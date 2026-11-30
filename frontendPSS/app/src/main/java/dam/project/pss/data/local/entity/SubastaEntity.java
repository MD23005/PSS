package dam.project.pss.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "subastas")
public class SubastaEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "id_nube")
    private Long idNube;

    @ColumnInfo(name = "producto_id")
    private int productoId;

    @ColumnInfo(name = "precio_actual")
    private double precioActual;

    @ColumnInfo(name = "fecha_inicio")
    private long fechaInicio;

    @ColumnInfo(name = "fecha_fin")
    private long fechaFin;

    @ColumnInfo(name = "estado")
    private String estado; // "ACTIVA", "FINALIZADA", "CANCELADA"

    @ColumnInfo(name = "sincronizado")
    private boolean sincronizado = false;

    public SubastaEntity() {
    }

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

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public double getPrecioActual() {
        return precioActual;
    }

    public void setPrecioActual(double precioActual) {
        this.precioActual = precioActual;
    }

    public long getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(long fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public long getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(long fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isSincronizado() {
        return sincronizado;
    }

    public void setSincronizado(boolean sincronizado) {
        this.sincronizado = sincronizado;
    }
}
