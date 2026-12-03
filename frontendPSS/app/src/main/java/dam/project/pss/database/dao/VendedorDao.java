package dam.project.pss.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import dam.project.pss.database.entity.Vendedor;

@Dao
public interface VendedorDao {

    @Insert
    long insert(Vendedor vendedor);

    @Update
    void update(Vendedor vendedor);

    @Delete
    void delete(Vendedor vendedor);

    @Query("SELECT * FROM vendedores WHERE id = :id")
    Vendedor getById(int id);

    @Query("SELECT * FROM vendedores WHERE id_nube = :idNube LIMIT 1")
    Vendedor getByIdNube(Long idNube);

    @Query("SELECT * FROM vendedores WHERE email = :email AND password = :password LIMIT 1")
    Vendedor login(String email, String password);

    @Query("SELECT * FROM vendedores WHERE email = :email LIMIT 1")
    Vendedor getByEmail(String email);

    @Query("SELECT * FROM vendedores ORDER BY id DESC")
    List<Vendedor> getAllVendedores();

    @Query("SELECT * FROM vendedores WHERE sincronizado = 0")
    List<Vendedor> getPendientesSync();

    @Query("UPDATE vendedores SET sincronizado = 1 WHERE id = :id")
    void marcarSincronizado(int id);
}
