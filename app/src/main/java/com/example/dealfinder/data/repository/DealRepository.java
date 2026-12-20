package com.example.dealfinder.data.repository;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.dealfinder.R;
import com.example.dealfinder.data.local.AppDatabase;
import com.example.dealfinder.data.local.HistoryEntity;
import com.example.dealfinder.data.local.WatchlistDao;
import com.example.dealfinder.data.local.WatchlistEntity;
import com.example.dealfinder.data.model.Deal;
import com.example.dealfinder.data.model.DealLookup;
import com.example.dealfinder.data.model.GameInfo;
import com.example.dealfinder.data.model.GameSearchResult;
import com.example.dealfinder.data.model.Store;
import com.example.dealfinder.data.remote.ApiService;
import com.example.dealfinder.data.remote.RetrofitClient;
import com.example.dealfinder.util.Constants;
import com.example.dealfinder.util.NotificationHelper;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Uzak API (CheapShark) ve yerel veritabanı (Room) kaynaklarını tek bir merkezde
 * birleştiren Repository sınıfı. Tüm ağ ve veritabanı işlemleri arka plan thread'lerinde çalışır.
 */
public class DealRepository {

    private static volatile DealRepository instance;

    private final Context appContext;
    private final ApiService apiService;
    private final WatchlistDao watchlistDao;
    private final MutableLiveData<Map<String, Store>> storesMapLiveData = new MutableLiveData<>(Collections.emptyMap());
    private volatile boolean storesLoaded = false;

