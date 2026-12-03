package dam.project.pss.vendedor;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import dam.project.pss.R;
import dam.project.pss.data.local.entity.PendingSyncEntity;
import dam.project.pss.data.remote.api.ApiClient;
import dam.project.pss.data.remote.dto.response.ApiResponse;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.AppExecutors;
import dam.project.pss.database.entity.Categoria;
import dam.project.pss.database.entity.Producto;
import dam.project.pss.netutils.internetVerifier;
import dam.project.pss.session.SessionManager;
import dam.project.pss.sync.CategoriaSyncHelper;
import dam.project.pss.sync.SyncWorkManager;
import retrofit2.Response;

public class VendedorArticulosFragment extends Fragment {

    private Uri selectedImageUri = null;
    private ImageView imgPreviewDialog = null;
    private ActivityResultLauncher<String> imagePickerLauncher;
    private RecyclerView rvArticulos;
    private VendedorProductosAdapter productosAdapter;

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

        rvArticulos = view.findViewById(R.id.rvArticulos);
        rvArticulos.setLayoutManager(new LinearLayoutManager(getContext()));
        productosAdapter = new VendedorProductosAdapter();
        rvArticulos.setAdapter(productosAdapter);

        cargarProductosVendedor();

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

                        int currentVendedorId = SessionManager.getInstance(requireContext()).getLocalUserId();
                        if (currentVendedorId == -1) {
                            currentVendedorId = 1;
                        }

                        int finalVendedorId = currentVendedorId;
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

                            long insertedId = db.productoDao().insert(producto);
                            producto.setId((int) insertedId);

                            boolean isOnline = internetVerifier.existeConexionInternet(requireContext());

                            if (isOnline) {
                                try {
                                    Response<ApiResponse<Producto>> response = ApiClient.getProductoApiService(requireContext()).crearProducto(producto).execute();
                                    if (!response.isSuccessful() || response.body() == null || !response.body().isSuccess()) {
                                        encolarProductoOffline(db, producto);
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    encolarProductoOffline(db, producto);
                                }
                            } else {
                                encolarProductoOffline(db, producto);
                            }

                            AppExecutors.getInstance().mainThread().execute(() -> {
                                if (isAdded()) {
                                    Toast.makeText(requireContext(), "Producto agregado exitosamente", Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                    cargarProductosVendedor(); // Recargar lista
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

    private void encolarProductoOffline(AppDatabase db, Producto producto) {
        PendingSyncEntity pendingSync = new PendingSyncEntity(
                "PRODUCTO",
                producto.getId(),
                "CREATE",
                new Gson().toJson(producto)
        );
        db.pendingSyncDao().insert(pendingSync);
        SyncWorkManager.scheduleImmediateSync(requireContext());
    }

    private void cargarProductosVendedor() {
        if (getContext() == null) return;
        int currentVendedorId = SessionManager.getInstance(requireContext()).getLocalUserId();
        if (currentVendedorId == -1) {
            currentVendedorId = 1;
        }

        int finalVendedorId = currentVendedorId;
        AppExecutors.getInstance().diskIO().execute(() -> {
            List<Producto> lista = AppDatabase.getInstance(requireContext()).productoDao().getProductosPorVendedor(finalVendedorId);
            AppExecutors.getInstance().mainThread().execute(() -> {
                if (productosAdapter != null) {
                    productosAdapter.setProductos(lista);
                }
            });
        });
    }

    private static class VendedorProductosAdapter extends RecyclerView.Adapter<VendedorProductosAdapter.ProductoViewHolder> {

        private List<Producto> productos = new ArrayList<>();

        public void setProductos(List<Producto> productos) {
            this.productos = productos != null ? productos : new ArrayList<>();
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.vendedor_producto_card, parent, false);
            return new ProductoViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
            Producto producto = productos.get(position);
            holder.txtNombre.setText(producto.getNombre() != null ? producto.getNombre() : "");

            if (producto.getImagenUri() != null && !producto.getImagenUri().isEmpty() && !producto.getImagenUri().equals("default_image_url")) {
                try {
                    holder.imgArticulo.setImageURI(Uri.parse(producto.getImagenUri()));
                } catch (Exception e) {
                    holder.imgArticulo.setImageResource(R.drawable.ic_launcher_background);
                }
            } else {
                holder.imgArticulo.setImageResource(R.drawable.ic_launcher_background);
            }
        }

        @Override
        public int getItemCount() {
            return productos.size();
        }

        static class ProductoViewHolder extends RecyclerView.ViewHolder {
            ImageView imgArticulo;
            TextView txtNombre;
            Button btnEditar, btnSubastar;

            public ProductoViewHolder(@NonNull View itemView) {
                super(itemView);
                imgArticulo = itemView.findViewById(R.id.imgArticulo);
                txtNombre = itemView.findViewById(R.id.txtNombre);
                btnEditar = itemView.findViewById(R.id.btnEditar);
                btnSubastar = itemView.findViewById(R.id.btnSubastar);
            }
        }
    }
}
