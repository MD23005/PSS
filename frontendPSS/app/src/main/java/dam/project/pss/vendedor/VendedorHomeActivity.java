package dam.project.pss.vendedor;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.navigationrail.NavigationRailView;

import dam.project.pss.R;

public class VendedorHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.vendedor_landingpage);

        NavigationRailView navigationRail = findViewById(R.id.navigationRail);
        if (navigationRail != null) {
            navigationRail.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_articulos) {
                    Intent intent = new Intent(VendedorHomeActivity.this, VendedorArticulosActivity.class);
                    startActivity(intent);
                    return true;
                } else if (id == R.id.nav_logout) {
                    finish();
                    return true;
                }
                return false;
            });
        }
    }
}
