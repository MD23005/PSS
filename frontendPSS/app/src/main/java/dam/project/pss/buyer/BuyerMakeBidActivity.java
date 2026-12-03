package dam.project.pss.buyer;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;
import java.util.Locale;

import dam.project.pss.R;
import dam.project.pss.comprador_backend.api.CompradorApiService;
import dam.project.pss.comprador_backend.dto.CrearOfertaRequest;
import dam.project.pss.comprador_backend.dto.OfertaResponse;
import dam.project.pss.comprador_backend.dto.SubastaResponse;
import dam.project.pss.data.remote.api.ApiClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BuyerMakeBidActivity extends AppCompatActivity {

    private TextView tvNombreProductoPuja;
    private TextView tvPrecioActualPuja;
    private EditText etCantidadPuja;
    private Button btnEnviarPuja;

    private long idSubasta = -1;

    private BigDecimal precioActual;
    private boolean subastaActiva = false;

    private CompradorApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.buyer_make_bid);

        apiService = ApiClient.getCompradorApiService(this);

        tvNombreProductoPuja = findViewById(R.id.tvNombreProductoPuja);
        tvPrecioActualPuja = findViewById(R.id.tvPrecioActualPuja);
        etCantidadPuja = findViewById(R.id.etCantidadPuja);
        btnEnviarPuja = findViewById(R.id.btnEnviarPuja);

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

        btnEnviarPuja.setEnabled(false);

        btnEnviarPuja.setOnClickListener(v -> registrarPuja());

        cargarSubasta();
    }

    private void cargarSubasta() {

        btnEnviarPuja.setEnabled(false);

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
                                    BuyerMakeBidActivity.this,
                                    "No se pudo consultar la subasta. CÃ³digo: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        SubastaResponse subasta = response.body();

                        tvNombreProductoPuja.setText(
                                subasta.getProductoNombre() == null
                                        ? "Producto sin nombre"
                                        : subasta.getProductoNombre()
                        );

                        precioActual = subasta.getPrecioActual() == null
                                ? BigDecimal.ZERO
                                : subasta.getPrecioActual();

                        tvPrecioActualPuja.setText(
                                String.format(
                                        Locale.getDefault(),
                                        "$ %.2f",
                                        precioActual.doubleValue()
                                )
                        );

                        subastaActiva = "ACTIVA".equalsIgnoreCase(
                                subasta.getEstado()
                        );

                        btnEnviarPuja.setEnabled(subastaActiva);

                        if (!subastaActiva) {
                            Toast.makeText(
                                    BuyerMakeBidActivity.this,
                                    "Esta subasta no estÃ¡ activa.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<SubastaResponse> call,
                            Throwable t
                    ) {

                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(
                                    BuyerMakeBidActivity.this,
                                    "No se pudo conectar con el servidor.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
                }
        );
    }

    private void registrarPuja() {

        if (!subastaActiva || precioActual == null) {
            Toast.makeText(
                    this,
                    "La subasta no estÃ¡ disponible para recibir ofertas.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        String cantidadTexto = etCantidadPuja.getText()
                .toString()
                .trim()
                .replace(",", ".");

        if (cantidadTexto.isEmpty()) {
            etCantidadPuja.setError("Ingresa el monto de tu oferta.");
            etCantidadPuja.requestFocus();
            return;
        }

        final BigDecimal cantidad;

        try {
            cantidad = new BigDecimal(cantidadTexto);
        } catch (NumberFormatException e) {
            etCantidadPuja.setError("Ingresa una cantidad vÃ¡lida.");
            etCantidadPuja.requestFocus();
            return;
        }

        if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            etCantidadPuja.setError(
                    "La cantidad debe ser mayor que cero."
            );
            etCantidadPuja.requestFocus();
            return;
        }

        if (cantidad.compareTo(precioActual) <= 0) {
            etCantidadPuja.setError(
                    "Tu oferta debe superar el precio actual."
            );
            etCantidadPuja.requestFocus();
            return;
        }

        btnEnviarPuja.setEnabled(false);

        CrearOfertaRequest request = new CrearOfertaRequest(
                idSubasta,
                cantidad
        );

        apiService.registrarOferta(request).enqueue(
                new Callback<OfertaResponse>() {

                    @Override
                    public void onResponse(
                            Call<OfertaResponse> call,
                            Response<OfertaResponse> response
                    ) {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        if (response.isSuccessful() && response.body() != null) {

                            Toast.makeText(
                                    BuyerMakeBidActivity.this,
                                    "Â¡Tu oferta se registrÃ³ correctamente!",
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();
                            return;
                        }

                        btnEnviarPuja.setEnabled(true);

                        String mensaje;

                        if (response.code() == 401 || response.code() == 403) {
                            mensaje = "Tu sesiÃ³n no estÃ¡ autorizada. Inicia sesiÃ³n nuevamente.";
                        } else if (response.code() == 400 || response.code() == 409) {
                            mensaje = "El servidor rechazÃ³ la oferta. Es posible que el precio haya cambiado o la subasta ya no estÃ© activa.";
                        } else {
                            mensaje = "No se pudo registrar la oferta. CÃ³digo: "
                                    + response.code();
                        }

                        Toast.makeText(
                                BuyerMakeBidActivity.this,
                                mensaje,
                                Toast.LENGTH_LONG
                        ).show();

                        cargarSubasta();
                    }

                    @Override
                    public void onFailure(
                            Call<OfertaResponse> call,
                            Throwable t
                    ) {

                        if (!isFinishing() && !isDestroyed()) {

                            btnEnviarPuja.setEnabled(subastaActiva);

                            Toast.makeText(
                                    BuyerMakeBidActivity.this,
                                    "No se pudo conectar con el servidor. Tu oferta no fue confirmada.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
                }
        );
    }
}
