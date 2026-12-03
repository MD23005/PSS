package dam.project.pss.vendedor;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.navigationrail.NavigationRailView;

import dam.project.pss.R;
import dam.project.pss.sync.CategoriaSyncHelper;

public class VendedorHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.vendedor_landingpage);

        // Sincronizar categorías con el servidor remoto al iniciar
        CategoriaSyncHelper.sincronizarCategorias(this);

        NavigationRailView navigationRail = findViewById(R.id.navigationRail);

        if (savedInstanceState == null) {
            cambiarFragmento(new VendedorArticulosFragment());
            if (navigationRail != null) {
                navigationRail.setSelectedItemId(R.id.nav_articulos);
            }
        }

        if (navigationRail != null) {
            navigationRail.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_articulos) {
                    cambiarFragmento(new VendedorArticulosFragment());
                    return true;
                } else if (id == R.id.nav_logout) {
                    finish();
                    return true;
                }
                return false;
            });
        }
    }

    private void cambiarFragmento(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
