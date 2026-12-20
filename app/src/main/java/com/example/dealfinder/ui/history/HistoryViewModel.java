package com.example.dealfinder.ui.history;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.dealfinder.data.local.HistoryEntity;
import com.example.dealfinder.data.model.Store;
import com.example.dealfinder.data.repository.DealRepository;

import java.util.List;
import java.util.Map;

/**
 * Geçmiş fiyat düşüşü bildirimlerini Room veritabanından sunan ViewModel.
 */
public class HistoryViewModel extends AndroidViewModel {

    private final DealRepository repository;
    private final LiveData<List<HistoryEntity>> historyLiveData;

    public HistoryViewModel(@NonNull Application application) {
        super(application);
        repository = DealRepository.getInstance(application);
        historyLiveData = repository.getAllHistory();
    }

    public LiveData<List<HistoryEntity>> getHistory() {
        return historyLiveData;
    }

    public LiveData<Map<String, Store>> getStoresMap() {
        return repository.getStoresMap();
    }

    public void clearAllHistory() {
        repository.clearAllHistory();
    }
}
