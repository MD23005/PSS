
package dam.project.pss.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import dam.project.pss.database.entity.Producto;

@Dao
public interface ProductoDao {

    @Insert
    long insert(Producto producto);

    @Update
    void update(Producto producto);

    @Delete
    void delete(Producto producto);

    @Query("SELECT * FROM productos_comprador WHERE id = :id")
    Producto getById(int id);

    @Query("SELECT * FROM productos_comprador WHERE estado = 'ACTIVA' ORDER BY id DESC")
    List<Producto> getProductosActivos();

    @Query("SELECT * FROM productos_comprador WHERE idVendedor = :idVendedor")
    List<Producto> getProductosPorVendedor(int idVendedor);

    @Query("SELECT * FROM productos_comprador ORDER BY id DESC")
    List<Producto> getAllProductos();
}
