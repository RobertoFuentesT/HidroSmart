package cl.ist.huertomvvm.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import cl.ist.huertomvvm.databinding.ActivityAuthRegistroBinding;
import cl.ist.huertomvvm.model.Usuario;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.firestore.FirebaseFirestore;

public class AuthRegistroActivity extends AppCompatActivity {

    private ActivityAuthRegistroBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAuthRegistroBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        binding.btnRegistrar.setOnClickListener(v -> registrarUsuario());
        binding.tvIrLogin.setOnClickListener(v -> finish());
    }

    private void registrarUsuario() {
        String nombre = textoDe(binding.etNombre).trim();
        String correo = textoDe(binding.etCorreo).trim();
        String contrasena = textoDe(binding.etContrasena);
        String confirmar = textoDe(binding.etConfirmar);

        if (!validarCampos(nombre, correo, contrasena, confirmar)) {
            return;
        }

        mostrarCarga(true);

        auth.createUserWithEmailAndPassword(correo, contrasena)
                .addOnCompleteListener(this, tarea -> {
                    if (tarea.isSuccessful()) {
                        String uid = auth.getCurrentUser().getUid();
                        // El primer usuario registrado será admin, los demás serán usuario
                        verificarPrimerUsuarioYGuardar(uid, nombre, correo);
                    } else {
                        mostrarCarga(false);
                        mostrarErrorRegistro(tarea.getException());
                    }
                });
    }

    private void verificarPrimerUsuarioYGuardar(String uid, String nombre, String correo) {
        db.collection("usuarios").get()
                .addOnSuccessListener(resultado -> {
                    // Si no hay usuarios en Firestore, el primero es admin
                    String rol = resultado.isEmpty() ? "admin" : "usuario";
                    guardarUsuarioEnFirestore(uid, nombre, correo, rol);
                })
                .addOnFailureListener(e -> {
                    // Si falla la consulta, crear como usuario normal
                    guardarUsuarioEnFirestore(uid, nombre, correo, "usuario");
                });
    }

    private void guardarUsuarioEnFirestore(String uid, String nombre, String correo, String rol) {
        Usuario usuario = new Usuario(uid, correo, nombre, rol);

        db.collection("usuarios").document(uid).set(usuario)
                .addOnSuccessListener(aVoid -> {
                    mostrarCarga(false);
                    String msg = rol.equals("admin")
                            ? "¡Cuenta de administrador creada!"
                            : "¡Cuenta creada exitosamente!";
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                    irALoginMqtt();
                })
                .addOnFailureListener(e -> {
                    mostrarCarga(false);
                    Toast.makeText(this, "Cuenta creada pero error al guardar perfil",
                            Toast.LENGTH_LONG).show();
                    irALoginMqtt();
                });
    }

    private boolean validarCampos(String nombre, String correo, String contrasena, String confirmar) {
        boolean esValido = true;

        if (nombre.isEmpty()) {
            binding.tilNombre.setError("Ingresa tu nombre");
            esValido = false;
        } else {
            binding.tilNombre.setError(null);
        }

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
            binding.tilContrasena.setError("Ingresa una contraseña");
            esValido = false;
        } else if (contrasena.length() < 6) {
            binding.tilContrasena.setError("Mínimo 6 caracteres");
            esValido = false;
        } else {
            binding.tilContrasena.setError(null);
        }

        if (confirmar.isEmpty()) {
            binding.tilConfirmar.setError("Confirma tu contraseña");
            esValido = false;
        } else if (!confirmar.equals(contrasena)) {
            binding.tilConfirmar.setError("Las contraseñas no coinciden");
            esValido = false;
        } else {
            binding.tilConfirmar.setError(null);
        }

        return esValido;
    }

    private void mostrarErrorRegistro(Exception error) {
        if (error instanceof FirebaseAuthUserCollisionException) {
            binding.tilCorreo.setError("Este correo ya está registrado");
        } else if (error instanceof FirebaseAuthWeakPasswordException) {
            binding.tilContrasena.setError("Contraseña muy débil");
        } else if (error instanceof FirebaseAuthInvalidCredentialsException) {
            binding.tilCorreo.setError("Correo no válido");
        } else if (error instanceof FirebaseNetworkException) {
            Toast.makeText(this, "Sin conexión a internet", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Error al registrar", Toast.LENGTH_LONG).show();
        }
    }

    private void mostrarCarga(boolean cargando) {
        binding.progressRegistro.setVisibility(cargando ? View.VISIBLE : View.GONE);
        binding.btnRegistrar.setEnabled(!cargando);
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
