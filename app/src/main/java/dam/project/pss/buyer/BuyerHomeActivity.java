
package dam.project.pss.buyer;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import dam.project.pss.R;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.AppExecutors;
import dam.project.pss.database.entity.Producto;
import dam.project.pss.database.entity.Puja;
import dam.project.pss.database.entity.Usuario;

public class BuyerHomeActivity extends AppCompatActivity {

    // Identificador temporal del comprador para las pruebas.
    private static final int ID_COMPRADOR_PRUEBA = 1;

    private LinearLayout contenedorPrincipal;
    private LinearLayout contenedorProductos;

    private BottomNavigationView navegacionInferior;
    private View contenidoInicio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.buyer_home);

        contenedorPrincipal = findViewById(
                R.id.contenedorPrincipalComprador
        );

        contenedorProductos = findViewById(
                R.id.contenedorProductos
        );

        navegacionInferior = findViewById(
                R.id.bottomNavigationComprador
        );

        contenidoInicio = contenedorPrincipal.getChildAt(0);

        navegacionInferior.setSelectedItemId(
                R.id.nav_inicio_comprador
        );

        navegacionInferior.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_inicio_comprador) {

                mostrarInicio();
                return true;

            } else if (id == R.id.nav_mis_pujas) {

                mostrarPantalla(R.layout.buyer_my_bids);
                cargarMisPujas();
                return true;

            } else if (id == R.id.nav_perfil_comprador) {

                mostrarPantalla(R.layout.buyer_profile);
                cargarPerfil();
                return true;
            }

            return false;
        });

        // Crear o completar el comprador ficticio.
        crearCompradorPruebaSiNoExiste();

        cargarProductos();
    }

    // Actualizar el catálogo al regresar a esta actividad.
    @Override
    protected void onResume() {
        super.onResume();

        if (contenidoInicio != null
                && contenedorPrincipal != null
                && contenedorPrincipal.getChildAt(0) == contenidoInicio) {

            cargarProductos();
        }
    }

    // Crear o completar los datos del comprador de prueba.
    private void crearCompradorPruebaSiNoExiste() {

        AppExecutors.getInstance().diskIO().execute(() -> {

            AppDatabase db = AppDatabase.getInstance(
                    getApplicationContext()
            );

            Usuario usuario = db.usuarioDao().getById(
                    ID_COMPRADOR_PRUEBA
            );

            if (usuario == null) {

                // Crear comprador ficticio.
                usuario = new Usuario(
                        "Carlos",
                        "Martínez",
                        "00000000-0",
                        "7000-0000",
                        "carlos.prueba@gmail.com",
                        "123456",
                        "San Salvador",
                        "Comprador",
                        ""
                );

                usuario.setId(ID_COMPRADOR_PRUEBA);
                usuario.setEstadoCuenta("ACTIVA");

                db.usuarioDao().insert(usuario);

            } else {

                // Completar la fecha si está vacía.
                if (usuario.getFechaRegistro() == null
                        || usuario.getFechaRegistro().trim().isEmpty()) {

                    String fechaActual =
                            new java.text.SimpleDateFormat(
                                    "yyyy-MM-dd HH:mm:ss",
                                    Locale.getDefault()
                            ).format(new java.util.Date());

                    usuario.setFechaRegistro(fechaActual);
                }

                // Completar el estado si está vacío.
                if (usuario.getEstadoCuenta() == null
                        || usuario.getEstadoCuenta().trim().isEmpty()) {

                    usuario.setEstadoCuenta("ACTIVA");
                }

                // Guardar los cambios del comprador existente.
                db.usuarioDao().update(usuario);
            }
        });
    }

    // Consultar productos activos en Room.
    private void cargarProductos() {

        AppExecutors.getInstance().diskIO().execute(() -> {

            AppDatabase db = AppDatabase.getInstance(
                    getApplicationContext()
            );

            // Insertar productos de prueba solo si la tabla está vacía.
            List<Producto> existentes =
                    db.productoDao().getAllProductos();

            if (existentes == null || existentes.isEmpty()) {

                Producto producto1 = new Producto(
                        "Laptop Lenovo",
                        "Laptop en buen estado, ideal para estudio y trabajo.",
                        350.00,
                        350.00,
                        null,
                        null,
                        null,
                        "ACTIVA",
                        0
                );

                Producto producto2 = new Producto(
                        "Bicicleta de montaña",
                        "Bicicleta con cambios y suspensión delantera.",
                        120.00,
                        120.00,
                        null,
                        null,
                        null,
                        "ACTIVA",
                        0
                );

                Producto producto3 = new Producto(
                        "Cámara fotográfica",
                        "Cámara digital para fotografía y video.",
                        200.00,
                        200.00,
                        null,
                        null,
                        null,
                        "ACTIVA",
                        0
                );

                db.productoDao().insert(producto1);
                db.productoDao().insert(producto2);
                db.productoDao().insert(producto3);
            }

            // Consultar productos activos.
            List<Producto> productos =
                    db.productoDao().getProductosActivos();

            AppExecutors.getInstance().mainThread().execute(() -> {

                if (!isFinishing() && !isDestroyed()) {
                    mostrarProductos(productos);
                }
            });
        });
    }

    // Mostrar las tarjetas de productos.
    private void mostrarProductos(List<Producto> productos) {

        contenedorProductos.removeAllViews();

        if (productos == null || productos.isEmpty()) {

            TextView mensaje = new TextView(this);

            mensaje.setText(
                    "Todavía no hay productos disponibles en las subastas."
            );

            mensaje.setTextSize(14);
            mensaje.setTextColor(0xFF687386);
            mensaje.setPadding(32, 48, 32, 48);
            mensaje.setGravity(android.view.Gravity.CENTER);

            contenedorProductos.addView(mensaje);

            return;
        }

        for (Producto producto : productos) {

            LinearLayout tarjeta = new LinearLayout(this);

            tarjeta.setOrientation(LinearLayout.VERTICAL);
            tarjeta.setPadding(32, 32, 32, 32);
            tarjeta.setBackgroundColor(0xFFFFFFFF);
            tarjeta.setElevation(4);

            LinearLayout.LayoutParams parametrosTarjeta =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            parametrosTarjeta.bottomMargin = 24;

            // Fotografía.
            ImageView imagen = new ImageView(this);

            LinearLayout.LayoutParams parametrosImagen =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            190
                    );

            imagen.setLayoutParams(parametrosImagen);
            imagen.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imagen.setBackgroundColor(0xFFDCE4EF);
            imagen.setContentDescription("Fotografía del producto");

            String imagenUri = producto.getImagenUri();

            if (imagenUri != null && !imagenUri.trim().isEmpty()) {

                try {
                    imagen.setImageURI(Uri.parse(imagenUri));

                } catch (Exception e) {
                    imagen.setImageDrawable(null);
                }
            }

            // Nombre.
            TextView nombre = new TextView(this);

            nombre.setText(producto.getNombre());
            nombre.setTextSize(18);
            nombre.setTextColor(0xFF172B4D);
            nombre.setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
            );
            nombre.setPadding(0, 20, 0, 0);

            // Descripción.
            TextView descripcion = new TextView(this);

            descripcion.setText(
                    producto.getDescripcion() == null
                            ? "Sin descripción disponible."
                            : producto.getDescripcion()
            );

            descripcion.setTextSize(14);
            descripcion.setTextColor(0xFF687386);
            descripcion.setPadding(0, 8, 0, 0);

            // Precio actual.
            TextView precio = new TextView(this);

            precio.setText(
                    "Precio actual: $ " +
                            String.format(
                                    Locale.getDefault(),
                                    "%.2f",
                                    producto.getPrecioActual()
                            )
            );

            precio.setTextSize(16);
            precio.setTextColor(0xFF17365D);
            precio.setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
            );
            precio.setPadding(0, 20, 0, 15);

            // Botón para ver el detalle.
            Button btnVerSubasta = new Button(this);

            btnVerSubasta.setText("Ver subasta");
            btnVerSubasta.setTextColor(0xFFFFFFFF);

            btnVerSubasta.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            0xFF17365D
                    )
            );

            btnVerSubasta.setOnClickListener(v -> {

                Intent intent = new Intent(
                        BuyerHomeActivity.this,
                        BuyerProductDetailActivity.class
                );

                intent.putExtra(
                        "idProducto",
                        producto.getId()
                );

                startActivity(intent);
            });

            tarjeta.addView(imagen);
            tarjeta.addView(nombre);
            tarjeta.addView(descripcion);
            tarjeta.addView(precio);
            tarjeta.addView(btnVerSubasta);

            contenedorProductos.addView(
                    tarjeta,
                    parametrosTarjeta
            );
        }
    }

    // Consultar las pujas del comprador y mostrar su historial.
    private void cargarMisPujas() {

        AppExecutors.getInstance().diskIO().execute(() -> {

            AppDatabase db = AppDatabase.getInstance(
                    getApplicationContext()
            );

            // Consultar todas las pujas del comprador de prueba.
            List<Puja> pujas =
                    db.pujaDao().getPujasPorComprador(
                            ID_COMPRADOR_PRUEBA
                    );

            if (pujas == null) {
                pujas = new ArrayList<>();
            }

            // Ordenar de la más reciente a la más antigua.
            // Se presupone el formato yyyy-MM-dd HH:mm:ss.
            Collections.sort(pujas, (puja1, puja2) -> {

                String fecha1 = puja1.getFechaPuja();
                String fecha2 = puja2.getFechaPuja();

                if (fecha1 == null && fecha2 == null) {
                    return 0;
                }

                if (fecha1 == null) {
                    return 1;
                }

                if (fecha2 == null) {
                    return -1;
                }

                return fecha2.compareTo(fecha1);
            });

            List<String[]> datosPujas = new ArrayList<>();

            // Identificar productos diferentes.
            Set<Integer> productosParticipados = new HashSet<>();

            for (Puja puja : pujas) {

                Producto producto = db.productoDao()
                        .getById(puja.getIdProducto());

                String nombreProducto = producto == null
                        ? "Producto no disponible"
                        : producto.getNombre();

                String cantidad = String.format(
                        Locale.getDefault(),
                        "$ %.2f",
                        puja.getCantidad()
                );

                String fecha = puja.getFechaPuja() == null
                        ? "Fecha no disponible"
                        : puja.getFechaPuja();

                String estado = puja.getEstado() == null
                        ? "Sin estado"
                        : puja.getEstado();

                datosPujas.add(new String[]{
                        nombreProducto,
                        cantidad,
                        fecha,
                        estado
                });

                productosParticipados.add(puja.getIdProducto());
            }

            // Calcular los totales.
            final int totalPujas = datosPujas.size();
            final int totalProductos = productosParticipados.size();

            AppExecutors.getInstance().mainThread().execute(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                // Actualizar el contador de pujas.
                TextView tvTotalPujas = findViewById(
                        R.id.tvTotalPujas
                );

                // Actualizar el contador de productos.
                TextView tvProductosParticipados = findViewById(
                        R.id.tvProductosParticipados
                );

                if (tvTotalPujas != null) {
                    tvTotalPujas.setText(String.valueOf(totalPujas));
                }

                if (tvProductosParticipados != null) {
                    tvProductosParticipados.setText(
                            String.valueOf(totalProductos)
                    );
                }

                // Obtener el contenedor del historial.
                LinearLayout contenedor = findViewById(
                        R.id.contenedorMisPujas
                );

                if (contenedor == null) {
                    return;
                }

                contenedor.removeAllViews();

                // Mostrar mensaje cuando no existen pujas.
                if (datosPujas.isEmpty()) {

                    TextView mensaje = new TextView(this);

                    mensaje.setText(
                            "Todavía no has realizado ninguna puja."
                    );

                    mensaje.setTextSize(14);
                    mensaje.setTextColor(0xFF687386);
                    mensaje.setPadding(20, 35, 20, 35);

                    mensaje.setGravity(
                            android.view.Gravity.CENTER
                    );

                    contenedor.addView(mensaje);

                    return;
                }

                // Crear una tarjeta por cada puja.
                for (String[] datos : datosPujas) {

                    LinearLayout tarjeta = new LinearLayout(this);

                    tarjeta.setOrientation(LinearLayout.VERTICAL);
                    tarjeta.setPadding(36, 32, 36, 32);
                    tarjeta.setBackgroundColor(0xFFFFFFFF);
                    tarjeta.setElevation(4);

                    LinearLayout.LayoutParams parametros =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                            );

                    parametros.bottomMargin = 24;

                    // Nombre del producto.
                    TextView nombre = new TextView(this);

                    nombre.setText(datos[0]);
                    nombre.setTextSize(18);
                    nombre.setTextColor(0xFF172B4D);

                    nombre.setTypeface(
                            null,
                            android.graphics.Typeface.BOLD
                    );

                    // Cantidad ofertada.
                    TextView cantidad = new TextView(this);

                    cantidad.setText("Mi oferta: " + datos[1]);
                    cantidad.setTextSize(16);
                    cantidad.setTextColor(0xFF17365D);
                    cantidad.setPadding(0, 18, 0, 0);

                    // Fecha de la oferta.
                    TextView fecha = new TextView(this);

                    fecha.setText("Fecha: " + datos[2]);
                    fecha.setTextSize(13);
                    fecha.setTextColor(0xFF687386);
                    fecha.setPadding(0, 12, 0, 0);

                    // Estado de la oferta.
                    TextView estado = new TextView(this);

                    estado.setText("Estado: " + datos[3]);
                    estado.setTextSize(13);
                    estado.setTextColor(0xFF17365D);

                    estado.setTypeface(
                            null,
                            android.graphics.Typeface.BOLD
                    );

                    estado.setBackgroundColor(0xFFE8EEF7);
                    estado.setPadding(16, 12, 16, 12);

                    LinearLayout.LayoutParams parametrosEstado =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.WRAP_CONTENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                            );

                    parametrosEstado.topMargin = 18;

                    tarjeta.addView(nombre);
                    tarjeta.addView(cantidad);
                    tarjeta.addView(fecha);
                    tarjeta.addView(estado, parametrosEstado);

                    contenedor.addView(tarjeta, parametros);
                }
            });
        });
    }

    // Consultar y mostrar la información del comprador.
    private void cargarPerfil() {

        AppExecutors.getInstance().diskIO().execute(() -> {

            AppDatabase db = AppDatabase.getInstance(
                    getApplicationContext()
            );

            Usuario usuario = db.usuarioDao().getById(
                    ID_COMPRADOR_PRUEBA
            );

            AppExecutors.getInstance().mainThread().execute(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                TextView tvNombre = findViewById(
                        R.id.tvNombreComprador
                );

                TextView tvCorreo = findViewById(
                        R.id.tvCorreoComprador
                );

                TextView tvTipo = findViewById(
                        R.id.tvTipoUsuario
                );

                TextView tvEstado = findViewById(
                        R.id.tvEstadoCuenta
                );

                TextView tvFecha = findViewById(
                        R.id.tvFechaRegistro
                );

                if (tvNombre == null
                        || tvCorreo == null
                        || tvTipo == null
                        || tvEstado == null
                        || tvFecha == null) {
                    return;
                }

                if (usuario == null) {

                    tvNombre.setText("Información no disponible");
                    tvCorreo.setText("Información no disponible");
                    tvTipo.setText("Comprador");
                    tvEstado.setText("No disponible");
                    tvFecha.setText("Fecha no disponible");

                    return;
                }

                // Nombre completo.
                String nombres = usuario.getNombres() == null
                        ? ""
                        : usuario.getNombres();

                String apellidos = usuario.getApellidos() == null
                        ? ""
                        : usuario.getApellidos();

                String nombreCompleto = nombres + " " + apellidos;

                tvNombre.setText(nombreCompleto.trim());

                // Correo electrónico.
                tvCorreo.setText(
                        usuario.getEmail() == null
                                ? "Correo no disponible"
                                : usuario.getEmail()
                );

                // Tipo de usuario.
                tvTipo.setText(
                        usuario.getRol() == null
                                ? "Comprador"
                                : usuario.getRol()
                );

                // Estado de la cuenta.
                tvEstado.setText(
                        usuario.getEstadoCuenta() == null
                                || usuario.getEstadoCuenta().trim().isEmpty()
                                ? "No disponible"
                                : usuario.getEstadoCuenta()
                );

                // Fecha de registro.
                tvFecha.setText(
                        usuario.getFechaRegistro() == null
                                || usuario.getFechaRegistro().trim().isEmpty()
                                ? "Fecha no disponible"
                                : usuario.getFechaRegistro()
                );
            });
        });
    }

    // Regresar al catálogo.
    private void mostrarInicio() {

        if (contenedorPrincipal.getChildAt(0) != contenidoInicio) {

            contenedorPrincipal.removeViewAt(0);

            contenedorPrincipal.addView(contenidoInicio, 0);

            cargarProductos();
        }
    }

    // Cambiar entre Mis pujas y Perfil.
    private void mostrarPantalla(int recursoLayout) {

        contenedorPrincipal.removeViewAt(0);

        View nuevaPantalla = LayoutInflater.from(this)
                .inflate(recursoLayout, contenedorPrincipal, false);

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1
                );

        contenedorPrincipal.addView(
                nuevaPantalla,
                0,
                parametros
        );
    }
}