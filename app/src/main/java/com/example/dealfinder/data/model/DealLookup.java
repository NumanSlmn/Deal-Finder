package com.example.dealfinder.data.model;

import com.example.dealfinder.util.PriceFormatter;
import com.google.gson.annotations.SerializedName;

/**
 * CheapShark /deals?id={dealID} endpoint'inden dönen fırsat detayı modeli.
 * Arama veya takip listesinden detay ekranına geçildiğinde Metacritic ve Steam
 * puanlarını tamamlamak için kullanılır.
 */
public class DealLookup {

    @SerializedName("gameInfo")
    private DealGameInfo gameInfo;

    public DealGameInfo getGameInfo() {
        return gameInfo;
    }

    public static class DealGameInfo {

        @SerializedName("storeID")
        private String storeID;

        @SerializedName("gameID")
        private String gameID;

        @SerializedName("name")
        private String name;

        @SerializedName("steamAppID")
        private String steamAppID;

        @SerializedName("salePrice")
        private String salePrice;

        @SerializedName("retailPrice")
        private String retailPrice;

        @SerializedName("steamRatingText")
        private String steamRatingText;

        @SerializedName("steamRatingPercent")
        private String steamRatingPercent;

        @SerializedName("metacriticScore")
        private String metacriticScore;

        @SerializedName("thumb")
        private String thumb;

        public String getStoreID() {
            return storeID;
        }

        public String getGameID() {
            return gameID;
        }

        public String getName() {
            return name;
        }

        public String getSteamAppID() {
            return steamAppID;
        }

        public String getSalePrice() {
            return salePrice;
        }

        public String getRetailPrice() {
            return retailPrice;
        }

        public String getSteamRatingText() {
            return steamRatingText;
        }

        public String getSteamRatingPercent() {
            return steamRatingPercent;
        }

        public String getMetacriticScore() {
            return metacriticScore;
        }

        public int getMetacriticScoreInt() {
            return PriceFormatter.parseIntSafe(metacriticScore);
        }

        public int getSteamRatingPercentInt() {
            return PriceFormatter.parseIntSafe(steamRatingPercent);
        }

        public String getThumb() {
            return thumb;
        }
    }
}
