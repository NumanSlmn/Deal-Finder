package com.example.dealfinder.ui.watchlist;

import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dealfinder.R;
import com.example.dealfinder.data.local.WatchlistEntity;
import com.example.dealfinder.databinding.DialogTargetPriceBinding;
import com.example.dealfinder.databinding.FragmentWatchlistBinding;
import com.example.dealfinder.util.Constants;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

/**
 * Room veritabanındaki takip edilen oyunları gösteren, kaydırarak silme (ItemTouchHelper)
 * ve hedef fiyat belirleme özellikleri sunan Takip Listesi ekranı.
 */
public class WatchlistFragment extends Fragment {

    private FragmentWatchlistBinding binding;
    private WatchlistViewModel viewModel;
    private WatchlistAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentWatchlistBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(WatchlistViewModel.class);

        setupRecyclerView();
        setupSwipeToDelete();
        observeViewModel();
    }

    private void setupRecyclerView() {
        adapter = new WatchlistAdapter(new WatchlistAdapter.OnWatchlistActionListener() {
            @Override
            public void onItemClick(WatchlistEntity item) {
                navigateToDetail(item);
            }

            @Override
            public void onTargetPriceClick(WatchlistEntity item) {
                showTargetPriceDialog(item);
            }
        });

        binding.rvWatchlist.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvWatchlist.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refreshPricesNow());
        binding.btnCheckPricesNow.setOnClickListener(v -> {
            Toast.makeText(requireContext(), R.string.watchlist_checking, Toast.LENGTH_SHORT).show();
            viewModel.refreshPricesNow();
        });
    }

    /**
     * Sola veya sağa kaydırarak takip listesinden silme ve Geri Al (Undo) Snackbar desteği.
     */
    private void setupSwipeToDelete() {
        ColorDrawable deleteBg = new ColorDrawable(
                ContextCompat.getColor(requireContext(), R.color.delete_swipe_bg)
        );
        Drawable deleteIcon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_delete);

        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(
                0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT
        ) {
            @Override
            public boolean onMove(
                    @NonNull RecyclerView recyclerView,
                    @NonNull RecyclerView.ViewHolder viewHolder,
                    @NonNull RecyclerView.ViewHolder target
            ) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) {
                    return;
                }
                WatchlistEntity deletedItem = adapter.getItemAt(position);
                viewModel.removeItem(deletedItem);

                Snackbar.make(
                        binding.getRoot(),
                        getString(R.string.watchlist_removed_snackbar, deletedItem.getTitle()),
                        Snackbar.LENGTH_LONG
                ).setAction(R.string.action_undo, v -> viewModel.restoreItem(deletedItem)).show();
            }

            @Override
            public void onChildDraw(
                    @NonNull Canvas c,
                    @NonNull RecyclerView recyclerView,
                    @NonNull RecyclerView.ViewHolder viewHolder,
                    float dX,
                    float dY,
                    int actionState,
                    boolean isCurrentlyActive
            ) {
                View itemView = viewHolder.itemView;
                if (dX > 0) {
                    deleteBg.setBounds(itemView.getLeft(), itemView.getTop(),
                            itemView.getLeft() + (int) dX, itemView.getBottom());
                } else if (dX < 0) {
                    deleteBg.setBounds(itemView.getRight() + (int) dX, itemView.getTop(),
                            itemView.getRight(), itemView.getBottom());
                } else {
                    deleteBg.setBounds(0, 0, 0, 0);
                }
                deleteBg.draw(c);

                if (deleteIcon != null && Math.abs(dX) > 48) {
                    int iconSize = deleteIcon.getIntrinsicHeight();
                    int iconMargin = (itemView.getHeight() - iconSize) / 2;
                    int iconTop = itemView.getTop() + iconMargin;
                    int iconBottom = iconTop + iconSize;
                    if (dX > 0) {
                        int iconLeft = itemView.getLeft() + iconMargin;
                        deleteIcon.setBounds(iconLeft, iconTop, iconLeft + iconSize, iconBottom);
                    } else {
                        int iconRight = itemView.getRight() - iconMargin;
                        deleteIcon.setBounds(iconRight - iconSize, iconTop, iconRight, iconBottom);
                    }
                    deleteIcon.setTint(ContextCompat.getColor(requireContext(), android.R.color.white));
                    deleteIcon.draw(c);
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        };

        new ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.rvWatchlist);
    }

    private void observeViewModel() {
        viewModel.getWatchlist().observe(getViewLifecycleOwner(), items -> {
            boolean isEmpty = items == null || items.isEmpty();
            binding.layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.watchlistHeader.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            adapter.submitList(items);
        });

        viewModel.isRefreshing().observe(getViewLifecycleOwner(), isRefreshing -> {
            boolean refreshing = Boolean.TRUE.equals(isRefreshing);
            if (!refreshing && binding.swipeRefresh.isRefreshing()) {
                Toast.makeText(requireContext(), R.string.watchlist_checked_done, Toast.LENGTH_SHORT).show();
            }
            binding.swipeRefresh.setRefreshing(refreshing);
            binding.btnCheckPricesNow.setEnabled(!refreshing);
        });
    }

    /**
     * Kullanıcıdan opsiyonel hedef fiyat alan Material dialog penceresi.
     */
    private void showTargetPriceDialog(WatchlistEntity item) {
        DialogTargetPriceBinding dialogBinding = DialogTargetPriceBinding.inflate(getLayoutInflater());
        if (item.getTargetPrice() != null) {
            dialogBinding.etTargetPrice.setText(String.format(Locale.US, "%.2f", item.getTargetPrice()));
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.watchlist_target_dialog_title)
                .setView(dialogBinding.getRoot())
                .setPositiveButton(R.string.watchlist_target_save, (dialog, which) -> {
                    String input = dialogBinding.etTargetPrice.getText() != null
                            ? dialogBinding.etTargetPrice.getText().toString().trim()
                            : "";
                    if (input.isEmpty()) {
                        viewModel.updateTargetPrice(item.getGameId(), null);
                        return;
                    }
                    try {
                        double value = Double.parseDouble(input.replace(',', '.'));
                        if (value < 0) {
                            Toast.makeText(requireContext(), R.string.watchlist_target_invalid, Toast.LENGTH_SHORT).show();
                        } else {
                            viewModel.updateTargetPrice(item.getGameId(), value);
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), R.string.watchlist_target_invalid, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNeutralButton(R.string.watchlist_target_clear, (dialog, which) ->
                        viewModel.updateTargetPrice(item.getGameId(), null)
                )
                .setNegativeButton(R.string.watchlist_target_cancel, null)
                .show();
    }

    private void navigateToDetail(WatchlistEntity item) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_GAME_ID, item.getGameId());
        args.putString(Constants.ARG_GAME_TITLE, item.getTitle());
        args.putString(Constants.ARG_GAME_THUMB, item.getThumb());
        args.putString(Constants.ARG_DEAL_ID, item.getCheapestDealId());

        Navigation.findNavController(requireView()).navigate(R.id.action_watchlist_to_detail, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
