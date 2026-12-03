package dam.project.pss;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class Step3Fragment extends Fragment {

    public Step3Fragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.step3_fragment, container, false);

        View btnTerminos = view.findViewById(R.id.btnTerminos);
        View btnDeclaracion = view.findViewById(R.id.btnDeclaracion);
        FloatingActionButton fabAtras = view.findViewById(R.id.fabAtrasPaso3);
        FloatingActionButton fabSiguiente = view.findViewById(R.id.fabSiguientePaso4);

        if (btnTerminos != null) {
            btnTerminos.setOnClickListener(v -> {
                if (getContext() == null) return;
                BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext());
                View sheetView = LayoutInflater.from(getContext()).inflate(R.layout.bottom_page_tyc, null);
                bottomSheetDialog.setContentView(sheetView);

                View btnAceptar = sheetView.findViewById(R.id.btnAceptarTerminos);
                if (btnAceptar != null) {
                    btnAceptar.setOnClickListener(btnView -> bottomSheetDialog.dismiss());
                }

                bottomSheetDialog.show();
            });
        }

        if (btnDeclaracion != null) {
            btnDeclaracion.setOnClickListener(v -> {
                if (getContext() == null) return;
                BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext());
                View sheetView = LayoutInflater.from(getContext()).inflate(R.layout.bottom_page_dv, null);
                bottomSheetDialog.setContentView(sheetView);

                View btnAceptar = sheetView.findViewById(R.id.btnAceptarDeclaracion);
                if (btnAceptar != null) {
                    btnAceptar.setOnClickListener(btnView -> bottomSheetDialog.dismiss());
                }

                bottomSheetDialog.show();
            });
        }

        if (fabAtras != null) {
            fabAtras.setOnClickListener(v -> {
                if (getParentFragment() instanceof RegisterFragment) {
                    ((RegisterFragment) getParentFragment()).navigateToStep(1);
                }
            });
        }

        if (fabSiguiente != null) {
            fabSiguiente.setOnClickListener(v -> {
                if (getParentFragment() instanceof RegisterFragment) {
                    ((RegisterFragment) getParentFragment()).navigateToStep(3);
                }
            });
        }

        return view;
    }
}
