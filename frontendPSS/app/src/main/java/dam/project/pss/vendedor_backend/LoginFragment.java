package dam.project.pss.vendedor_backend;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;

import dam.project.pss.R;
import dam.project.pss.vendedor_backend.TwoFactorValidation.LocalPinDialogFragment;
import dam.project.pss.vendedor_backend.TwoFactorValidation.OtpDialogFragment;

public class LoginFragment extends Fragment {

    private static final String ARG_ROL = "rol";
    private AuthViewModel authViewModel;
    private String currentEmail;

    public LoginFragment() {
        // Required empty public constructor
    }

    public static LoginFragment newInstance(String rol) {
        LoginFragment fragment = new LoginFragment();
        Bundle args = new Bundle();
        args.putString(ARG_ROL, rol);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.login_activty, container, false);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        TextView tvRol = view.findViewById(R.id.tvRol);
        TextInputEditText edtEmail = view.findViewById(R.id.edtEmail);
        TextInputEditText edtPass = view.findViewById(R.id.edtPass);
        CheckBox chkBot = view.findViewById(R.id.chkBot);
        AppCompatButton btnLogin = view.findViewById(R.id.btnLogin);

        String selectedRol = getArguments() != null ? getArguments().getString(ARG_ROL) : null;
        if (selectedRol == null && getActivity() != null && getActivity().getIntent() != null) {
            selectedRol = getActivity().getIntent().getStringExtra("rol");
        }

        if (selectedRol != null && tvRol != null) {
            tvRol.setText(selectedRol);
        }

        observeViewModel();

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> {
                if (chkBot != null && !chkBot.isChecked()) {
                    Toast.makeText(getContext(), "Por favor confirme que no es un robot", Toast.LENGTH_SHORT).show();
                    return;
                }

                String email = edtEmail != null && edtEmail.getText() != null ? edtEmail.getText().toString().trim() : "";
                String password = edtPass != null && edtPass.getText() != null ? edtPass.getText().toString().trim() : "";

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(getContext(), "Por favor ingrese su correo y contraseña", Toast.LENGTH_SHORT).show();
                    return;
                }

                currentEmail = email;
                Toast.makeText(getContext(), "Verificando credenciales...", Toast.LENGTH_SHORT).show();
                authViewModel.login(email, password);
            });
        }

        return view;
    }

    private void observeViewModel() {
        authViewModel.getLoginResult().observe(getViewLifecycleOwner(), result -> {
            if (result == null) return;

            if (result.isSuccess()) {
                if (result.getData() != null && result.getData().isRequiresOtp() && result.getData().getToken() == null) {
                    // Flujo Online: requiere validar OTP
                    showOtpDialog(currentEmail);
                } else {
                    // Flujo Offline: contraseña validada localmente, requiere PIN
                    showLocalPinDialog(currentEmail);
                }
            } else if (result.isError()) {
                Toast.makeText(getContext(), result.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        authViewModel.getOtpResult().observe(getViewLifecycleOwner(), result -> {
            if (result == null) return;

            if (result.isSuccess()) {
                Toast.makeText(getContext(), "¡Sesión iniciada correctamente (Online)!", Toast.LENGTH_SHORT).show();
                // Redirección al Home
            } else if (result.isError()) {
                Toast.makeText(getContext(), "Error OTP: " + result.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        authViewModel.getPinResult().observe(getViewLifecycleOwner(), result -> {
            if (result == null) return;

            if (result.isSuccess()) {
                Toast.makeText(getContext(), "¡PIN correcto! Sesión offline iniciada.", Toast.LENGTH_SHORT).show();
                // Redirección al Home en modo limitado
            } else if (result.isError()) {
                Toast.makeText(getContext(), result.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showOtpDialog(String email) {
        OtpDialogFragment dialog = OtpDialogFragment.newInstance(email);
        dialog.setOnOtpVerifiedListener(otpCode -> {
            Toast.makeText(getContext(), "Validando OTP con el servidor...", Toast.LENGTH_SHORT).show();
            authViewModel.verifyOtp(email, otpCode);
        });
        dialog.show(getChildFragmentManager(), "OTP_DIALOG");
    }

    private void showLocalPinDialog(String email) {
        LocalPinDialogFragment dialog = LocalPinDialogFragment.newInstance(email);
        dialog.setOnPinVerifiedListener(isValidPin -> {
            if (isValidPin) {
                authViewModel.verifyLocalPin(email, "1234"); // o delegar la verificación mediante authViewModel
            }
        });
        dialog.show(getChildFragmentManager(), "PIN_DIALOG");
    }
}
