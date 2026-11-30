package dam.project.pss.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import dam.project.pss.data.local.dao.OfertaDao;
import dam.project.pss.data.local.dao.PendingSyncDao;
import dam.project.pss.data.local.dao.ProductoDao;
import dam.project.pss.data.local.dao.SubastaDao;
import dam.project.pss.data.local.entity.OfertaEntity;
import dam.project.pss.data.local.entity.PendingSyncEntity;
import dam.project.pss.data.local.entity.ProductoEntity;
import dam.project.pss.data.local.entity.SubastaEntity;
import dam.project.pss.database.dao.VendedorDao;
import dam.project.pss.database.entity.Vendedor;

@Database(
    entities = {
        Vendedor.class,
        PendingSyncEntity.class,
        ProductoEntity.class,
        SubastaEntity.class,
        OfertaEntity.class
    },
    version = 4,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "pss_database";
    private static volatile AppDatabase instance;

    public abstract VendedorDao vendedorDao();

    public abstract PendingSyncDao pendingSyncDao();

    public abstract ProductoDao productoDao();

    public abstract SubastaDao subastaDao();

    public abstract OfertaDao ofertaDao();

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
