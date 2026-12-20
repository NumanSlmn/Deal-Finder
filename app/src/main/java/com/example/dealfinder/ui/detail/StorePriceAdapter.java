package com.example.dealfinder.ui.detail;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.dealfinder.R;
import com.example.dealfinder.data.model.GameInfo;
import com.example.dealfinder.data.model.Store;
import com.example.dealfinder.databinding.ItemStorePriceBinding;
import com.example.dealfinder.util.PriceFormatter;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Oyun detay ekranında ilgili oyunun tüm mağazalardaki güncel fiyatlarını listeleyen adaptör.
 */
public class StorePriceAdapter extends ListAdapter<GameInfo.GameDeal, StorePriceAdapter.StorePriceViewHolder> {

    public interface OnBuyClickListener {
        void onBuyClick(GameInfo.GameDeal deal);
    }

    private final OnBuyClickListener buyClickListener;
    private Map<String, Store> storeMap = Collections.emptyMap();

    public StorePriceAdapter(OnBuyClickListener buyClickListener) {
        super(DIFF_CALLBACK);
        this.buyClickListener = buyClickListener;
    }

    public void setStoreMap(Map<String, Store> storeMap) {
        this.storeMap = storeMap != null ? storeMap : Collections.emptyMap();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StorePriceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStorePriceBinding binding = ItemStorePriceBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new StorePriceViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StorePriceViewHolder holder, int position) {
        holder.bind(getItem(position), storeMap, buyClickListener);
    }

    static class StorePriceViewHolder extends RecyclerView.ViewHolder {

        private final ItemStorePriceBinding binding;

        StorePriceViewHolder(ItemStorePriceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(GameInfo.GameDeal deal, Map<String, Store> storeMap, OnBuyClickListener listener) {
            Context context = binding.getRoot().getContext();

            // Mağaza adı ve logosu
            Store store = storeMap.get(deal.getStoreID());
            if (store != null) {
                binding.tvStoreName.setText(store.getStoreName());
                String imageUrl = store.getFullLogoUrl() != null ? store.getFullLogoUrl() : store.getFullIconUrl();
                if (imageUrl != null) {
                    binding.ivStoreLogo.setVisibility(View.VISIBLE);
                    Glide.with(binding.ivStoreLogo)
                            .load(imageUrl)
                            .into(binding.ivStoreLogo);
                } else {
                    binding.ivStoreLogo.setVisibility(View.INVISIBLE);
                }
            } else {
                binding.tvStoreName.setText(context.getString(R.string.detail_store_unknown, deal.getStoreID()));
                binding.ivStoreLogo.setVisibility(View.INVISIBLE);
            }

            // Normal fiyat ve indirimli fiyat
            double price = deal.getPriceValue();
            double retail = deal.getRetailPriceValue();
            if (retail > price + 0.001) {
                binding.tvRetailPrice.setVisibility(View.VISIBLE);
                binding.tvRetailPrice.setText(PriceFormatter.formatPriceExact(retail));
                binding.tvRetailPrice.setPaintFlags(
                        binding.tvRetailPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
                );
            } else {
                binding.tvRetailPrice.setVisibility(View.GONE);
            }

            binding.tvStorePrice.setText(PriceFormatter.formatPrice(context, price));

            double savings = deal.getSavingsValue();
            if (savings >= 1.0) {
                binding.tvStoreDiscount.setVisibility(View.VISIBLE);
                binding.tvStoreDiscount.setText(PriceFormatter.formatDiscount(context, savings));
            } else {
                binding.tvStoreDiscount.setVisibility(View.GONE);
            }

            binding.btnBuyStore.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBuyClick(deal);
                }
            });
        }
    }

    private static final DiffUtil.ItemCallback<GameInfo.GameDeal> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<GameInfo.GameDeal>() {
                @Override
                public boolean areItemsTheSame(@NonNull GameInfo.GameDeal oldItem, @NonNull GameInfo.GameDeal newItem) {
                    return Objects.equals(oldItem.getDealID(), newItem.getDealID());
                }

                @Override
                public boolean areContentsTheSame(@NonNull GameInfo.GameDeal oldItem, @NonNull GameInfo.GameDeal newItem) {
                    return Objects.equals(oldItem.getPrice(), newItem.getPrice())
                            && Objects.equals(oldItem.getStoreID(), newItem.getStoreID());
                }
            };
}
