package me.zhanghai.android.files.widget.dino;

import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;

import me.zhanghai.android.files.R;

/** Configuration is per widget instance, and is only applied when saved. */
public final class DinoWidgetConfigureActivity extends AppCompatActivity {
    private int widgetId;
    private int value;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setResult(RESULT_CANCELED);
        widgetId = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID);
        AppWidgetManager manager = AppWidgetManager.getInstance(this);
        if (!DinoWidgetProvider.ownsWidget(this, manager, widgetId)) {
            finish();
            return;
        }

        value = state == null ? DinoWidgetProvider.opacity(this, widgetId)
                : state.getInt("opacity", 100);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = Math.round(24 * getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding / 2, padding, 0);
        TextView label = new TextView(this);
        label.setText(getString(R.string.dino_widget_opacity, format(value)));
        content.addView(label);
        SeekBar slider = new SeekBar(this);
        slider.setMax(100);
        slider.setProgress(value);
        slider.setContentDescription(getString(R.string.dino_widget_opacity_label));
        content.addView(slider);
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                value = progress;
                label.setText(getString(R.string.dino_widget_opacity, format(value)));
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.dino_widget_settings)
                .setView(content)
                .setNegativeButton(android.R.string.cancel, (d, which) -> finish())
                .setPositiveButton(R.string.dino_widget_save, (d, which) -> {
                    if (!DinoWidgetProvider.ownsWidget(this, manager, widgetId)) {
                        finish();
                        return;
                    }
                    DinoWidgetProvider.saveOpacity(this, widgetId, value);
                    DinoWidgetProvider.update(this, manager, widgetId,
                            manager.getAppWidgetOptions(widgetId));
                    setResult(RESULT_OK, new Intent().putExtra(
                            AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId));
                    finish();
                })
                .create();
        dialog.setOnCancelListener(d -> finish());
        dialog.show();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putInt("opacity", value);
        super.onSaveInstanceState(state);
    }

    private static String format(int value) {
        return NumberFormat.getPercentInstance().format(value / 100.0);
    }
}
