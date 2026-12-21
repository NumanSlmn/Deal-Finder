package com.example.dealfinder.data.repository;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.dealfinder.R;
import com.example.dealfinder.data.ai.EvrenTitleSuggester;
import com.example.dealfinder.data.local.AppDatabase;
import com.example.dealfinder.data.local.HistoryEntity;
import com.example.dealfinder.data.local.WatchlistDao;
import com.example.dealfinder.data.local.WatchlistEntity;
import com.example.dealfinder.data.model.Deal;
import com.example.dealfinder.data.model.DealLookup;
import com.example.dealfinder.data.model.FreeGame;
import com.example.dealfinder.data.model.GameInfo;
import com.example.dealfinder.data.model.GameSearchResult;
import com.example.dealfinder.data.model.Store;
import com.example.dealfinder.data.remote.ApiService;
import com.example.dealfinder.data.remote.RetrofitClient;
import com.example.dealfinder.util.Constants;
import com.example.dealfinder.util.FreeGameMatcher;
import com.example.dealfinder.util.NotificationHelper;
import com.example.dealfinder.util.SearchQueryExpander;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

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
    /** Mağaza listesi isteği sürerken ikinci bir istek gönderilmesini önler. */
    private final AtomicBoolean storesLoading = new AtomicBoolean(false);
    /** Akıllı aramadaki paralel sorgular için iş parçacığı havuzu. */
    private final ExecutorService searchExecutor = Executors.newFixedThreadPool(2);

    /** Akıllı arama sonucunu bildiren geri çağırım (arka plan thread'inden çağrılır). */
    public interface SearchCallback {
        void onResult(@NonNull SearchOutcome outcome);

        void onError(@StringRes int messageResId);

        /** Kullanıcı yeni bir arama başlattıysa true; pahalı adımlar (EVREN) atlanır. */
        default boolean isCancelled() {
            return false;
        }
    }

    /** EVREN yedeğinin en fazla bekleneceği süre; aşılırsa "sonuç yok" gösterilir. */
    private static final long AI_FALLBACK_TIMEOUT_SECONDS = 12;
    /** Ücretsiz oyun listesi bellekte bu süre tutulur (liste nadiren değişir). */
    private static final long FREE_GAMES_TTL_MS = 30L * 60 * 1000;
    private volatile List<FreeGame> freeGamesCache;
    private volatile long freeGamesCachedAt;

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
        if (storesLoaded || !storesLoading.compareAndSet(false, true)) {
            return;
        }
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
                storesLoading.set(false);
            }

            @Override
            public void onFailure(@NonNull Call<List<Store>> call, @NonNull Throwable t) {
                // Mağaza listesi alınamazsa uygulama çalışmaya devam eder, sonraki çağrıda tekrar denenir
                storesLoading.set(false);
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
        loadDeals(storeId, freeOnly, false, targetLiveData);
    }

    /**
     * @param forceRefresh true ise HTTP önbelleği atlanır (aşağı çekip yenileme için).
     */
    public void loadDeals(
            @Nullable String storeId,
            boolean freeOnly,
            boolean forceRefresh,
            MutableLiveData<Resource<List<Deal>>> targetLiveData
    ) {
        targetLiveData.setValue(Resource.loading(null));
        Integer upperPrice = freeOnly ? 0 : null;

        apiService.getDeals(
                forceRefresh ? "no-cache" : null,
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
     * FreeToGame'den popülerliğe göre sıralı ücretsiz (free-to-play) PC oyunlarını getirir.
     */
    public void loadFreeGames(MutableLiveData<Resource<List<FreeGame>>> targetLiveData) {
        targetLiveData.setValue(Resource.loading(null));
        RetrofitClient.getFreeToGameService()
                .getGames(Constants.FREETOGAME_PLATFORM_PC, Constants.FREETOGAME_SORT_POPULARITY)
                .enqueue(new Callback<List<FreeGame>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<FreeGame>> call,
                                           @NonNull Response<List<FreeGame>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            targetLiveData.postValue(Resource.success(response.body()));
                        } else {
                            targetLiveData.postValue(Resource.error(R.string.error_api_generic, null));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<FreeGame>> call, @NonNull Throwable t) {
                        targetLiveData.postValue(Resource.error(resolveErrorResId(t), null));
                    }
                });
    }

    /**
     * Tek ücretsiz oyunun ayrıntılarını (açıklama, sistem gereksinimleri) getirir.
     */
    public void loadFreeGameDetail(int id, MutableLiveData<Resource<FreeGame>> targetLiveData) {
        targetLiveData.setValue(Resource.loading(null));
        RetrofitClient.getFreeToGameService().getGame(id).enqueue(new Callback<FreeGame>() {
            @Override
            public void onResponse(@NonNull Call<FreeGame> call, @NonNull Response<FreeGame> response) {
                if (response.isSuccessful() && response.body() != null) {
                    targetLiveData.postValue(Resource.success(response.body()));
                } else {
                    targetLiveData.postValue(Resource.error(R.string.error_api_generic, null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<FreeGame> call, @NonNull Throwable t) {
                targetLiveData.postValue(Resource.error(resolveErrorResId(t), null));
            }
        });
    }

    /**
     * Akıllı arama: kısaltma/eski ad tablosundan üretilen sorguları paralel gönderir,
     * sonuçları birleştirir; hiç sonuç yoksa EVREN yapay zekasından resmi başlıkları ister.
     */
    public void searchGamesSmart(@NonNull String query, @NonNull SearchCallback callback) {
        searchExecutor.execute(() -> {
            List<String> queries = SearchQueryExpander.expand(query);
            if (queries.isEmpty()) {
                callback.onResult(new SearchOutcome(Collections.emptyList(), null, false));
                return;
            }
            // Ücretsiz oyun listesi CheapShark aramasıyla aynı anda iner
            Future<List<FreeGame>> freeGames = SEARCH_IO.submit(this::getFreeGamesSync);
            SearchBatch batch = runSearchQueries(queries);
            List<GameSearchResult> freeMatches = matchFreeGames(freeGames, queries);

            if (batch.results.isEmpty() && freeMatches.isEmpty() && batch.allFailed) {
                callback.onError(resolveErrorResId(batch.lastError));
                return;
            }
            if (!batch.results.isEmpty() || !freeMatches.isEmpty()) {
                callback.onResult(new SearchOutcome(
                        mergeFreeFirst(freeMatches, batch.results),
                        batch.interpretedAs(queries.get(0)),
                        false));
                return;
            }
            if (callback.isCancelled()) {
                return;
            }
            // Ne tablo ne ücretsiz liste sonuç verdi: EVREN'e kullanıcının ne kastettiğini sor
            List<String> aiTitles = suggestTitlesWithTimeout(query);
            if (aiTitles.isEmpty() || callback.isCancelled()) {
                callback.onResult(new SearchOutcome(Collections.emptyList(), null, false));
                return;
            }
            SearchBatch aiBatch = runSearchQueries(aiTitles);
            List<GameSearchResult> aiFree = matchFreeGames(freeGames, aiTitles);
            callback.onResult(new SearchOutcome(
                    mergeFreeFirst(aiFree, aiBatch.results), TextUtils.join(", ", aiTitles), true));
        });
    }

    /** EVREN'i en fazla {@link #AI_FALLBACK_TIMEOUT_SECONDS} saniye bekler. */
    private List<String> suggestTitlesWithTimeout(String query) {
        Future<List<String>> future = SEARCH_IO.submit(() -> EvrenTitleSuggester.suggestTitles(query));
        try {
            return future.get(AI_FALLBACK_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (Exception e) {
            future.cancel(true);
            return Collections.emptyList();
        }
    }

    /**
     * FreeToGame listesini döndürür (30 dk bellek önbelleği). Ağ hatasında boş liste:
     * ücretsiz oyunlar ek kaynak olduğu için arama yine de CheapShark ile çalışır.
     */
    private List<FreeGame> getFreeGamesSync() {
        List<FreeGame> cached = freeGamesCache;
        if (cached != null && System.currentTimeMillis() - freeGamesCachedAt < FREE_GAMES_TTL_MS) {
            return cached;
        }
        try {
            Response<List<FreeGame>> r = RetrofitClient.getFreeToGameService()
                    .getGames(Constants.FREETOGAME_PLATFORM_PC, Constants.FREETOGAME_SORT_POPULARITY)
                    .execute();
            if (r.isSuccessful() && r.body() != null) {
                freeGamesCache = r.body();
                freeGamesCachedAt = System.currentTimeMillis();
                return r.body();
            }
        } catch (IOException ignored) {
            // aşağıda eski önbellek (varsa) kullanılır
        }
        return cached != null ? cached : Collections.<FreeGame>emptyList();
    }

    private static List<GameSearchResult> matchFreeGames(Future<List<FreeGame>> freeGames, List<String> queries) {
        try {
            List<FreeGame> games = freeGames.get(20, TimeUnit.SECONDS);
            List<GameSearchResult> out = new ArrayList<>();
            for (FreeGame g : FreeGameMatcher.match(games, queries)) {
                out.add(GameSearchResult.fromFreeGame(g));
            }
            return out;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /** Ücretsiz eşleşmeler üstte; aynı adlı CheapShark sonucu tekrar gösterilmez. */
    private static List<GameSearchResult> mergeFreeFirst(List<GameSearchResult> free, List<GameSearchResult> paid) {
        if (free.isEmpty()) {
            return paid;
        }
        List<GameSearchResult> merged = new ArrayList<>(free);
        for (GameSearchResult p : paid) {
            boolean duplicate = false;
            for (GameSearchResult f : free) {
                if (p.getTitle() != null && p.getTitle().equalsIgnoreCase(f.getTitle())) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) {
                merged.add(p);
            }
        }
        return merged;
    }

    /** Sorguları paralel çalıştırır, sonuçları sırayı koruyarak ve tekrarsız birleştirir. */
    private SearchBatch runSearchQueries(List<String> queries) {
        List<Future<List<GameSearchResult>>> futures = new ArrayList<>();
        for (String q : queries) {
            futures.add(SEARCH_IO.submit(() -> {
                Response<List<GameSearchResult>> r = apiService.searchGames(q).execute();
                if (!r.isSuccessful()) {
                    throw new IOException("HTTP " + r.code());
                }
                return r.body() == null ? Collections.<GameSearchResult>emptyList() : r.body();
            }));
        }
        SearchBatch batch = new SearchBatch();
        Map<String, GameSearchResult> merged = new LinkedHashMap<>();
        int failures = 0;
        for (int i = 0; i < futures.size(); i++) {
            try {
                List<GameSearchResult> part = futures.get(i).get(30, TimeUnit.SECONDS);
                if (!part.isEmpty() && i > 0) {
                    batch.matchedQueries.add(queries.get(i));
                }
                for (GameSearchResult g : part) {
                    String key = g.getGameID() != null ? g.getGameID() : g.getTitle();
                    if (key != null && !merged.containsKey(key)) {
                        merged.put(key, g);
                    }
                }
            } catch (Exception e) {
                failures++;
                batch.lastError = e.getCause() != null ? e.getCause() : e;
            }
        }
        batch.results = new ArrayList<>(merged.values());
        batch.allFailed = failures == futures.size();
        return batch;
    }

    /** Paralel ağ istekleri için ayrı havuz (akıllı arama havuzunun kilitlenmesini önler). */
    private static final ExecutorService SEARCH_IO = Executors.newFixedThreadPool(SearchQueryExpander.MAX_QUERIES);

    private static final class SearchBatch {
        List<GameSearchResult> results = Collections.emptyList();
        final List<String> matchedQueries = new ArrayList<>();
        boolean allFailed;
        Throwable lastError;

        /** Özgün sorgu dışında sonuç veren sorgular varsa bunları döndürür. */
        @Nullable
        String interpretedAs(String original) {
            return matchedQueries.isEmpty() ? null : TextUtils.join(", ", matchedQueries);
        }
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

    /**
     * Hedef fiyatı kaydeder. Güncel fiyat zaten hedefe eşit veya altındaysa
     * 6 saatlik kontrolü beklemeden hemen bildirim gönderir ve geçmişe yazar.
     */
    public void updateTargetPrice(String gameId, @Nullable Double targetPrice) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            watchlistDao.updateTargetPrice(gameId, targetPrice);
            if (targetPrice == null) {
                return;
            }
            WatchlistEntity item = watchlistDao.getWatchlistItemByIdSync(gameId);
            if (item == null || !isTargetAlreadyReached(item.getCurrentPrice(), targetPrice)) {
                return;
            }
            watchlistDao.insertHistoryItem(new HistoryEntity(
                    item.getGameId(),
                    item.getTitle(),
                    item.getThumb(),
                    item.getAddedPrice(),
                    item.getCurrentPrice(),
                    item.getCheapestDealId(),
                    item.getStoreId(),
                    System.currentTimeMillis()
            ));
            NotificationHelper.showPriceDropNotification(
                    appContext,
                    item.getGameId(),
                    item.getTitle(),
                    item.getThumb(),
                    item.getCheapestDealId(),
                    item.getAddedPrice(),
                    item.getCurrentPrice(),
                    true
            );
        });
    }

    /** Güncel fiyat hedefe eşit veya altındaysa true (kuruş yuvarlama payıyla). */
    static boolean isTargetAlreadyReached(double currentPrice, double targetPrice) {
        return currentPrice > 0 && currentPrice <= targetPrice + 0.001;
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
