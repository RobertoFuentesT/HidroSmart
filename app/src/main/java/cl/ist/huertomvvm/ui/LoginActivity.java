package cl.ist.huertomvvm.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import cl.ist.huertomvvm.data.HuertoRepository;
import cl.ist.huertomvvm.data.SessionManager;
import cl.ist.huertomvvm.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private boolean navigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionManager.haySesionActiva()) {
            startActivity(new Intent(this, AuthLoginActivity.class));
            finish();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SharedPreferences prefs = getSharedPreferences("huerto_prefs", MODE_PRIVATE);
        String lastIp = prefs.getString("last_broker_ip", "broker.hivemq.com");
        binding.etBrokerIp.setText(lastIp);

        String correo = SessionManager.obtenerCorreo();
        if (correo != null) {
            binding.tvEstadoConexion.setText("Sesión: " + correo);
            binding.tvEstadoConexion.setVisibility(View.VISIBLE);
        }

        binding.btnConectar.setOnClickListener(v -> conectar());
    }

    private void conectar() {
        String ip = binding.etBrokerIp.getText().toString().trim();
        if (ip.isEmpty()) {
            Toast.makeText(this, "Ingresa la dirección del broker", Toast.LENGTH_SHORT).show();
            return;
        }

        getSharedPreferences("huerto_prefs", MODE_PRIVATE)
                .edit().putString("last_broker_ip", ip).apply();

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnConectar.setEnabled(false);
        binding.tvEstadoConexion.setText("Conectando a " + ip + "...");
        binding.tvEstadoConexion.setVisibility(View.VISIBLE);
        navigated = false;

        HuertoRepository repo = HuertoRepository.getInstance();
        repo.conectar(ip, 1883);

        // Observar estado de conexión
        repo.getConnected().observe(this, conectado -> {
            if (conectado && !navigated) {
                navigated = true;
                Toast.makeText(this, "¡Conectado al huerto!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, DashboardActivity.class));
                finish();
            }
        });

        // Observar errores
        repo.getConnectionError().observe(this, error -> {
            if (error != null && !error.isEmpty() && !navigated) {
                binding.tvEstadoConexion.setText("Error: " + error);
            }
        });

        // Timeout: entrar en modo demo después de 10 segundos
        new Handler().postDelayed(() -> {
            if (!isFinishing() && !navigated) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnConectar.setEnabled(true);
                String err = repo.getConnectionError().getValue();
                if (err != null && !err.isEmpty()) {
                    binding.tvEstadoConexion.setText("Error: " + err + "\nEntrando en modo demo...");
                } else {
                    binding.tvEstadoConexion.setText("Timeout · Entrando en modo demo");
                }
                Toast.makeText(this, "Modo demo (sin MQTT)", Toast.LENGTH_LONG).show();
                navigated = true;
                startActivity(new Intent(this, DashboardActivity.class));
                finish();
            }
        }, 10000);
    }
}
