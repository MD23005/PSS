
package dam.project.pss.database.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@Entity(tableName = "usuarios")
public class Usuario {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String nombres;
    private String apellidos;
    private String dui;
    private String telefono;
    private String email;
    private String password;
    private String departamento;
    private String rol;
    private String imagenDuiUri;

    // Nuevos campos
    private String fechaRegistro;
    private String estadoCuenta;

    // Constructor por defecto requerido por Room
    public Usuario() {
    }

    @Ignore
    public Usuario(
            String nombres,
            String apellidos,
            String dui,
            String telefono,
            String email,
            String password,
            String departamento,
            String rol,
            String imagenDuiUri
    ) {
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.dui = dui;
        this.telefono = telefono;
        this.email = email;
        this.password = password;
        this.departamento = departamento;
        this.rol = rol;
        this.imagenDuiUri = imagenDuiUri;

        // Fecha y estado inicial de la cuenta
        this.fechaRegistro = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());

        this.estadoCuenta = "ACTIVA";
    }

    // Getters y Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDui() {
        return dui;
    }

    public void setDui(String dui) {
        this.dui = dui;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getImagenDuiUri() {
        return imagenDuiUri;
    }

    public void setImagenDuiUri(String imagenDuiUri) {
        this.imagenDuiUri = imagenDuiUri;
    }

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(String fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getEstadoCuenta() {
        return estadoCuenta;
    }

    public void setEstadoCuenta(String estadoCuenta) {
        this.estadoCuenta = estadoCuenta;
    }
}
