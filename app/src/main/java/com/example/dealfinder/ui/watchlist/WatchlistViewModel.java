package com.example.dealfinder.ui.watchlist;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.dealfinder.data.local.WatchlistEntity;
import com.example.dealfinder.data.repository.DealRepository;

import java.util.List;

/**
 * Takip listesi ekranının veritabanı işlemlerini ve manuel fiyat yenilemesini yöneten ViewModel.
 */
public class WatchlistViewModel extends AndroidViewModel {

    private final DealRepository repository;
    private final LiveData<List<WatchlistEntity>> watchlistLiveData;
    private final MutableLiveData<Boolean> refreshingLiveData = new MutableLiveData<>(false);

    public WatchlistViewModel(@NonNull Application application) {
        super(application);
        repository = DealRepository.getInstance(application);
        watchlistLiveData = repository.getAllWatchlist();
    }

    public LiveData<List<WatchlistEntity>> getWatchlist() {
        return watchlistLiveData;
    }

    public LiveData<Boolean> isRefreshing() {
        return refreshingLiveData;
    }

    public void removeItem(WatchlistEntity entity) {
        repository.removeFromWatchlist(entity);
    }

    public void restoreItem(WatchlistEntity entity) {
        repository.addToWatchlist(entity);
    }

    public void updateTargetPrice(String gameId, @Nullable Double targetPrice) {
        repository.updateTargetPrice(gameId, targetPrice);
    }

    /**
     * Takip listesindeki oyunların güncel fiyatlarını API'den anlık olarak kontrol eder.
     */
    public void refreshPricesNow() {
        refreshingLiveData.setValue(true);
        repository.refreshWatchlistPricesNow(() -> refreshingLiveData.postValue(false));
    }
}
