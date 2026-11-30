package dam.project.pss.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import dam.project.pss.data.local.entity.OfertaEntity;

@Dao
public interface OfertaDao {

    @Insert
    long insert(OfertaEntity oferta);

    @Update
    void update(OfertaEntity oferta);

    @Delete
    void delete(OfertaEntity oferta);

    @Query("SELECT * FROM ofertas WHERE id = :id")
    OfertaEntity getById(int id);

    @Query("SELECT * FROM ofertas WHERE subasta_id = :subastaId ORDER BY monto DESC")
    List<OfertaEntity> getBySubastaId(int subastaId);

    @Query("SELECT * FROM ofertas ORDER BY id DESC")
    List<OfertaEntity> getAll();
}
