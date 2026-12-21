package com.example.dealfinder.util;

/**
 * Uygulama genelinde kullanılan API, mağaza, bildirim ve navigasyon sabitleri.
 */
public final class Constants {

    private Constants() {
        // Sabit sınıfından nesne üretilmesini engelle
    }

    // CheapShark API adresleri
    public static final String BASE_URL = "https://www.cheapshark.com/api/1.0/";

    /** Ücretsiz (free-to-play) PC oyunları kaynağı; anahtar gerektirmez. */
    public static final String FREETOGAME_BASE_URL = "https://www.freetogame.com/api/";
    public static final String FREETOGAME_PLATFORM_PC = "pc";
    public static final String FREETOGAME_SORT_POPULARITY = "popularity";
    public static final String CHEAPSHARK_WEB_BASE = "https://www.cheapshark.com";
    public static final String REDIRECT_URL_PREFIX = "https://www.cheapshark.com/redirect?dealID=";

    // CheapShark mağaza kimlikleri
    public static final String STORE_ID_STEAM = "1";
    public static final String STORE_ID_GOG = "7";
    public static final String STORE_ID_EPIC = "25";

    // Varsayılan fırsat sorgu parametreleri
    public static final int DEFAULT_PAGE_SIZE = 60;
    public static final String SORT_BY_SAVINGS = "Savings";
    public static final int ON_SALE_FLAG = 1;

    // WorkManager ve Bildirim sabitleri
    public static final String PRICE_CHECK_WORK_NAME = "dealfinder_periodic_price_check";
    public static final long PRICE_CHECK_INTERVAL_HOURS = 6L;
    public static final String NOTIFICATION_CHANNEL_ID = "dealfinder_price_drops";

    // Fragment arası veri aktarımı (Bundle) anahtarları
    public static final String ARG_GAME_ID = "arg_game_id";
    public static final String ARG_GAME_TITLE = "arg_game_title";
    public static final String ARG_GAME_THUMB = "arg_game_thumb";
    public static final String ARG_DEAL_ID = "arg_deal_id";
    public static final String ARG_METACRITIC_SCORE = "arg_metacritic_score";
    public static final String ARG_STEAM_RATING_TEXT = "arg_steam_rating_text";
    public static final String ARG_STEAM_RATING_PERCENT = "arg_steam_rating_percent";
}
