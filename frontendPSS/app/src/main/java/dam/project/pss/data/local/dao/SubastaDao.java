package dam.project.pss.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import dam.project.pss.data.local.entity.SubastaEntity;

@Dao
public interface SubastaDao {

    @Insert
    long insert(SubastaEntity subasta);

    @Update
    void update(SubastaEntity subasta);

    @Delete
    void delete(SubastaEntity subasta);

    @Query("SELECT * FROM subastas WHERE id = :id")
    SubastaEntity getById(int id);

    @Query("SELECT * FROM subastas WHERE estado = 'ACTIVA' ORDER BY fecha_fin ASC")
    List<SubastaEntity> getActivas();

    @Query("SELECT * FROM subastas ORDER BY id DESC")
    List<SubastaEntity> getAll();
}
