package dam.project.pss.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "ofertas")
public class OfertaEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "id_nube")
    private Long idNube;

    @ColumnInfo(name = "subasta_id")
    private int subastaId;

    @ColumnInfo(name = "comprador_id")
    private int compradorId;

    private double monto;
    private long fechaOferta;

    @ColumnInfo(name = "sincronizado")
    private boolean sincronizado = false;

    public OfertaEntity() {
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

    public int getSubastaId() {
        return subastaId;
    }

    public void setSubastaId(int subastaId) {
        this.subastaId = subastaId;
    }

    public int getCompradorId() {
        return compradorId;
    }

    public void setCompradorId(int compradorId) {
        this.compradorId = compradorId;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public long getFechaOferta() {
        return fechaOferta;
    }

    public void setFechaOferta(long fechaOferta) {
        this.fechaOferta = fechaOferta;
    }

    public boolean isSincronizado() {
        return sincronizado;
    }

    public void setSincronizado(boolean sincronizado) {
        this.sincronizado = sincronizado;
    }
}
