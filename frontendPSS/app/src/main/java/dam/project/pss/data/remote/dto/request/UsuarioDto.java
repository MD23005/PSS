package dam.project.pss.data.remote.dto.request;

public class UsuarioDto {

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
    private String rol;

    public UsuarioDto() {
    }

    public UsuarioDto(Long id, String nombres, String apellidos, String dui, String telefono, String email, String aliasPublico, String password, String departamento, String imagenDuiUri, String rol) {
        this.id = id;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.dui = dui;
        this.telefono = telefono;
        this.email = email;
        this.aliasPublico = aliasPublico;
        this.password = password;
        this.departamento = departamento;
        this.imagenDuiUri = imagenDuiUri;
        this.rol = rol;
    }

    public Long getId() {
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

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
