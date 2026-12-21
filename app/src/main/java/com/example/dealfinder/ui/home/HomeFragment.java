package com.example.dealfinder.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.dealfinder.R;
import com.example.dealfinder.data.model.Deal;
import com.example.dealfinder.data.repository.Resource;
import com.example.dealfinder.databinding.FragmentHomeBinding;
import com.example.dealfinder.util.Constants;

import java.util.List;

/**
 * En çok indirime giren ve ücretsiz oyunları listeleyen Ana Sayfa ekranı.
 */
public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    private DealAdapter dealAdapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        setupRecyclerView();
        setupFilters();
        observeViewModel();
    }

    private void setupRecyclerView() {
        dealAdapter = new DealAdapter(this::navigateToDetail);
        binding.rvDeals.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvDeals.setAdapter(dealAdapter);

        // Pull-to-refresh yenileme
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refreshDeals());
        binding.btnRetry.setOnClickListener(v -> viewModel.loadDeals());
    }

    private void setupFilters() {
        // Ekran dönüşlerinde veya geri dönüşlerde mevcut filtre durumunu UI'a yansıt
        binding.switchFreeOnly.setChecked(viewModel.isFreeOnly());
        String currentStore = viewModel.getSelectedStoreId();
        if (Constants.STORE_ID_STEAM.equals(currentStore)) {
            binding.chipGroupStores.check(R.id.chipSteam);
        } else if (Constants.STORE_ID_EPIC.equals(currentStore)) {
            binding.chipGroupStores.check(R.id.chipEpic);
        } else if (Constants.STORE_ID_GOG.equals(currentStore)) {
            binding.chipGroupStores.check(R.id.chipGog);
        } else {
            binding.chipGroupStores.check(R.id.chipAllStores);
        }

        // Mağaza çip seçimi
        binding.chipGroupStores.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipSteam) {
                viewModel.setStoreFilter(Constants.STORE_ID_STEAM);
            } else if (checkedId == R.id.chipEpic) {
                viewModel.setStoreFilter(Constants.STORE_ID_EPIC);
            } else if (checkedId == R.id.chipGog) {
                viewModel.setStoreFilter(Constants.STORE_ID_GOG);
            } else {
                viewModel.setStoreFilter(null);
            }
        });

        // Sadece ücretsiz oyunlar anahtarı
        binding.switchFreeOnly.setOnCheckedChangeListener((buttonView, isChecked) ->
                viewModel.setFreeOnly(isChecked)
        );
    }

    private void observeViewModel() {
        viewModel.getStoresMap().observe(getViewLifecycleOwner(), storesMap ->
                dealAdapter.setStoreMap(storesMap)
        );

        viewModel.getDeals().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) {
                return;
            }
            switch (resource.getStatus()) {
                case LOADING:
                    binding.layoutError.setVisibility(View.GONE);
                    binding.tvEmpty.setVisibility(View.GONE);
                    if (!binding.swipeRefresh.isRefreshing()) {
                        binding.progressBar.setVisibility(View.VISIBLE);
                    }
                    break;

                case SUCCESS:
                    binding.progressBar.setVisibility(View.GONE);
                    binding.swipeRefresh.setRefreshing(false);
                    binding.layoutError.setVisibility(View.GONE);

                    List<Deal> deals = resource.getData();
                    if (deals == null || deals.isEmpty()) {
                        dealAdapter.submitList(null);
                        binding.tvEmpty.setVisibility(View.VISIBLE);
                    } else {
                        binding.tvEmpty.setVisibility(View.GONE);
                        dealAdapter.submitList(deals);
                    }
                    break;

                case ERROR:
                    binding.progressBar.setVisibility(View.GONE);
                    binding.swipeRefresh.setRefreshing(false);
                    binding.tvEmpty.setVisibility(View.GONE);
                    dealAdapter.submitList(null);
                    binding.layoutError.setVisibility(View.VISIBLE);
                    binding.tvErrorMessage.setText(resource.getErrorMessageResId());
                    break;
            }
        });
    }

    /**
     * Tıklanan oyun fırsatının detay ekranına geçiş yapar.
     */
    private void navigateToDetail(Deal deal) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_GAME_ID, deal.getGameID());
        args.putString(Constants.ARG_GAME_TITLE, deal.getTitle());
        args.putString(Constants.ARG_GAME_THUMB, deal.getThumb());
        args.putString(Constants.ARG_DEAL_ID, deal.getDealID());
        args.putString(Constants.ARG_METACRITIC_SCORE, deal.getMetacriticScore());
        args.putString(Constants.ARG_STEAM_RATING_TEXT, deal.getSteamRatingText());
        args.putString(Constants.ARG_STEAM_RATING_PERCENT, deal.getSteamRatingPercent());

        Navigation.findNavController(requireView()).navigate(R.id.action_home_to_detail, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
