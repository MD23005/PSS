package dam.project.pss.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import dam.project.pss.database.entity.Categoria;

@Dao
public interface CategoriaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Categoria categoria);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Categoria> categorias);

    @Query("SELECT * FROM categorias WHERE is_active = 1")
    List<Categoria> getAllCategorias();

    @Query("SELECT * FROM categorias WHERE id = :id")
    Categoria getById(long id);
}
