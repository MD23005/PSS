package dam.project.pss.data.repository;

import android.content.Context;

import java.util.HashMap;
import java.util.Map;

import dam.project.pss.data.remote.api.ApiClient;
import dam.project.pss.data.remote.api.AuthApiService;
import dam.project.pss.data.remote.dto.request.LoginRequest;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import dam.project.pss.data.remote.dto.response.AuthResponse;
import dam.project.pss.data.remote.dto.response.TwoFactorResponse;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.AppExecutors;
import dam.project.pss.database.dao.UsuarioDao;
import dam.project.pss.database.entity.Usuario;
import dam.project.pss.netutils.internetVerifier;
import dam.project.pss.security.BCryptUtils;
import dam.project.pss.session.SessionManager;
import dam.project.pss.utils.Result;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.google.gson.Gson;
import android.util.Log;
import java.io.IOException;

public class AuthRepository {

    public interface AuthCallback<T> {
        void onResult(Result<T> result);
    }

    private final Context context;
    private final AuthApiService authApiService;
    private final UsuarioDao usuarioDao;
    private final SessionManager sessionManager;

    public AuthRepository(Context context) {
        this.context = context.getApplicationContext();
        this.authApiService = ApiClient.getAuthApiService(this.context);
        this.usuarioDao = AppDatabase.getInstance(this.context).usuarioDao();
        this.sessionManager = SessionManager.getInstance(this.context);
    }

    /**
     * Inicia sesión intentando autenticación online si hay red; de lo contrario, intenta offline.
     */
    public void login(String email, String password, AuthCallback<AuthResponse> callback) {
        boolean isOnline = internetVerifier.existeConexionInternet(context);

        if (isOnline) {
            loginOnline(email, password, callback);
        } else {
            loginOfflinePasswordCheck(email, password, callback);
        }
    }

    private void loginOnline(String email, String password,
                             AuthCallback<AuthResponse> callback) {

        LoginRequest request = new LoginRequest(email, password);

        authApiService.login(request).enqueue(
                new Callback<AuthResponse>() {

                    @Override
                    public void onResponse(
                            Call<AuthResponse> call,
                            Response<AuthResponse> response) {

                        // Registrar información de la respuesta HTTP
                        Log.d("LOGIN_API", "Código HTTP: " + response.code());

                        // Comprobar si la respuesta HTTP fue exitosa
                        if (!response.isSuccessful()) {

                            String errorMessage = "Error HTTP " + response.code();

                            try {
                                if (response.errorBody() != null) {
                                    String errorBody = response.errorBody().string();

                                    Log.e("LOGIN_API", "Error del servidor: " + errorBody);

                                    if (!errorBody.trim().isEmpty()) {
                                        errorMessage += ": " + errorBody;
                                    }
                                }
                            } catch (IOException e) {
                                Log.e("LOGIN_API", "No se pudo leer errorBody", e);
                            }

                            callback.onResult(Result.error(errorMessage));
                            return;
                        }

                        // Obtener directamente el AuthResponse
                        AuthResponse authData = response.body();

                        if (authData == null) {
                            Log.e("LOGIN_API", "El servidor devolvió un body nulo");

                            callback.onResult(
                                    Result.error("El servidor devolvió una respuesta vacía")
                            );
                            return;
                        }

                        // Registrar información de autenticación
                        Log.d("LOGIN_API", "Mensaje: " + authData.getMessage());
                        Log.d("LOGIN_API", "Cloud User ID: " + authData.getCloudUserId());

                        // Credenciales válidas: iniciar el proceso 2FA
                        enviarCodigo2FA(email, result2FA -> {

                            if (result2FA == null) {
                                callback.onResult(
                                        Result.error("No se recibió respuesta del servicio 2FA")
                                );
                                return;
                            }

                            if (result2FA.isSuccess()) {

                                authData.setRequiresOtp(true);

                                Log.d("LOGIN_API", "Login correcto. Código 2FA enviado.");

                                callback.onResult(Result.success(authData));

                            } else {

                                String message = result2FA.getMessage();

                                if (message == null || message.trim().isEmpty()) {
                                    message = "No se pudo completar el envío del código 2FA";
                                }

                                Log.e("LOGIN_API", "Error 2FA: " + message);

                                callback.onResult(Result.error(message));
                            }
                        });
                    }
                    @Override
                    public void onFailure(
                            Call<AuthResponse> call,
                            Throwable t) {

                        Log.e("LOGIN_API",
                                "Falló la conexión con el servidor. Se intentará login offline.",
                                t);

                        // Fallback a autenticación local
                        loginOfflinePasswordCheck(email, password, callback);
                    }
                });
            }

