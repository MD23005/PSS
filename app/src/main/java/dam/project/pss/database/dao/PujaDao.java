
package dam.project.pss.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import dam.project.pss.database.entity.Puja;

@Dao
public interface PujaDao {

    @Insert
    long insert(Puja puja);

    @Update
    void update(Puja puja);

    @Delete
    void delete(Puja puja);

    @Query("SELECT * FROM pujas WHERE id = :id")
    Puja getById(int id);

    @Query("SELECT * FROM pujas WHERE idProducto = :idProducto ORDER BY cantidad DESC")
    List<Puja> getPujasPorProducto(int idProducto);

    @Query("SELECT * FROM pujas WHERE idComprador = :idComprador ORDER BY id DESC")
    List<Puja> getPujasPorComprador(int idComprador);

    @Query("SELECT * FROM pujas WHERE idProducto = :idProducto ORDER BY cantidad DESC LIMIT 1")
    Puja getPujaMasAlta(int idProducto);

    @Query("SELECT * FROM pujas ORDER BY id DESC")
    List<Puja> getAllPujas();
}
