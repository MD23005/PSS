package dam.project.pss.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import dam.project.pss.data.local.entity.ProductoEntity;

@Dao
public interface ProductoDao {

    @Insert
    long insert(ProductoEntity producto);

    @Update
    void update(ProductoEntity producto);

    @Delete
    void delete(ProductoEntity producto);

    @Query("SELECT * FROM productos WHERE id = :id")
    ProductoEntity getById(int id);

    @Query("SELECT * FROM productos WHERE vendedor_id = :vendedorId ORDER BY id DESC")
    List<ProductoEntity> getByVendedorId(int vendedorId);

    @Query("SELECT * FROM productos ORDER BY id DESC")
    List<ProductoEntity> getAll();
}
