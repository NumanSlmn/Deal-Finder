package com.example.dealfinder.util;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.dealfinder.data.model.FreeGame;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Arama sorgularını FreeToGame'in ücretsiz oyun listesinde eşleştirir.
 * FreeToGame'de arama ucu olmadığı için liste bir kez indirilir, burada süzülür.
 * Eşleşme kelime başından yapılır ve tire/iki nokta gibi işaretler yok sayılır:
 * "counter strike 2" → "Counter-Strike 2", "valo" → "VALORANT".
 */
public final class FreeGameMatcher {

    public static final int MAX_RESULTS = 8;
    /** Bitişik yazım eşleşmesi ("counterstrike") için en kısa sorgu uzunluğu. */
    private static final int MIN_COMPACT_LENGTH = 4;

    private FreeGameMatcher() {
    }

    /**
     * Sorgulardan herhangi birine uyan oyunları listenin (popülerlik) sırasıyla döndürür.
     */
    @NonNull
    public static List<FreeGame> match(@Nullable List<FreeGame> games, @NonNull List<String> queries) {
        List<FreeGame> result = new ArrayList<>();
        if (games == null || games.isEmpty()) {
            return result;
        }
        List<String> keys = new ArrayList<>();
        for (String q : queries) {
            String key = key(q);
            if (!key.isEmpty() && !keys.contains(key)) {
                keys.add(key);
            }
        }
        if (keys.isEmpty()) {
            return result;
        }
        for (FreeGame game : games) {
            if (matchesAny(game.getTitle(), keys)) {
                result.add(game);
                if (result.size() >= MAX_RESULTS) {
                    break;
                }
            }
        }
        return result;
    }

    static boolean matchesAny(@Nullable String title, List<String> queryKeys) {
        String titleKey = key(title);
        if (titleKey.isEmpty()) {
            return false;
        }
        String spaced = " " + titleKey;
        String compactTitle = titleKey.replace(" ", "");
        for (String q : queryKeys) {
            if (spaced.contains(" " + q)) {
                return true;
            }
            String compactQuery = q.replace(" ", "");
            if (compactQuery.length() >= MIN_COMPACT_LENGTH && compactTitle.startsWith(compactQuery)) {
                return true;
            }
        }
        return false;
    }

    /** Küçük harf, Türkçe ı/İ düzeltmesi; harf/rakam dışı her şey boşluk. */
    @NonNull
    static String key(@Nullable String text) {
        if (text == null) {
            return "";
        }
        String lower = text.toLowerCase(Locale.ROOT).replace("i\u0307", "i").replace('ı', 'i');
        return lower.replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }
}
