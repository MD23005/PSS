
package dam.project.pss.database.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "pujas")
public class Puja {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int idProducto;
    private int idComprador;
    private double cantidad;
    private String fechaPuja;
    private String estado;

    // Constructor vacío requerido por Room
    public Puja() {
    }

    // Constructor para registrar una puja
    @Ignore
    public Puja(int idProducto, int idComprador,
                double cantidad, String fechaPuja, String estado) {

        this.idProducto = idProducto;
        this.idComprador = idComprador;
        this.cantidad = cantidad;
        this.fechaPuja = fechaPuja;
        this.estado = estado;
    }

    // Getters y setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public int getIdComprador() {
        return idComprador;
    }

    public void setIdComprador(int idComprador) {
        this.idComprador = idComprador;
    }

    public double getCantidad() {
        return cantidad;
    }

    public void setCantidad(double cantidad) {
        this.cantidad = cantidad;
    }

    public String getFechaPuja() {
        return fechaPuja;
    }

    public void setFechaPuja(String fechaPuja) {
        this.fechaPuja = fechaPuja;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
