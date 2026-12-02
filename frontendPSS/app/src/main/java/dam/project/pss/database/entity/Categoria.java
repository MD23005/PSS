package dam.project.pss.database.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(tableName = "categorias")
@jakarta.persistence.Entity
@Table(name = "categorias")
public class Categoria {

    @PrimaryKey(autoGenerate = true)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ColumnInfo(name = "nombre")
    @Column(nullable = false)
    private String nombre;

    @ColumnInfo(name = "is_active")
    @Column(nullable = false)
    private boolean isActive = true;

    public Categoria() {}

    public Categoria(String nombre) {
        this.nombre = nombre;
        this.isActive = true;
    }

    public Categoria(Long id, String nombre, boolean isActive) {
        this.id = id;
        this.nombre = nombre;
        this.isActive = isActive;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
