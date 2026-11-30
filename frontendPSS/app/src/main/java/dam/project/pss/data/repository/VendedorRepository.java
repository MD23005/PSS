package dam.project.pss.data.repository;

import android.content.Context;

import com.google.gson.Gson;

import dam.project.pss.data.local.dao.PendingSyncDao;
import dam.project.pss.data.local.entity.PendingSyncEntity;
import dam.project.pss.data.remote.api.ApiClient;
import dam.project.pss.data.remote.api.VendedorApiService;
import dam.project.pss.data.remote.dto.request.VendedorDto;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.AppExecutors;
import dam.project.pss.database.dao.VendedorDao;
import dam.project.pss.database.entity.Vendedor;
import dam.project.pss.netutils.internetVerifier;
import dam.project.pss.utils.Result;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VendedorRepository {

    public interface RepositoryCallback<T> {
        void onResult(Result<T> result);
    }

    private final Context context;
    private final VendedorDao vendedorDao;
    private final PendingSyncDao pendingSyncDao;
    private final VendedorApiService vendedorApiService;
    private final Gson gson;

    public VendedorRepository(Context context) {
        this.context = context.getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(this.context);
        this.vendedorDao = db.vendedorDao();
        this.pendingSyncDao = db.pendingSyncDao();
        this.vendedorApiService = ApiClient.getVendedorApiService(this.context);
        this.gson = new Gson();
    }

    /**
     * Guarda el vendedor localmente en Room y registra o ejecuta la sincronización con el servidor.
     */
    public void registrarVendedor(Vendedor vendedor, RepositoryCallback<Vendedor> callback) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            try {
                long insertedId = vendedorDao.insert(vendedor);
                vendedor.setId((int) insertedId);

                boolean isOnline = internetVerifier.existeConexionInternet(context);

                if (isOnline) {
                    sincronizarVendedorOnline(vendedor, callback);
                } else {
                    vendedor.setSincronizado(false);
                    vendedorDao.update(vendedor);

                    VendedorDto dto = mapEntityToDto(vendedor);
                    PendingSyncEntity pendingSync = new PendingSyncEntity(
                            "VENDEDOR",
                            vendedor.getId(),
                            "CREATE",
                            gson.toJson(dto)
                    );
                    pendingSyncDao.insert(pendingSync);

                    AppExecutors.getInstance().mainThread().execute(() ->
                            callback.onResult(Result.success(vendedor)));
                }
            } catch (Exception e) {
                AppExecutors.getInstance().mainThread().execute(() ->
                        callback.onResult(Result.error("Error al registrar vendedor localmente: " + e.getMessage(), e)));
            }
        });
    }

    private void sincronizarVendedorOnline(Vendedor vendedor, RepositoryCallback<Vendedor> callback) {
        VendedorDto dto = mapEntityToDto(vendedor);

        vendedorApiService.registrarVendedor(dto).enqueue(new Callback<ApiResponse<VendedorDto>>() {
            @Override
            public void onResponse(Call<ApiResponse<VendedorDto>> call, Response<ApiResponse<VendedorDto>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    VendedorDto responseDto = response.body().getData();

                    AppExecutors.getInstance().diskIO().execute(() -> {
                        if (responseDto != null && responseDto.getId() != null) {
                            vendedor.setIdNube(responseDto.getId());
                        }
                        vendedor.setSincronizado(true);
                        vendedor.setUltimoIntentoSync(System.currentTimeMillis());
                        vendedorDao.update(vendedor);

                        pendingSyncDao.deletePendingForEntity("VENDEDOR", vendedor.getId());

                        AppExecutors.getInstance().mainThread().execute(() ->
                                callback.onResult(Result.success(vendedor)));
                    });
                } else {
                    encolarYCerrarOffline(vendedor, dto, callback);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<VendedorDto>> call, Throwable t) {
                encolarYCerrarOffline(vendedor, dto, callback);
            }
        });
    }

    private void encolarYCerrarOffline(Vendedor vendedor, VendedorDto dto, RepositoryCallback<Vendedor> callback) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            vendedor.setSincronizado(false);
            vendedorDao.update(vendedor);

            PendingSyncEntity pendingSync = new PendingSyncEntity(
                    "VENDEDOR",
                    vendedor.getId(),
                    "CREATE",
                    gson.toJson(dto)
            );
            pendingSyncDao.insert(pendingSync);

            AppExecutors.getInstance().mainThread().execute(() ->
                    callback.onResult(Result.success(vendedor)));
        });
    }

    public VendedorDto mapEntityToDto(Vendedor vendedor) {
        return new VendedorDto(
                vendedor.getIdNube(),
                vendedor.getNombres(),
                vendedor.getApellidos(),
                vendedor.getDui(),
                vendedor.getTelefono(),
                vendedor.getEmail(),
                vendedor.getAliasPublico(),
                vendedor.getPassword(),
                vendedor.getDepartamento(),
                vendedor.getImagenDuiUri()
        );
    }
}
