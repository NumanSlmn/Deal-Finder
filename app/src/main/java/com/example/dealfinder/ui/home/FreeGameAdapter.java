package com.example.dealfinder.ui.home;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.dealfinder.R;
import com.example.dealfinder.data.model.FreeGame;
import com.example.dealfinder.databinding.ItemDealBinding;

import java.util.Objects;

/**
 * "Ücretsiz Oyunlar" listesini, fırsat kartlarıyla aynı neon tasarımda gösterir.
 * Fiyat yerine "ÜCRETSİZ", mağaza yerine yayıncı, Metacritic yerine tür yazılır.
 */
public class FreeGameAdapter extends ListAdapter<FreeGame, FreeGameAdapter.FreeGameViewHolder> {

    public interface OnFreeGameClickListener {
        void onFreeGameClick(FreeGame game);
    }

    private final OnFreeGameClickListener clickListener;

    public FreeGameAdapter(OnFreeGameClickListener clickListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public FreeGameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDealBinding binding = ItemDealBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new FreeGameViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FreeGameViewHolder holder, int position) {
        holder.bind(getItem(position), clickListener);
    }

    static class FreeGameViewHolder extends RecyclerView.ViewHolder {
        private final ItemDealBinding binding;

        FreeGameViewHolder(@NonNull ItemDealBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(FreeGame game, OnFreeGameClickListener listener) {
            Context context = binding.getRoot().getContext();

            Glide.with(binding.ivGameThumb)
                    .load(game.getThumbnail())
                    .placeholder(R.drawable.ic_placeholder_game)
                    .error(R.drawable.ic_placeholder_game)
                    .centerCrop()
                    .into(binding.ivGameThumb);

            binding.tvTitle.setText(game.getTitle());

            // Sol üst: ÜCRETSİZ rozeti (turkuaz)
            binding.tvDiscountBadge.setVisibility(View.VISIBLE);
            binding.tvDiscountBadge.setText(R.string.label_free);
            setBadgeColor(binding.tvDiscountBadge, ContextCompat.getColor(context, R.color.free_badge_bg));

            // Sağ üst: tür rozeti (mor)
            String genre = game.getGenre();
            if (genre != null && !genre.trim().isEmpty()) {
                binding.tvMetacritic.setVisibility(View.VISIBLE);
                binding.tvMetacritic.setText(genre.trim());
                setBadgeColor(binding.tvMetacritic, ContextCompat.getColor(context, R.color.neon_purple));
            } else {
                binding.tvMetacritic.setVisibility(View.GONE);
            }

            // Alt şerit: yayıncı ve "Ücretsiz" fiyat
            binding.ivStoreIcon.setVisibility(View.GONE);
            String publisher = game.getPublisher() != null ? game.getPublisher() : game.getDeveloper();
            binding.tvStoreName.setText(publisher != null ? publisher : "");
            binding.tvNormalPrice.setVisibility(View.GONE);
            binding.tvSalePrice.setText(R.string.free_to_play_price);

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFreeGameClick(game);
                }
            });
        }

        private void setBadgeColor(View view, int color) {
            Drawable background = view.getBackground();
            if (background != null) {
                Drawable mutated = background.mutate();
                if (mutated instanceof GradientDrawable) {
                    ((GradientDrawable) mutated).setColor(color);
                }
            }
        }
    }

    private static final DiffUtil.ItemCallback<FreeGame> DIFF_CALLBACK = new DiffUtil.ItemCallback<FreeGame>() {
        @Override
        public boolean areItemsTheSame(@NonNull FreeGame oldItem, @NonNull FreeGame newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull FreeGame oldItem, @NonNull FreeGame newItem) {
            return Objects.equals(oldItem.getTitle(), newItem.getTitle())
                    && Objects.equals(oldItem.getThumbnail(), newItem.getThumbnail());
        }
    };
}
