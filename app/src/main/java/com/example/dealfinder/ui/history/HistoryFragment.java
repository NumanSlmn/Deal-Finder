package com.example.dealfinder.ui.history;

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
import com.example.dealfinder.data.local.HistoryEntity;
import com.example.dealfinder.databinding.FragmentHistoryBinding;
import com.example.dealfinder.util.Constants;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Daha önce bildirim gönderilen fiyat düşüşlerinin geçmişini listeleyen ekran.
 */
public class HistoryFragment extends Fragment {

    private FragmentHistoryBinding binding;
    private HistoryViewModel viewModel;
    private HistoryAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(HistoryViewModel.class);

        setupRecyclerView();
        observeViewModel();
    }

    private void setupRecyclerView() {
        adapter = new HistoryAdapter(this::navigateToDetail);
        binding.rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHistory.setAdapter(adapter);

        binding.btnClearHistory.setOnClickListener(v -> showClearConfirmationDialog());
    }

    private void observeViewModel() {
        viewModel.getStoresMap().observe(getViewLifecycleOwner(), storesMap ->
                adapter.setStoreMap(storesMap)
        );

        viewModel.getHistory().observe(getViewLifecycleOwner(), list -> {
            boolean isEmpty = list == null || list.isEmpty();
            binding.layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.btnClearHistory.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            adapter.submitList(list);
        });
    }

    private void showClearConfirmationDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.history_clear_confirm_title)
                .setMessage(R.string.history_clear_confirm_message)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> viewModel.clearAllHistory())
                .setNegativeButton(R.string.watchlist_target_cancel, null)
                .show();
    }

    private void navigateToDetail(HistoryEntity item) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_GAME_ID, item.getGameId());
        args.putString(Constants.ARG_GAME_TITLE, item.getTitle());
        args.putString(Constants.ARG_GAME_THUMB, item.getThumb());
        args.putString(Constants.ARG_DEAL_ID, item.getDealId());

        Navigation.findNavController(requireView()).navigate(R.id.action_history_to_detail, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
