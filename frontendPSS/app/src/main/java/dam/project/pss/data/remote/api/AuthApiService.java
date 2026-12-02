package dam.project.pss.data.remote.api;

import java.util.Map;

import dam.project.pss.data.remote.dto.request.LoginRequest;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import dam.project.pss.data.remote.dto.response.AuthResponse;
import dam.project.pss.data.remote.dto.response.TwoFactorResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApiService {

    @POST("api/usuarios/login")
    Call<AuthResponse> login(@Body LoginRequest loginRequest);

    @POST("api/2fa/enviar")
    Call<TwoFactorResponse> enviarCodigo2FA(@Body Map<String, String> body);

    @POST("api/2fa/verificar")
    Call<TwoFactorResponse> verificarCodigo2FA(@Body Map<String, String> body);
}
