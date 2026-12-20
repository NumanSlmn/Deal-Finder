package com.example.dealfinder.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.dealfinder.data.local.AppDatabase;
import com.example.dealfinder.data.local.HistoryEntity;
import com.example.dealfinder.data.local.WatchlistDao;
import com.example.dealfinder.data.local.WatchlistEntity;
import com.example.dealfinder.data.model.GameInfo;
import com.example.dealfinder.data.remote.ApiService;
import com.example.dealfinder.data.remote.RetrofitClient;
import com.example.dealfinder.util.Constants;
import com.example.dealfinder.util.NotificationHelper;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import retrofit2.Response;

/**
 * Her 6 saatte bir arka planda çalışarak takip listesindeki oyunların güncel fiyatlarını
 * CheapShark API (/games?id=) üzerinden kontrol eden WorkManager işçisi.
 * Fiyat düşüşü veya hedef fiyata ulaşma durumunda bildirim gönderir ve Geçmiş tablosuna kaydeder.
 */
public class PriceCheckWorker extends Worker {

    public PriceCheckWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        WatchlistDao dao = AppDatabase.getInstance(context).watchlistDao();
        ApiService apiService = RetrofitClient.getApiService();

        List<WatchlistEntity> watchedGames = dao.getAllWatchlistSync();
        if (watchedGames == null || watchedGames.isEmpty()) {
            return Result.success();
        }

        int networkFailures = 0;
        long checkedAt = System.currentTimeMillis();

        for (WatchlistEntity item : watchedGames) {
            try {
                Response<GameInfo> response = apiService.getGameInfo(item.getGameId()).execute();
                if (!response.isSuccessful() || response.body() == null) {
                    continue;
                }

                GameInfo.GameDeal cheapest = response.body().getCheapestCurrentDeal();
                if (cheapest == null) {
                    continue;
                }

                double oldPrice = item.getCurrentPrice();
                double newPrice = cheapest.getPriceValue();
                Double targetPrice = item.getTargetPrice();

                // Güncel fiyatı yerel veritabanında güncelle
                dao.updateCurrentPrice(
                        item.getGameId(),
                        newPrice,
                        cheapest.getDealID(),
                        cheapest.getStoreID(),
                        checkedAt
                );

                boolean priceDropped = newPrice + 0.009 < oldPrice;
                boolean targetReached = targetPrice != null
                        && newPrice <= targetPrice + 0.001
                        && (priceDropped || oldPrice > targetPrice + 0.001);

                // Fiyat düştüyse veya hedef fiyatın altına indiyse bildirim gönder ve geçmişe kaydet
                if (priceDropped || targetReached) {
                    HistoryEntity history = new HistoryEntity(
                            item.getGameId(),
                            item.getTitle(),
                            item.getThumb(),
                            oldPrice,
                            newPrice,
                            cheapest.getDealID(),
                            cheapest.getStoreID(),
                            checkedAt
                    );
                    dao.insertHistoryItem(history);

                    NotificationHelper.showPriceDropNotification(
                            context,
                            item.getGameId(),
                            item.getTitle(),
                            item.getThumb(),
                            cheapest.getDealID(),
                            oldPrice,
                            newPrice,
                            targetReached
                    );
                }
            } catch (IOException e) {
                networkFailures++;
            }
        }

        // Tüm istekler ağ hatası yüzünden başarısız olduysa daha sonra tekrar dene
        if (networkFailures == watchedGames.size()) {
            return Result.retry();
        }
        return Result.success();
    }

    /**
     * İnternet bağlantısı mevcutken her 6 saatte bir çalışacak tekil periyodik işi planlar.
     */
    public static void schedulePeriodicPriceCheck(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        PeriodicWorkRequest periodicRequest = new PeriodicWorkRequest.Builder(
                PriceCheckWorker.class,
                Constants.PRICE_CHECK_INTERVAL_HOURS,
                TimeUnit.HOURS
        )
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniquePeriodicWork(
                        Constants.PRICE_CHECK_WORK_NAME,
                        ExistingPeriodicWorkPolicy.KEEP,
                        periodicRequest
                );
    }
}
