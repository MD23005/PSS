package dam.project.pss.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import dam.project.pss.data.local.dao.OfertaDao;
import dam.project.pss.data.local.dao.PendingSyncDao;
import dam.project.pss.data.local.dao.SubastaDao;
import dam.project.pss.data.local.entity.OfertaEntity;
import dam.project.pss.data.local.entity.PendingSyncEntity;
import dam.project.pss.data.local.entity.SubastaEntity;
import dam.project.pss.database.dao.CategoriaDao;
import dam.project.pss.database.dao.ProductoDao;
import dam.project.pss.database.dao.PujaDao;
import dam.project.pss.database.dao.UsuarioDao;
import dam.project.pss.database.entity.Categoria;
import dam.project.pss.database.entity.Producto;
import dam.project.pss.database.entity.Puja;
import dam.project.pss.database.entity.Usuario;

@Database(
    entities = {
        Usuario.class,
        Producto.class,
        Puja.class,
        PendingSyncEntity.class,
        SubastaEntity.class,
        OfertaEntity.class,
        Categoria.class
    },
    version = 8,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "pss_database";
    private static volatile AppDatabase instance;

    public abstract UsuarioDao usuarioDao();

    public abstract ProductoDao productoDao();

    public abstract PujaDao pujaDao();

    public abstract PendingSyncDao pendingSyncDao();

    public abstract SubastaDao subastaDao();

    public abstract OfertaDao ofertaDao();

    public abstract CategoriaDao categoriaDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    DATABASE_NAME
            ).fallbackToDestructiveMigration().build();
        }
        return instance;
    }
}
