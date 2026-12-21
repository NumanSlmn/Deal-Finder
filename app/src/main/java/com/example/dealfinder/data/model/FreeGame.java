package com.example.dealfinder.data.model;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

/**
 * FreeToGame API'sinden gelen, sürekli ücretsiz (free-to-play) bir PC oyunu.
 * Örn. Valorant, Counter-Strike 2, Warframe. CheapShark bu oyunları listelemez
 * çünkü fiyatları ve dolayısıyla indirimleri yoktur.
 */
public class FreeGame {

    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title;

    @SerializedName("thumbnail")
    private String thumbnail;

    @SerializedName("short_description")
    private String shortDescription;

    @SerializedName("game_url")
    private String gameUrl;

    @SerializedName("genre")
    private String genre;

    @SerializedName("publisher")
    private String publisher;

    @SerializedName("developer")
    private String developer;

    public int getId() {
        return id;
    }

    @Nullable
    public String getTitle() {
        return title;
    }

    @Nullable
    public String getThumbnail() {
        return thumbnail;
    }

    @Nullable
    public String getShortDescription() {
        return shortDescription;
    }

    /** Oyunun resmi sitesine yönlendiren FreeToGame bağlantısı. */
    @Nullable
    public String getGameUrl() {
        return gameUrl;
    }

    @Nullable
    public String getGenre() {
        return genre;
    }

    @Nullable
    public String getPublisher() {
        return publisher;
    }

    @Nullable
    public String getDeveloper() {
        return developer;
    }
}
