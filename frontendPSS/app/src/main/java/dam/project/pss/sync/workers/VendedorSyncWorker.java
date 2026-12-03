package dam.project.pss.sync.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.gson.Gson;

import java.util.List;

import dam.project.pss.data.local.dao.PendingSyncDao;
import dam.project.pss.data.local.entity.PendingSyncEntity;
import dam.project.pss.data.remote.api.ApiClient;
import dam.project.pss.data.remote.api.VendedorApiService;
import dam.project.pss.data.remote.dto.request.VendedorDto;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.dao.VendedorDao;
import dam.project.pss.database.entity.Vendedor;
import retrofit2.Response;

public class VendedorSyncWorker extends Worker {

    private final PendingSyncDao pendingSyncDao;
    private final VendedorDao vendedorDao;
    private final VendedorApiService vendedorApiService;
    private final Gson gson;

    public VendedorSyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        AppDatabase db = AppDatabase.getInstance(context);
        this.pendingSyncDao = db.pendingSyncDao();
        this.vendedorDao = db.vendedorDao();
        this.vendedorApiService = ApiClient.getVendedorApiService(context);
        this.gson = new Gson();
    }

    @NonNull
    @Override
    public Result doWork() {
        List<PendingSyncEntity> pendingList = pendingSyncDao.getPendingByEntityType("VENDEDOR");

        if (pendingList == null || pendingList.isEmpty()) {
            return Result.success();
        }

        boolean hasError = false;

        for (PendingSyncEntity pending : pendingList) {
            try {
                VendedorDto dto = gson.fromJson(pending.getPayloadJson(), VendedorDto.class);
                if (dto == null) {
                    pendingSyncDao.delete(pending);
                    continue;
                }

                Response<ApiResponse<VendedorDto>> response;
                if ("CREATE".equals(pending.getOperation())) {
                    response = vendedorApiService.registrarVendedor(dto).execute();
                } else if ("UPDATE".equals(pending.getOperation()) && dto.getId() != null) {
                    response = vendedorApiService.actualizarVendedor(dto.getId(), dto).execute();
                } else {
                    response = vendedorApiService.registrarVendedor(dto).execute();
                }

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    VendedorDto resultDto = response.body().getData();
                    Vendedor localVendedor = vendedorDao.getById(pending.getLocalEntityId());

                    if (localVendedor != null) {
                        if (resultDto != null && resultDto.getId() != null) {
                            localVendedor.setIdNube(resultDto.getId());
                        }
                        localVendedor.setSincronizado(true);
                        localVendedor.setUltimoIntentoSync(System.currentTimeMillis());
                        vendedorDao.update(localVendedor);
                    }

                    pendingSyncDao.delete(pending);
                } else {
                    pending.setRetryCount(pending.getRetryCount() + 1);
                    pendingSyncDao.update(pending);
                    hasError = true;
                }
            } catch (Exception e) {
                e.printStackTrace();
                pending.setRetryCount(pending.getRetryCount() + 1);
                pendingSyncDao.update(pending);
                hasError = true;
            }
        }

        return hasError ? Result.retry() : Result.success();
    }
}
