package com.example.dealfinder.data.model;

import com.example.dealfinder.util.PriceFormatter;
import com.google.gson.annotations.SerializedName;

/**
 * CheapShark /games?title={arama} endpoint'inden dönen arama sonucu modeli.
 */
public class GameSearchResult {

    @SerializedName("gameID")
    private String gameID;

    @SerializedName("steamAppID")
    private String steamAppID;

    @SerializedName("cheapest")
    private String cheapest;

    @SerializedName("cheapestDealID")
    private String cheapestDealID;

    @SerializedName("external")
    private String external;

    @SerializedName("thumb")
    private String thumb;

    public String getGameID() {
        return gameID != null ? gameID : "";
    }

    public String getSteamAppID() {
        return steamAppID;
    }

    public String getCheapest() {
        return cheapest;
    }

    public double getCheapestPriceValue() {
        return PriceFormatter.parseDoubleSafe(cheapest);
    }

    public String getCheapestDealID() {
        return cheapestDealID;
    }

    public String getTitle() {
        return external != null ? external : "";
    }

    public String getThumb() {
        return thumb;
    }
}
