package dam.project.pss.vendedor;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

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
import dam.project.pss.sync.CategoriaSyncHelper;

public class VendedorArticulosFragment extends Fragment {

    private Uri selectedImageUri = null;
    private ImageView imgPreviewDialog = null;
    private ActivityResultLauncher<String> imagePickerLauncher;

    public VendedorArticulosFragment() {
        // Required empty public constructor
    }

    public static VendedorArticulosFragment newInstance() {
        return new VendedorArticulosFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        if (getContext() != null) {
                            try {
                                requireContext().getContentResolver().takePersistableUriPermission(
                                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                            } catch (Exception ignored) {
                            }
                        }

                        selectedImageUri = uri;
                        if (imgPreviewDialog != null) {
                            imgPreviewDialog.setVisibility(View.VISIBLE);
                            imgPreviewDialog.setImageURI(uri);
                        }

                        Toast.makeText(getContext(), "Imagen seleccionada", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.vendedor_articulos_fragment, container, false);

        FloatingActionButton fabAgregar = view.findViewById(R.id.fabAgregar);
        if (fabAgregar != null) {
            fabAgregar.setOnClickListener(v -> {
                if (getContext() == null) return;
                selectedImageUri = null; // Reset for new dialog

                LayoutInflater dialogInflater = LayoutInflater.from(getContext());
                View dialogView = dialogInflater.inflate(R.layout.vendedor_dialog_agregar_producto, null);

                AlertDialog dialog = new AlertDialog.Builder(requireContext())
                        .setView(dialogView)
                        .create();

                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                }

                TextInputEditText etNombre = dialogView.findViewById(R.id.etNombre);
                TextInputEditText etDescripcion = dialogView.findViewById(R.id.etDescripcion);
                MaterialAutoCompleteTextView actCategoria = dialogView.findViewById(R.id.actCategoria);
                imgPreviewDialog = dialogView.findViewById(R.id.imgPreview);
                MaterialButton btnSeleccionarImagen = dialogView.findViewById(R.id.btnSeleccionarImagen);

                if (btnSeleccionarImagen != null) {
                    btnSeleccionarImagen.setOnClickListener(viewImg -> imagePickerLauncher.launch("image/*"));
                }

                // Sincronizar y cargar categorías desde Room y Neon (remoto)
                AppExecutors.getInstance().diskIO().execute(() -> {
                    CategoriaSyncHelper.sincronizarCategorias(requireContext());

                    List<Categoria> categoriasList = AppDatabase.getInstance(requireContext()).categoriaDao().getAllCategorias();
                    List<String> nombresCategorias = new ArrayList<>();
                    if (categoriasList != null && !categoriasList.isEmpty()) {
                        for (Categoria cat : categoriasList) {
                            if (cat.isActive()) {
                                nombresCategorias.add(cat.getNombre());
                            }
                        }
                    }
                    if (nombresCategorias.isEmpty()) {
                        nombresCategorias.add("Electrónica");
                        nombresCategorias.add("Ropa y Moda");
                        nombresCategorias.add("Hogar y Cocina");
                        nombresCategorias.add("Vehículos");
                        nombresCategorias.add("Otros");
                    }

                    AppExecutors.getInstance().mainThread().execute(() -> {
                        if (getContext() != null) {
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    requireContext(),
                                    android.R.layout.simple_dropdown_item_1line,
                                    nombresCategorias
                            );
                            actCategoria.setAdapter(adapter);
                        }
                    });
                });

                MaterialButton btnCancelar = dialogView.findViewById(R.id.btnCancelar);
                if (btnCancelar != null) {
                    btnCancelar.setOnClickListener(viewDialog -> dialog.dismiss());
                }

                MaterialButton btnAgregar = dialogView.findViewById(R.id.btnAgregar);
                if (btnAgregar != null) {
                    btnAgregar.setOnClickListener(viewDialog -> {
                        String nombre = etNombre.getText() != null ? etNombre.getText().toString().trim() : "";
                        String descripcion = etDescripcion.getText() != null ? etDescripcion.getText().toString().trim() : "";
                        String categoriaNombre = actCategoria.getText() != null ? actCategoria.getText().toString().trim() : "";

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

                        int vendedorId = SessionManager.getInstance(requireContext()).getLocalUserId();
                        if (vendedorId == -1) {
                            vendedorId = 1;
                        }

                        int finalVendedorId = vendedorId;
                        String imageUriStr = selectedImageUri != null ? selectedImageUri.toString() : "default_image_url";

                        AppExecutors.getInstance().diskIO().execute(() -> {
                            AppDatabase db = AppDatabase.getInstance(requireContext());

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

                            Producto producto = new Producto(
                                    nombre,
                                    descripcion,
                                    0.0,
                                    0.0,
                                    LocalDate.now().toString(),
                                    "",
                                    imageUriStr,
                                    "ACTIVA",
                                    finalVendedorId
                            );

                            db.productoDao().insert(producto);

                            AppExecutors.getInstance().mainThread().execute(() -> {
                                if (isAdded()) {
                                    Toast.makeText(requireContext(), "Producto agregado exitosamente", Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                }
                            });
                        });
                    });
                }

                dialog.show();
            });
        }

        return view;
    }
}
