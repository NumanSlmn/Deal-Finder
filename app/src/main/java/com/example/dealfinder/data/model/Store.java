package com.example.dealfinder.data.model;

import com.example.dealfinder.util.Constants;
import com.google.gson.annotations.SerializedName;

/**
 * CheapShark /stores endpoint'inden dönen mağaza bilgisi modeli.
 */
public class Store {

    @SerializedName("storeID")
    private String storeID;

    @SerializedName("storeName")
    private String storeName;

    @SerializedName("isActive")
    private int isActive;

    @SerializedName("images")
    private StoreImages images;

    public String getStoreID() {
        return storeID != null ? storeID : "";
    }

    public String getStoreName() {
        return storeName != null ? storeName : "";
    }

    public boolean isActive() {
        return isActive == 1;
    }

    public StoreImages getImages() {
        return images;
    }

    /**
     * Mağaza ikonunun tam URL adresini döndürür.
     */
    public String getFullIconUrl() {
        if (images != null && images.icon != null && !images.icon.isEmpty()) {
            return Constants.CHEAPSHARK_WEB_BASE + images.icon;
        }
        return null;
    }

    /**
     * Mağaza logosunun tam URL adresini döndürür.
     */
    public String getFullLogoUrl() {
        if (images != null && images.logo != null && !images.logo.isEmpty()) {
            return Constants.CHEAPSHARK_WEB_BASE + images.logo;
        }
        return null;
    }

    /**
     * Mağaza görsellerinin göreli yollarını tutan iç sınıf.
     */
    public static class StoreImages {

        @SerializedName("banner")
        private String banner;

        @SerializedName("logo")
        private String logo;

        @SerializedName("icon")
        private String icon;

        public String getBanner() {
            return banner;
        }

        public String getLogo() {
            return logo;
        }

        public String getIcon() {
            return icon;
        }
    }
}
