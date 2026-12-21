package com.example.dealfinder.ui.home;

import android.content.Context;
import android.graphics.Paint;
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
import com.example.dealfinder.util.ImageUrls;
import com.example.dealfinder.R;
import com.example.dealfinder.data.model.Deal;
import com.example.dealfinder.data.model.Store;
import com.example.dealfinder.databinding.ItemDealBinding;
import com.example.dealfinder.util.PriceFormatter;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Ana sayfadaki indirimli ve ücretsiz oyun fırsatlarını RecyclerView içinde gösteren adaptör.
 */
public class DealAdapter extends ListAdapter<Deal, DealAdapter.DealViewHolder> {

    public interface OnDealClickListener {
        void onDealClick(Deal deal);
    }

    private final OnDealClickListener clickListener;
    private Map<String, Store> storeMap = Collections.emptyMap();

    public DealAdapter(OnDealClickListener clickListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
    }

    /**
     * Mağaza ikon ve isimlerini eşleştirmek için /stores verisini günceller.
     */
    public void setStoreMap(Map<String, Store> storeMap) {
        this.storeMap = storeMap != null ? storeMap : Collections.emptyMap();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDealBinding binding = ItemDealBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new DealViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DealViewHolder holder, int position) {
        holder.bind(getItem(position), storeMap, clickListener);
    }

    static class DealViewHolder extends RecyclerView.ViewHolder {

        private final ItemDealBinding binding;

        DealViewHolder(ItemDealBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Deal deal, Map<String, Store> storeMap, OnDealClickListener listener) {
            Context context = binding.getRoot().getContext();

            // Kapak görseli
            // Büyük kapak (Steam header.jpg); bulunamazsa özgün küçük kapağa düşülür
            Glide.with(binding.ivGameThumb)
                    .load(ImageUrls.forCard(deal.getThumb()))
                    .placeholder(R.drawable.ic_placeholder_game)
                    .error(Glide.with(binding.ivGameThumb)
                            .load(ImageUrls.forList(deal.getThumb()))
                            .error(R.drawable.ic_placeholder_game)
                            .centerCrop())
                    .centerCrop()
                    .into(binding.ivGameThumb);

            // Başlık
            binding.tvTitle.setText(deal.getTitle());

            // Eski fiyat (üstü çizili) ve yeni fiyat
            double normalPrice = deal.getNormalPriceValue();
            double salePrice = deal.getSalePriceValue();
            if (normalPrice > salePrice + 0.001) {
                binding.tvNormalPrice.setVisibility(View.VISIBLE);
                binding.tvNormalPrice.setText(PriceFormatter.formatPriceExact(normalPrice));
                binding.tvNormalPrice.setPaintFlags(
                        binding.tvNormalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
                );
            } else {
                binding.tvNormalPrice.setVisibility(View.GONE);
            }

            binding.tvSalePrice.setText(PriceFormatter.formatPrice(context, salePrice));

            // İndirim yüzdesi rozeti
            double savings = deal.getSavingsValue();
            if (deal.isFree()) {
                binding.tvDiscountBadge.setVisibility(View.VISIBLE);
                binding.tvDiscountBadge.setText(R.string.label_free);
                setBadgeColor(binding.tvDiscountBadge, ContextCompat.getColor(context, R.color.free_badge_bg));
            } else if (savings >= 1.0) {
                binding.tvDiscountBadge.setVisibility(View.VISIBLE);
                binding.tvDiscountBadge.setText(PriceFormatter.formatDiscount(context, savings));
                setBadgeColor(binding.tvDiscountBadge, ContextCompat.getColor(context, R.color.discount_badge_bg));
            } else {
                binding.tvDiscountBadge.setVisibility(View.GONE);
            }

            // Metacritic skoru (puana göre renk kodlu)
            int metacritic = deal.getMetacriticScoreInt();
            if (metacritic > 0) {
                binding.tvMetacritic.setVisibility(View.VISIBLE);
                binding.tvMetacritic.setText(context.getString(R.string.label_metacritic_format, String.valueOf(metacritic)));
                int mcColor;
                if (metacritic >= 75) {
                    mcColor = ContextCompat.getColor(context, R.color.metacritic_high);
                } else if (metacritic >= 50) {
                    mcColor = ContextCompat.getColor(context, R.color.metacritic_mid);
                } else {
                    mcColor = ContextCompat.getColor(context, R.color.metacritic_low);
                }
                setBadgeColor(binding.tvMetacritic, mcColor);
            } else {
                binding.tvMetacritic.setVisibility(View.GONE);
            }

            // Mağaza ikonu ve adı
            Store store = storeMap.get(deal.getStoreID());
            if (store != null) {
                binding.tvStoreName.setText(store.getStoreName());
                if (store.getFullIconUrl() != null) {
                    binding.ivStoreIcon.setVisibility(View.VISIBLE);
                    Glide.with(binding.ivStoreIcon)
                            .load(store.getFullIconUrl())
                            .into(binding.ivStoreIcon);
                } else {
                    binding.ivStoreIcon.setVisibility(View.GONE);
                }
            } else {
                binding.tvStoreName.setText(context.getString(R.string.detail_store_unknown, deal.getStoreID()));
                binding.ivStoreIcon.setVisibility(View.GONE);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDealClick(deal);
                }
            });
        }

        private void setBadgeColor(View view, int color) {
            if (view.getBackground() != null) {
                android.graphics.drawable.Drawable mutated = view.getBackground().mutate();
                if (mutated instanceof GradientDrawable) {
                    ((GradientDrawable) mutated).setColor(color);
                }
            }
        }
    }

    private static final DiffUtil.ItemCallback<Deal> DIFF_CALLBACK = new DiffUtil.ItemCallback<Deal>() {
        @Override
        public boolean areItemsTheSame(@NonNull Deal oldItem, @NonNull Deal newItem) {
            return Objects.equals(oldItem.getDealID(), newItem.getDealID());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Deal oldItem, @NonNull Deal newItem) {
            return Objects.equals(oldItem.getSalePrice(), newItem.getSalePrice())
                    && Objects.equals(oldItem.getSavings(), newItem.getSavings())
                    && Objects.equals(oldItem.getTitle(), newItem.getTitle());
        }
    };
}
