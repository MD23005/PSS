
package dam.project.pss.buyer;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import dam.project.pss.R;
import dam.project.pss.database.AppDatabase;
import dam.project.pss.database.AppExecutors;
import dam.project.pss.database.entity.Producto;

import java.util.Locale;

public class BuyerProductDetailActivity extends AppCompatActivity {

    private ImageView imgProductoDetalle;
    private TextView tvNombreProductoDetalle;
    private TextView tvDescripcionProductoDetalle;
    private TextView tvPrecioActual;
    private TextView tvTiempoRestante;
    private Button btnParticiparSubasta;
    private ImageButton btnRegresarDetalle;

    private int idProducto = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.buyer_product_detail);

        imgProductoDetalle = findViewById(R.id.imgProductoDetalle);
        tvNombreProductoDetalle = findViewById(R.id.tvNombreProductoDetalle);
        tvDescripcionProductoDetalle = findViewById(R.id.tvDescripcionProductoDetalle);
        tvPrecioActual = findViewById(R.id.tvPrecioActual);
        tvTiempoRestante = findViewById(R.id.tvTiempoRestante);
        btnParticiparSubasta = findViewById(R.id.btnParticiparSubasta);
        btnRegresarDetalle = findViewById(R.id.btnRegresarDetalle);

        btnRegresarDetalle.setOnClickListener(v -> finish());

        idProducto = getIntent().getIntExtra("idProducto", -1);

        if (idProducto == -1) {
            Toast.makeText(this,
                    "No se recibió el producto seleccionado.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        btnParticiparSubasta.setOnClickListener(v -> {

            Intent intent = new Intent(
                    BuyerProductDetailActivity.this,
                    BuyerMakeBidActivity.class
            );

            intent.putExtra("idProducto", idProducto);

            startActivity(intent);
        });

        cargarProducto();
    }

    // Consultar nuevamente el producto cada vez que se regresa al detalle.
    @Override
    protected void onResume() {
        super.onResume();

        if (idProducto != -1) {
            cargarProducto();
        }
    }

    private void cargarProducto() {

        AppExecutors.getInstance().diskIO().execute(() -> {

            Producto producto = AppDatabase.getInstance(
                    getApplicationContext()
            ).productoDao().getById(idProducto);

            AppExecutors.getInstance().mainThread().execute(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (producto == null) {
                    Toast.makeText(this,
                            "No se encontró el producto.",
                            Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }

                mostrarProducto(producto);
            });
        });
    }

    private void mostrarProducto(Producto producto) {

        tvNombreProductoDetalle.setText(producto.getNombre());

        tvDescripcionProductoDetalle.setText(
                producto.getDescripcion() == null
                        ? "Sin descripción disponible."
                        : producto.getDescripcion()
        );

        // Mostrar siempre el precio actualizado desde Room.
        tvPrecioActual.setText(
                String.format(
                        Locale.getDefault(),
                        "$ %.2f",
                        producto.getPrecioActual()
                )
        );

        tvTiempoRestante.setText("Pendiente");

        String imagenUri = producto.getImagenUri();

        if (imagenUri != null && !imagenUri.trim().isEmpty()) {

            try {
                imgProductoDetalle.setImageURI(Uri.parse(imagenUri));

            } catch (Exception e) {
                imgProductoDetalle.setImageDrawable(null);
            }
        }

        btnParticiparSubasta.setEnabled(
                "ACTIVA".equalsIgnoreCase(producto.getEstado())
        );
    }
}