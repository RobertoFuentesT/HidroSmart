package cl.ist.huertomvvm.ui;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import cl.ist.huertomvvm.R;
import cl.ist.huertomvvm.databinding.ActivityControlBinding;
import cl.ist.huertomvvm.model.ActuadorState;
import cl.ist.huertomvvm.viewmodel.ControlViewModel;

public class ControlActivity extends AppCompatActivity {
    private ActivityControlBinding binding;
    private ControlViewModel viewModel;

    private static final String[] EMOJIS = {"💧", "⬆️", "⬇️", "🧪", "🌀", "💡", "📦"};
    private static final int[] ICON_COLORS = {
        0xFF0EA5E9, 0xFF22C55E, 0xFFEF4444, 0xFF8B5CF6, 0xFF06B6D4, 0xFFEAB308, 0xFFF97316
    };

    private int dp(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityControlBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(ControlViewModel.class);

        viewModel.getActuadores().observe(this, actuadores -> {
            binding.layoutActuadores.removeAllViews();

            if (actuadores != null) {
                for (int i = 0; i < actuadores.size(); i++) {
                    ActuadorState act = actuadores.get(i);
                    final int index = i;
                    String emoji = i < EMOJIS.length ? EMOJIS[i] : "⚙️";
                    int iconColor = i < ICON_COLORS.length ? ICON_COLORS[i] : 0xFF94A3B8;

                    MaterialCardView card = new MaterialCardView(this);
                    LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);
                    cardParams.setMargins(0, 0, 0, dp(12));
                    card.setLayoutParams(cardParams);
                    card.setRadius(dp(20));
                    card.setCardElevation(dp(3));
                    card.setContentPadding(dp(20), dp(18), dp(20), dp(18));
                    card.setCardBackgroundColor(Color.WHITE);

                    LinearLayout fila = new LinearLayout(this);
                    fila.setOrientation(LinearLayout.HORIZONTAL);
                    fila.setGravity(Gravity.CENTER_VERTICAL);

                    // Icon circle
                    FrameLayout iconFrame = new FrameLayout(this);
                    LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(48), dp(48));
                    iconParams.setMarginEnd(dp(16));
                    iconFrame.setLayoutParams(iconParams);

                    GradientDrawable circleBg = new GradientDrawable();
                    circleBg.setShape(GradientDrawable.OVAL);
                    circleBg.setColor((iconColor & 0x00FFFFFF) | 0x20000000);
                    iconFrame.setBackground(circleBg);

                    TextView tvEmoji = new TextView(this);
                    tvEmoji.setText(emoji);
                    tvEmoji.setTextSize(22);
                    tvEmoji.setGravity(Gravity.CENTER);
                    tvEmoji.setLayoutParams(new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
                    iconFrame.addView(tvEmoji);
                    fila.addView(iconFrame);

                    // Name + status
                    LinearLayout infoLayout = new LinearLayout(this);
                    infoLayout.setOrientation(LinearLayout.VERTICAL);
                    infoLayout.setLayoutParams(new LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

                    TextView nombre = new TextView(this);
                    nombre.setText(act.getNombre());
                    nombre.setTextSize(15);
                    nombre.setTypeface(null, Typeface.BOLD);
                    nombre.setTextColor(getResources().getColor(R.color.text_primary, null));
                    infoLayout.addView(nombre);

                    TextView estado = new TextView(this);
                    estado.setTextSize(12);
                    if (act.isEncendido()) {
                        estado.setText("● Encendido");
                        estado.setTextColor(getResources().getColor(R.color.status_ok, null));
                    } else {
                        estado.setText("○ Apagado");
                        estado.setTextColor(getResources().getColor(R.color.text_hint, null));
                    }
                    infoLayout.addView(estado);

                    fila.addView(infoLayout);

                    // Switch
                    SwitchMaterial toggle = new SwitchMaterial(this);
                    toggle.setChecked(act.isEncendido());
                    toggle.setOnCheckedChangeListener((btn, checked) -> {
                        viewModel.toggleActuador(index);
                    });
                    fila.addView(toggle);

                    card.addView(fila);
                    binding.layoutActuadores.addView(card);
                }
            }
        });
    }
}