    public void enviarCodigo2FA(String email, AuthCallback<TwoFactorResponse> callback) {
        Map<String, String> body = new HashMap<>();
        body.put("email", email);

        authApiService.enviarCodigo2FA(body).enqueue(new Callback<TwoFactorResponse>() {
            @Override
            public void onResponse(Call<TwoFactorResponse> call, Response<TwoFactorResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onResult(Result.success(response.body()));
                } else {
                    callback.onResult(Result.error("No se pudo enviar el código 2FA al correo"));
                }
            }

            @Override
            public void onFailure(Call<TwoFactorResponse> call, Throwable t) {
                callback.onResult(Result.error("Error al enviar código 2FA: " + t.getMessage(), t));
            }
        });
    }

    public void verifyOtp(String email, String otpCode, AuthCallback<AuthResponse> callback) {
        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("codigo", otpCode);

        authApiService.verificarCodigo2FA(body).enqueue(new Callback<TwoFactorResponse>() {
            @Override
            public void onResponse(Call<TwoFactorResponse> call, Response<TwoFactorResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isVerificado()) {
                    AppExecutors.getInstance().diskIO().execute(() -> {
                        Usuario localUsuario = usuarioDao.getByEmail(email);
                        int localId = localUsuario != null ? localUsuario.getId() : -1;
                        Long cloudId = localUsuario != null ? localUsuario.getIdNube() : null;
                        String rol = localUsuario != null && localUsuario.getRol() != null ? localUsuario.getRol() : "vendedor";

                        AuthResponse authData = new AuthResponse(false, "token_online_placeholder", "2FA verificado exitosamente", cloudId, rol);

                        sessionManager.createOnlineSession(
                                localId,
                                cloudId,
                                email,
                                rol,
                                authData.getToken()
                        );

                        AppExecutors.getInstance().mainThread().execute(() ->
                                callback.onResult(Result.success(authData)));
                    });
                } else {
                    String msg = response.body() != null && response.body().getMensaje() != null
                            ? response.body().getMensaje()
                            : "Código 2FA incorrecto o expirado";
                    callback.onResult(Result.error(msg));
                }
            }

            @Override
            public void onFailure(Call<TwoFactorResponse> call, Throwable t) {
                callback.onResult(Result.error("Error al conectar con el servidor para validar 2FA: " + t.getMessage(), t));
            }
        });
    }

    private void loginOfflinePasswordCheck(String email, String password, AuthCallback<AuthResponse> callback) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            Usuario usuario = usuarioDao.getByEmail(email);

            if (usuario == null) {
                AppExecutors.getInstance().mainThread().execute(() ->
                        callback.onResult(Result.error("Usuario no registrado localmente.")));
                return;
            }

            boolean passwordValid = BCryptUtils.verify(password, usuario.getPassword())
                    || password.equals(usuario.getPassword());

            if (!passwordValid) {
                AppExecutors.getInstance().mainThread().execute(() ->
                        callback.onResult(Result.error("Credenciales incorrectas.")));
                return;
            }

            // Credenciales válidas: indicar que requiere PIN local
            AuthResponse offlineResponse = new AuthResponse(false, null, "Contraseña correcta. Requiere PIN local.", usuario.getIdNube(), usuario.getRol());
            AppExecutors.getInstance().mainThread().execute(() ->
                    callback.onResult(Result.success(offlineResponse)));
        });
    }

    public void verifyLocalPinAndStartSession(String email, String pin, AuthCallback<Boolean> callback) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            Usuario usuario = usuarioDao.getByEmail(email);

            if (usuario == null || usuario.getPin() == null) {
                AppExecutors.getInstance().mainThread().execute(() ->
                        callback.onResult(Result.error("No existe PIN configurado localmente.")));
                return;
            }

            boolean pinValid = BCryptUtils.verify(pin, usuario.getPin())
                    || pin.equals(usuario.getPin());

            if (pinValid) {
                sessionManager.createOfflineSession(
                        usuario.getId(),
                        usuario.getIdNube(),
                        usuario.getEmail(),
                        usuario.getRol() != null ? usuario.getRol() : "vendedor"
                );
                AppExecutors.getInstance().mainThread().execute(() ->
                        callback.onResult(Result.success(true)));
            } else {
                AppExecutors.getInstance().mainThread().execute(() ->
                        callback.onResult(Result.error("PIN local incorrecto.")));
            }
        });
    }
}
