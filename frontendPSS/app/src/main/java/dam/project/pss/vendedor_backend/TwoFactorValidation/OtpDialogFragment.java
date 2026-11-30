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

public class OtpDialogFragment extends DialogFragment {

    private static final String ARG_EMAIL = "arg_email";

    private String email;
    private OnOtpVerifiedListener listener;

    public interface OnOtpVerifiedListener {
        void onOtpEntered(String otpCode);
    }

    public static OtpDialogFragment newInstance(String email) {
        OtpDialogFragment fragment = new OtpDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EMAIL, email);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnOtpVerifiedListener(OnOtpVerifiedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_2fa_verification, container, false);

        if (getArguments() != null) {
            email = getArguments().getString(ARG_EMAIL);
        }

        TextInputEditText edtCodigo = view.findViewById(R.id.edtCodigo2FA);
        MaterialButton btnCancelar = view.findViewById(R.id.btnCancelar2FA);
        MaterialButton btnVerificar = view.findViewById(R.id.btnVerificar2FA);

        if (edtCodigo != null) {
            edtCodigo.setHint("Código OTP de correo");
        }

        if (btnCancelar != null) {
            btnCancelar.setOnClickListener(v -> dismiss());
        }

        if (btnVerificar != null) {
            btnVerificar.setOnClickListener(v -> {
                String codigo = edtCodigo != null && edtCodigo.getText() != null
                        ? edtCodigo.getText().toString().trim() : "";

                if (codigo.length() < 4) {
                    Toast.makeText(getContext(), "Ingrese el código OTP recibido", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (listener != null) {
                    listener.onOtpEntered(codigo);
                }
                dismiss();
            });
        }

        return view;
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
