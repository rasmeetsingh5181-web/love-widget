package com.ichchha.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.RemoteViews;
import java.io.InputStream;
import java.net.URL;

public class PhotoWidgetProvider extends AppWidgetProvider {

    private static final String ACTION_NEXT = "com.ichchha.widget.NEXT_PHOTO";
    private static final String[] PHOTO_URLS = {
        "https://rasmeetsingh5181-web.github.io/love-widget/photos/1.jpg",
        "https://rasmeetsingh5181-web.github.io/love-widget/photos/2.jpg",
        "https://rasmeetsingh5181-web.github.io/love-widget/photos/3.jpg",
        "https://rasmeetsingh5181-web.github.io/love-widget/photos/4.jpg"
    };

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_NEXT.equals(intent.getAction())) {
            SharedPreferences prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE);
            int idx = (prefs.getInt("idx", 0) + 1) % PHOTO_URLS.length;
            prefs.edit().putInt("idx", idx).apply();

            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, PhotoWidgetProvider.class));
            for (int id : ids) {
                updateWidget(context, manager, id);
            }
        }
    }

    static void updateWidget(Context context, AppWidgetManager manager, int id) {
        SharedPreferences prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE);
        int idx = prefs.getInt("idx", 0) % PHOTO_URLS.length;
        String url = PHOTO_URLS[idx];

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_layout);
        Intent nextIntent = new Intent(context, PhotoWidgetProvider.class);
        nextIntent.setAction(ACTION_NEXT);
        PendingIntent pi = PendingIntent.getBroadcast(
            context, 0, nextIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widgetRoot, pi);
        views.setTextViewText(R.id.widgetSub, "Photo " + (idx + 1) + "/" + PHOTO_URLS.length + " • Tap for next");
        manager.updateAppWidget(id, views);

        new Thread(() -> {
            try (InputStream is = new URL(url).openStream()) {
                Bitmap bmp = BitmapFactory.decodeStream(is);
                if (bmp != null) {
                    views.setImageViewBitmap(R.id.widgetImage, bmp);
                    manager.updateAppWidget(id, views);
                }
            } catch (Exception ignored) {}
        }).start();
    }
}
