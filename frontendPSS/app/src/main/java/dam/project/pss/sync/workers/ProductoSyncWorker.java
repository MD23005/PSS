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
import dam.project.pss.data.remote.api.ProductoApiService;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.dao.ProductoDao;
import dam.project.pss.database.entity.Producto;
import retrofit2.Response;

public class ProductoSyncWorker extends Worker {

    private final PendingSyncDao pendingSyncDao;
    private final ProductoDao productoDao;
    private final ProductoApiService productoApiService;
    private final Gson gson;

    public ProductoSyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        AppDatabase db = AppDatabase.getInstance(context);
        this.pendingSyncDao = db.pendingSyncDao();
        this.productoDao = db.productoDao();
        this.productoApiService = ApiClient.getProductoApiService(context);
        this.gson = new Gson();
    }

    @NonNull
    @Override
    public Result doWork() {
        List<PendingSyncEntity> pendingList = pendingSyncDao.getPendingByEntityType("PRODUCTO");

        if (pendingList == null || pendingList.isEmpty()) {
            return Result.success();
        }

        boolean hasError = false;

        for (PendingSyncEntity pending : pendingList) {
            try {
                Producto producto = gson.fromJson(pending.getPayloadJson(), Producto.class);
                if (producto == null) {
                    pendingSyncDao.delete(pending);
                    continue;
                }

                Response<ApiResponse<Producto>> response = productoApiService.crearProducto(producto).execute();

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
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
