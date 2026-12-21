package com.example.dealfinder.ui.watchlist;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.dealfinder.util.ImageUrls;
import com.example.dealfinder.R;
import com.example.dealfinder.data.local.WatchlistEntity;
import com.example.dealfinder.databinding.ItemWatchlistBinding;
import com.example.dealfinder.util.PriceFormatter;

import java.util.Objects;

/**
 * Takip listesindeki oyunları, eklendiği fiyat / güncel fiyat karşılaştırması ve
 * hedef fiyat çipi ile birlikte gösteren adaptör.
 */
public class WatchlistAdapter extends ListAdapter<WatchlistEntity, WatchlistAdapter.WatchlistViewHolder> {

    public interface OnWatchlistActionListener {
        void onItemClick(WatchlistEntity item);

        void onTargetPriceClick(WatchlistEntity item);
    }

    private final OnWatchlistActionListener listener;

    public WatchlistAdapter(OnWatchlistActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public WatchlistEntity getItemAt(int position) {
        return getItem(position);
    }

    @NonNull
    @Override
    public WatchlistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemWatchlistBinding binding = ItemWatchlistBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new WatchlistViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull WatchlistViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class WatchlistViewHolder extends RecyclerView.ViewHolder {

        private final ItemWatchlistBinding binding;

        WatchlistViewHolder(ItemWatchlistBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(WatchlistEntity item, OnWatchlistActionListener listener) {
            Context context = binding.getRoot().getContext();

            Glide.with(binding.ivGameThumb)
                    .load(ImageUrls.forList(item.getThumb()))
                    .placeholder(R.drawable.ic_placeholder_game)
                    .error(R.drawable.ic_placeholder_game)
                    .centerCrop()
                    .into(binding.ivGameThumb);

            binding.tvTitle.setText(item.getTitle());

            String addedPriceStr = PriceFormatter.formatPrice(context, item.getAddedPrice());
            String currentPriceStr = PriceFormatter.formatPrice(context, item.getCurrentPrice());

            binding.tvAddedPrice.setText(context.getString(R.string.watchlist_added_price, addedPriceStr));
            binding.tvCurrentPrice.setText(context.getString(R.string.watchlist_current_price, currentPriceStr));

            // Fiyat eklendiği fiyattan düşükse yeşil vurgula
            if (item.getCurrentPrice() + 0.009 < item.getAddedPrice()) {
                binding.tvCurrentPrice.setTextColor(ContextCompat.getColor(context, R.color.price_new_text));
            } else {
                binding.tvCurrentPrice.setTextColor(ContextCompat.getColor(context, R.color.md_theme_onSurface));
            }

            // Opsiyonel hedef fiyat çipi
            if (item.getTargetPrice() != null) {
                String targetStr = PriceFormatter.formatPriceExact(item.getTargetPrice());
                binding.chipTargetPrice.setText(context.getString(R.string.watchlist_target_price, targetStr));
            } else {
                binding.chipTargetPrice.setText(R.string.watchlist_set_target);
            }

            binding.chipTargetPrice.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTargetPriceClick(item);
                }
            });

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });
        }
    }

    private static final DiffUtil.ItemCallback<WatchlistEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<WatchlistEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull WatchlistEntity oldItem, @NonNull WatchlistEntity newItem) {
                    return Objects.equals(oldItem.getGameId(), newItem.getGameId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull WatchlistEntity oldItem, @NonNull WatchlistEntity newItem) {
                    return Double.compare(oldItem.getCurrentPrice(), newItem.getCurrentPrice()) == 0
                            && Double.compare(oldItem.getAddedPrice(), newItem.getAddedPrice()) == 0
                            && Objects.equals(oldItem.getTargetPrice(), newItem.getTargetPrice())
                            && Objects.equals(oldItem.getTitle(), newItem.getTitle());
                }
            };
}
