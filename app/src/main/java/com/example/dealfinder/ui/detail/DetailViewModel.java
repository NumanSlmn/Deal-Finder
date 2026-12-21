package com.example.dealfinder.ui.detail;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.dealfinder.data.local.WatchlistEntity;
import com.example.dealfinder.data.model.DealLookup;
import com.example.dealfinder.data.model.GameInfo;
import com.example.dealfinder.data.model.Store;
import com.example.dealfinder.data.repository.DealRepository;
import com.example.dealfinder.data.repository.Resource;

import java.util.Map;

/**
 * Oyun detay ekranının API verilerini ve takip listesi ekleme/çıkarma durumunu yöneten ViewModel.
 */
public class DetailViewModel extends AndroidViewModel {

    private final DealRepository repository;
    private final MutableLiveData<Resource<GameInfo>> gameInfoLiveData = new MutableLiveData<>();
    private final MutableLiveData<DealLookup> dealLookupLiveData = new MutableLiveData<>();
    private String currentGameId;

    public DetailViewModel(@NonNull Application application) {
        super(application);
        repository = DealRepository.getInstance(application);
    }

    public void loadGameDetail(String gameId, @Nullable String initialDealId, boolean fetchRatingsIfMissing) {
        if (gameId == null || gameId.isEmpty()) {
            return;
        }
        currentGameId = gameId;
        repository.loadGameInfo(gameId, gameInfoLiveData);
        if (fetchRatingsIfMissing && initialDealId != null && !initialDealId.isEmpty()) {
            repository.loadDealLookup(initialDealId, dealLookupLiveData);
        }
    }

    public void loadRatingsByDealId(@Nullable String dealId) {
        if (dealId != null && !dealId.isEmpty() && dealLookupLiveData.getValue() == null) {
            repository.loadDealLookup(dealId, dealLookupLiveData);
        }
    }

    public void retry() {
        if (currentGameId != null) {
            repository.loadGameInfo(currentGameId, gameInfoLiveData);
        }
    }

    public LiveData<Resource<GameInfo>> getGameInfo() {
        return gameInfoLiveData;
    }

    public LiveData<DealLookup> getDealLookup() {
        return dealLookupLiveData;
    }

    public LiveData<Map<String, Store>> getStoresMap() {
        return repository.getStoresMap();
    }

    public LiveData<Boolean> isGameInWatchlist(String gameId) {
        return repository.isGameInWatchlist(gameId);
    }

    /** Fiyatı bilinen ve 0'dan büyük oyunlar takip edilebilir; bedava oyunlar edilemez. */
    public static boolean canTrackPrice(boolean priceKnown, double currentPrice) {
        return priceKnown && currentPrice > 0.001;
    }

    public void addToWatchlist(
            String gameId,
            String title,
            @Nullable String thumb,
            double currentPrice,
            @Nullable String cheapestDealId,
            @Nullable String storeId
    ) {
        if (!canTrackPrice(true, currentPrice)) {
            return; // bedava oyun takip listesine girmez
        }
        long now = System.currentTimeMillis();
        WatchlistEntity entity = new WatchlistEntity(
                gameId,
                title,
                thumb,
                currentPrice,
                currentPrice,
                null,
                cheapestDealId,
                storeId,
                now,
                now
        );
        repository.addToWatchlist(entity);
    }

    public void removeFromWatchlist(String gameId) {
        repository.removeFromWatchlistById(gameId);
    }
}
