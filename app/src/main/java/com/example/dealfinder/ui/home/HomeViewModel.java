package com.example.dealfinder.ui.home;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.dealfinder.data.model.Deal;
import com.example.dealfinder.data.model.FreeGame;
import com.example.dealfinder.data.model.Store;
import com.example.dealfinder.data.repository.DealRepository;
import com.example.dealfinder.data.repository.Resource;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Ana sayfa (Fırsatlar) ekranının durumunu ve filtrelerini yöneten ViewModel.
 */
public class HomeViewModel extends AndroidViewModel {

    private final DealRepository repository;
    private final MutableLiveData<Resource<List<Deal>>> dealsLiveData = new MutableLiveData<>();

    @Nullable
    private String selectedStoreId = null;
    private boolean freeOnly = false;
    /** "Ücretsiz Oyunlar" çipi seçiliyse true: liste FreeToGame'den gelir. */
    private boolean freeToPlayMode = false;
    private final MutableLiveData<Resource<List<FreeGame>>> freeGamesLiveData = new MutableLiveData<>();

    public HomeViewModel(@NonNull Application application) {
        super(application);
        repository = DealRepository.getInstance(application);
        // Başlangıçta mağaza listesini ve tüm fırsatları yükle
        // Mağaza listesi getStoresMap() ile tek sefer istenir; burada fırsatları yükle
        loadDeals();
    }

    public LiveData<Resource<List<Deal>>> getDeals() {
        return dealsLiveData;
    }

    public LiveData<Resource<List<FreeGame>>> getFreeGames() {
        return freeGamesLiveData;
    }

    public boolean isFreeToPlayMode() {
        return freeToPlayMode;
    }

    /** "Ücretsiz Oyunlar" çipine geçildiğinde liste ilk kez (veya hatadan sonra) yüklenir. */
    public void showFreeToPlay() {
        freeToPlayMode = true;
        Resource<List<FreeGame>> current = freeGamesLiveData.getValue();
        if (current == null || current.getStatus() == Resource.Status.ERROR) {
            repository.loadFreeGames(freeGamesLiveData);
        }
    }

    public LiveData<Map<String, Store>> getStoresMap() {
        return repository.getStoresMap();
    }

    @Nullable
    public String getSelectedStoreId() {
        return selectedStoreId;
    }

    public boolean isFreeOnly() {
        return freeOnly;
    }

    /**
     * Mağaza filtresini günceller ve yeni listeyi çeker.
     */
    public void setStoreFilter(@Nullable String storeId) {
        if (freeToPlayMode) {
            // Ücretsiz oyunlardan bir mağaza çipine dönülüyor: fırsat listesini göster/yenile
            freeToPlayMode = false;
            if (!Objects.equals(selectedStoreId, storeId)) {
                selectedStoreId = storeId;
                loadDeals();
            }
            return;
        }
        if ((selectedStoreId == null && storeId == null)
                || (selectedStoreId != null && selectedStoreId.equals(storeId))) {
            return;
        }
        selectedStoreId = storeId;
        loadDeals();
    }

    /**
     * "Sadece Ücretsiz" filtresini günceller ve yeni listeyi çeker.
     */
    public void setFreeOnly(boolean freeOnly) {
        if (this.freeOnly == freeOnly) {
            return;
        }
        this.freeOnly = freeOnly;
        loadDeals();
    }

    /**
     * Mevcut filtrelerle fırsat listesini yeniden yükler (pull-to-refresh ve tekrar dene için).
     */
    public void loadDeals() {
        if (freeToPlayMode) {
            repository.loadFreeGames(freeGamesLiveData);
            return;
        }
        repository.fetchStores(); // zaten yüklendiyse hiçbir şey yapmaz
        repository.loadDeals(selectedStoreId, freeOnly, dealsLiveData);
    }

    /** Aşağı çekip yenileme: önbelleği atlayıp sunucudan güncel listeyi ister. */
    public void refreshDeals() {
        if (freeToPlayMode) {
            repository.loadFreeGames(freeGamesLiveData);
            return;
        }
        repository.loadDeals(selectedStoreId, freeOnly, true, dealsLiveData);
    }
}
