package cl.ist.huertomvvm.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import cl.ist.huertomvvm.data.SessionManager;
import cl.ist.huertomvvm.databinding.ActivityAuthLoginBinding;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class AuthLoginActivity extends AppCompatActivity {

    private ActivityAuthLoginBinding binding;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Si ya hay sesión activa, ir directo al login MQTT
        if (SessionManager.haySesionActiva()) {
            irALoginMqtt();
            return;
        }

        binding = ActivityAuthLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        auth = FirebaseAuth.getInstance();

        binding.btnLogin.setOnClickListener(v -> iniciarSesion());
        binding.tvIrRegistro.setOnClickListener(v ->
                startActivity(new Intent(this, AuthRegistroActivity.class)));
    }

    private void iniciarSesion() {
        String correo = textoDe(binding.etCorreo).trim();
        String contrasena = textoDe(binding.etContrasena);

        if (!validarCampos(correo, contrasena)) {
            return;
        }

        mostrarCarga(true);

        auth.signInWithEmailAndPassword(correo, contrasena)
                .addOnCompleteListener(this, tarea -> {
                    mostrarCarga(false);
                    if (tarea.isSuccessful()) {
                        Toast.makeText(this, "¡Sesión iniciada!", Toast.LENGTH_SHORT).show();
                        irALoginMqtt();
                    } else {
                        mostrarErrorLogin(tarea.getException());
                    }
                });
    }

    private boolean validarCampos(String correo, String contrasena) {
        boolean esValido = true;

        if (correo.isEmpty()) {
            binding.tilCorreo.setError("Ingresa tu correo");
            esValido = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            binding.tilCorreo.setError("Correo no válido");
            esValido = false;
        } else {
            binding.tilCorreo.setError(null);
        }

        if (contrasena.isEmpty()) {
            binding.tilContrasena.setError("Ingresa tu contraseña");
            esValido = false;
        } else {
            binding.tilContrasena.setError(null);
        }

        return esValido;
    }

    private void mostrarErrorLogin(Exception error) {
        String mensaje;

        if (error instanceof FirebaseAuthInvalidUserException) {
            String codigo = ((FirebaseAuthInvalidUserException) error).getErrorCode();
            mensaje = "ERROR_USER_DISABLED".equals(codigo)
                    ? "Cuenta deshabilitada"
                    : "Correo o contraseña incorrectos";
        } else if (error instanceof FirebaseAuthInvalidCredentialsException) {
            mensaje = "Correo o contraseña incorrectos";
        } else if (error instanceof FirebaseTooManyRequestsException) {
            mensaje = "Demasiados intentos. Espera un momento.";
        } else if (error instanceof FirebaseNetworkException) {
            mensaje = "Sin conexión a internet";
        } else {
            mensaje = "Error al iniciar sesión";
        }

        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    private void mostrarCarga(boolean cargando) {
        binding.progressLogin.setVisibility(cargando ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!cargando);
    }

    private void irALoginMqtt() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String textoDe(com.google.android.material.textfield.TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString();
    }
}
