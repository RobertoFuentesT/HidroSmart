package cl.ist.huertomvvm.ui;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import cl.ist.huertomvvm.R;
import cl.ist.huertomvvm.databinding.ItemTorreBinding;
import cl.ist.huertomvvm.model.CultivoConfig;
import cl.ist.huertomvvm.model.Torre;

import java.util.ArrayList;
import java.util.List;

public class TorreAdapter extends RecyclerView.Adapter<TorreAdapter.TorreViewHolder> {

    private final List<Torre> torres = new ArrayList<>();
    private OnTorreListener listener;
    private boolean esAdmin = false;

    public interface OnTorreListener {
        void onEditar(Torre torre);
        void onEliminar(Torre torre);
    }

    public void setOnTorreListener(OnTorreListener listener) {
        this.listener = listener;
    }

    public void setEsAdmin(boolean esAdmin) {
        this.esAdmin = esAdmin;
        notifyDataSetChanged();
    }

    public void actualizarTorres(List<Torre> nuevasTorres) {
        torres.clear();
        torres.addAll(nuevasTorres);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TorreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTorreBinding binding = ItemTorreBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TorreViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TorreViewHolder holder, int position) {
        Torre torre = torres.get(position);
        ItemTorreBinding b = holder.binding;

        // Emoji del cultivo
        CultivoConfig config = CultivoConfig.obtenerConfig(torre.getCultivo());
        b.tvEmoji.setText(config.getEmoji());

        // Color del icono según cultivo
        int color;
        switch (torre.getCultivo().toLowerCase()) {
            case "tomate": color = 0xFFFF6B6B; break;
            case "albahaca": color = 0xFF06D6A0; break;
            case "frutilla": color = 0xFFFF69B4; break;
            case "espinaca": color = 0xFF4ECDC4; break;
            case "pepino": color = 0xFF45B7D1; break;
            default: color = 0xFF7BC950; break; // lechuga y otros
        }
        GradientDrawable iconBg = new GradientDrawable();
        iconBg.setShape(GradientDrawable.OVAL);
        iconBg.setColor((color & 0x00FFFFFF) | 0x20000000); // 12% opacity
        b.iconBg.setBackground(iconBg);

        // Nombre y cultivo
        b.tvNombreTorre.setText(torre.getNombre());
        b.tvCultivo.setText(config.getEmoji() + " " + config.getNombre());

        // Estado con badge de color
        b.tvEstado.setText(torre.getEstado() != null ? torre.getEstado() : "activa");
        GradientDrawable estadoBg = new GradientDrawable();
        estadoBg.setCornerRadius(20f);
        int estadoColor;
        switch (torre.getEstado() != null ? torre.getEstado() : "activa") {
            case "mantenimiento": estadoColor = 0xFFFFA000; break;
            case "inactiva": estadoColor = 0xFFEF4444; break;
            default: estadoColor = 0xFF06D6A0; break; // activa
        }
        estadoBg.setColor(estadoColor);
        b.tvEstado.setBackground(estadoBg);

        // Rangos de parámetros
        b.tvRangoTemp.setText(String.format("%.0f-%.0f°C", torre.getTempMinima(), torre.getTempMaxima()));
        b.tvRangoPh.setText(String.format("%.1f-%.1f", torre.getPhMinimo(), torre.getPhMaximo()));
        b.tvRangoTds.setText(String.format("%.0f-%.0f", torre.getTdsMinimo(), torre.getTdsMaximo()));

        // Ubicación y plantas
        b.tvUbicacion.setText("📍 " + (torre.getUbicacion() != null ? torre.getUbicacion() : "Sin ubicación"));
        b.tvPlantas.setText("🌱 " + torre.getCantidadPlantas() + " plantas");

        // Botones solo para admin
        b.layoutBotones.setVisibility(esAdmin ? View.VISIBLE : View.GONE);

        b.btnEditar.setOnClickListener(v -> {
            if (listener != null) listener.onEditar(torre);
        });

        b.btnEliminar.setOnClickListener(v -> {
            if (listener != null) listener.onEliminar(torre);
        });
    }

    @Override
    public int getItemCount() {
        return torres.size();
    }

    static class TorreViewHolder extends RecyclerView.ViewHolder {
        final ItemTorreBinding binding;

        TorreViewHolder(ItemTorreBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
