package com.example.dealfinder.ui.history;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.dealfinder.util.ImageUrls;
import com.example.dealfinder.R;
import com.example.dealfinder.data.local.HistoryEntity;
import com.example.dealfinder.data.model.Store;
import com.example.dealfinder.databinding.ItemHistoryBinding;
import com.example.dealfinder.util.PriceFormatter;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Geçmiş fiyat düşüşü bildirimlerini RecyclerView içinde gösteren adaptör.
 */
public class HistoryAdapter extends ListAdapter<HistoryEntity, HistoryAdapter.HistoryViewHolder> {

    public interface OnHistoryClickListener {
        void onHistoryClick(HistoryEntity item);
    }

    private final OnHistoryClickListener clickListener;
    private Map<String, Store> storeMap = Collections.emptyMap();

    public HistoryAdapter(OnHistoryClickListener clickListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
    }

    public void setStoreMap(Map<String, Store> storeMap) {
        this.storeMap = storeMap != null ? storeMap : Collections.emptyMap();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHistoryBinding binding = ItemHistoryBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new HistoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        holder.bind(getItem(position), storeMap, clickListener);
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {

        private final ItemHistoryBinding binding;

        HistoryViewHolder(ItemHistoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(HistoryEntity item, Map<String, Store> storeMap, OnHistoryClickListener listener) {
            Context context = binding.getRoot().getContext();

            Glide.with(binding.ivGameThumb)
                    .load(ImageUrls.forList(item.getThumb()))
                    .placeholder(R.drawable.ic_placeholder_game)
                    .error(R.drawable.ic_placeholder_game)
                    .centerCrop()
                    .into(binding.ivGameThumb);

            binding.tvTitle.setText(item.getTitle());

            String oldPriceStr = PriceFormatter.formatPrice(context, item.getOldPrice());
            String newPriceStr = PriceFormatter.formatPrice(context, item.getNewPrice());
            binding.tvPriceChange.setText(
                    context.getString(R.string.history_price_change, oldPriceStr, newPriceStr)
            );

            String dateStr = PriceFormatter.formatDateTime(item.getNotifiedAt());
            Store store = item.getStoreId() != null ? storeMap.get(item.getStoreId()) : null;
            if (store != null) {
                binding.tvTimestamp.setText(store.getStoreName() + " · " + dateStr);
            } else {
                binding.tvTimestamp.setText(dateStr);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onHistoryClick(item);
                }
            });
        }
    }

    private static final DiffUtil.ItemCallback<HistoryEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<HistoryEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull HistoryEntity oldItem, @NonNull HistoryEntity newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull HistoryEntity oldItem, @NonNull HistoryEntity newItem) {
                    return oldItem.getNotifiedAt() == newItem.getNotifiedAt()
                            && Double.compare(oldItem.getNewPrice(), newItem.getNewPrice()) == 0
                            && Objects.equals(oldItem.getTitle(), newItem.getTitle());
                }
            };
}
