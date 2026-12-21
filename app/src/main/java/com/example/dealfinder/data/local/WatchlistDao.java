package com.example.dealfinder.data.local;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * Takip listesi (watchlist) ve fiyat düşüşü geçmişi (price_history) tabloları için
 * Room veri erişim arayüzü (DAO).
 */
@Dao
public interface WatchlistDao {

    // --- Takip Listesi İşlemleri ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertWatchlistItem(WatchlistEntity item);

    @Delete
    void deleteWatchlistItem(WatchlistEntity item);

    @Query("DELETE FROM watchlist WHERE game_id = :gameId")
    void deleteByGameId(String gameId);

    @Query("SELECT * FROM watchlist ORDER BY added_at DESC")
    LiveData<List<WatchlistEntity>> getAllWatchlistLive();

    /** WorkManager arka plan işçisi tarafından senkron okuma için kullanılır. */
    @Query("SELECT * FROM watchlist ORDER BY added_at DESC")
    List<WatchlistEntity> getAllWatchlistSync();

    @Query("SELECT * FROM watchlist WHERE game_id = :gameId LIMIT 1")
    LiveData<WatchlistEntity> getWatchlistItemByIdLive(String gameId);

    /** Arka plan thread'inde tek kaydı senkron okur; yoksa null. */
    @Query("SELECT * FROM watchlist WHERE game_id = :gameId LIMIT 1")
    WatchlistEntity getWatchlistItemByIdSync(String gameId);

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE game_id = :gameId)")
    LiveData<Boolean> isGameInWatchlistLive(String gameId);

    @Query("UPDATE watchlist SET target_price = :targetPrice WHERE game_id = :gameId")
    void updateTargetPrice(String gameId, @Nullable Double targetPrice);

    @Query("UPDATE watchlist SET current_price = :currentPrice, cheapest_deal_id = :dealId, store_id = :storeId, last_checked_at = :checkedAt WHERE game_id = :gameId")
    void updateCurrentPrice(
            String gameId,
            double currentPrice,
            @Nullable String dealId,
            @Nullable String storeId,
            long checkedAt
    );

    // --- Bildirim Geçmişi İşlemleri ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertHistoryItem(HistoryEntity history);

    @Query("SELECT * FROM price_history ORDER BY notified_at DESC")
    LiveData<List<HistoryEntity>> getAllHistoryLive();

    @Query("DELETE FROM price_history")
    void clearAllHistory();
}
