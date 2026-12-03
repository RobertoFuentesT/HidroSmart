package cl.ist.huertomvvm.ui;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import cl.ist.huertomvvm.R;
import cl.ist.huertomvvm.databinding.ActivityIaBinding;
import cl.ist.huertomvvm.ia.Recomendacion;
import cl.ist.huertomvvm.viewmodel.IAViewModel;
import java.util.List;

public class IAActivity extends AppCompatActivity {
    private ActivityIaBinding binding;
    private IAViewModel viewModel;

    private int dp(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(IAViewModel.class);

        // Back button
        binding.btnBack.setOnClickListener(v -> finish());

        // Tabs
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Recomendaciones"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Chat"));

        binding.tabLayout.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    binding.layoutRecomendaciones.setVisibility(View.VISIBLE);
                    binding.layoutChat.setVisibility(View.GONE);
                } else {
                    binding.layoutRecomendaciones.setVisibility(View.GONE);
                    binding.layoutChat.setVisibility(View.VISIBLE);
                }
            }
            @Override public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
            @Override public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
        });

        // Enviar mensaje
        binding.btnEnviar.setOnClickListener(v -> {
            String msg = binding.etMensaje.getText().toString().trim();
            if (!msg.isEmpty()) {
                viewModel.enviarMensaje(msg);
                binding.etMensaje.setText("");
            }
        });

        // Observar mensajes del chat
        viewModel.getMensajes().observe(this, mensajes -> {
            binding.layoutMensajes.removeAllViews();
            if (mensajes != null) {
                for (IAViewModel.MensajeChat msg : mensajes) {
                    addChatBubble(msg.getTexto(), msg.isEsUsuario());
                }
            }
            binding.scrollChat.post(() ->
                    binding.scrollChat.fullScroll(View.FOCUS_DOWN));
        });

        // Observar recomendaciones
        viewModel.getRecomendaciones().observe(this, recs -> {
            binding.layoutCards.removeAllViews();
            if (recs != null) {
                for (Recomendacion rec : recs) {
                    addRecomendacionCard(rec);
                }
            }
        });

        // Observar acciones automáticas
        viewModel.getAccionesAuto().observe(this, acciones -> {
            if (acciones != null && !acciones.isEmpty()) {
                StringBuilder sb = new StringBuilder("🤖 Acciones automáticas:\n");
                for (String a : acciones) sb.append("• ").append(a).append("\n");
                Toast.makeText(this, sb.toString(), Toast.LENGTH_LONG).show();
            }
        });

        // Mensaje de bienvenida
        if (viewModel.getMensajes().getValue() == null || viewModel.getMensajes().getValue().isEmpty()) {
            viewModel.enviarMensaje("ayuda");
        }
    }

    private void addChatBubble(String text, boolean isUser) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(isUser ? dp(60) : dp(8), dp(6), isUser ? dp(8) : dp(60), dp(6));
        card.setLayoutParams(params);
        card.setRadius(dp(20));
        card.setCardElevation(dp(2));
        card.setContentPadding(dp(16), dp(12), dp(16), dp(12));

        if (isUser) {
            card.setCardBackgroundColor(getResources().getColor(R.color.primary, null));
        } else {
            card.setCardBackgroundColor(Color.WHITE);
        }

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(14);
        tv.setTextColor(isUser ? Color.WHITE : getResources().getColor(R.color.text_primary, null));

        card.addView(tv);

        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        wrapper.setGravity(isUser ? Gravity.END : Gravity.START);
        wrapper.addView(card);

        binding.layoutMensajes.addView(wrapper);
    }

    private void addRecomendacionCard(Recomendacion rec) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(12));
        card.setLayoutParams(params);
        card.setRadius(dp(20));
        card.setCardElevation(dp(3));
        card.setContentPadding(dp(20), dp(18), dp(20), dp(18));
        card.setCardBackgroundColor(Color.WHITE);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setGravity(Gravity.CENTER_VERTICAL);

        // Icon circle by level
        int iconColor;
        String emoji;
        switch (rec.getNivel()) {
            case CRITICO:
                iconColor = 0xFFEF4444;
                emoji = "🔴";
                break;
            case ADVERTENCIA:
                iconColor = 0xFFF59E0B;
                emoji = "🟡";
                break;
            case OK:
                iconColor = 0xFF22C55E;
                emoji = "🟢";
                break;
            default:
                iconColor = 0xFF3B82F6;
                emoji = "🔵";
        }

        FrameLayout iconFrame = new FrameLayout(this);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(44), dp(44));
        iconParams.setMarginEnd(dp(14));
        iconFrame.setLayoutParams(iconParams);

        GradientDrawable circleBg = new GradientDrawable();
        circleBg.setShape(GradientDrawable.OVAL);
        circleBg.setColor((iconColor & 0x00FFFFFF) | 0x20000000);
        iconFrame.setBackground(circleBg);

        TextView tvEmoji = new TextView(this);
        tvEmoji.setText(emoji);
        tvEmoji.setTextSize(20);
        tvEmoji.setGravity(Gravity.CENTER);
        tvEmoji.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        iconFrame.addView(tvEmoji);
        content.addView(iconFrame);

        // Text content
        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView tvTitulo = new TextView(this);
        tvTitulo.setText(rec.getTitulo());
        tvTitulo.setTextSize(15);
        tvTitulo.setTypeface(null, Typeface.BOLD);
        tvTitulo.setTextColor(getResources().getColor(R.color.text_primary, null));
        textCol.addView(tvTitulo);

        TextView tvDesc = new TextView(this);
        tvDesc.setText(rec.getDescripcion());
        tvDesc.setTextSize(13);
        tvDesc.setTextColor(getResources().getColor(R.color.text_secondary, null));
        tvDesc.setPadding(0, dp(4), 0, 0);
        textCol.addView(tvDesc);

        if (rec.tieneAccion()) {
            MaterialButton btnAccion = new MaterialButton(this, null,
                    com.google.android.material.R.attr.materialButtonOutlinedStyle);
            btnAccion.setText("Ejecutar");
            btnAccion.setTextSize(12);
            btnAccion.setCornerRadius(dp(12));
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            btnParams.topMargin = dp(8);
            btnAccion.setLayoutParams(btnParams);
            btnAccion.setOnClickListener(v -> {
                viewModel.ejecutarAccion(rec.getTopicAccion());
                Toast.makeText(this, "Comando enviado", Toast.LENGTH_SHORT).show();
            });
            textCol.addView(btnAccion);
        }

        content.addView(textCol);
        card.addView(content);
        binding.layoutCards.addView(card);
    }
}
