package dam.project.pss.data.remote.api;

import android.content.Context;

import java.util.concurrent.TimeUnit;

import dam.project.pss.session.SessionManager;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static final String BASE_URL = "http://127.0.0.1:8080/"; // IP para emulador Android apuntando a Spring Boot local
    private static Retrofit retrofit;

    public static synchronized Retrofit getClient(Context context) {
        if (retrofit == null) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .addInterceptor(new Interceptor() {
                        @Override
                        public Response intercept(Chain chain) throws java.io.IOException {
                            Request originalRequest = chain.request();
                            Request.Builder builder = originalRequest.newBuilder();

                            SessionManager sessionManager = SessionManager.getInstance(context);
                            String token = sessionManager.getJwtToken();

                            if (token != null && !token.trim().isEmpty()) {
                                builder.header("Authorization", "Bearer " + token);
                            }

                            builder.header("Accept", "application/json");
                            return chain.proceed(builder.build());
                        }
                    })
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .writeTimeout(15, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static AuthApiService getAuthApiService(Context context) {
        return getClient(context).create(AuthApiService.class);
    }

    public static UsuarioApiService getUsuarioApiService(Context context) {
        return getClient(context).create(UsuarioApiService.class);
    }

    public static CategoriaApiService getCategoriaApiService(Context context) {
        return getClient(context).create(CategoriaApiService.class);
    }

    public static ProductoApiService getProductoApiService(Context context) {
        return getClient(context).create(ProductoApiService.class);
    }
}
