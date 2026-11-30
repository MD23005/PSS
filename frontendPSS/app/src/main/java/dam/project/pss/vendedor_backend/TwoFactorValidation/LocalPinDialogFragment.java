package dam.project.pss.vendedor_backend.TwoFactorValidation;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import dam.project.pss.R;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.AppExecutors;
import dam.project.pss.database.entity.Vendedor;
import dam.project.pss.security.BCryptUtils;

public class LocalPinDialogFragment extends DialogFragment {

    private static final String ARG_EMAIL = "email";
    private static final int MAX_INTENTOS = 3;

    private String email;
    private int intentosFallidos = 0;
    private OnPinVerifiedListener listener;

    public interface OnPinVerifiedListener {
        void onPinVerified(boolean valido);
    }

    public static LocalPinDialogFragment newInstance(String email) {
        LocalPinDialogFragment fragment = new LocalPinDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EMAIL, email);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnPinVerifiedListener(OnPinVerifiedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        // Reutilizamos el mismo layout del 2FA
        View view = inflater.inflate(R.layout.dialog_2fa_verification, container, false);

        if (getArguments() != null) {
            email = getArguments().getString(ARG_EMAIL);
        }

        TextInputEditText edtCodigo = view.findViewById(R.id.edtCodigo2FA);
        MaterialButton btnCancelar = view.findViewById(R.id.btnCancelar2FA);
        MaterialButton btnVerificar = view.findViewById(R.id.btnVerificar2FA);

        if (edtCodigo != null) {
            edtCodigo.setHint("PIN local de 4 dígitos");
            // Forzar teclado numérico si el layout no lo define
            edtCodigo.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                    | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        }

        if (btnCancelar != null) {
            btnCancelar.setOnClickListener(v -> {
                if (listener != null) listener.onPinVerified(false);
                dismiss();
            });
        }

        if (btnVerificar != null) {
            btnVerificar.setOnClickListener(v -> {
                String pin = edtCodigo != null && edtCodigo.getText() != null
                        ? edtCodigo.getText().toString().trim() : "";

                if (pin.length() != 4) {
                    Toast.makeText(getContext(),
                            "Ingrese su PIN de 4 dígitos",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                verificarLocalPin(pin);
            });
        }

        return view;
    }

    private void verificarLocalPin(String pin) {
        if (getContext() == null) return;

        Toast.makeText(getContext(),
                "Verificando PIN local...", Toast.LENGTH_SHORT).show();

        AppExecutors.getInstance().diskIO().execute(() -> {
            if (getContext() == null) return;

            AppDatabase db = AppDatabase.getInstance(getContext());
            Vendedor vendedor = db.vendedorDao().getByEmail(email);

            boolean valido = false;

            if (vendedor != null && vendedor.getPin() != null && !vendedor.getPin().isEmpty()) {
                // Verificación con BCrypt (mismo criterio que en LoginFragment)
                valido = BCryptUtils.verify(pin, vendedor.getPin())
                        || pin.equals(vendedor.getPin()); // fallback si se guardó sin cifrar
            }

            final boolean resultado = valido;

            AppExecutors.getInstance().mainThread().execute(() -> {
                if (getContext() == null) return;

                if (resultado) {
                    intentosFallidos = 0;
                    Toast.makeText(getContext(),
                            "¡PIN correcto! Acceso concedido.",
                            Toast.LENGTH_SHORT).show();

                    if (listener != null) listener.onPinVerified(true);
                    dismiss();

                } else {
                    intentosFallidos++;
                    int restantes = MAX_INTENTOS - intentosFallidos;

                    if (intentosFallidos >= MAX_INTENTOS) {
                        Toast.makeText(getContext(),
                                "Demasiados intentos fallidos. Intente más tarde.",
                                Toast.LENGTH_LONG).show();
                        if (listener != null) listener.onPinVerified(false);
                        dismiss();
                    } else {
                        Toast.makeText(getContext(),
                                "PIN incorrecto. Intentos restantes: " + restantes,
                                Toast.LENGTH_LONG).show();
                    }
                }
            });
        });
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        return dialog;
    }
}
