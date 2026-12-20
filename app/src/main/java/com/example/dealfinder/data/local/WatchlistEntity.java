package com.example.dealfinder.data.local;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Kullanıcının takip listesine eklediği oyunları Room veritabanında saklayan tablo varlığı.
 */
@Entity(tableName = "watchlist")
public class WatchlistEntity {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "game_id")
    private String gameId;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @Nullable
    @ColumnInfo(name = "thumb")
    private String thumb;

    /** Oyunun takip listesine eklendiği andaki fiyatı (USD). */
    @ColumnInfo(name = "added_price")
    private double addedPrice;

    /** En son kontrol edilen güncel en ucuz fiyat (USD). */
    @ColumnInfo(name = "current_price")
    private double currentPrice;

    /** Kullanıcının opsiyonel olarak belirlediği hedef fiyat (USD); null ise hedefli takip kapalıdır. */
    @Nullable
    @ColumnInfo(name = "target_price")
    private Double targetPrice;

    /** Güncel en ucuz fırsatın CheapShark dealID bilgisi. */
    @Nullable
    @ColumnInfo(name = "cheapest_deal_id")
    private String cheapestDealId;

    /** Güncel en ucuz fırsatın mağaza kimliği. */
    @Nullable
    @ColumnInfo(name = "store_id")
    private String storeId;

    /** Takibe eklendiği zaman (epoch ms). */
    @ColumnInfo(name = "added_at")
    private long addedAt;

    /** Fiyatın en son kontrol edildiği zaman (epoch ms). */
    @ColumnInfo(name = "last_checked_at")
    private long lastCheckedAt;

    public WatchlistEntity(
            @NonNull String gameId,
            @NonNull String title,
            @Nullable String thumb,
            double addedPrice,
            double currentPrice,
            @Nullable Double targetPrice,
            @Nullable String cheapestDealId,
            @Nullable String storeId,
            long addedAt,
            long lastCheckedAt
    ) {
        this.gameId = gameId;
        this.title = title;
        this.thumb = thumb;
        this.addedPrice = addedPrice;
        this.currentPrice = currentPrice;
        this.targetPrice = targetPrice;
        this.cheapestDealId = cheapestDealId;
        this.storeId = storeId;
        this.addedAt = addedAt;
        this.lastCheckedAt = lastCheckedAt;
    }

    @NonNull
    public String getGameId() {
        return gameId;
    }

    public void setGameId(@NonNull String gameId) {
        this.gameId = gameId;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    public void setTitle(@NonNull String title) {
        this.title = title;
    }

    @Nullable
    public String getThumb() {
        return thumb;
    }

    public void setThumb(@Nullable String thumb) {
        this.thumb = thumb;
    }

    public double getAddedPrice() {
        return addedPrice;
    }

    public void setAddedPrice(double addedPrice) {
        this.addedPrice = addedPrice;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }

    @Nullable
    public Double getTargetPrice() {
        return targetPrice;
    }

    public void setTargetPrice(@Nullable Double targetPrice) {
        this.targetPrice = targetPrice;
    }

    @Nullable
    public String getCheapestDealId() {
        return cheapestDealId;
    }

    public void setCheapestDealId(@Nullable String cheapestDealId) {
        this.cheapestDealId = cheapestDealId;
    }

    @Nullable
    public String getStoreId() {
        return storeId;
    }

    public void setStoreId(@Nullable String storeId) {
        this.storeId = storeId;
    }

    public long getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(long addedAt) {
        this.addedAt = addedAt;
    }

    public long getLastCheckedAt() {
        return lastCheckedAt;
    }

    public void setLastCheckedAt(long lastCheckedAt) {
        this.lastCheckedAt = lastCheckedAt;
    }
}
