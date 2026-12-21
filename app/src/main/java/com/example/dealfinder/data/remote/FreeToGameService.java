package com.example.dealfinder.data.remote;

import com.example.dealfinder.data.model.FreeGame;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * FreeToGame API (https://www.freetogame.com/api-doc): ücretsiz PC oyunlarının listesi.
 * Ücretsizdir, API anahtarı gerektirmez; kullanımda kaynak olarak FreeToGame anılmalıdır.
 */
public interface FreeToGameService {

    /**
     * @param platform "pc"
     * @param sortBy   "popularity", "release-date", "alphabetical" veya "relevance"
     */
    @GET("games")
    Call<List<FreeGame>> getGames(
            @Query("platform") String platform,
            @Query("sort-by") String sortBy
    );

    /** Tek oyunun ayrıntıları (uzun açıklama, sistem gereksinimleri). */
    @GET("game")
    Call<FreeGame> getGame(@Query("id") int id);
}
