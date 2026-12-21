package com.example.dealfinder.data.remote;

import com.example.dealfinder.data.model.Deal;
import com.example.dealfinder.data.model.DealLookup;
import com.example.dealfinder.data.model.GameInfo;
import com.example.dealfinder.data.model.GameSearchResult;
import com.example.dealfinder.data.model.Store;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;

/**
 * CheapShark REST API (v1.0) uç noktalarını tanımlayan Retrofit arayüzü.
 */
public interface ApiService {

    /**
     * İndirimli veya ücretsiz oyun fırsatlarını getirir.
     * storeID veya upperPrice null gönderilirse ilgili filtre uygulanmaz.
     */
    @GET("deals")
    Call<List<Deal>> getDeals(
            @Header("Cache-Control") String cacheControl,
            @Query("storeID") String storeId,
            @Query("upperPrice") Integer upperPrice,
            @Query("pageSize") int pageSize,
            @Query("sortBy") String sortBy,
            @Query("onSale") int onSale
    );

    /**
     * CheapShark tarafından desteklenen tüm dijital mağazaların listesini getirir.
     */
    @GET("stores")
    Call<List<Store>> getStores();

    /**
     * Oyun adına göre arama yapar ve en ucuz fiyatları döndürür.
     */
    @GET("games")
    Call<List<GameSearchResult>> searchGames(
            @Query("title") String title
    );

    /**
     * Belirli bir oyunun (gameID) tüm mağazalardaki güncel fiyatlarını ve tarihi en düşük fiyatını getirir.
     */
    @GET("games")
    Call<GameInfo> getGameInfo(
            @Query("id") String gameId
    );

    /**
     * Belirli bir fırsatın (dealID) Metacritic ve Steam puanı dahil detay bilgisini getirir.
     * CheapShark dealID değeri hazır URL-encoded geldiği için encoded = true kullanılır.
     */
    @GET("deals")
    Call<DealLookup> getDealLookup(
            @Query(value = "id", encoded = true) String dealId
    );
}
