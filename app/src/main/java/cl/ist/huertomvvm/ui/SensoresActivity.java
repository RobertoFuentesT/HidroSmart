package cl.ist.huertomvvm.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import cl.ist.huertomvvm.R;
import cl.ist.huertomvvm.databinding.ActivitySensoresBinding;
import cl.ist.huertomvvm.model.CultivoConfig;
import cl.ist.huertomvvm.viewmodel.SensoresViewModel;

public class SensoresActivity extends AppCompatActivity {
    private ActivitySensoresBinding binding;
    private SensoresViewModel viewModel;
    private CultivoConfig cultivoActivo = null;
    private String nombreTorre = "";
    private static final String TAG = "SensoresActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySensoresBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(SensoresViewModel.class);

        // Cargar la torre activa desde Firestore
        cargarTorreActiva();

        // Observar datos de sensores
        viewModel.getSensorData().observe(this, datos -> {
            if (datos != null) {
                actualizarValor(binding.tvTemperatura, String.format("%.1f °C", datos.getTemperature()),
                        datos.getTemperature(), true);
                binding.tvHumedad.setText(String.format("%.1f %%", datos.getHumidity()));
                actualizarValor(binding.tvTempAgua, String.format("%.1f °C", datos.getWaterTemp()),
                        datos.getWaterTemp(), true);
                actualizarValor(binding.tvPh, String.format("%.2f", datos.getPh()),
                        datos.getPh(), false);
                actualizarValorTds(binding.tvTds, String.format("%.0f ppm", datos.getTds()),
                        datos.getTds());
                binding.tvLuz.setText(String.format("%.0f", datos.getLight()));

                // Nivel de agua
                if (datos.isWaterLevel()) {
                    binding.tvNivelAgua.setText("Nivel OK");
                    binding.tvNivelAgua.setTextColor(getResources().getColor(R.color.status_ok, null));
                } else {
                    binding.tvNivelAgua.setText("Nivel BAJO");
                    binding.tvNivelAgua.setTextColor(getResources().getColor(R.color.status_critical, null));
                }
            }
        });
    }

    private void cargarTorreActiva() {
        FirebaseFirestore.getInstance()
                .collection("torres")
                .whereEqualTo("estado", "activa")
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        nombreTorre = doc.getString("nombre");
                        String cultivo = doc.getString("cultivo");

                        if (cultivo != null) {
                            cultivoActivo = CultivoConfig.obtenerConfig(cultivo);
                            actualizarInfoTorre();
                        }
                    }
                })
                .addOnFailureListener(e -> Log.w(TAG, "Error al cargar torre activa", e));
    }

    private void actualizarInfoTorre() {
        if (cultivoActivo == null) return;

        // Actualizar subtextos con rangos óptimos del cultivo
        binding.tvRangoTemp.setText(String.format("Óptimo: %.0f – %.0f°C",
                cultivoActivo.getTempMin(), cultivoActivo.getTempMax()));
        binding.tvRangoPh.setText(String.format("Óptimo: %.1f – %.1f",
                cultivoActivo.getPhMin(), cultivoActivo.getPhMax()));
        binding.tvRangoTds.setText(String.format("Ópt: %.0f – %.0f",
                cultivoActivo.getTdsMin(), cultivoActivo.getTdsMax()));

        // Mostrar info de torre en el header
        binding.tvSubtitulo.setText(cultivoActivo.getEmoji() + " " + nombreTorre
                + " · " + cultivoActivo.getNombre());
    }

    private void actualizarValor(TextView tv, String texto, double valor, boolean esTemp) {
        tv.setText(texto);
        if (cultivoActivo == null) return;

        double min, max;
        if (esTemp) {
            min = cultivoActivo.getTempMin();
            max = cultivoActivo.getTempMax();
        } else {
            // pH
            min = cultivoActivo.getPhMin();
            max = cultivoActivo.getPhMax();
        }

        if (valor >= min && valor <= max) {
            tv.setTextColor(getResources().getColor(R.color.status_ok, null));
        } else {
            tv.setTextColor(getResources().getColor(R.color.status_critical, null));
        }
    }

    private void actualizarValorTds(TextView tv, String texto, double valor) {
        tv.setText(texto);
        if (cultivoActivo == null) return;

        if (valor >= cultivoActivo.getTdsMin() && valor <= cultivoActivo.getTdsMax()) {
            tv.setTextColor(getResources().getColor(R.color.status_ok, null));
        } else {
            tv.setTextColor(getResources().getColor(R.color.status_critical, null));
        }
    }
}
