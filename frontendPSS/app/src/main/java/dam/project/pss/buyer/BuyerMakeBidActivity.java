
package dam.project.pss.buyer;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import dam.project.pss.R;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.AppExecutors;
import dam.project.pss.database.entity.Producto;
import dam.project.pss.database.entity.Puja;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BuyerMakeBidActivity extends AppCompatActivity {

    // Identificador temporal mientras el login no funcione.
    private static final int ID_COMPRADOR_PRUEBA = 1;

    private TextView tvNombreProductoPuja;
    private TextView tvPrecioActualPuja;
    private EditText etCantidadPuja;
    private Button btnEnviarPuja;

    private int idProducto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.buyer_make_bid);

        tvNombreProductoPuja = findViewById(R.id.tvNombreProductoPuja);
        tvPrecioActualPuja = findViewById(R.id.tvPrecioActualPuja);
        etCantidadPuja = findViewById(R.id.etCantidadPuja);
        btnEnviarPuja = findViewById(R.id.btnEnviarPuja);

        idProducto = getIntent().getIntExtra("idProducto", -1);

        if (idProducto == -1) {
            Toast.makeText(this,
                    "No se recibió el producto seleccionado.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        cargarProducto();

        btnEnviarPuja.setOnClickListener(v -> registrarPuja());
    }

    private void cargarProducto() {

        AppExecutors.getInstance().diskIO().execute(() -> {

            Producto producto = AppDatabase.getInstance(getApplicationContext())
                    .productoDao()
                    .getById(idProducto);

            AppExecutors.getInstance().mainThread().execute(() -> {

                if (producto == null) {
                    Toast.makeText(this,
                            "No se encontró el producto.",
                            Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }

                tvNombreProductoPuja.setText(producto.getNombre());

                tvPrecioActualPuja.setText(
                        String.format(
                                Locale.getDefault(),
                                "$ %.2f",
                                producto.getPrecioActual()
                        )
                );

                if (!"ACTIVA".equalsIgnoreCase(producto.getEstado())) {
                    btnEnviarPuja.setEnabled(false);

                    Toast.makeText(this,
                            "Esta subasta no está activa.",
                            Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void registrarPuja() {

        String cantidadTexto = etCantidadPuja.getText().toString().trim();

        if (cantidadTexto.isEmpty()) {
            etCantidadPuja.setError("Ingresa el monto de tu oferta.");
            etCantidadPuja.requestFocus();
            return;
        }

        final double cantidad;

        try {
            cantidad = Double.parseDouble(
                    cantidadTexto.replace(",", ".")
            );
        } catch (NumberFormatException e) {
            etCantidadPuja.setError("Ingresa una cantidad válida.");
            etCantidadPuja.requestFocus();
            return;
        }

        if (Double.isNaN(cantidad) || Double.isInfinite(cantidad)
                || cantidad <= 0) {
            etCantidadPuja.setError("La cantidad debe ser mayor que cero.");
            etCantidadPuja.requestFocus();
            return;
        }

        btnEnviarPuja.setEnabled(false);

        AppExecutors.getInstance().diskIO().execute(() -> {

            AppDatabase db = AppDatabase.getInstance(getApplicationContext());

            String[] resultado = new String[1];

            db.runInTransaction(() -> {

                Producto producto = db.productoDao().getById(idProducto);

                if (producto == null) {
                    resultado[0] = "No se encontró el producto.";
                    return;
                }

                if (!"ACTIVA".equalsIgnoreCase(producto.getEstado())) {
                    resultado[0] = "La subasta ya no está activa.";
                    return;
                }

                if (cantidad <= producto.getPrecioActual()) {
                    resultado[0] = "Tu oferta debe superar el precio actual de $"
                            + String.format(
                            Locale.getDefault(),
                            "%.2f",
                            producto.getPrecioActual()
                    );
                    return;
                }

                String fecha = new SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss",
                        Locale.getDefault()
                ).format(new Date());

                Puja puja = new Puja(
                        idProducto,
                        ID_COMPRADOR_PRUEBA,
                        cantidad,
                        fecha,
                        "REGISTRADA"
                );

                db.pujaDao().insert(puja);

                producto.setPrecioActual(cantidad);

                db.productoDao().update(producto);

                resultado[0] = "OK";
            });

            AppExecutors.getInstance().mainThread().execute(() -> {

                btnEnviarPuja.setEnabled(true);

                if ("OK".equals(resultado[0])) {

                    Toast.makeText(this,
                            "¡Tu oferta se registró correctamente!",
                            Toast.LENGTH_LONG).show();

                    finish();

                } else {

                    Toast.makeText(
                            this,
                            resultado[0] == null
                                    ? "No se pudo registrar la oferta."
                                    : resultado[0],
                            Toast.LENGTH_LONG
                    ).show();

                    cargarProducto();
                }
            });
        });
    }
}
