

package dam.project.pss.comprador_backend.repository;

import android.content.Context;
import android.util.Log;

import dam.project.pss.comprador_backend.api.CompradorApiService;
import dam.project.pss.comprador_backend.dto.CompradorRegistroRequest;
import dam.project.pss.comprador_backend.dto.CompradorResponse;
import dam.project.pss.data.remote.api.ApiClient;
import dam.project.pss.data.remote.dto.request.LoginRequest;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import dam.project.pss.data.remote.dto.response.AuthResponse;
import dam.project.pss.session.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CompradorRepository {

    private static final String TAG = "CompradorRepository";

    public interface ResultadoCallback<T> {
        void onSuccess(T resultado);
        void onError(String mensaje);
    }

    private final CompradorApiService apiService;
    private final SessionManager sessionManager;

    public CompradorRepository(Context context) {
        Context appContext = context.getApplicationContext();
        apiService = ApiClient.getCompradorApiService(appContext);
        sessionManager = SessionManager.getInstance(appContext);
    }

    public void registrar(
            CompradorRegistroRequest request,
            ResultadoCallback<CompradorResponse> callback) {

        apiService.registrarComprador(request)
                .enqueue(new Callback<CompradorResponse>() {

                    @Override
                    public void onResponse(
                            Call<CompradorResponse> call,
                            Response<CompradorResponse> response) {

                        Log.d(TAG, "Respuesta de registro. Código HTTP: "
                                + response.code());

                        if (response.isSuccessful() && response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            callback.onError(
                                    obtenerMensajeError(response.code())
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<CompradorResponse> call,
                            Throwable t) {

                        Log.e(TAG, "Fallo al conectar durante el registro", t);

                        callback.onError(
                                obtenerDetalleConexion(t)
                        );
                    }
                });
    }

    public void login(
            String email,
            String password,
            ResultadoCallback<AuthResponse> callback) {

        sessionManager.clearSession();

        LoginRequest request = new LoginRequest(email, password);

        apiService.loginComprador(request)
                .enqueue(new Callback<ApiResponse<AuthResponse>>() {

                    @Override
                    public void onResponse(
                            Call<ApiResponse<AuthResponse>> call,
                            Response<ApiResponse<AuthResponse>> response) {

                        Log.d(TAG, "Respuesta de login. Código HTTP: "
                                + response.code());

                        if (!response.isSuccessful()
                                || response.body() == null
                                || !response.body().isSuccess()
                                || response.body().getData() == null) {

                            callback.onError(
                                    obtenerMensajeError(response.code())
                            );
                            return;
                        }

                        AuthResponse auth = response.body().getData();

                        if (auth.getToken() == null
                                || auth.getToken().trim().isEmpty()
                                || auth.getCloudUserId() == null) {

                            callback.onError(
                                    "El servidor no devolvió una sesión válida."
                            );
                            return;
                        }

                        sessionManager.createOnlineSession(
                                -1,
                                auth.getCloudUserId(),
                                email.trim(),
                                "COMPRADOR",
                                auth.getToken()
                        );

                        callback.onSuccess(auth);
                    }

                    @Override
                    public void onFailure(
                            Call<ApiResponse<AuthResponse>> call,
                            Throwable t) {

                        Log.e(TAG, "Fallo al conectar durante el login", t);

                        callback.onError(
                                obtenerDetalleConexion(t)
                        );
                    }
                });
    }

    private String obtenerDetalleConexion(Throwable t) {
        String detalle = t.getMessage();

        if (detalle == null || detalle.trim().isEmpty()) {
            detalle = "Sin detalles adicionales";
        }

        return "Error de conexión (" +
                t.getClass().getSimpleName() + "): " + detalle;
    }

    private String obtenerMensajeError(int codigo) {

        switch (codigo) {
            case 400:
                return "Los datos enviados no son válidos.";

            case 401:
                return "Correo o contraseña incorrectos.";

            case 403:
                return "No tienes permiso para realizar esta operación.";

            case 404:
                return "No se encontró el recurso solicitado.";

            case 409:
                return "El correo o DUI ya se encuentra registrado.";

            case 500:
                return "Ocurrió un error interno en el servidor.";

            default:
                return "No se pudo completar la operación. Código: " + codigo;
        }
    }
}
