package dam.project.pss.data.repository;

import android.content.Context;

import dam.project.pss.data.remote.api.ApiClient;
import dam.project.pss.data.remote.api.AuthApiService;
import dam.project.pss.data.remote.dto.request.LoginRequest;
import dam.project.pss.data.remote.dto.request.VerifyOtpRequest;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import dam.project.pss.data.remote.dto.response.AuthResponse;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.AppExecutors;
import dam.project.pss.database.dao.VendedorDao;
import dam.project.pss.database.entity.Vendedor;
import dam.project.pss.netutils.internetVerifier;
import dam.project.pss.security.BCryptUtils;
import dam.project.pss.session.SessionManager;
import dam.project.pss.utils.Result;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {

    public interface AuthCallback<T> {
        void onResult(Result<T> result);
    }

    private final Context context;
    private final AuthApiService authApiService;
    private final VendedorDao vendedorDao;
    private final SessionManager sessionManager;

    public AuthRepository(Context context) {
        this.context = context.getApplicationContext();
        this.authApiService = ApiClient.getAuthApiService(this.context);
        this.vendedorDao = AppDatabase.getInstance(this.context).vendedorDao();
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

    private void loginOnline(String email, String password, AuthCallback<AuthResponse> callback) {
        LoginRequest request = new LoginRequest(email, password);
        authApiService.login(request).enqueue(new Callback<ApiResponse<AuthResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse>> call, Response<ApiResponse<AuthResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    AuthResponse authData = response.body().getData();
                    callback.onResult(Result.success(authData));
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "Error en autenticación remota";
                    // Fallback a offline en caso de falla de servidor
                    loginOfflinePasswordCheck(email, password, callback);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<AuthResponse>> call, Throwable t) {
                // Fallback a autenticación offline si falla la conexión
                loginOfflinePasswordCheck(email, password, callback);
            }
        });
    }

    public void verifyOtp(String email, String otpCode, AuthCallback<AuthResponse> callback) {
        VerifyOtpRequest request = new VerifyOtpRequest(email, otpCode);
        authApiService.verifyOtp(request).enqueue(new Callback<ApiResponse<AuthResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse>> call, Response<ApiResponse<AuthResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    AuthResponse authData = response.body().getData();
                    if (authData != null && authData.getToken() != null) {
                        AppExecutors.getInstance().diskIO().execute(() -> {
                            Vendedor localVendedor = vendedorDao.getByEmail(email);
                            int localId = localVendedor != null ? localVendedor.getId() : -1;

                            if (localVendedor != null && authData.getCloudUserId() != null) {
                                localVendedor.setIdNube(authData.getCloudUserId());
                                vendedorDao.update(localVendedor);
                            }

                            sessionManager.createOnlineSession(
                                    localId,
                                    authData.getCloudUserId(),
                                    email,
                                    authData.getRol() != null ? authData.getRol() : "vendedor",
                                    authData.getToken()
                            );

                            AppExecutors.getInstance().mainThread().execute(() ->
                                    callback.onResult(Result.success(authData)));
                        });
                    } else {
                        callback.onResult(Result.error("Token no recibido del servidor."));
                    }
                } else {
                    String errorMsg = response.body() != null ? response.body().getMessage() : "Código OTP inválido.";
                    callback.onResult(Result.error(errorMsg));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<AuthResponse>> call, Throwable t) {
                callback.onResult(Result.error("Error al conectar con el servidor para validar OTP: " + t.getMessage(), t));
            }
        });
    }

    private void loginOfflinePasswordCheck(String email, String password, AuthCallback<AuthResponse> callback) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            Vendedor vendedor = vendedorDao.getByEmail(email);

            if (vendedor == null) {
                AppExecutors.getInstance().mainThread().execute(() ->
                        callback.onResult(Result.error("Usuario no registrado localmente.")));
                return;
            }

            boolean passwordValid = BCryptUtils.verify(password, vendedor.getPassword())
                    || password.equals(vendedor.getPassword());

            if (!passwordValid) {
                AppExecutors.getInstance().mainThread().execute(() ->
                        callback.onResult(Result.error("Credenciales incorrectas.")));
                return;
            }

            // Credenciales válidas: indicar que requiere PIN local
            AuthResponse offlineResponse = new AuthResponse(true, null, "Contraseña correcta. Requiere PIN local.", vendedor.getIdNube(), vendedor.getRol());
            AppExecutors.getInstance().mainThread().execute(() ->
                    callback.onResult(Result.success(offlineResponse)));
        });
    }

    public void verifyLocalPinAndStartSession(String email, String pin, AuthCallback<Boolean> callback) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            Vendedor vendedor = vendedorDao.getByEmail(email);

            if (vendedor == null || vendedor.getPin() == null) {
                AppExecutors.getInstance().mainThread().execute(() ->
                        callback.onResult(Result.error("No existe PIN configurado localmente.")));
                return;
            }

            boolean pinValid = BCryptUtils.verify(pin, vendedor.getPin())
                    || pin.equals(vendedor.getPin());

            if (pinValid) {
                sessionManager.createOfflineSession(
                        vendedor.getId(),
                        vendedor.getIdNube(),
                        vendedor.getEmail(),
                        vendedor.getRol() != null ? vendedor.getRol() : "vendedor"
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
