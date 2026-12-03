
package dam.project.pss.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import dam.project.pss.data.local.dao.OfertaDao;
import dam.project.pss.data.local.dao.PendingSyncDao;
import dam.project.pss.data.local.dao.ProductoDao;
import dam.project.pss.data.local.dao.SubastaDao;

import dam.project.pss.data.local.entity.OfertaEntity;
import dam.project.pss.data.local.entity.PendingSyncEntity;
import dam.project.pss.data.local.entity.ProductoEntity;
import dam.project.pss.data.local.entity.SubastaEntity;

import dam.project.pss.database.dao.VendedorDao;
import dam.project.pss.database.dao.UsuarioDao;
import dam.project.pss.database.dao.PujaDao;

import dam.project.pss.database.entity.Vendedor;
import dam.project.pss.database.entity.Usuario;
import dam.project.pss.database.entity.Producto;
import dam.project.pss.database.entity.Puja;

@Database(
        entities = {
                Vendedor.class,
                PendingSyncEntity.class,
                ProductoEntity.class,
                SubastaEntity.class,
                OfertaEntity.class,
                Usuario.class,
                Producto.class,
                Puja.class
        },
        version = 5,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "pss_database";

    private static volatile AppDatabase instance;

    public abstract VendedorDao vendedorDao();

    public abstract PendingSyncDao pendingSyncDao();

    // DAO del módulo vendedor.
    public abstract ProductoDao productoDao();

    public abstract SubastaDao subastaDao();

    public abstract OfertaDao ofertaDao();

    // DAO del módulo comprador.
    public abstract UsuarioDao usuarioDao();

    public abstract dam.project.pss.database.dao.ProductoDao
            productoCompradorDao();

    public abstract PujaDao pujaDao();

    private static final Migration MIGRATION_4_5 =
            new Migration(4, 5) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {

                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `usuarios` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`nombres` TEXT, " +
                                    "`apellidos` TEXT, " +
                                    "`dui` TEXT, " +
                                    "`telefono` TEXT, " +
                                    "`email` TEXT, " +
                                    "`password` TEXT, " +
                                    "`departamento` TEXT, " +
                                    "`rol` TEXT, " +
                                    "`imagenDuiUri` TEXT, " +
                                    "`fechaRegistro` TEXT, " +
                                    "`estadoCuenta` TEXT)"
                    );

                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `productos_comprador` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`nombre` TEXT, " +
                                    "`descripcion` TEXT, " +
                                    "`precioInicial` REAL NOT NULL, " +
                                    "`precioActual` REAL NOT NULL, " +
                                    "`fechaInicio` TEXT, " +
                                    "`fechaFin` TEXT, " +
                                    "`imagenUri` TEXT, " +
                                    "`estado` TEXT, " +
                                    "`idVendedor` INTEGER NOT NULL)"
                    );

                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `pujas` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`idProducto` INTEGER NOT NULL, " +
                                    "`idComprador` INTEGER NOT NULL, " +
                                    "`cantidad` REAL NOT NULL, " +
                                    "`fechaPuja` TEXT, " +
                                    "`estado` TEXT)"
                    );
                }
            };

    public static synchronized AppDatabase getInstance(Context context) {

        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DATABASE_NAME
                    )
                    .addMigrations(MIGRATION_4_5)
                    .fallbackToDestructiveMigration()
                    .build();
        }

        return instance;
    }
}

