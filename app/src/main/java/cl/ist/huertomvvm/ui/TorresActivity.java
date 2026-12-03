package cl.ist.huertomvvm.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import cl.ist.huertomvvm.data.SessionManager;
import cl.ist.huertomvvm.data.TorreRepository;
import cl.ist.huertomvvm.databinding.ActivityTorresBinding;
import cl.ist.huertomvvm.model.Torre;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class TorresActivity extends AppCompatActivity {

    private ActivityTorresBinding binding;
    private TorreRepository repository;
    private TorreAdapter adapter;
    private boolean esAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTorresBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new TorreRepository();

        binding.btnBack.setOnClickListener(v -> finish());

        configurarRecyclerView();
        verificarRolUsuario();
    }

    private void configurarRecyclerView() {
        adapter = new TorreAdapter();
        binding.rvTorres.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTorres.setAdapter(adapter);

        adapter.setOnTorreListener(new TorreAdapter.OnTorreListener() {
            @Override
            public void onEditar(Torre torre) {
                Intent intent = new Intent(TorresActivity.this, TorreFormActivity.class);
                intent.putExtra("torreId", torre.getId());
                intent.putExtra("nombre", torre.getNombre());
                intent.putExtra("cultivo", torre.getCultivo());
                intent.putExtra("ubicacion", torre.getUbicacion());
                intent.putExtra("cantidadPlantas", torre.getCantidadPlantas());
                intent.putExtra("estado", torre.getEstado());
                startActivity(intent);
            }

            @Override
            public void onEliminar(Torre torre) {
                new AlertDialog.Builder(TorresActivity.this)
                        .setTitle("Eliminar torre")
                        .setMessage("¿Estás seguro de eliminar \"" + torre.getNombre() + "\"?\n\nEsta acción no se puede deshacer.")
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Eliminar", (d, w) -> eliminarTorre(torre))
                        .show();
            }
        });
    }

    private void verificarRolUsuario() {
        String uid = SessionManager.obtenerUid();
        if (uid == null) {
            cargarTorres();
            return;
        }

        FirebaseFirestore.getInstance().collection("usuarios").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String rol = doc.getString("rol");
                        esAdmin = "admin".equals(rol);
                    }
                    adapter.setEsAdmin(esAdmin);
                    binding.fabAgregar.setVisibility(esAdmin ? View.VISIBLE : View.GONE);
                    
                    if (esAdmin) {
                        binding.fabAgregar.setOnClickListener(v -> {
                            startActivity(new Intent(this, TorreFormActivity.class));
                        });
                    }
                    
                    cargarTorres();
                })
                .addOnFailureListener(e -> cargarTorres());
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarTorres();
    }

    private void cargarTorres() {
        binding.progressTorres.setVisibility(View.VISIBLE);
        binding.tvVacio.setVisibility(View.GONE);

        repository.obtenerTorres()
                .addOnSuccessListener(resultado -> {
                    List<Torre> torres = new ArrayList<>();
                    resultado.forEach(doc -> {
                        Torre torre = doc.toObject(Torre.class);
                        torre.setId(doc.getId());
                        torres.add(torre);
                    });

                    adapter.actualizarTorres(torres);
                    int cantidad = torres.size();
                    binding.tvContador.setText(cantidad + (cantidad == 1 ? " torre" : " torres"));
                    binding.progressTorres.setVisibility(View.GONE);

                    if (torres.isEmpty()) {
                        binding.tvVacio.setText("No hay torres registradas.\n" +
                                (esAdmin ? "¡Agrega tu primera torre!" : "El administrador debe agregar torres."));
                        binding.tvVacio.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    binding.progressTorres.setVisibility(View.GONE);
                    adapter.actualizarTorres(new ArrayList<>());
                    binding.tvContador.setText("0 torres");
                    binding.tvVacio.setText("Error al cargar las torres");
                    binding.tvVacio.setVisibility(View.VISIBLE);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void eliminarTorre(Torre torre) {
        binding.progressTorres.setVisibility(View.VISIBLE);
        repository.eliminarTorre(torre.getId())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Torre eliminada", Toast.LENGTH_SHORT).show();
                    cargarTorres();
                })
                .addOnFailureListener(e -> {
                    binding.progressTorres.setVisibility(View.GONE);
                    Toast.makeText(this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
