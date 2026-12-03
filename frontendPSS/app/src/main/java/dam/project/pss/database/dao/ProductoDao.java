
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

<<<<<<< HEAD:app/src/main/java/dam/project/pss/database/dao/ProductoDao.java
    @Query("SELECT * FROM productos WHERE id = :id")
    Producto getById(int id);

    @Query("SELECT * FROM productos WHERE estado = 'ACTIVA' ORDER BY id DESC")
    List<Producto> getProductosActivos();

    @Query("SELECT * FROM productos WHERE idVendedor = :idVendedor")
    List<Producto> getProductosPorVendedor(int idVendedor);

    @Query("SELECT * FROM productos ORDER BY id DESC")
=======
    @Query("SELECT * FROM productos_comprador WHERE id = :id")
    Producto getById(int id);

    @Query("SELECT * FROM productos_comprador WHERE estado = 'ACTIVA' ORDER BY id DESC")
    List<Producto> getProductosActivos();

    @Query("SELECT * FROM productos_comprador WHERE idVendedor = :idVendedor")
    List<Producto> getProductosPorVendedor(int idVendedor);

    @Query("SELECT * FROM productos_comprador ORDER BY id DESC")
>>>>>>> feature/comprador-backend:frontendPSS/app/src/main/java/dam/project/pss/database/dao/ProductoDao.java
    List<Producto> getAllProductos();
}
