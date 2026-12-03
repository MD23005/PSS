
package dam.project.pss;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import dam.project.pss.vendedor_backend.LoginFragment;
import dam.project.pss.vendedor_backend.RegisterFragment;

import dam.project.pss.comprador_backend.fragments.CompradorLoginFragment;
import dam.project.pss.comprador_backend.fragments.CompradorRegisterFragment;

public class MainContainerActivity extends AppCompatActivity {

    private String rol;

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_container);

        if (getIntent() != null) {
            rol = getIntent().getStringExtra("rol");
        }

        bottomNavigationView =
                findViewById(R.id.bottomNavigationView);

        // Mostrar el login correspondiente al rol seleccionado.
        if (savedInstanceState == null) {
            mostrarLogin();
        }

        // Navegación inferior.
        bottomNavigationView.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_login) {

                mostrarLogin();
                return true;

            } else if (itemId == R.id.nav_registro) {

                mostrarRegistro();
                return true;
            }

            return false;
        });
    }

    private void mostrarLogin() {

        Fragment fragment;

        if ("comprador".equalsIgnoreCase(rol)) {

            fragment = CompradorLoginFragment.newInstance();

        } else {

            fragment = LoginFragment.newInstance(rol);
        }

        cambiarFragmento(fragment);
    }

    private void mostrarRegistro() {

        Fragment fragment;

        if ("comprador".equalsIgnoreCase(rol)) {

            fragment = CompradorRegisterFragment.newInstance();

        } else {

            fragment = RegisterFragment.newInstance(rol);
        }

        cambiarFragmento(fragment);
    }

    private void cambiarFragmento(Fragment fragment) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
