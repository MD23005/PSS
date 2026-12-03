package dam.project.pss.data.repository;

import android.content.Context;

import com.google.gson.Gson;

import dam.project.pss.data.local.dao.PendingSyncDao;
import dam.project.pss.data.local.entity.PendingSyncEntity;
import dam.project.pss.data.remote.api.ApiClient;
import dam.project.pss.data.remote.api.UsuarioApiService;
import dam.project.pss.data.remote.dto.request.UsuarioDto;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.AppExecutors;
import dam.project.pss.database.dao.UsuarioDao;
import dam.project.pss.database.entity.Usuario;
import dam.project.pss.netutils.internetVerifier;
import dam.project.pss.utils.Result;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsuarioRepository {

    public interface RepositoryCallback<T> {
        void onResult(Result<T> result);
    }

    private final Context context;
    private final UsuarioDao usuarioDao;
    private final PendingSyncDao pendingSyncDao;
    private final UsuarioApiService usuarioApiService;
    private final Gson gson;

    public UsuarioRepository(Context context) {
        this.context = context.getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(this.context);
        this.usuarioDao = db.usuarioDao();
        this.pendingSyncDao = db.pendingSyncDao();
        this.usuarioApiService = ApiClient.getUsuarioApiService(this.context);
        this.gson = new Gson();
    }

    /**
     * Registra el usuario en Room (local) e intenta enviarlo a la API en la nube si hay red.
     * Si no hay red o la API falla, se encola la sincronización en PendingSyncDao.
     */
    public void registrarUsuario(Usuario usuario, String rawPassword, RepositoryCallback<Usuario> callback) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            try {
                long insertedId = usuarioDao.insert(usuario);
                usuario.setId((int) insertedId);

                UsuarioDto dto = mapEntityToDto(usuario, rawPassword);
                boolean isOnline = internetVerifier.existeConexionInternet(context);

                if (isOnline) {
                    sincronizarUsuarioOnline(usuario, dto, callback);
                } else {
                    encolarYCerrarOffline(usuario, dto, callback);
                }
            } catch (Exception e) {
                AppExecutors.getInstance().mainThread().execute(() ->
                        callback.onResult(Result.error("Error al registrar usuario localmente: " + e.getMessage(), e)));
            }
        });
    }

    public void registrarUsuario(Usuario usuario, RepositoryCallback<Usuario> callback) {
        registrarUsuario(usuario, usuario.getPassword(), callback);
    }

    private void sincronizarUsuarioOnline(
            Usuario usuario,
            UsuarioDto dto,
            RepositoryCallback<Usuario> callback) {

        usuarioApiService.registrarUsuario(dto)
                .enqueue(new Callback<ApiResponse<UsuarioDto>>() {

                    @Override
                    public void onResponse(
                            Call<ApiResponse<UsuarioDto>> call,
                            Response<ApiResponse<UsuarioDto>> response) {

                        android.util.Log.d("REGISTRO_NUBE",
                                "URL: " + call.request().url());

                        android.util.Log.d("REGISTRO_NUBE",
                                "HTTP: " + response.code());

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isSuccess()) {

                            UsuarioDto responseDto = response.body().getData();

                            AppExecutors.getInstance().diskIO().execute(() -> {

                                if (responseDto != null
                                        && responseDto.getId() != null) {
                                    usuario.setIdNube(responseDto.getId());
                                }

                                usuario.setSincronizado(true);
                                usuario.setUltimoIntentoSync(
                                        System.currentTimeMillis());

                                usuarioDao.update(usuario);

                                pendingSyncDao.deletePendingForEntity(
                                        "USUARIO", usuario.getId());

                                AppExecutors.getInstance().mainThread().execute(
                                        () -> callback.onResult(Result.success(usuario)));
                            });

                        } else {

                            android.util.Log.e("REGISTRO_NUBE",
                                    "Error HTTP: " + response.code());

                            try {
                                if (response.errorBody() != null) {
                                    android.util.Log.e("REGISTRO_NUBE",
                                            response.errorBody().string());
                                }
                            } catch (Exception e) {
                                android.util.Log.e("REGISTRO_NUBE",
                                        "No se pudo leer el error", e);
                            }

                            encolarYCerrarOffline(usuario, dto, callback);
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ApiResponse<UsuarioDto>> call,
                            Throwable t) {

                        android.util.Log.e("REGISTRO_NUBE",
                                "Falló la conexión al registrar usuario", t);

                        encolarYCerrarOffline(usuario, dto, callback);
                    }
                });
    }

    private void encolarYCerrarOffline(Usuario usuario, UsuarioDto dto, RepositoryCallback<Usuario> callback) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            usuario.setSincronizado(false);
            usuarioDao.update(usuario);

            PendingSyncEntity pendingSync = new PendingSyncEntity(
                    "USUARIO",
                    usuario.getId(),
                    "CREATE",
                    gson.toJson(dto)
            );
            pendingSyncDao.insert(pendingSync);

            AppExecutors.getInstance().mainThread().execute(() ->
                    callback.onResult(Result.success(usuario)));
        });
    }

    public UsuarioDto mapEntityToDto(Usuario usuario, String rawPassword) {
        return new UsuarioDto(
                usuario.getIdNube(),
                usuario.getNombres(),
                usuario.getApellidos(),
                usuario.getDui(),
                usuario.getTelefono(),
                usuario.getEmail(),
                usuario.getAliasPublico(),
                rawPassword != null ? rawPassword : usuario.getPassword(),
                usuario.getDepartamento(),
                usuario.getImagenDuiUri(),
                usuario.getRol()
        );
    }
}
