package com.example.dealfinder.ui.search;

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
import com.example.dealfinder.data.model.GameSearchResult;
import com.example.dealfinder.databinding.ItemSearchGameBinding;
import com.example.dealfinder.util.PriceFormatter;

import java.util.Objects;

/**
 * Arama ekranındaki oyun sonuçlarını ve en ucuz fiyatlarını listeleyen adaptör.
 */
public class SearchAdapter extends ListAdapter<GameSearchResult, SearchAdapter.SearchViewHolder> {

    public interface OnGameClickListener {
        void onGameClick(GameSearchResult game);
    }

    private final OnGameClickListener clickListener;

    public SearchAdapter(OnGameClickListener clickListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public SearchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSearchGameBinding binding = ItemSearchGameBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new SearchViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchViewHolder holder, int position) {
        holder.bind(getItem(position), clickListener);
    }

    static class SearchViewHolder extends RecyclerView.ViewHolder {

        private final ItemSearchGameBinding binding;

        SearchViewHolder(ItemSearchGameBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(GameSearchResult game, OnGameClickListener listener) {
            Context context = binding.getRoot().getContext();

            Glide.with(binding.ivGameThumb)
                    .load(ImageUrls.forList(game.getThumb()))
                    .placeholder(R.drawable.ic_placeholder_game)
                    .error(R.drawable.ic_placeholder_game)
                    .centerCrop()
                    .into(binding.ivGameThumb);

            binding.tvGameTitle.setText(game.getTitle());

            if (game.isFreeToPlay()) {
                // Sürekli ücretsiz oyun: fiyat yerine "Ücretsiz · Tür"
                String genre = game.getFreeGameGenre();
                String label = context.getString(R.string.free_to_play_price);
                binding.tvCheapestPrice.setText(genre != null && !genre.trim().isEmpty()
                        ? label + " · " + genre.trim()
                        : label);
            } else {
                String cheapestText = PriceFormatter.formatPrice(context, game.getCheapestPriceValue());
                binding.tvCheapestPrice.setText(context.getString(R.string.search_cheapest_label, cheapestText));
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onGameClick(game);
                }
            });
        }
    }

    private static final DiffUtil.ItemCallback<GameSearchResult> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<GameSearchResult>() {
                @Override
                public boolean areItemsTheSame(@NonNull GameSearchResult oldItem, @NonNull GameSearchResult newItem) {
                    return Objects.equals(oldItem.getGameID(), newItem.getGameID());
                }

                @Override
                public boolean areContentsTheSame(@NonNull GameSearchResult oldItem, @NonNull GameSearchResult newItem) {
                    return Objects.equals(oldItem.getTitle(), newItem.getTitle())
                            && Objects.equals(oldItem.getCheapest(), newItem.getCheapest());
                }
            };
}
