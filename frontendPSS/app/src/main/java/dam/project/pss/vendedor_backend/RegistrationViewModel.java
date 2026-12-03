package dam.project.pss.vendedor_backend;

import android.content.Context;

import androidx.lifecycle.ViewModel;

import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.AppExecutors;
import dam.project.pss.database.entity.Vendedor;
import dam.project.pss.security.BCryptUtils;

public class RegistrationViewModel extends ViewModel {

    private String nombres = "";
    private String apellidos = "";
    private String dui = "";
    private String telefono = "";
    private String email = "";
    private String aliasPublico = "";
    private String password = "";
    private String departamento = "San Salvador";
    private String pin = "";
    private String rol = "vendedor";
    private String imagenDuiUri = "";

    public interface RegistrationCallback {
        void onSuccess(Vendedor vendedor);
        void onSuccessLocalOnly(Vendedor vendedor, String causa);
        void onError(String message);
    }

    // Getters y Setters
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getDui() { return dui; }
    public void setDui(String dui) { this.dui = dui; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAliasPublico() { return aliasPublico; }
    public void setAliasPublico(String aliasPublico) { this.aliasPublico = aliasPublico; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }

    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getImagenDuiUri() { return imagenDuiUri; }
    public void setImagenDuiUri(String imagenDuiUri) { this.imagenDuiUri = imagenDuiUri; }

    /**
     * Realiza el registro del vendedor guardando en la base de datos local Room.
     * Cifra la contraseña y el PIN con BCrypt antes de guardar.
     */
    public void registrarVendedor(Context context, RegistrationCallback callback) {
        if (nombres.trim().isEmpty() || apellidos.trim().isEmpty()) {
            if (callback != null) callback.onError("Por favor complete sus nombres y apellidos en el Paso 1");
            return;
        }

        if (dui.trim().isEmpty()) {
            if (callback != null) callback.onError("Por favor ingrese su número de DUI en el Paso 1");
            return;
        }

        if (password.trim().isEmpty()) {
            if (callback != null) callback.onError("Por favor ingrese una contraseña en el Paso 1");
            return;
        }

        if (telefono.trim().isEmpty() || email.trim().isEmpty()) {
            if (callback != null) callback.onError("Por favor complete su teléfono y correo en el Paso 2");
            return;
        }

        if (pin == null || pin.trim().length() < 4) {
            if (callback != null) callback.onError("Por favor defina un PIN de 4 dígitos en el Paso 4");
            return;
        }

        String aliasFinal = aliasPublico != null && !aliasPublico.trim().isEmpty()
                ? aliasPublico.trim()
                : nombres.trim().toLowerCase().replaceAll("\\s+", "_");

        // Cifrar la contraseña y el PIN con BCrypt
        String hashedPassword = BCryptUtils.hash(password.trim());
        String hashedPin = BCryptUtils.hash(pin.trim());

        // Construir entidad de Vendedor con las credenciales cifradas
        Vendedor vendedor = new Vendedor(
                nombres.trim(),
                apellidos.trim(),
                dui.trim(),
                telefono.trim(),
                email.trim(),
                aliasFinal,
                hashedPassword,
                hashedPin,
                departamento,
                rol,
                imagenDuiUri
        );

        AppExecutors.getInstance().diskIO().execute(() -> {
            AppDatabase db = AppDatabase.getInstance(context);
            try {
                long idLocal = db.vendedorDao().insert(vendedor);
                vendedor.setId((int) idLocal);
                AppExecutors.getInstance().mainThread().execute(() -> {
                    if (callback != null) callback.onSuccess(vendedor);
                });
            } catch (Exception e) {
                AppExecutors.getInstance().mainThread().execute(() -> {
                    if (callback != null) callback.onError("Error durante el guardado local: " + e.getMessage());
                });
            }
        });
    }

    public void registrarUsuario(Context context, RegistrationCallback callback) {
        registrarVendedor(context, callback);
    }
}
