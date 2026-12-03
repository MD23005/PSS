
package dam.project.pss.comprador_backend.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import dam.project.pss.R;
import dam.project.pss.buyer.BuyerHomeActivity;
import dam.project.pss.comprador_backend.repository.CompradorRepository;
import dam.project.pss.data.remote.dto.response.AuthResponse;

public class CompradorLoginFragment extends Fragment {

    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;

    private TextInputEditText etEmail;
    private TextInputEditText etPassword;

    private MaterialButton btnLogin;
    private ProgressBar progressBar;
    private TextView tvError;

    private CompradorRepository repository;

    public CompradorLoginFragment() {
    }

    public static CompradorLoginFragment newInstance() {
        return new CompradorLoginFragment();
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_comprador_login,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        tilEmail = view.findViewById(R.id.tilCompradorEmail);
        tilPassword = view.findViewById(R.id.tilCompradorPassword);

        etEmail = view.findViewById(R.id.etCompradorEmail);
        etPassword = view.findViewById(R.id.etCompradorPassword);

        btnLogin = view.findViewById(R.id.btnCompradorLogin);
        progressBar = view.findViewById(R.id.progressCompradorLogin);
        tvError = view.findViewById(R.id.tvCompradorLoginError);

        repository = new CompradorRepository(requireContext());

        btnLogin.setOnClickListener(v -> iniciarSesion());
    }

    private void iniciarSesion() {

        String email = etEmail.getText() != null
                ? etEmail.getText().toString().trim()
                : "";

        String password = etPassword.getText() != null
                ? etPassword.getText().toString()
                : "";

        tilEmail.setError(null);
        tilPassword.setError(null);
        tvError.setVisibility(View.GONE);

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Ingresa tu correo electrónico");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Ingresa un correo válido");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Ingresa tu contraseña");
            return;
        }

        cambiarEstadoCarga(true);

        repository.login(
                email,
                password,
                new CompradorRepository.ResultadoCallback<AuthResponse>() {

                    @Override
                    public void onSuccess(AuthResponse resultado) {

                        if (!isAdded()) return;

                        cambiarEstadoCarga(false);

                        Toast.makeText(
                                requireContext(),
                                "Inicio de sesión exitoso",
                                Toast.LENGTH_SHORT
                        ).show();

                        Intent intent = new Intent(
                                requireContext(),
                                BuyerHomeActivity.class
                        );

                        startActivity(intent);
                        requireActivity().finish();
                    }

                    @Override
                    public void onError(String mensaje) {

                        if (!isAdded()) return;

                        cambiarEstadoCarga(false);

                        tvError.setText(mensaje);
                        tvError.setVisibility(View.VISIBLE);
                    }
                }
        );
    }

    private void cambiarEstadoCarga(boolean cargando) {

        btnLogin.setEnabled(!cargando);

        progressBar.setVisibility(
                cargando ? View.VISIBLE : View.GONE
        );
    }
}
