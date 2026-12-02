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
import dam.project.pss.data.remote.api.UsuarioApiService;
import dam.project.pss.data.remote.dto.request.UsuarioDto;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.dao.UsuarioDao;
import dam.project.pss.database.entity.Usuario;
import retrofit2.Response;

public class UsuarioSyncWorker extends Worker {

    private final PendingSyncDao pendingSyncDao;
    private final UsuarioDao usuarioDao;
    private final UsuarioApiService usuarioApiService;
    private final Gson gson;

    public UsuarioSyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        AppDatabase db = AppDatabase.getInstance(context);
        this.pendingSyncDao = db.pendingSyncDao();
        this.usuarioDao = db.usuarioDao();
        this.usuarioApiService = ApiClient.getUsuarioApiService(context);
        this.gson = new Gson();
    }

    @NonNull
    @Override
    public Result doWork() {
        List<PendingSyncEntity> pendingList = pendingSyncDao.getPendingByEntityType("USUARIO");

        if (pendingList == null || pendingList.isEmpty()) {
            return Result.success();
        }

        boolean hasError = false;

        for (PendingSyncEntity pending : pendingList) {
            try {
                UsuarioDto dto = gson.fromJson(pending.getPayloadJson(), UsuarioDto.class);
                if (dto == null) {
                    pendingSyncDao.delete(pending);
                    continue;
                }

                Response<ApiResponse<UsuarioDto>> response;
                if ("CREATE".equals(pending.getOperation())) {
                    response = usuarioApiService.registrarUsuario(dto).execute();
                } else if ("UPDATE".equals(pending.getOperation()) && dto.getId() != null) {
                    response = usuarioApiService.actualizarUsuario(dto).execute();
                } else {
                    response = usuarioApiService.registrarUsuario(dto).execute();
                }

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    UsuarioDto resultDto = response.body().getData();
                    Usuario localUsuario = usuarioDao.getById(pending.getLocalEntityId());

                    if (localUsuario != null) {
                        if (resultDto != null && resultDto.getId() != null) {
                            localUsuario.setIdNube(resultDto.getId());
                        }
                        localUsuario.setSincronizado(true);
                        localUsuario.setUltimoIntentoSync(System.currentTimeMillis());
                        usuarioDao.update(localUsuario);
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
