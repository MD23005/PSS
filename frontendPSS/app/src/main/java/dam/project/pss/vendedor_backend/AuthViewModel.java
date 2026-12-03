package dam.project.pss.vendedor_backend;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import dam.project.pss.data.remote.dto.response.AuthResponse;
import dam.project.pss.data.repository.AuthRepository;
import dam.project.pss.utils.Result;

public class AuthViewModel extends AndroidViewModel {

    private final AuthRepository authRepository;
    private final MutableLiveData<Result<AuthResponse>> loginResult = new MutableLiveData<>();
    private final MutableLiveData<Result<AuthResponse>> otpResult = new MutableLiveData<>();
    private final MutableLiveData<Result<Boolean>> pinResult = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        this.authRepository = new AuthRepository(application);
    }

    public LiveData<Result<AuthResponse>> getLoginResult() {
        return loginResult;
    }

    public LiveData<Result<AuthResponse>> getOtpResult() {
        return otpResult;
    }

    public LiveData<Result<Boolean>> getPinResult() {
        return pinResult;
    }

    public void login(String email, String password) {
        loginResult.setValue(Result.loading());
        authRepository.login(email, password, result -> loginResult.setValue(result));
    }

    public void verifyOtp(String email, String otpCode) {
        otpResult.setValue(Result.loading());
        authRepository.verifyOtp(email, otpCode, result -> otpResult.setValue(result));
    }

    public void verifyLocalPin(String email, String pin) {
        pinResult.setValue(Result.loading());
        authRepository.verifyLocalPinAndStartSession(email, pin, result -> pinResult.setValue(result));
    }
}
