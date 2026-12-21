package com.example.dealfinder.util;

import androidx.annotation.Nullable;

/**
 * Oyun kapak görseli adreslerini, ekranda gösterilecek boyuta göre küçültür.
 *
 * Epic Games kapakları CheapShark'tan tam çözünürlükte gelir (400–700 KB),
 * Steam'inkiler ise zaten küçüktür (10–20 KB). Epic'in CDN'i boyut parametrelerini
 * desteklediği için aynı görsel ~15 kat daha küçük indirilebilir.
 */
public final class ImageUrls {

    /** Liste satırlarındaki küçük kapaklar için genişlik (piksel). */
    static final int LIST_WIDTH = 360;

    /** Detay ekranındaki büyük kapak için genişlik (piksel). */
    static final int BANNER_WIDTH = 1024;

    private static final String EPIC_CDN_HOST = "cdn1.epicgames.com/";

    private ImageUrls() {
    }

    /** Liste satırları (fırsatlar, arama, takip listesi, geçmiş) için. */
    @Nullable
    public static String forList(@Nullable String url) {
        return resize(url, LIST_WIDTH);
    }

    /** Detay ekranındaki büyük görsel için. */
    @Nullable
    public static String forBanner(@Nullable String url) {
        return resize(url, BANNER_WIDTH);
    }

    @Nullable
    static String resize(@Nullable String url, int width) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        // Yalnızca Epic CDN'i ve henüz parametre taşımayan adresler değiştirilir
        if (!url.contains(EPIC_CDN_HOST) || url.contains("?")) {
            return url;
        }
        return url + "?resize=1&w=" + width + "&quality=medium";
    }
}
