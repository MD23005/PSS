package dam.project.pss.database.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "usuarios")
public class Usuario {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "id_nube")
    private Long idNube;

    private String nombres;
    private String apellidos;
    private String dui;
    private String telefono;
    private String email;

    @ColumnInfo(name = "alias_publico")
    private String aliasPublico;

    private String password;
    private String pin;
    private String departamento;
    private String rol;

    @ColumnInfo(name = "imagen_dui_uri")
    private String imagenDuiUri;

    @ColumnInfo(name = "estado_cuenta")
    private String estadoCuenta;

    @ColumnInfo(name = "fecha_registro")
    private String fechaRegistro;

    @ColumnInfo(name = "sincronizado")
    private boolean sincronizado = false;

    @ColumnInfo(name = "ultimo_intento_sync")
    private Long ultimoIntentoSync = null;

    @ColumnInfo(name = "created_at")
    private String createdAt;

    @ColumnInfo(name = "updated_at")
    private String updatedAt;

    // Constructor por defecto requerido por Room
    public Usuario() {
    }

    @Ignore
    public Usuario(String nombres, String apellidos, String dui, String telefono, String email, String aliasPublico, String password, String pin, String departamento, String rol, String imagenDuiUri) {
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.dui = dui;
        this.telefono = telefono;
        this.email = email;
        this.aliasPublico = aliasPublico;
        this.password = password;
        this.pin = pin;
        this.departamento = departamento;
        this.rol = rol;
        this.imagenDuiUri = imagenDuiUri;
    }

    @Ignore
    public Usuario(String nombres, String apellidos, String dui, String telefono, String email, String password, String pin, String departamento, String rol, String imagenDuiUri) {
        this(nombres, apellidos, dui, telefono, email, null, password, pin, departamento, rol, imagenDuiUri);
    }

    @Ignore
    public Usuario(String nombres, String apellidos, String dui, String telefono, String email, String password, String departamento, String rol, String imagenDuiUri) {
        this(nombres, apellidos, dui, telefono, email, null, password, null, departamento, rol, imagenDuiUri);
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Long getIdNube() {
        return idNube;
    }

    public void setIdNube(Long idNube) {
        this.idNube = idNube;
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

    public String getAliasPublico() {
        return aliasPublico;
    }

    public void setAliasPublico(String aliasPublico) {
        this.aliasPublico = aliasPublico;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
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

    public String getEstadoCuenta() {
        return estadoCuenta;
    }

    public void setEstadoCuenta(String estadoCuenta) {
        this.estadoCuenta = estadoCuenta;
    }

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(String fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Long getUltimoIntentoSync() {
        return ultimoIntentoSync;
    }

    public void setUltimoIntentoSync(Long ultimoIntentoSync) {
        this.ultimoIntentoSync = ultimoIntentoSync;
    }

    public boolean isSincronizado() {
        return sincronizado;
    }

    public void setSincronizado(boolean sincronizado) {
        this.sincronizado = sincronizado;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
