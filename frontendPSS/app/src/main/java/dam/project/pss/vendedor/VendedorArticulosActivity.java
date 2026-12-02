package dam.project.pss.vendedor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import dam.project.pss.R;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.AppExecutors;
import dam.project.pss.database.entity.Categoria;
import dam.project.pss.database.entity.Producto;
import dam.project.pss.session.SessionManager;

public class VendedorArticulosActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.vendedor_articulos_fragment);

        FloatingActionButton fabAgregar = findViewById(R.id.fabAgregar);
        if (fabAgregar != null) {
            fabAgregar.setOnClickListener(v -> {
                LayoutInflater inflater = LayoutInflater.from(this);
                View dialogView = inflater.inflate(R.layout.vendedor_dialog_agregar_producto, null);

                AlertDialog dialog = new AlertDialog.Builder(this)
                        .setView(dialogView)
                        .create();

                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                }

                TextInputEditText etNombre = dialogView.findViewById(R.id.etNombre);
                TextInputEditText etDescripcion = dialogView.findViewById(R.id.etDescripcion);
                MaterialAutoCompleteTextView actCategoria = dialogView.findViewById(R.id.actCategoria);

                // Cargar categorías en el Autocomplete
                AppExecutors.getInstance().diskIO().execute(() -> {
                    List<Categoria> categoriasList = AppDatabase.getInstance(this).categoriaDao().getAllCategorias();
                    List<String> nombresCategorias = new ArrayList<>();
                    if (categoriasList != null && !categoriasList.isEmpty()) {
                        for (Categoria cat : categoriasList) {
                            nombresCategorias.add(cat.getNombre());
                        }
                    } else {
                        // Categorías por defecto si la tabla está vacía
                        nombresCategorias.add("Electrónica");
                        nombresCategorias.add("Ropa y Moda");
                        nombresCategorias.add("Hogar y Cocina");
                        nombresCategorias.add("Vehículos");
                        nombresCategorias.add("Otros");
                    }

                    AppExecutors.getInstance().mainThread().execute(() -> {
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                this,
                                android.R.layout.simple_dropdown_item_1line,
                                nombresCategorias
                        );
                        actCategoria.setAdapter(adapter);
                    });
                });

                MaterialButton btnCancelar = dialogView.findViewById(R.id.btnCancelar);
                if (btnCancelar != null) {
                    btnCancelar.setOnClickListener(view -> dialog.dismiss());
                }

                MaterialButton btnAgregar = dialogView.findViewById(R.id.btnAgregar);
                if (btnAgregar != null) {
                    btnAgregar.setOnClickListener(view -> {
                        String nombre = etNombre.getText() != null ? etNombre.getText().toString().trim() : "";
                        String descripcion = etDescripcion.getText() != null ? etDescripcion.getText().toString().trim() : "";
                        String categoriaNombre = actCategoria.getText() != null ? actCategoria.getText().toString().trim() : "";

                        // Validación: que todo esté lleno en el dialog
                        if (nombre.isEmpty()) {
                            etNombre.setError("Ingrese el nombre del artículo");
                            etNombre.requestFocus();
                            return;
                        }
                        if (descripcion.isEmpty()) {
                            etDescripcion.setError("Ingrese la descripción");
                            etDescripcion.requestFocus();
                            return;
                        }
                        if (categoriaNombre.isEmpty()) {
                            actCategoria.setError("Seleccione o ingrese una categoría");
                            actCategoria.requestFocus();
                            return;
                        }

                        int vendedorId = SessionManager.getInstance(this).getLocalUserId();
                        if (vendedorId == -1) {
                            vendedorId = 1; // ID por defecto para pruebas si no hay sesión activa
                        }

                        int finalVendedorId = vendedorId;
                        AppExecutors.getInstance().diskIO().execute(() -> {
                            AppDatabase db = AppDatabase.getInstance(this);

                            // Buscar o insertar categoría si no existe
                            List<Categoria> existingCategorias = db.categoriaDao().getAllCategorias();
                            boolean catExists = false;
                            if (existingCategorias != null) {
                                for (Categoria c : existingCategorias) {
                                    if (c.getNombre().equalsIgnoreCase(categoriaNombre)) {
                                        catExists = true;
                                        break;
                                    }
                                }
                            }
                            if (!catExists) {
                                db.categoriaDao().insert(new Categoria(categoriaNombre));
                            }

                            // Crear y guardar Producto usando ProductoDao
                            Producto producto = new Producto(
                                    nombre,
                                    descripcion,
                                    0.0,
                                    0.0,
                                    LocalDate.now().toString(),
                                    "",
                                    "default_image_url",
                                    "ACTIVA",
                                    finalVendedorId
                            );

                            db.productoDao().insert(producto);

                            AppExecutors.getInstance().mainThread().execute(() -> {
                                Toast.makeText(this, "Producto agregado exitosamente", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                            });
                        });
                    });
                }

                dialog.show();
            });
        }
    }
}
