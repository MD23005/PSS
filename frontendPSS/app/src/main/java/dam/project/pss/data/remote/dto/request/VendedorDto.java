<<<<<<< HEAD:app/src/main/java/dam/project/pss/database/entity/Usuario.java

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
=======
package dam.project.pss.data.remote.dto.request;

public class VendedorDto {
>>>>>>> feature/comprador-backend:frontendPSS/app/src/main/java/dam/project/pss/data/remote/dto/request/VendedorDto.java

    private Long id;
    private String nombres;
    private String apellidos;
    private String dui;
    private String telefono;
    private String email;
    private String aliasPublico;
    private String password;
    private String departamento;
    private String imagenDuiUri;

<<<<<<< HEAD:app/src/main/java/dam/project/pss/database/entity/Usuario.java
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
=======
    public VendedorDto() {
    }

    public VendedorDto(Long id, String nombres, String apellidos, String dui, String telefono, String email, String aliasPublico, String password, String departamento, String imagenDuiUri) {
        this.id = id;
>>>>>>> feature/comprador-backend:frontendPSS/app/src/main/java/dam/project/pss/data/remote/dto/request/VendedorDto.java
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.dui = dui;
        this.telefono = telefono;
        this.email = email;
        this.aliasPublico = aliasPublico;
        this.password = password;
        this.departamento = departamento;
        this.imagenDuiUri = imagenDuiUri;

        // Fecha y estado inicial de la cuenta
        this.fechaRegistro = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());

        this.estadoCuenta = "ACTIVA";
    }

<<<<<<< HEAD:app/src/main/java/dam/project/pss/database/entity/Usuario.java
    // Getters y Setters

    public int getId() {
=======
    public Long getId() {
>>>>>>> feature/comprador-backend:frontendPSS/app/src/main/java/dam/project/pss/data/remote/dto/request/VendedorDto.java
        return id;
    }

    public void setId(Long id) {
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

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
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
