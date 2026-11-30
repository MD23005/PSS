package dam.project.pss.data.remote.api;

import dam.project.pss.data.remote.dto.request.LoginRequest;
import dam.project.pss.data.remote.dto.request.VerifyOtpRequest;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import dam.project.pss.data.remote.dto.response.AuthResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApiService {

    @POST("api/v1/auth/login")
    Call<ApiResponse<AuthResponse>> login(@Body LoginRequest loginRequest);

    @POST("api/v1/auth/verify-otp")
    Call<ApiResponse<AuthResponse>> verifyOtp(@Body VerifyOtpRequest verifyOtpRequest);
}
