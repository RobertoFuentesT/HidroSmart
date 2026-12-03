package cl.ist.huertomvvm.data;

import android.app.Activity;
import android.content.Intent;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Maneja la sesión del usuario con Firebase Auth.
 * Los métodos son static, se usan sin crear un objeto:
 *     SessionManager.haySesionActiva()
 */
public class SessionManager {

    // ¿Hay alguien con la sesión iniciada?
    public static boolean haySesionActiva() {
        return FirebaseAuth.getInstance().getCurrentUser() != null;
    }

    // UID del usuario conectado (o null si no hay sesión)
    public static String obtenerUid() {
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        return usuario == null ? null : usuario.getUid();
    }

    // Correo del usuario conectado (o null si no hay sesión)
    public static String obtenerCorreo() {
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        return usuario == null ? null : usuario.getEmail();
    }

    /**
     * Protege una pantalla: si no hay sesión, manda al login y cierra la pantalla actual.
     * Se usa al inicio de onCreate:
     *     if (!SessionManager.protegerPantalla(this)) return;
     */
    public static boolean protegerPantalla(Activity pantalla) {
        if (haySesionActiva()) {
            return true;
        }
        irAlLogin(pantalla);
        return false;
    }

    // Cierra la sesión en Firebase y vuelve al login
    public static void cerrarSesion(Activity pantalla) {
        FirebaseAuth.getInstance().signOut();
        irAlLogin(pantalla);
    }

    // Abre el login y borra las pantallas anteriores
    private static void irAlLogin(Activity pantalla) {
        try {
            Class<?> loginClass = Class.forName("cl.ist.huertomvvm.ui.AuthLoginActivity");
            Intent intent = new Intent(pantalla, loginClass);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            pantalla.startActivity(intent);
            pantalla.finish();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
