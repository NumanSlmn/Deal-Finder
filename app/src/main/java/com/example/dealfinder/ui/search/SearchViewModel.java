package com.example.dealfinder.ui.search;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.dealfinder.data.model.GameSearchResult;
import com.example.dealfinder.data.repository.DealRepository;
import com.example.dealfinder.data.repository.Resource;

import java.util.List;

/**
 * Oyun arama ekranının sorgu ve sonuç durumlarını yöneten ViewModel.
 */
public class SearchViewModel extends AndroidViewModel {

    private final DealRepository repository;
    private final MutableLiveData<Resource<List<GameSearchResult>>> searchResultsLiveData = new MutableLiveData<>();
    private String lastQuery = "";

    public SearchViewModel(@NonNull Application application) {
        super(application);
        repository = DealRepository.getInstance(application);
    }

    public LiveData<Resource<List<GameSearchResult>>> getSearchResults() {
        return searchResultsLiveData;
    }

    public String getLastQuery() {
        return lastQuery;
    }

    /**
     * Verilen oyun adına göre CheapShark API araması başlatır.
     */
    public void search(String query) {
        String trimmed = query != null ? query.trim() : "";
        lastQuery = trimmed;
        if (trimmed.isEmpty()) {
            searchResultsLiveData.setValue(null);
            return;
        }
        repository.searchGames(trimmed, searchResultsLiveData);
    }

    public void retryLastSearch() {
        if (!lastQuery.isEmpty()) {
            repository.searchGames(lastQuery, searchResultsLiveData);
        }
    }
}
