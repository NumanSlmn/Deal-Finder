package com.example.dealfinder.ui.freegame;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.dealfinder.data.model.FreeGame;
import com.example.dealfinder.data.repository.DealRepository;
import com.example.dealfinder.data.repository.Resource;

/**
 * Ücretsiz oyun detay ekranı: uzun açıklama ve sistem gereksinimlerini yükler.
 * Başlık, görsel, tür gibi temel bilgiler listeden argüman olarak gelir.
 */
public class FreeGameDetailViewModel extends AndroidViewModel {

    private final DealRepository repository;
    private final MutableLiveData<Resource<FreeGame>> detail = new MutableLiveData<>();
    private int loadedId = -1;

    public FreeGameDetailViewModel(@NonNull Application application) {
        super(application);
        repository = DealRepository.getInstance(application);
    }

    public LiveData<Resource<FreeGame>> getDetail() {
        return detail;
    }

    /** Aynı oyun için ekran dönüşlerinde tekrar istek atmaz. */
    public void load(int id) {
        if (id == loadedId && detail.getValue() != null
                && detail.getValue().getStatus() != Resource.Status.ERROR) {
            return;
        }
        loadedId = id;
        repository.loadFreeGameDetail(id, detail);
    }
}
