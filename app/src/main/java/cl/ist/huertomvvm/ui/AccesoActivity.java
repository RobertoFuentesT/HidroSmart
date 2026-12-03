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
import cl.ist.huertomvvm.R;
import cl.ist.huertomvvm.databinding.ActivityAccesoBinding;
import cl.ist.huertomvvm.model.AccesoLog;
import cl.ist.huertomvvm.viewmodel.AccesoViewModel;

public class AccesoActivity extends AppCompatActivity {
    private ActivityAccesoBinding binding;
    private AccesoViewModel viewModel;

    private int dp(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAccesoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(AccesoViewModel.class);

        viewModel.getAccesos().observe(this, accesos -> {
            binding.layoutAccesos.removeAllViews();

            if (accesos != null && !accesos.isEmpty()) {
                for (AccesoLog log : accesos) {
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

                    boolean autorizado = log.isAutorizado();
                    int iconColor = autorizado ? 0xFF22C55E : 0xFFEF4444;

                    GradientDrawable circleBg = new GradientDrawable();
                    circleBg.setShape(GradientDrawable.OVAL);
                    circleBg.setColor((iconColor & 0x00FFFFFF) | 0x20000000);
                    iconFrame.setBackground(circleBg);

                    TextView tvEmoji = new TextView(this);
                    tvEmoji.setText(autorizado ? "✅" : "🚫");
                    tvEmoji.setTextSize(22);
                    tvEmoji.setGravity(Gravity.CENTER);
                    tvEmoji.setLayoutParams(new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
                    iconFrame.addView(tvEmoji);
                    fila.addView(iconFrame);

                    // Info
                    LinearLayout infoLayout = new LinearLayout(this);
                    infoLayout.setOrientation(LinearLayout.VERTICAL);
                    infoLayout.setLayoutParams(new LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

                    TextView uid = new TextView(this);
                    uid.setText("UID: " + log.getUid());
                    uid.setTextSize(15);
                    uid.setTypeface(null, Typeface.BOLD);
                    uid.setTextColor(getResources().getColor(R.color.text_primary, null));
                    infoLayout.addView(uid);

                    TextView estado = new TextView(this);
                    estado.setTextSize(13);
                    if (autorizado) {
                        estado.setText("● Autorizado");
                        estado.setTextColor(getResources().getColor(R.color.status_ok, null));
                    } else {
                        estado.setText("● No autorizado");
                        estado.setTextColor(getResources().getColor(R.color.status_error, null));
                    }
                    infoLayout.addView(estado);

                    TextView fecha = new TextView(this);
                    fecha.setText(log.getTimestamp());
                    fecha.setTextSize(12);
                    fecha.setTextColor(getResources().getColor(R.color.text_hint, null));
                    infoLayout.addView(fecha);

                    fila.addView(infoLayout);

                    card.addView(fila);
                    binding.layoutAccesos.addView(card);
                }
            } else {
                TextView empty = new TextView(this);
                empty.setText("Sin registros de acceso");
                empty.setTextSize(15);
                empty.setTextColor(getResources().getColor(R.color.text_hint, null));
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(0, dp(40), 0, dp(40));
                binding.layoutAccesos.addView(empty);
            }
        });
    }
}
