package com.example.aquasafe;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;

public class NotificacionHelper {

    public static final String CHANNEL_ID = "AQUASAFE_ALERTS";

    public static void crearCanalNotificaciones(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence nombre = "Alertas de Calidad del Agua";
            String descripcion = "Notifica cuando el agua no es potable";
            int importancia = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel canal = new NotificationChannel(CHANNEL_ID, nombre, importancia);
            canal.setDescription(descripcion);
            canal.enableLights(true);
            canal.setLightColor(Color.RED);
            canal.enableVibration(true);

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(canal);
        }
    }
}
