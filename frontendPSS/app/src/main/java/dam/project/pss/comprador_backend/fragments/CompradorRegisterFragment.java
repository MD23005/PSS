package dam.project.pss.comprador_backend.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import dam.project.pss.R;
import dam.project.pss.comprador_backend.dto.CompradorRegistroRequest;
import dam.project.pss.comprador_backend.dto.CompradorResponse;
import dam.project.pss.comprador_backend.repository.CompradorRepository;

public class CompradorRegisterFragment extends Fragment {

    private TextInputLayout tilNombres;
    private TextInputLayout tilApellidos;
    private TextInputLayout tilDui;
    private TextInputLayout tilTelefono;
    private TextInputLayout tilDepartamento;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputLayout tilConfirmarPassword;

    private TextInputEditText etNombres;
    private TextInputEditText etApellidos;
    private TextInputEditText etDui;
    private TextInputEditText etTelefono;
    private TextInputEditText etDepartamento;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirmarPassword;

    private MaterialButton btnRegistrar;
    private ProgressBar progressBar;
    private TextView tvError;

    private CompradorRepository repository;

    public CompradorRegisterFragment() {
    }

    public static CompradorRegisterFragment newInstance() {
        return new CompradorRegisterFragment();
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_comprador_registro,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        repository = new CompradorRepository(requireContext());

        enlazarVistas(view);

        btnRegistrar.setOnClickListener(v -> registrarComprador());
    }

    private void enlazarVistas(View view) {

        tilNombres = view.findViewById(R.id.tilRegistroNombres);
        tilApellidos = view.findViewById(R.id.tilRegistroApellidos);
        tilDui = view.findViewById(R.id.tilRegistroDui);
        tilTelefono = view.findViewById(R.id.tilRegistroTelefono);
        tilDepartamento = view.findViewById(R.id.tilRegistroDepartamento);
        tilEmail = view.findViewById(R.id.tilRegistroEmail);
        tilPassword = view.findViewById(R.id.tilRegistroPassword);
        tilConfirmarPassword = view.findViewById(R.id.tilRegistroConfirmarPassword);

        etNombres = view.findViewById(R.id.etRegistroNombres);
        etApellidos = view.findViewById(R.id.etRegistroApellidos);
        etDui = view.findViewById(R.id.etRegistroDui);
        etTelefono = view.findViewById(R.id.etRegistroTelefono);
        etDepartamento = view.findViewById(R.id.etRegistroDepartamento);
        etEmail = view.findViewById(R.id.etRegistroEmail);
        etPassword = view.findViewById(R.id.etRegistroPassword);
        etConfirmarPassword = view.findViewById(R.id.etRegistroConfirmarPassword);

        btnRegistrar = view.findViewById(R.id.btnRegistrarComprador);
        progressBar = view.findViewById(R.id.progressRegistroComprador);
        tvError = view.findViewById(R.id.tvRegistroCompradorError);
    }

    private void registrarComprador() {

        limpiarErrores();

        String nombres = obtenerTexto(etNombres);
        String apellidos = obtenerTexto(etApellidos);
        String dui = obtenerTexto(etDui);
        String telefono = obtenerTexto(etTelefono);
        String departamento = obtenerTexto(etDepartamento);
        String email = obtenerTexto(etEmail);
        String password = obtenerTexto(etPassword);
        String confirmarPassword = obtenerTexto(etConfirmarPassword);

        if (TextUtils.isEmpty(nombres)) {
            tilNombres.setError("Ingresa tus nombres");
            return;
        }

        if (TextUtils.isEmpty(apellidos)) {
            tilApellidos.setError("Ingresa tus apellidos");
            return;
        }

        if (!TextUtils.isEmpty(dui) &&
                !dui.matches("\\d{8}-?\\d")) {
            tilDui.setError("El DUI debe tener 9 dígitos");
            return;
        }

        if (TextUtils.isEmpty(email) ||
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Ingresa un correo válido");
            return;
        }

        if (password.length() < 8) {
            tilPassword.setError(
                    "La contraseña debe tener al menos 8 caracteres"
            );
            return;
        }

        if (!password.equals(confirmarPassword)) {
            tilConfirmarPassword.setError(
                    "Las contraseñas no coinciden"
            );
            return;
        }

        CompradorRegistroRequest request =
                new CompradorRegistroRequest(
                        nombres,
                        apellidos,
                        dui,
                        telefono,
                        email,
                        password,
                        departamento
                );

        cambiarEstadoCarga(true);

        repository.registrar(
                request,
                new CompradorRepository.ResultadoCallback<CompradorResponse>() {

                    @Override
                    public void onSuccess(CompradorResponse resultado) {

                        if (!isAdded()) return;

                        cambiarEstadoCarga(false);

                        Toast.makeText(
                                requireContext(),
                                "Cuenta creada correctamente. Ahora inicia sesión.",
                                Toast.LENGTH_LONG
                        ).show();

                        BottomNavigationView navigation =
                                requireActivity().findViewById(
                                        R.id.bottomNavigationView
                                );

                        if (navigation != null) {
                            navigation.setSelectedItemId(R.id.nav_login);
                        }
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

    private String obtenerTexto(TextInputEditText campo) {

        return campo.getText() != null
                ? campo.getText().toString().trim()
                : "";
    }

    private void limpiarErrores() {

        tilNombres.setError(null);
        tilApellidos.setError(null);
        tilDui.setError(null);
        tilTelefono.setError(null);
        tilDepartamento.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmarPassword.setError(null);

        tvError.setVisibility(View.GONE);
    }

    private void cambiarEstadoCarga(boolean cargando) {

        btnRegistrar.setEnabled(!cargando);

        progressBar.setVisibility(
                cargando ? View.VISIBLE : View.GONE
        );
    }
}