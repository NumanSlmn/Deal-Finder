package com.example.dealfinder.ui.search;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.dealfinder.R;
import com.example.dealfinder.data.model.GameSearchResult;
import com.example.dealfinder.databinding.FragmentSearchBinding;
import com.example.dealfinder.util.Constants;

import java.util.List;

/**
 * SearchView ile oyun adı araması yapan ve en ucuz fiyatları listeleyen Arama ekranı.
 */
public class SearchFragment extends Fragment {

    private static final long SEARCH_DEBOUNCE_MS = 450L;

    private FragmentSearchBinding binding;
    private SearchViewModel viewModel;
    private SearchAdapter searchAdapter;
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingSearchRunnable;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        setupRecyclerView();
        setupSearchView();
        observeViewModel();
    }

    private void setupRecyclerView() {
        searchAdapter = new SearchAdapter(this::navigateToDetail);
        binding.rvSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSearchResults.setAdapter(searchAdapter);
        binding.btnRetry.setOnClickListener(v -> viewModel.retryLastSearch());
    }

    private void setupSearchView() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                cancelPendingSearch();
                viewModel.search(query);
                binding.searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                cancelPendingSearch();
                String trimmed = newText != null ? newText.trim() : "";
                if (trimmed.isEmpty()) {
                    viewModel.search("");
                    return true;
                }
                if (trimmed.length() < 2) {
                    return true;
                }
                // Kullanıcı yazarken gereksiz API çağrılarını önlemek için kısa gecikme (debounce)
                pendingSearchRunnable = () -> viewModel.search(trimmed);
                searchHandler.postDelayed(pendingSearchRunnable, SEARCH_DEBOUNCE_MS);
                return true;
            }
        });
    }

    private void observeViewModel() {
        viewModel.getOutcome().observe(getViewLifecycleOwner(), outcome -> {
            if (outcome == null || outcome.getInterpretedAs() == null) {
                binding.tvSearchHint.setVisibility(View.GONE);
                return;
            }
            int format = outcome.isFromAi()
                    ? R.string.search_hint_ai
                    : R.string.search_hint_alias;
            binding.tvSearchHint.setText(getString(format, viewModel.getLastQuery(), outcome.getInterpretedAs()));
            binding.tvSearchHint.setVisibility(View.VISIBLE);
        });

        viewModel.getSearchResults().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) {
                binding.progressBar.setVisibility(View.GONE);
                binding.layoutError.setVisibility(View.GONE);
                searchAdapter.submitList(null);
                binding.tvPromptOrEmpty.setText(R.string.search_prompt);
                binding.tvPromptOrEmpty.setVisibility(View.VISIBLE);
                return;
            }

            switch (resource.getStatus()) {
                case LOADING:
                    binding.progressBar.setVisibility(View.VISIBLE);
                    binding.layoutError.setVisibility(View.GONE);
                    binding.tvPromptOrEmpty.setVisibility(View.GONE);
                    break;

                case SUCCESS:
                    binding.progressBar.setVisibility(View.GONE);
                    binding.layoutError.setVisibility(View.GONE);
                    List<GameSearchResult> list = resource.getData();
                    if (list == null || list.isEmpty()) {
                        searchAdapter.submitList(null);
                        binding.tvPromptOrEmpty.setText(
                                getString(R.string.search_empty, viewModel.getLastQuery())
                        );
                        binding.tvPromptOrEmpty.setVisibility(View.VISIBLE);
                    } else {
                        binding.tvPromptOrEmpty.setVisibility(View.GONE);
                        searchAdapter.submitList(list);
                    }
                    break;

                case ERROR:
                    binding.progressBar.setVisibility(View.GONE);
                    binding.tvPromptOrEmpty.setVisibility(View.GONE);
                    searchAdapter.submitList(null);
                    binding.layoutError.setVisibility(View.VISIBLE);
                    binding.tvErrorMessage.setText(resource.getErrorMessageResId());
                    break;
            }
        });
    }

    private void navigateToDetail(GameSearchResult game) {
        if (game.isFreeToPlay()) {
            openFreeGamePage(game);
            return;
        }
        Bundle args = new Bundle();
        args.putString(Constants.ARG_GAME_ID, game.getGameID());
        args.putString(Constants.ARG_GAME_TITLE, game.getTitle());
        args.putString(Constants.ARG_GAME_THUMB, game.getThumb());
        args.putString(Constants.ARG_DEAL_ID, game.getCheapestDealID());

        Navigation.findNavController(requireView()).navigate(R.id.action_search_to_detail, args);
    }

    /** Ücretsiz oyunların fiyat/detay verisi yok; oyunun sayfası tarayıcıda açılır. */
    private void openFreeGamePage(GameSearchResult game) {
        if (TextUtils.isEmpty(game.getFreeGameUrl())) {
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(game.getFreeGameUrl())));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.error_no_browser, Toast.LENGTH_SHORT).show();
        }
    }

    private void cancelPendingSearch() {
        if (pendingSearchRunnable != null) {
            searchHandler.removeCallbacks(pendingSearchRunnable);
            pendingSearchRunnable = null;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        cancelPendingSearch();
        binding = null;
    }
}
