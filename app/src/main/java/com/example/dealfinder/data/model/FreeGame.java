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

    @SerializedName("release_date")
    private String releaseDate;

    /** Uzun açıklama: yalnızca tek oyun (/game?id=) cevabında gelir. */
    @SerializedName("description")
    private String description;

    @SerializedName("minimum_system_requirements")
    private SystemRequirements minimumSystemRequirements;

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

    /** "2020-06-02" biçiminde çıkış tarihi. */
    @Nullable
    public String getReleaseDate() {
        return releaseDate;
    }

    @Nullable
    public String getDescription() {
        return description;
    }

    @Nullable
    public SystemRequirements getMinimumSystemRequirements() {
        return minimumSystemRequirements;
    }

    /** Detay ekranına geçmek için liste kaydından kopya üretir (açıklama sonradan yüklenir). */
    public static FreeGame copyOf(int id, String title, String thumbnail, String shortDescription,
                                  String gameUrl, String genre, String publisher, String developer,
                                  String releaseDate) {
        FreeGame g = new FreeGame();
        g.id = id;
        g.title = title;
        g.thumbnail = thumbnail;
        g.shortDescription = shortDescription;
        g.gameUrl = gameUrl;
        g.genre = genre;
        g.publisher = publisher;
        g.developer = developer;
        g.releaseDate = releaseDate;
        return g;
    }

    /** FreeToGame'in verdiği en düşük sistem gereksinimleri. */
    public static class SystemRequirements {
        @SerializedName("os")
        private String os;
        @SerializedName("processor")
        private String processor;
        @SerializedName("memory")
        private String memory;
        @SerializedName("graphics")
        private String graphics;
        @SerializedName("storage")
        private String storage;

        @Nullable
        public String getOs() {
            return os;
        }

        @Nullable
        public String getProcessor() {
            return processor;
        }

        @Nullable
        public String getMemory() {
            return memory;
        }

        @Nullable
        public String getGraphics() {
            return graphics;
        }

        @Nullable
        public String getStorage() {
            return storage;
        }
    }
}
