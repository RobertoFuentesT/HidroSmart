package cl.ist.huertomvvm.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import cl.ist.huertomvvm.R;
import cl.ist.huertomvvm.data.HuertoRepository;
import cl.ist.huertomvvm.data.SessionManager;
import cl.ist.huertomvvm.databinding.ActivityDashboardBinding;
import cl.ist.huertomvvm.model.CultivoConfig;

public class DashboardActivity extends AppCompatActivity {
    private ActivityDashboardBinding binding;
    private CultivoConfig cultivoActivo = null;
    private static final String TAG = "DashboardActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionManager.haySesionActiva()) {
            SessionManager.protegerPantalla(this);
            return;
        }

        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        cargarDatosUsuario();
        cargarTorreActiva();
        configurarSensores();
        configurarNavegacion();
    }

    private void cargarDatosUsuario() {
        String uid = SessionManager.obtenerUid();
        String correo = SessionManager.obtenerCorreo();

        if (uid == null) return;

        if (correo != null) {
            binding.tvUsuarioNombre.setText(correo);
        }

        FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String nombre = doc.getString("nombre");
                        String rol = doc.getString("rol");

                        if (nombre != null && !nombre.isEmpty()) {
                            binding.tvUsuarioNombre.setText(nombre);
                        }
                        if (rol != null) {
                            binding.tvUsuarioRol.setText(
                                    rol.equals("admin") ? "Administrador" : "Usuario");
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Log.w(TAG, "Error al cargar datos de usuario", e));
    }

    private void cargarTorreActiva() {
        FirebaseFirestore.getInstance()
                .collection("torres")
                .whereEqualTo("estado", "activa")
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        String cultivo = doc.getString("cultivo");
                        String nombre = doc.getString("nombre");

                        if (cultivo != null) {
                            cultivoActivo = CultivoConfig.obtenerConfig(cultivo);
                            // Actualizar el resumen con info de la torre
                            binding.tvResumen.setText(cultivoActivo.getEmoji()
                                    + " " + nombre + " · " + cultivoActivo.getNombre());
                        }
                    }
                    if (querySnapshot.isEmpty()) {
                        binding.tvResumen.setText("Sin torre activa · Configura una torre");
                    }
                })
                .addOnFailureListener(e ->
                        Log.w(TAG, "Error al cargar torre activa", e));
    }

    private void configurarSensores() {
        HuertoRepository repo = HuertoRepository.getInstance();

        repo.getSensorData().observe(this, datos -> {
            if (datos != null) {
                // Temperatura
                String tempText = String.format("%.1f°C", datos.getTemperature());
                binding.tvMiniTemp.setText(tempText);
                colorearValor(binding.tvMiniTemp, datos.getTemperature(),
                        cultivoActivo != null ? cultivoActivo.getTempMin() : -999,
                        cultivoActivo != null ? cultivoActivo.getTempMax() : 999);

                // pH
                String phText = String.format("%.1f", datos.getPh());
                binding.tvMiniPh.setText(phText);
                colorearValor(binding.tvMiniPh, datos.getPh(),
                        cultivoActivo != null ? cultivoActivo.getPhMin() : -999,
                        cultivoActivo != null ? cultivoActivo.getPhMax() : 999);

                // TDS
                String tdsText = String.format("%d", (int) datos.getTds());
                binding.tvMiniTds.setText(tdsText);
                colorearValor(binding.tvMiniTds, datos.getTds(),
                        cultivoActivo != null ? cultivoActivo.getTdsMin() : -999,
                        cultivoActivo != null ? cultivoActivo.getTdsMax() : 999);
            }
        });

        repo.getConnected().observe(this, conectado -> {
            binding.tvEstado.setText(conectado ? "Conectado" : "Desconectado");
            binding.tvEstado.setTextColor(getResources().getColor(
                    conectado ? R.color.white : R.color.status_critical, null));
            binding.indicadorConexion.getBackground().setTint(getResources().getColor(
                    conectado ? R.color.status_ok : R.color.status_critical, null));
        });
    }

    private void colorearValor(TextView tv, double valor, double min, double max) {
        if (cultivoActivo == null) {
            tv.setTextColor(getResources().getColor(R.color.text_primary, null));
            return;
        }
        if (valor >= min && valor <= max) {
            tv.setTextColor(getResources().getColor(R.color.status_ok, null));
        } else {
            tv.setTextColor(getResources().getColor(R.color.status_critical, null));
        }
    }

    private void configurarNavegacion() {
        HuertoRepository repo = HuertoRepository.getInstance();

        binding.btnSensores.setOnClickListener(v ->
                startActivity(new Intent(this, SensoresActivity.class)));
        binding.btnControl.setOnClickListener(v ->
                startActivity(new Intent(this, ControlActivity.class)));
        binding.btnAcceso.setOnClickListener(v ->
                startActivity(new Intent(this, AccesoActivity.class)));
        binding.btnIA.setOnClickListener(v ->
                startActivity(new Intent(this, IAActivity.class)));
        binding.btnTorres.setOnClickListener(v ->
                startActivity(new Intent(this, TorresActivity.class)));

        binding.btnDesconectar.setOnClickListener(v -> {
            repo.desconectar();
            SessionManager.cerrarSesion(this);
        });
    }
}
