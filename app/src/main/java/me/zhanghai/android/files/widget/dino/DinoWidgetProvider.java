package me.zhanghai.android.files.widget.dino;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import me.zhanghai.android.files.R;

/** A static, independently configurable shortcut to Vanadium's Dino game. */
public final class DinoWidgetProvider extends AppWidgetProvider {
    private static final String PREFS = "dino_widgets";
    private static final int REFERENCE_SIZE = 136;

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static int opacity(Context context, int id) {
        return Math.max(0, Math.min(100, prefs(context).getInt(Integer.toString(id), 100)));
    }

    static void saveOpacity(Context context, int id, int value) {
        prefs(context).edit().putInt(Integer.toString(id), value).apply();
    }

    static boolean ownsWidget(Context context, AppWidgetManager manager, int id) {
        android.appwidget.AppWidgetProviderInfo info = manager.getAppWidgetInfo(id);
        return info != null && new ComponentName(context, DinoWidgetProvider.class)
                .equals(info.provider);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) update(context, manager, id, manager.getAppWidgetOptions(id));
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id,
            Bundle options) {
        update(context, manager, id, options);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (Intent.ACTION_LOCALE_CHANGED.equals(intent.getAction())) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            onUpdate(context, manager, manager.getAppWidgetIds(
                    new ComponentName(context, DinoWidgetProvider.class)));
        }
    }

    @Override
    public void onDeleted(Context context, int[] ids) {
        SharedPreferences.Editor editor = prefs(context).edit();
        for (int id : ids) editor.remove(Integer.toString(id));
        editor.apply();
    }

    @Override
    public void onRestored(Context context, int[] oldIds, int[] newIds) {
        SharedPreferences.Editor editor = prefs(context).edit();
        for (int i = 0; i < oldIds.length && i < newIds.length; i++) {
            editor.remove(Integer.toString(oldIds[i]));
            editor.putInt(Integer.toString(newIds[i]), opacity(context, oldIds[i]));
        }
        editor.apply();
    }

    static void update(Context context, AppWidgetManager manager, int id, Bundle options) {
        int minWidth = positive(options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH));
        int maxWidth = positive(options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH));
        int minHeight = positive(options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT));
        int maxHeight = positive(options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT));
        int alpha = Math.round(opacity(context, id) * 255f / 100);
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("chrome://dino/"))
                .setClassName("app.vanadium.browser",
                        "com.google.android.apps.chrome.IntentDispatcher")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent launch = PendingIntent.getActivity(context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        RemoteViews landscape = views(context, maxWidth, minHeight, alpha, launch);
        RemoteViews portrait = views(context, minWidth, maxHeight, alpha, launch);
        manager.updateAppWidget(id, new RemoteViews(landscape, portrait));
    }

    private static int positive(int value) {
        return value > 0 ? value : REFERENCE_SIZE;
    }

    private static RemoteViews views(Context context, int width, int height, int alpha,
            PendingIntent launch) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.dino_widget);
        int edge = Math.min(width, height);
        float scale = edge / (float) REFERENCE_SIZE;
        float density = context.getResources().getDisplayMetrics().density;
        int x = Math.round((width - edge) * density / 2);
        int y = Math.round((height - edge) * density / 2);
        views.setViewPadding(R.id.dino_widget_area, x, y, x, y);
        int start = Math.round(12 * scale * density);
        int vertical = Math.round(18 * scale * density);
        boolean rtl = context.getResources().getConfiguration().getLayoutDirection()
                == View.LAYOUT_DIRECTION_RTL;
        views.setViewPadding(R.id.dino_widget_content, rtl ? 0 : start, vertical,
                rtl ? start : 0, vertical);
        views.setTextViewTextSize(R.id.dino_widget_text, TypedValue.COMPLEX_UNIT_DIP,
                13.5f * scale);
        views.setInt(R.id.dino_widget_background, "setImageAlpha", alpha);
        views.setOnClickPendingIntent(R.id.dino_widget_button, launch);
        return views;
    }
}
