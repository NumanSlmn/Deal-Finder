package com.example.dealfinder.util;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.dealfinder.MainActivity;
import com.example.dealfinder.R;

/**
 * Fiyat düşüşü bildirim kanalı oluşturma ve Android 13+ izin kontrolüyle
 * bildirim gönderme işlemlerini yöneten yardımcı sınıf.
 */
public final class NotificationHelper {

    private NotificationHelper() {
    }

    /**
     * Android 8.0 (API 26) ve üzeri için fiyat düşüşü bildirim kanalını oluşturur.
     */
    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = context.getString(R.string.notification_channel_name);
            String description = context.getString(R.string.notification_channel_desc);
            int importance = NotificationManager.IMPORTANCE_DEFAULT;

            NotificationChannel channel = new NotificationChannel(
                    Constants.NOTIFICATION_CHANNEL_ID,
                    name,
                    importance
            );
            channel.setDescription(description);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * Takip edilen bir oyunun fiyatı düştüğünde veya hedef fiyata ulaştığında bildirim gösterir.
     * Bildirime tıklandığında ilgili oyunun detay ekranı açılır.
     */
    public static void showPriceDropNotification(
            Context context,
            String gameId,
            String gameTitle,
            @Nullable String gameThumb,
            @Nullable String dealId,
            double oldPrice,
            double newPrice,
            boolean targetPriceReached
    ) {
        // Android 13+ (API 33+) cihazlarda POST_NOTIFICATIONS iznini kontrol et
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        createNotificationChannel(context);

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra(Constants.ARG_GAME_ID, gameId);
        intent.putExtra(Constants.ARG_GAME_TITLE, gameTitle);
        intent.putExtra(Constants.ARG_GAME_THUMB, gameThumb);
        intent.putExtra(Constants.ARG_DEAL_ID, dealId);

        int notificationId = gameId != null ? gameId.hashCode() : (int) System.currentTimeMillis();
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String oldPriceStr = PriceFormatter.formatPrice(context, oldPrice);
        String newPriceStr = PriceFormatter.formatPrice(context, newPrice);

        String contentTitle = context.getString(R.string.notification_title_price_drop, gameTitle);
        String contentText = targetPriceReached
                ? context.getString(R.string.notification_body_target_hit, newPriceStr, oldPriceStr)
                : context.getString(R.string.notification_body_price_drop, oldPriceStr, newPriceStr);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(contentTitle)
                .setContentText(contentText)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(contentText))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(notificationId, builder.build());
    }
}
