
package dam.project.pss.buyer;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

import dam.project.pss.R;
import dam.project.pss.comprador_backend.api.CompradorApiService;
import dam.project.pss.comprador_backend.dto.SubastaResponse;
import dam.project.pss.data.remote.api.ApiClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BuyerProductDetailActivity extends AppCompatActivity {

    private ImageView imgProductoDetalle;
    private TextView tvNombreProductoDetalle;
    private TextView tvDescripcionProductoDetalle;
    private TextView tvPrecioActual;
    private TextView tvTiempoRestante;
    private Button btnParticiparSubasta;
    private ImageButton btnRegresarDetalle;

    private long idSubasta = -1;
    private SubastaResponse subastaActual;

    private CompradorApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.buyer_product_detail);

        apiService = ApiClient.getCompradorApiService(this);

        imgProductoDetalle = findViewById(R.id.imgProductoDetalle);
        tvNombreProductoDetalle = findViewById(R.id.tvNombreProductoDetalle);
        tvDescripcionProductoDetalle =
                findViewById(R.id.tvDescripcionProductoDetalle);
        tvPrecioActual = findViewById(R.id.tvPrecioActual);
        tvTiempoRestante = findViewById(R.id.tvTiempoRestante);
        btnParticiparSubasta = findViewById(R.id.btnParticiparSubasta);
        btnRegresarDetalle = findViewById(R.id.btnRegresarDetalle);

        btnRegresarDetalle.setOnClickListener(v -> finish());

        if (getIntent().hasExtra("idSubasta")) {
            idSubasta = getIntent().getLongExtra("idSubasta", -1);
        } else {
            idSubasta = getIntent().getIntExtra("idProducto", -1);
        }

        if (idSubasta <= 0) {
            Toast.makeText(
                    this,
                    "No se recibiÃ³ una subasta vÃ¡lida.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        btnParticiparSubasta.setEnabled(false);

        btnParticiparSubasta.setOnClickListener(v -> {

            if (subastaActual == null) {
                return;
            }

            if (!"ACTIVA".equalsIgnoreCase(subastaActual.getEstado())) {
                Toast.makeText(
                        this,
                        "Esta subasta no estÃ¡ activa.",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            Intent intent = new Intent(
                    BuyerProductDetailActivity.this,
                    BuyerMakeBidActivity.class
            );

            intent.putExtra("idSubasta", idSubasta);
            startActivity(intent);
        });

        cargarSubasta();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (idSubasta > 0) {
            cargarSubasta();
        }
    }

    private void cargarSubasta() {

        btnParticiparSubasta.setEnabled(false);

        apiService.obtenerSubasta(idSubasta).enqueue(
                new Callback<SubastaResponse>() {

                    @Override
                    public void onResponse(
                            Call<SubastaResponse> call,
                            Response<SubastaResponse> response
                    ) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(
                                    BuyerProductDetailActivity.this,
                                    "No se pudo cargar la subasta. CÃ³digo: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        subastaActual = response.body();
                        mostrarSubasta(subastaActual);
                    }

                    @Override
                    public void onFailure(
                            Call<SubastaResponse> call,
                            Throwable t
                    ) {

                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(
                                    BuyerProductDetailActivity.this,
                                    "No se pudo conectar con el servidor.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
                }
        );
    }

    private void mostrarSubasta(SubastaResponse subasta) {

        tvNombreProductoDetalle.setText(
                subasta.getProductoNombre() == null
                        ? "Producto sin nombre"
                        : subasta.getProductoNombre()
        );

        tvDescripcionProductoDetalle.setText(
                subasta.getProductoDescripcion() == null
                        ? "Sin descripciÃ³n disponible."
                        : subasta.getProductoDescripcion()
        );

        tvPrecioActual.setText(
                String.format(
                        Locale.getDefault(),
                        "$ %.2f",
                        subasta.getPrecioActual() == null
                                ? 0.0
                                : subasta.getPrecioActual().doubleValue()
                )
        );

        String estado = subasta.getEstado() == null
                ? "NO DISPONIBLE"
                : subasta.getEstado();

        String inicio = subasta.getFechaHoraInicio() == null
                ? "No disponible"
                : subasta.getFechaHoraInicio();

        String finalizacion = subasta.getFechaHoraFinalizacion() == null
                ? "No disponible"
                : subasta.getFechaHoraFinalizacion();

        tvTiempoRestante.setText(
                "Estado: " + estado
                        + "\nInicio: " + inicio
                        + "\nFinalizaciÃ³n: " + finalizacion
        );

        cargarImagen(subasta.getImagenUrl());

        btnParticiparSubasta.setEnabled(
                "ACTIVA".equalsIgnoreCase(estado)
        );
    }

    private void cargarImagen(String ruta) {

        if (ruta == null || ruta.trim().isEmpty()) {
            imgProductoDetalle.setImageDrawable(null);
            return;
        }

        if (!ruta.startsWith("http://") && !ruta.startsWith("https://")) {
            try {
                imgProductoDetalle.setImageURI(Uri.parse(ruta));
            } catch (Exception ignored) {
                imgProductoDetalle.setImageDrawable(null);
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

            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed() && resultado != null) {
                    imgProductoDetalle.setImageBitmap(resultado);
                }
            });

        }).start();
    }
}
