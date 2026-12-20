package com.example.dealfinder.data.model;

import com.example.dealfinder.util.PriceFormatter;
import com.google.gson.annotations.SerializedName;

/**
 * CheapShark /deals endpoint'inden dönen indirimli oyun fırsatı modeli.
 */
public class Deal {

    @SerializedName("dealID")
    private String dealID;

    @SerializedName("title")
    private String title;

    @SerializedName("storeID")
    private String storeID;

    @SerializedName("gameID")
    private String gameID;

    @SerializedName("salePrice")
    private String salePrice;

    @SerializedName("normalPrice")
    private String normalPrice;

    @SerializedName("savings")
    private String savings;

    @SerializedName("metacriticScore")
    private String metacriticScore;

    @SerializedName("steamRatingText")
    private String steamRatingText;

    @SerializedName("steamRatingPercent")
    private String steamRatingPercent;

    @SerializedName("steamAppID")
    private String steamAppID;

    @SerializedName("thumb")
    private String thumb;

    @SerializedName("dealRating")
    private String dealRating;

    public String getDealID() {
        return dealID;
    }

    public String getTitle() {
        return title != null ? title : "";
    }

    public String getStoreID() {
        return storeID != null ? storeID : "";
    }

    public String getGameID() {
        return gameID != null ? gameID : "";
    }

    public String getSalePrice() {
        return salePrice;
    }

    public String getNormalPrice() {
        return normalPrice;
    }

    public String getSavings() {
        return savings;
    }

    public String getMetacriticScore() {
        return metacriticScore;
    }

    public String getSteamRatingText() {
        return steamRatingText;
    }

    public String getSteamRatingPercent() {
        return steamRatingPercent;
    }

    public String getSteamAppID() {
        return steamAppID;
    }

    public String getThumb() {
        return thumb;
    }

    public String getDealRating() {
        return dealRating;
    }

    // Sayısal dönüşüm kolaylaştırıcıları
    public double getSalePriceValue() {
        return PriceFormatter.parseDoubleSafe(salePrice);
    }

    public double getNormalPriceValue() {
        return PriceFormatter.parseDoubleSafe(normalPrice);
    }

    public double getSavingsValue() {
        return PriceFormatter.parseDoubleSafe(savings);
    }

    public int getMetacriticScoreInt() {
        return PriceFormatter.parseIntSafe(metacriticScore);
    }

    public int getSteamRatingPercentInt() {
        return PriceFormatter.parseIntSafe(steamRatingPercent);
    }

    public boolean isFree() {
        return getSalePriceValue() <= 0.001;
    }
}
