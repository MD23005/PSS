package dam.project.pss.buyer;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import dam.project.pss.R;
import dam.project.pss.comprador_backend.api.CompradorApiService;
import dam.project.pss.comprador_backend.dto.OfertaResponse;
import dam.project.pss.comprador_backend.dto.SubastaResponse;
import dam.project.pss.data.remote.api.ApiClient;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.AppExecutors;
import dam.project.pss.database.entity.Usuario;
import dam.project.pss.session.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BuyerHomeActivity extends AppCompatActivity {

    private LinearLayout contenedorPrincipal;
    private LinearLayout contenedorProductos;
    private BottomNavigationView navegacionInferior;
    private View contenidoInicio;

    private SessionManager sessionManager;
    private CompradorApiService apiService;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.buyer_home);

        sessionManager = SessionManager.getInstance(this);
        apiService = ApiClient.getCompradorApiService(this);

        contenedorPrincipal = findViewById(R.id.contenedorPrincipalComprador);
        contenedorProductos = findViewById(R.id.contenedorProductos);
        navegacionInferior = findViewById(R.id.bottomNavigationComprador);

        contenidoInicio = contenedorPrincipal.getChildAt(0);

        navegacionInferior.setSelectedItemId(R.id.nav_inicio_comprador);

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

        crearCompradorLocalSiNoExiste();
        cargarProductos();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (contenidoInicio != null
                && contenedorPrincipal != null
                && contenedorPrincipal.getChildAt(0) == contenidoInicio) {
            cargarProductos();
        }
    }

    // Se conserva el registro local para no afectar el perfil existente.
    private int obtenerCompradorLocalId(AppDatabase db) {

        String email = sessionManager.getUserEmail();

        if (email == null || email.trim().isEmpty()) {
            return -1;
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        Usuario usuario = db.usuarioDao().getByEmail(email);

        if (usuario == null) {

            usuario = new Usuario();
            usuario.setEmail(email);
            usuario.setNombres("");
            usuario.setApellidos("");
            usuario.setRol("Comprador");
            usuario.setEstadoCuenta("ACTIVA");

            usuario.setFechaRegistro(
                    new SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss",
                            Locale.getDefault()
                    ).format(new Date())
            );

            long nuevoId = db.usuarioDao().insert(usuario);

            if (nuevoId <= 0 || nuevoId > Integer.MAX_VALUE) {
                return -1;
            }

            usuario.setId((int) nuevoId);

        } else {

            if (usuario.getRol() == null || usuario.getRol().trim().isEmpty()) {
                usuario.setRol("Comprador");
            }

            if (usuario.getEstadoCuenta() == null
                    || usuario.getEstadoCuenta().trim().isEmpty()) {
                usuario.setEstadoCuenta("ACTIVA");
            }

            if (usuario.getFechaRegistro() == null
                    || usuario.getFechaRegistro().trim().isEmpty()) {

                usuario.setFechaRegistro(
                        new SimpleDateFormat(
                                "yyyy-MM-dd HH:mm:ss",
                                Locale.getDefault()
                        ).format(new Date())
                );
            }

            db.usuarioDao().update(usuario);
        }

        sessionManager.createOnlineSession(
                usuario.getId(),
                sessionManager.getCloudUserId(),
                email,
                "COMPRADOR",
                sessionManager.getJwtToken()
        );

        return usuario.getId();
    }

    private void crearCompradorLocalSiNoExiste() {

        AppExecutors.getInstance().diskIO().execute(() -> {

            AppDatabase db = AppDatabase.getInstance(
                    getApplicationContext()
            );

            int id = obtenerCompradorLocalId(db);

            if (id <= 0) {
                mainHandler.post(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(
                                this,
                                "No se pudo asociar la sesiÃ³n del comprador.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
            }
        });
    }

    // CATÃLOGO REAL DESDE SPRING BOOT.
    private void cargarProductos() {

        contenedorProductos.removeAllViews();

        TextView cargando = new TextView(this);
        cargando.setText("Cargando subastas...");
        cargando.setTextSize(14);
        cargando.setTextColor(0xFF687386);
        cargando.setPadding(32, 48, 32, 48);
        cargando.setGravity(android.view.Gravity.CENTER);
        contenedorProductos.addView(cargando);

        apiService.listarSubastas().enqueue(new Callback<List<SubastaResponse>>() {

            @Override
            public void onResponse(
                    Call<List<SubastaResponse>> call,
                    Response<List<SubastaResponse>> response
            ) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (!response.isSuccessful()) {
                    mostrarErrorCatalogo(
                            "No se pudieron cargar las subastas. CÃ³digo: "
                                    + response.code()
                    );
                    return;
                }

                List<SubastaResponse> subastas = response.body();

                if (subastas == null) {
                    mostrarErrorCatalogo("El servidor no devolviÃ³ subastas.");
                    return;
                }

                mostrarProductos(subastas);
            }

            @Override
            public void onFailure(
                    Call<List<SubastaResponse>> call,
                    Throwable t
            ) {
                mostrarErrorCatalogo(
                        "No se pudo conectar con el servidor. Verifica que el backend estÃ© activo."
                );
            }
        });
    }

    private void mostrarErrorCatalogo(String mensaje) {

        if (isFinishing() || isDestroyed()) {
            return;
        }

        contenedorProductos.removeAllViews();

        TextView texto = new TextView(this);
        texto.setText(mensaje);
        texto.setTextSize(14);
        texto.setTextColor(0xFF687386);
        texto.setPadding(32, 48, 32, 48);
        texto.setGravity(android.view.Gravity.CENTER);

        contenedorProductos.addView(texto);
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    private void mostrarProductos(List<SubastaResponse> subastas) {

        contenedorProductos.removeAllViews();

        if (subastas.isEmpty()) {

            TextView mensaje = new TextView(this);
            mensaje.setText("TodavÃ­a no hay subastas disponibles.");
            mensaje.setTextSize(14);
            mensaje.setTextColor(0xFF687386);
            mensaje.setPadding(32, 48, 32, 48);
            mensaje.setGravity(android.view.Gravity.CENTER);

            contenedorProductos.addView(mensaje);
            return;
        }

        for (SubastaResponse subasta : subastas) {

            if (subasta == null || subasta.getId() == null) {
                continue;
            }

            if ("CANCELADA".equalsIgnoreCase(subasta.getEstado())) {
                continue;
            }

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

            ImageView imagen = new ImageView(this);

            LinearLayout.LayoutParams parametrosImagen =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            190
                    );

            imagen.setLayoutParams(parametrosImagen);
            imagen.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imagen.setBackgroundColor(0xFFDCE4EF);
            imagen.setContentDescription("FotografÃ­a del producto");

            cargarImagen(subasta.getImagenUrl(), imagen);

            TextView nombre = new TextView(this);
            nombre.setText(
                    subasta.getProductoNombre() == null
                            ? "Producto sin nombre"
                            : subasta.getProductoNombre()
            );
            nombre.setTextSize(18);
            nombre.setTextColor(0xFF172B4D);
            nombre.setTypeface(null, android.graphics.Typeface.BOLD);
            nombre.setPadding(0, 20, 0, 0);

            TextView descripcion = new TextView(this);
            descripcion.setText(
                    subasta.getProductoDescripcion() == null
                            ? "Sin descripciÃ³n disponible."
                            : subasta.getProductoDescripcion()
            );
            descripcion.setTextSize(14);
            descripcion.setTextColor(0xFF687386);
            descripcion.setPadding(0, 8, 0, 0);

            TextView precio = new TextView(this);

            String precioActual = subasta.getPrecioActual() == null
                    ? "0.00"
                    : subasta.getPrecioActual().toPlainString();

            precio.setText("Precio actual: $ " + precioActual);
            precio.setTextSize(16);
            precio.setTextColor(0xFF17365D);
            precio.setTypeface(null, android.graphics.Typeface.BOLD);
            precio.setPadding(0, 20, 0, 15);

            TextView estado = new TextView(this);
            estado.setText(
                    "Estado: " + (
                            subasta.getEstado() == null
                                    ? "No disponible"
                                    : subasta.getEstado()
                    )
            );
            estado.setTextSize(13);
            estado.setTextColor(0xFF687386);
            estado.setPadding(0, 0, 0, 15);

            Button btnVerSubasta = new Button(this);
            btnVerSubasta.setText("Ver subasta");
            btnVerSubasta.setTextColor(0xFFFFFFFF);

            btnVerSubasta.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(0xFF17365D)
            );

            btnVerSubasta.setOnClickListener(v -> {

                Intent intent = new Intent(
                        BuyerHomeActivity.this,
                        BuyerProductDetailActivity.class
                );

                intent.putExtra("idSubasta", subasta.getId());
                startActivity(intent);
            });

            tarjeta.addView(imagen);
            tarjeta.addView(nombre);
            tarjeta.addView(descripcion);
            tarjeta.addView(precio);
            tarjeta.addView(estado);
            tarjeta.addView(btnVerSubasta);

            contenedorProductos.addView(tarjeta, parametrosTarjeta);
        }

        if (contenedorProductos.getChildCount() == 0) {

            TextView mensaje = new TextView(this);
            mensaje.setText("No hay subastas disponibles.");
            mensaje.setTextSize(14);
            mensaje.setTextColor(0xFF687386);
            mensaje.setPadding(32, 48, 32, 48);
            mensaje.setGravity(android.view.Gravity.CENTER);

            contenedorProductos.addView(mensaje);
        }
    }

    // Carga imÃ¡genes HTTP sin bloquear la interfaz.
    private void cargarImagen(String ruta, ImageView imagen) {

        if (ruta == null || ruta.trim().isEmpty()) {
            return;
        }

        imagen.setTag(ruta);

        if (!ruta.startsWith("http://") && !ruta.startsWith("https://")) {
            try {
                imagen.setImageURI(Uri.parse(ruta));
            } catch (Exception ignored) {
                imagen.setImageDrawable(null);
            }
            return;
        }

        new Thread(() -> {

            Bitmap bitmap = null;
            HttpURLConnection conexion = null;

            try {
                URL url = new URL(ruta);
                conexion = (HttpURLConnection) url.openConnection();
                conexion.setConnectTimeout(8000);
                conexion.setReadTimeout(8000);
                conexion.setDoInput(true);
                conexion.connect();

                try (InputStream entrada = conexion.getInputStream()) {
                    bitmap = BitmapFactory.decodeStream(entrada);
                }

            } catch (Exception ignored) {
                bitmap = null;

            } finally {
                if (conexion != null) {
                    conexion.disconnect();
                }
            }

            Bitmap resultado = bitmap;

            mainHandler.post(() -> {
                if (!isFinishing()
                        && !isDestroyed()
                        && ruta.equals(imagen.getTag())
                        && resultado != null) {
                    imagen.setImageBitmap(resultado);
                }
            });

        }).start();
    }

    // HISTORIAL REAL DE OFERTAS.
    private void cargarMisPujas() {

        TextView tvTotalPujas = findViewById(R.id.tvTotalPujas);
        TextView tvProductosParticipados =
                findViewById(R.id.tvProductosParticipados);

        LinearLayout contenedor = findViewById(R.id.contenedorMisPujas);

        if (contenedor == null) {
            return;
        }

        contenedor.removeAllViews();

        TextView cargando = new TextView(this);
        cargando.setText("Cargando tus ofertas...");
        cargando.setTextSize(14);
        cargando.setTextColor(0xFF687386);
        cargando.setPadding(20, 35, 20, 35);
        cargando.setGravity(android.view.Gravity.CENTER);

        contenedor.addView(cargando);

        apiService.obtenerMisOfertas().enqueue(new Callback<List<OfertaResponse>>() {

            @Override
            public void onResponse(
                    Call<List<OfertaResponse>> call,
                    Response<List<OfertaResponse>> response
            ) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (!response.isSuccessful()) {
                    mostrarErrorHistorial(
                            contenedor,
                            "No se pudo cargar tu historial. CÃ³digo: "
                                    + response.code()
                    );
                    return;
                }

                List<OfertaResponse> ofertas = response.body();

                mostrarHistorial(
                        ofertas == null ? java.util.Collections.emptyList() : ofertas,
                        contenedor,
                        tvTotalPujas,
                        tvProductosParticipados
                );
            }

            @Override
            public void onFailure(
                    Call<List<OfertaResponse>> call,
                    Throwable t
            ) {
                mostrarErrorHistorial(
                        contenedor,
                        "No se pudo conectar con el servidor para consultar tus ofertas."
                );
            }
        });
    }

    private void mostrarErrorHistorial(
            LinearLayout contenedor,
            String mensaje
    ) {

        if (isFinishing() || isDestroyed()) {
            return;
        }

        contenedor.removeAllViews();

        TextView texto = new TextView(this);
        texto.setText(mensaje);
        texto.setTextSize(14);
        texto.setTextColor(0xFF687386);
        texto.setPadding(20, 35, 20, 35);
        texto.setGravity(android.view.Gravity.CENTER);

        contenedor.addView(texto);
    }

    private void mostrarHistorial(
            List<OfertaResponse> ofertas,
            LinearLayout contenedor,
            TextView tvTotalPujas,
            TextView tvProductosParticipados
    ) {

        contenedor.removeAllViews();

        Set<Long> subastasParticipadas = new HashSet<>();

        for (OfertaResponse oferta : ofertas) {
            if (oferta != null && oferta.getSubastaId() != null) {
                subastasParticipadas.add(oferta.getSubastaId());
            }
        }

        if (tvTotalPujas != null) {
            tvTotalPujas.setText(String.valueOf(ofertas.size()));
        }

        if (tvProductosParticipados != null) {
            tvProductosParticipados.setText(
                    String.valueOf(subastasParticipadas.size())
            );
        }

        if (ofertas.isEmpty()) {

            TextView mensaje = new TextView(this);
            mensaje.setText("TodavÃ­a no has realizado ninguna oferta.");
            mensaje.setTextSize(14);
            mensaje.setTextColor(0xFF687386);
            mensaje.setPadding(20, 35, 20, 35);
            mensaje.setGravity(android.view.Gravity.CENTER);

            contenedor.addView(mensaje);
            return;
        }

        for (OfertaResponse oferta : ofertas) {

            if (oferta == null) {
                continue;
            }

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

            TextView nombre = new TextView(this);
            nombre.setText(
                    "Subasta #" + (
                            oferta.getSubastaId() == null
                                    ? "No disponible"
                                    : oferta.getSubastaId()
                    )
            );
            nombre.setTextSize(18);
            nombre.setTextColor(0xFF172B4D);
            nombre.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView cantidad = new TextView(this);
            cantidad.setText(
                    "Mi oferta: $ " + (
                            oferta.getMonto() == null
                                    ? "0.00"
                                    : oferta.getMonto().toPlainString()
                    )
            );
            cantidad.setTextSize(16);
            cantidad.setTextColor(0xFF17365D);
            cantidad.setPadding(0, 18, 0, 0);

            TextView fecha = new TextView(this);
            fecha.setText(
                    "Fecha: " + (
                            oferta.getFechaHora() == null
                                    ? "No disponible"
                                    : oferta.getFechaHora()
                    )
            );
            fecha.setTextSize(13);
            fecha.setTextColor(0xFF687386);
            fecha.setPadding(0, 12, 0, 0);

            TextView estado = new TextView(this);
            estado.setText("Estado: Registrada");
            estado.setTextSize(13);
            estado.setTextColor(0xFF17365D);
            estado.setTypeface(null, android.graphics.Typeface.BOLD);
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
    }

    // PERFIL: se conserva la consulta local existente.
    private void cargarPerfil() {

        AppExecutors.getInstance().diskIO().execute(() -> {

            AppDatabase db = AppDatabase.getInstance(
                    getApplicationContext()
            );

            int compradorLocalId = obtenerCompradorLocalId(db);

            Usuario usuario = compradorLocalId <= 0
                    ? null
                    : db.usuarioDao().getById(compradorLocalId);

            AppExecutors.getInstance().mainThread().execute(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                TextView tvNombre = findViewById(R.id.tvNombreComprador);
                TextView tvCorreo = findViewById(R.id.tvCorreoComprador);
                TextView tvTipo = findViewById(R.id.tvTipoUsuario);
                TextView tvEstado = findViewById(R.id.tvEstadoCuenta);
                TextView tvFecha = findViewById(R.id.tvFechaRegistro);

                if (tvNombre == null || tvCorreo == null || tvTipo == null
                        || tvEstado == null || tvFecha == null) {
                    return;
                }

                if (usuario == null) {
                    tvNombre.setText("InformaciÃ³n no disponible");
                    tvCorreo.setText("InformaciÃ³n no disponible");
                    tvTipo.setText("Comprador");
                    tvEstado.setText("No disponible");
                    tvFecha.setText("Fecha no disponible");
                    return;
                }

                String nombres = usuario.getNombres() == null
                        ? "" : usuario.getNombres().trim();

                String apellidos = usuario.getApellidos() == null
                        ? "" : usuario.getApellidos().trim();

                String nombreCompleto = (nombres + " " + apellidos).trim();

                if (nombreCompleto.isEmpty()) {
                    nombreCompleto = usuario.getEmail() == null
                            ? "Comprador"
                            : usuario.getEmail();
                }

                tvNombre.setText(nombreCompleto);

                tvCorreo.setText(
                        usuario.getEmail() == null
                                ? "Correo no disponible"
                                : usuario.getEmail()
                );

                tvTipo.setText(
                        usuario.getRol() == null
                                ? "Comprador"
                                : usuario.getRol()
                );

                tvEstado.setText(
                        usuario.getEstadoCuenta() == null
                                || usuario.getEstadoCuenta().trim().isEmpty()
                                ? "No disponible"
                                : usuario.getEstadoCuenta()
                );

                tvFecha.setText(
                        usuario.getFechaRegistro() == null
                                || usuario.getFechaRegistro().trim().isEmpty()
                                ? "Fecha no disponible"
                                : usuario.getFechaRegistro()
                );
            });
        });
    }

    private void mostrarInicio() {

        if (contenedorPrincipal.getChildAt(0) != contenidoInicio) {
            contenedorPrincipal.removeViewAt(0);
            contenedorPrincipal.addView(contenidoInicio, 0);
            cargarProductos();
        }
    }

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

        contenedorPrincipal.addView(nuevaPantalla, 0, parametros);
    }
}

