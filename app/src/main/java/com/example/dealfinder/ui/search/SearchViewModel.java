package com.example.dealfinder.ui.search;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.dealfinder.data.model.GameSearchResult;
import com.example.dealfinder.data.repository.DealRepository;
import com.example.dealfinder.data.repository.Resource;
import com.example.dealfinder.data.repository.SearchOutcome;

import java.util.List;

/**
 * Oyun arama ekranının sorgu ve sonuç durumlarını yöneten ViewModel.
 * Arama; kısaltma/eski ad tablosu ve gerekirse EVREN yapay zekasıyla genişletilir.
 */
public class SearchViewModel extends AndroidViewModel {

    private final DealRepository repository;
    private final MutableLiveData<Resource<List<GameSearchResult>>> searchResultsLiveData = new MutableLiveData<>();
    /** Aramanın nasıl yorumlandığını gösteren ipucu; özgün sorgu yeterliyse null. */
    private final MutableLiveData<SearchOutcome> outcomeLiveData = new MutableLiveData<>();
    private String lastQuery = "";
    /** Her yeni aramada artar; eski aramaların geç gelen sonuçları yok sayılır. */
    private volatile int generation = 0;

    public SearchViewModel(@NonNull Application application) {
        super(application);
        repository = DealRepository.getInstance(application);
    }

    public LiveData<Resource<List<GameSearchResult>>> getSearchResults() {
        return searchResultsLiveData;
    }

    public LiveData<SearchOutcome> getOutcome() {
        return outcomeLiveData;
    }

    public String getLastQuery() {
        return lastQuery;
    }

    /**
     * Verilen oyun adına göre akıllı arama başlatır.
     */
    public void search(@Nullable String query) {
        String trimmed = query != null ? query.trim() : "";
        lastQuery = trimmed;
        int myGeneration = ++generation;
        outcomeLiveData.setValue(null);
        if (trimmed.isEmpty()) {
            searchResultsLiveData.setValue(null);
            return;
        }
        searchResultsLiveData.setValue(Resource.loading(null));
        repository.searchGamesSmart(trimmed, new DealRepository.SearchCallback() {
            @Override
            public void onResult(@NonNull SearchOutcome outcome) {
                if (myGeneration != generation) {
                    return;
                }
                outcomeLiveData.postValue(outcome);
                searchResultsLiveData.postValue(Resource.success(outcome.getResults()));
            }

            @Override
            public boolean isCancelled() {
                return myGeneration != generation;
            }

            @Override
            public void onError(int messageResId) {
                if (myGeneration != generation) {
                    return;
                }
                searchResultsLiveData.postValue(Resource.error(messageResId, null));
            }
        });
    }

    public void retryLastSearch() {
        if (!lastQuery.isEmpty()) {
            search(lastQuery);
        }
    }
}
