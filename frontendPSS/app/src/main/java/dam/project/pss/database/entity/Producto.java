
package dam.project.pss.database.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "productos_comprador")
public class Producto {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String nombre;
    private String descripcion;
    private double precioInicial;
    private double precioActual;
    private String fechaInicio;
    private String fechaFin;
    private String imagenUri;
    private String estado;
    private int idVendedor;

    // Constructor vacío requerido por Room
    public Producto() {
    }

    // Constructor para crear productos
    @Ignore
    public Producto(String nombre, String descripcion,
                    double precioInicial, double precioActual,
                    String fechaInicio, String fechaFin,
                    String imagenUri, String estado, int idVendedor) {

        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioInicial = precioInicial;
        this.precioActual = precioActual;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.imagenUri = imagenUri;
        this.estado = estado;
        this.idVendedor = idVendedor;
    }

    // Getters y setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getPrecioInicial() {
        return precioInicial;
    }

    public void setPrecioInicial(double precioInicial) {
        this.precioInicial = precioInicial;
    }

    public double getPrecioActual() {
        return precioActual;
    }

    public void setPrecioActual(double precioActual) {
        this.precioActual = precioActual;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(String fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getImagenUri() {
        return imagenUri;
    }

    public void setImagenUri(String imagenUri) {
        this.imagenUri = imagenUri;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getIdVendedor() {
        return idVendedor;
    }

    public void setIdVendedor(int idVendedor) {
        this.idVendedor = idVendedor;
    }
}
