package dam.project.pss.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import dam.project.pss.database.entity.Categoria;

@Dao
public interface CategoriaDao {

    @Insert
    long insert(Categoria categoria);

    @Query("SELECT * FROM categorias")
    List<Categoria> getAllCategorias();

    @Query("SELECT * FROM categorias WHERE id = :id")
    Categoria getById(long id);
}
