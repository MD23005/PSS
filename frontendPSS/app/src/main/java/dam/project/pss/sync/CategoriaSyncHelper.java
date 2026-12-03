package dam.project.pss.sync;

import android.content.Context;

import java.util.List;

import dam.project.pss.data.remote.api.ApiClient;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.AppExecutors;
import dam.project.pss.database.entity.Categoria;
import dam.project.pss.netutils.internetVerifier;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoriaSyncHelper {

    public static void sincronizarCategorias(Context context) {
        if (context == null) return;
        Context appContext = context.getApplicationContext();

        boolean isOnline = internetVerifier.existeConexionInternet(appContext);
        if (isOnline) {
            ApiClient.getCategoriaApiService(appContext).listarCategorias().enqueue(new Callback<List<Categoria>>() {
                @Override
                public void onResponse(Call<List<Categoria>> call, Response<List<Categoria>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<Categoria> remoteCategorias = response.body();
                        AppExecutors.getInstance().diskIO().execute(() -> {
                            try {
                                AppDatabase.getInstance(appContext).categoriaDao().insertAll(remoteCategorias);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        });
                    }
                }

                @Override
                public void onFailure(Call<List<Categoria>> call, Throwable t) {
                    // Si falla la red, se mantiene la caché local de Room
                }
            });
        }
    }
}
