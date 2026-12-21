package com.example.dealfinder;

import android.app.Application;

import com.example.dealfinder.data.remote.RetrofitClient;
import com.example.dealfinder.util.NotificationHelper;
import com.example.dealfinder.worker.PriceCheckWorker;

/**
 * Uygulama başlatıldığında bildirim kanalını oluşturan ve
 * 6 saatlik periyodik fiyat kontrol görevini (WorkManager) başlatan Application sınıfı.
 */
public class DealFinderApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        RetrofitClient.init(this);
        NotificationHelper.createNotificationChannel(this);
        PriceCheckWorker.schedulePeriodicPriceCheck(this);
    }
}
