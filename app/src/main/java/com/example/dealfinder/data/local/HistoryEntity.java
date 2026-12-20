package com.example.dealfinder.data.local;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Fiyat düşüşü bildirimlerinin geçmişini Room veritabanında saklayan tablo varlığı.
 */
@Entity(tableName = "price_history")
public class HistoryEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    @ColumnInfo(name = "game_id")
    private String gameId;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @Nullable
    @ColumnInfo(name = "thumb")
    private String thumb;

    /** Bildirim öncesi eski fiyat (USD). */
    @ColumnInfo(name = "old_price")
    private double oldPrice;

    /** Tespit edilen yeni düşük fiyat (USD). */
    @ColumnInfo(name = "new_price")
    private double newPrice;

    /** Yönlendirme için fırsat kimliği. */
    @Nullable
    @ColumnInfo(name = "deal_id")
    private String dealId;

    /** Fırsatın bulunduğu mağaza kimliği. */
    @Nullable
    @ColumnInfo(name = "store_id")
    private String storeId;

    /** Bildirimin oluşturulduğu zaman (epoch ms). */
    @ColumnInfo(name = "notified_at")
    private long notifiedAt;

    public HistoryEntity(
            @NonNull String gameId,
            @NonNull String title,
            @Nullable String thumb,
            double oldPrice,
            double newPrice,
            @Nullable String dealId,
            @Nullable String storeId,
            long notifiedAt
    ) {
        this.gameId = gameId;
        this.title = title;
        this.thumb = thumb;
        this.oldPrice = oldPrice;
        this.newPrice = newPrice;
        this.dealId = dealId;
        this.storeId = storeId;
        this.notifiedAt = notifiedAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public double getOldPrice() {
        return oldPrice;
    }

    public void setOldPrice(double oldPrice) {
        this.oldPrice = oldPrice;
    }

    public double getNewPrice() {
        return newPrice;
    }

    public void setNewPrice(double newPrice) {
        this.newPrice = newPrice;
    }

    @Nullable
    public String getDealId() {
        return dealId;
    }

    public void setDealId(@Nullable String dealId) {
        this.dealId = dealId;
    }

    @Nullable
    public String getStoreId() {
        return storeId;
    }

    public void setStoreId(@Nullable String storeId) {
        this.storeId = storeId;
    }

    public long getNotifiedAt() {
        return notifiedAt;
    }

    public void setNotifiedAt(long notifiedAt) {
        this.notifiedAt = notifiedAt;
    }
}
