package com.example.dealfinder.data.model;

import com.example.dealfinder.util.PriceFormatter;
import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/**
 * CheapShark /games?id={gameID} endpoint'inden dönen detaylı oyun ve
 * tüm mağazalardaki güncel fiyat listesi modeli.
 */
public class GameInfo {

    @SerializedName("info")
    private Info info;

    @SerializedName("cheapestPriceEver")
    private CheapestPriceEver cheapestPriceEver;

    @SerializedName("deals")
    private List<GameDeal> deals;

    public Info getInfo() {
        return info;
    }

    public CheapestPriceEver getCheapestPriceEver() {
        return cheapestPriceEver;
    }

    public List<GameDeal> getDeals() {
        return deals != null ? deals : Collections.emptyList();
    }

    /**
     * Oyunun şu anki tüm mağazalar içindeki en ucuz fırsatını döndürür.
     */
    public GameDeal getCheapestCurrentDeal() {
        if (deals == null || deals.isEmpty()) {
            return null;
        }
        GameDeal cheapest = deals.get(0);
        for (GameDeal deal : deals) {
            if (deal.getPriceValue() < cheapest.getPriceValue()) {
                cheapest = deal;
            }
        }
        return cheapest;
    }

    /**
     * Oyunun temel başlık ve görsel bilgisi.
     */
    public static class Info {

        @SerializedName("title")
        private String title;

        @SerializedName("steamAppID")
        private String steamAppID;

        @SerializedName("thumb")
        private String thumb;

        public String getTitle() {
            return title != null ? title : "";
        }

        public String getSteamAppID() {
            return steamAppID;
        }

        public String getThumb() {
            return thumb;
        }
    }

    /**
     * Oyunun şimdiye kadar gördüğü en düşük fiyat bilgisi.
     */
    public static class CheapestPriceEver {

        @SerializedName("price")
        private String price;

        @SerializedName("date")
        private long date;

        public String getPrice() {
            return price;
        }

        public double getPriceValue() {
            return PriceFormatter.parseDoubleSafe(price);
        }

        public long getDate() {
            return date;
        }
    }

    /**
     * Oyunun belirli bir mağazadaki güncel fiyat satırı.
     */
    public static class GameDeal {

        @SerializedName("storeID")
        private String storeID;

        @SerializedName("dealID")
        private String dealID;

        @SerializedName("price")
        private String price;

        @SerializedName("retailPrice")
        private String retailPrice;

        @SerializedName("savings")
        private String savings;

        public String getStoreID() {
            return storeID != null ? storeID : "";
        }

        public String getDealID() {
            return dealID != null ? dealID : "";
        }

        public String getPrice() {
            return price;
        }

        public String getRetailPrice() {
            return retailPrice;
        }

        public String getSavings() {
            return savings;
        }

        public double getPriceValue() {
            return PriceFormatter.parseDoubleSafe(price);
        }

        public double getRetailPriceValue() {
            return PriceFormatter.parseDoubleSafe(retailPrice);
        }

        public double getSavingsValue() {
            return PriceFormatter.parseDoubleSafe(savings);
        }
    }
}
