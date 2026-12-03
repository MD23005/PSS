
package dam.project.pss.comprador_backend.dto;

public class CompradorResponse {

    private Long id;
    private String nombres;
    private String apellidos;
    private String email;
    private String aliasPublico;
    private String telefono;
    private String departamento;

    public CompradorResponse() {
    }

    public Long getId() {
        return id;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getEmail() {
        return email;
    }

    public String getAliasPublico() {
        return aliasPublico;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getDepartamento() {
        return departamento;
    }
}
