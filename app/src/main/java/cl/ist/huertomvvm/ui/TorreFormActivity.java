package cl.ist.huertomvvm.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import cl.ist.huertomvvm.data.TorreRepository;
import cl.ist.huertomvvm.databinding.ActivityTorreFormBinding;
import cl.ist.huertomvvm.model.CultivoConfig;
import cl.ist.huertomvvm.model.Torre;

public class TorreFormActivity extends AppCompatActivity {

    private ActivityTorreFormBinding binding;
    private TorreRepository repository;
    private String torreId;
    private boolean modoEdicion = false;
    private String[] cultivoKeys;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTorreFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new TorreRepository();

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnCancelar.setOnClickListener(v -> finish());

        configurarSpinners();

        // Detectar modo edición
        torreId = getIntent().getStringExtra("torreId");
        modoEdicion = torreId != null && !torreId.isEmpty();

        if (modoEdicion) {
            binding.tvTitulo.setText("✏️ Editar Torre");
            binding.btnGuardar.setText("Guardar Cambios");
            cargarDatosTorre();
        }

        binding.btnGuardar.setOnClickListener(v -> guardarTorre());
    }

    private void configurarSpinners() {
        // Spinner de cultivos
        String[] nombresConEmoji = CultivoConfig.obtenerNombres();
        cultivoKeys = CultivoConfig.obtenerKeys();

        ArrayAdapter<String> adapterCultivo = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nombresConEmoji);
        adapterCultivo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spCultivo.setAdapter(adapterCultivo);

        // Listener para mostrar info del cultivo seleccionado
        binding.spCultivo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String key = cultivoKeys[position];
                CultivoConfig config = CultivoConfig.obtenerConfig(key);
                binding.tvInfoCultivo.setText(config.getDescripcion());
                binding.tvParamsCultivo.setText(String.format(
                        "pH: %.1f-%.1f | TDS: %.0f-%.0f ppm | Temp: %.0f-%.0f°C",
                        config.getPhMin(), config.getPhMax(),
                        config.getTdsMin(), config.getTdsMax(),
                        config.getTempMin(), config.getTempMax()
                ));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Spinner de estado
        String[] estados = {"Activa", "Mantenimiento", "Inactiva"};
        ArrayAdapter<String> adapterEstado = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, estados);
        adapterEstado.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spEstado.setAdapter(adapterEstado);
    }

    private void cargarDatosTorre() {
        binding.etNombre.setText(getIntent().getStringExtra("nombre"));
        binding.etUbicacion.setText(getIntent().getStringExtra("ubicacion"));
        binding.etPlantas.setText(String.valueOf(getIntent().getIntExtra("cantidadPlantas", 0)));

        // Seleccionar cultivo
        String cultivo = getIntent().getStringExtra("cultivo");
        if (cultivo != null) {
            for (int i = 0; i < cultivoKeys.length; i++) {
                if (cultivoKeys[i].equalsIgnoreCase(cultivo)) {
                    binding.spCultivo.setSelection(i);
                    break;
                }
            }
        }

        // Seleccionar estado
        String estado = getIntent().getStringExtra("estado");
        if (estado != null) {
            String[] estados = {"activa", "mantenimiento", "inactiva"};
            for (int i = 0; i < estados.length; i++) {
                if (estados[i].equalsIgnoreCase(estado)) {
                    binding.spEstado.setSelection(i);
                    break;
                }
            }
        }
    }

    private void guardarTorre() {
        String nombre = binding.etNombre.getText().toString().trim();
        String ubicacion = binding.etUbicacion.getText().toString().trim();
        String plantasStr = binding.etPlantas.getText().toString().trim();

        // Validaciones
        if (nombre.isEmpty()) {
            binding.tilNombre.setError("Ingresa el nombre de la torre");
            return;
        }
        binding.tilNombre.setError(null);

        if (ubicacion.isEmpty()) {
            binding.tilUbicacion.setError("Ingresa la ubicación");
            return;
        }
        binding.tilUbicacion.setError(null);

        if (plantasStr.isEmpty()) {
            binding.tilPlantas.setError("Ingresa la cantidad de plantas");
            return;
        }
        binding.tilPlantas.setError(null);

        int plantas = Integer.parseInt(plantasStr);
        String cultivoKey = cultivoKeys[binding.spCultivo.getSelectedItemPosition()];
        String[] estadosKeys = {"activa", "mantenimiento", "inactiva"};
        String estado = estadosKeys[binding.spEstado.getSelectedItemPosition()];

        Torre torre = new Torre(nombre, cultivoKey, ubicacion, plantas);
        torre.setEstado(estado);

        binding.btnGuardar.setEnabled(false);
        binding.btnCancelar.setEnabled(false);
        binding.btnGuardar.setText("Guardando...");

        if (modoEdicion) {
            torre.setId(torreId);
            repository.actualizarTorre(torreId, torre)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Torre actualizada", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        resetBotones();
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        } else {
            repository.crearTorre(torre)
                    .addOnSuccessListener(ref -> {
                        Toast.makeText(this, "Torre creada", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        resetBotones();
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }
    }

    private void resetBotones() {
        binding.btnGuardar.setEnabled(true);
        binding.btnCancelar.setEnabled(true);
        binding.btnGuardar.setText(modoEdicion ? "Guardar Cambios" : "Guardar Torre");
    }
}
