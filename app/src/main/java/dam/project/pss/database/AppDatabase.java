
package dam.project.pss.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import dam.project.pss.database.dao.UsuarioDao;
import dam.project.pss.database.dao.ProductoDao;
import dam.project.pss.database.dao.PujaDao;

import dam.project.pss.database.entity.Usuario;
import dam.project.pss.database.entity.Producto;
import dam.project.pss.database.entity.Puja;

@Database(
        entities = {
                Usuario.class,
                Producto.class,
                Puja.class
        },
        version = 3,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "pss_database";

    private static volatile AppDatabase instance;

    // Migración de la versión 1 a la versión 2
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {

        @Override
        public void migrate(SupportSQLiteDatabase database) {

            // Crear tabla de productos
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `productos` (" +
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

            // Crear tabla de pujas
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

    // Migración de la versión 2 a la versión 3
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {

        @Override
        public void migrate(SupportSQLiteDatabase database) {

            // Agregar fecha de registro a los usuarios existentes
            database.execSQL(
                    "ALTER TABLE `usuarios` ADD COLUMN `fechaRegistro` TEXT"
            );

            // Agregar estado de cuenta a los usuarios existentes
            database.execSQL(
                    "ALTER TABLE `usuarios` ADD COLUMN `estadoCuenta` TEXT"
            );
        }
    };

    // DAO de usuarios
    public abstract UsuarioDao usuarioDao();

    // DAO de productos
    public abstract ProductoDao productoDao();

    // DAO de pujas
    public abstract PujaDao pujaDao();

    // Instancia única de la base de datos
    public static synchronized AppDatabase getInstance(Context context) {

        if (instance == null) {

            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DATABASE_NAME
                    )
                    .addMigrations(
                            MIGRATION_1_2,
                            MIGRATION_2_3
                    )
                    .build();
        }

        return instance;
    }
}
