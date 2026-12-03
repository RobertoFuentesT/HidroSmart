package cl.ist.huertomvvm.data;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import cl.ist.huertomvvm.model.Torre;

/**
 * Repositorio para operaciones CRUD de torres en Firestore.
 * Colección: torres
 */
public class TorreRepository {

    private final FirebaseFirestore db;
    private static final String COLECCION = "torres";

    public TorreRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // CREATE: Agregar nueva torre
    public Task<DocumentReference> crearTorre(Torre torre) {
        return db.collection(COLECCION).add(torre);
    }

    // READ: Obtener todas las torres
    public Task<QuerySnapshot> obtenerTorres() {
        return db.collection(COLECCION)
                .orderBy("fechaCreacion")
                .get();
    }

    // UPDATE: Actualizar una torre existente
    public Task<Void> actualizarTorre(String id, Torre torre) {
        return db.collection(COLECCION).document(id).set(torre);
    }

    // DELETE: Eliminar una torre
    public Task<Void> eliminarTorre(String id) {
        return db.collection(COLECCION).document(id).delete();
    }

    // READ: Obtener una torre por ID
    public Task<com.google.firebase.firestore.DocumentSnapshot> obtenerTorre(String id) {
        return db.collection(COLECCION).document(id).get();
    }
}