    private DealRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.apiService = RetrofitClient.getApiService();
        this.watchlistDao = AppDatabase.getInstance(appContext).watchlistDao();
    }

    public static DealRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (DealRepository.class) {
                if (instance == null) {
                    instance = new DealRepository(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    // ==================== UZAK API İŞLEMLERİ ====================

    /**
     * Mağaza listesini bellekte önbelleğe alır ve LiveData üzerinden paylaşır.
     */
    public LiveData<Map<String, Store>> getStoresMap() {
        if (!storesLoaded) {
            fetchStores();
        }
        return storesMapLiveData;
    }

    public void fetchStores() {
        apiService.getStores().enqueue(new Callback<List<Store>>() {
            @Override
            public void onResponse(@NonNull Call<List<Store>> call, @NonNull Response<List<Store>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Store> map = new HashMap<>();
                    for (Store store : response.body()) {
                        map.put(store.getStoreID(), store);
                    }
                    storesLoaded = true;
                    storesMapLiveData.postValue(map);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Store>> call, @NonNull Throwable t) {
                // Mağaza listesi alınamazsa uygulama çalışmaya devam eder, sonraki çağrıda tekrar denenir
            }
        });
    }

    /**
     * Seçili mağaza ve ücretsiz filtresine göre indirimli oyunları getirir.
     */
    public void loadDeals(
            @Nullable String storeId,
            boolean freeOnly,
            MutableLiveData<Resource<List<Deal>>> targetLiveData
    ) {
        targetLiveData.setValue(Resource.loading(null));
        Integer upperPrice = freeOnly ? 0 : null;

        apiService.getDeals(
                storeId,
                upperPrice,
                Constants.DEFAULT_PAGE_SIZE,
                Constants.SORT_BY_SAVINGS,
                Constants.ON_SALE_FLAG
        ).enqueue(new Callback<List<Deal>>() {
            @Override
            public void onResponse(@NonNull Call<List<Deal>> call, @NonNull Response<List<Deal>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    targetLiveData.postValue(Resource.success(response.body()));
                } else {
                    targetLiveData.postValue(Resource.error(R.string.error_api_generic, null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Deal>> call, @NonNull Throwable t) {
                targetLiveData.postValue(Resource.error(resolveErrorResId(t), null));
            }
        });
    }

    /**
     * Oyun başlığına göre CheapShark API üzerinde arama yapar.
     */
    public void searchGames(String query, MutableLiveData<Resource<List<GameSearchResult>>> targetLiveData) {
        targetLiveData.setValue(Resource.loading(null));
        apiService.searchGames(query).enqueue(new Callback<List<GameSearchResult>>() {
            @Override
            public void onResponse(
                    @NonNull Call<List<GameSearchResult>> call,
                    @NonNull Response<List<GameSearchResult>> response
            ) {
                if (response.isSuccessful() && response.body() != null) {
                    targetLiveData.postValue(Resource.success(response.body()));
                } else {
                    targetLiveData.postValue(Resource.error(R.string.error_api_generic, null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<GameSearchResult>> call, @NonNull Throwable t) {
                targetLiveData.postValue(Resource.error(resolveErrorResId(t), null));
            }
        });
    }

    /**
     * Belirli bir oyunun tüm mağazalardaki güncel fiyat detaylarını getirir.
     */
    public void loadGameInfo(String gameId, MutableLiveData<Resource<GameInfo>> targetLiveData) {
        targetLiveData.setValue(Resource.loading(null));
        apiService.getGameInfo(gameId).enqueue(new Callback<GameInfo>() {
            @Override
            public void onResponse(@NonNull Call<GameInfo> call, @NonNull Response<GameInfo> response) {
                if (response.isSuccessful() && response.body() != null) {
                    targetLiveData.postValue(Resource.success(response.body()));
                } else {
                    targetLiveData.postValue(Resource.error(R.string.error_api_generic, null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<GameInfo> call, @NonNull Throwable t) {
                targetLiveData.postValue(Resource.error(resolveErrorResId(t), null));
            }
        });
    }

    /**
     * Detay ekranında Metacritic ve Steam puanı eksikse /deals?id= çağrısı ile tamamlar.
     */
    public void loadDealLookup(String dealId, MutableLiveData<DealLookup> targetLiveData) {
        if (dealId == null || dealId.trim().isEmpty()) {
            return;
        }
        apiService.getDealLookup(dealId).enqueue(new Callback<DealLookup>() {
            @Override
            public void onResponse(@NonNull Call<DealLookup> call, @NonNull Response<DealLookup> response) {
                if (response.isSuccessful() && response.body() != null) {
                    targetLiveData.postValue(response.body());
                }
            }

            @Override
            public void onFailure(@NonNull Call<DealLookup> call, @NonNull Throwable t) {
                // Puan bilgisi tamamlayıcıdır, hata durumunda detay ekranı akışı kesilmez
            }
        });
    }

    // ==================== YEREL VERİTABANI (ROOM) İŞLEMLERİ ====================

    public LiveData<List<WatchlistEntity>> getAllWatchlist() {
        return watchlistDao.getAllWatchlistLive();
    }

    public LiveData<Boolean> isGameInWatchlist(String gameId) {
        return watchlistDao.isGameInWatchlistLive(gameId);
    }

    public LiveData<WatchlistEntity> getWatchlistItemById(String gameId) {
        return watchlistDao.getWatchlistItemByIdLive(gameId);
    }

    public void addToWatchlist(WatchlistEntity entity) {
        AppDatabase.databaseWriteExecutor.execute(() -> watchlistDao.insertWatchlistItem(entity));
    }

    public void removeFromWatchlist(WatchlistEntity entity) {
        AppDatabase.databaseWriteExecutor.execute(() -> watchlistDao.deleteWatchlistItem(entity));
    }

    public void removeFromWatchlistById(String gameId) {
        AppDatabase.databaseWriteExecutor.execute(() -> watchlistDao.deleteByGameId(gameId));
    }

    public void updateTargetPrice(String gameId, @Nullable Double targetPrice) {
        AppDatabase.databaseWriteExecutor.execute(() -> watchlistDao.updateTargetPrice(gameId, targetPrice));
    }

    public LiveData<List<HistoryEntity>> getAllHistory() {
        return watchlistDao.getAllHistoryLive();
    }

    public void clearAllHistory() {
        AppDatabase.databaseWriteExecutor.execute(watchlistDao::clearAllHistory);
    }

    /**
     * Takip listesindeki tüm oyunların güncel fiyatlarını arka planda yeniler.
     * Fiyat düşüşü varsa geçmiş tablosuna da kaydeder.
     */
    public void refreshWatchlistPricesNow(Runnable onFinished) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<WatchlistEntity> items = watchlistDao.getAllWatchlistSync();
            long now = System.currentTimeMillis();
            for (WatchlistEntity item : items) {
                try {
                    Response<GameInfo> response = apiService.getGameInfo(item.getGameId()).execute();
                    if (response.isSuccessful() && response.body() != null) {
                        GameInfo.GameDeal cheapest = response.body().getCheapestCurrentDeal();
                        if (cheapest != null) {
                            double newPrice = cheapest.getPriceValue();
                            double oldPrice = item.getCurrentPrice();
                            Double targetPrice = item.getTargetPrice();

                            watchlistDao.updateCurrentPrice(
                                    item.getGameId(),
                                    newPrice,
                                    cheapest.getDealID(),
                                    cheapest.getStoreID(),
                                    now
                            );

                            boolean priceDropped = newPrice + 0.009 < oldPrice;
                            boolean targetReached = targetPrice != null
                                    && newPrice <= targetPrice + 0.001
                                    && (priceDropped || oldPrice > targetPrice + 0.001);

                            // Fiyat düştüyse veya hedef fiyata ulaştıysa geçmişe kaydet ve bildirim gönder
                            if (priceDropped || targetReached) {
                                HistoryEntity history = new HistoryEntity(
                                        item.getGameId(),
                                        item.getTitle(),
                                        item.getThumb(),
                                        oldPrice,
                                        newPrice,
                                        cheapest.getDealID(),
                                        cheapest.getStoreID(),
                                        now
                                );
                                watchlistDao.insertHistoryItem(history);
                                NotificationHelper.showPriceDropNotification(
                                        appContext,
                                        item.getGameId(),
                                        item.getTitle(),
                                        item.getThumb(),
                                        cheapest.getDealID(),
                                        oldPrice,
                                        newPrice,
                                        targetReached
                                );
                            }
                        }
                    }
                } catch (IOException ignored) {
                    // Tek bir oyunun kontrolü başarısız olursa diğer oyunlarla devam et
                }
            }
            if (onFinished != null) {
                onFinished.run();
            }
        });
    }

    /**
     * Ağ hatası tipine göre kullanıcı dostu yerelleştirilmiş hata mesajı seçer.
     */
    @StringRes
    private int resolveErrorResId(Throwable throwable) {
        if (throwable instanceof UnknownHostException) {
            return R.string.error_no_internet;
        }
        if (throwable instanceof SocketTimeoutException) {
            return R.string.error_timeout;
        }
        if (throwable instanceof IOException) {
            return R.string.error_no_internet;
        }
        return R.string.error_api_generic;
    }
}
