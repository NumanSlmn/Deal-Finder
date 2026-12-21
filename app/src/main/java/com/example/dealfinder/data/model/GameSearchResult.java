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

    // ---- Ücretsiz (FreeToGame) sonuçlar ----
    // transient: Gson bu alanları CheapShark cevabından okumaz/yazmaz

    /** Ücretsiz oyunsa oyunun sayfası; CheapShark sonuçlarında null. */
    private transient String freeGameUrl;
    private transient String freeGameGenre;
    private transient FreeGame freeGame;

    /**
     * FreeToGame oyununu arama listesinde gösterilecek sonuca çevirir.
     */
    public static GameSearchResult fromFreeGame(FreeGame game) {
        GameSearchResult result = new GameSearchResult();
        result.gameID = "f2p-" + game.getId();
        result.external = game.getTitle();
        result.thumb = game.getThumbnail();
        result.cheapest = "0";
        result.freeGameUrl = game.getGameUrl();
        result.freeGameGenre = game.getGenre();
        result.freeGame = game;
        return result;
    }

    /** Sürekli ücretsiz (free-to-play) oyunsa true; detay yerine oyun sayfası açılır. */
    public boolean isFreeToPlay() {
        return freeGameUrl != null || (gameID != null && gameID.startsWith("f2p-"));
    }

    public String getFreeGameUrl() {
        return freeGameUrl;
    }

    public String getFreeGameGenre() {
        return freeGameGenre;
    }

    /** Ücretsiz sonucun kaynak FreeToGame kaydı; CheapShark sonuçlarında null. */
    public FreeGame getFreeGame() {
        return freeGame;
    }
}
