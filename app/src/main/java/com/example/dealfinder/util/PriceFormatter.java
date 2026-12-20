package com.example.dealfinder.util;

import android.content.Context;

import com.example.dealfinder.R;

import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Fiyat, indirim yüzdesi ve tarih biçimlendirme yardımcı metodları.
 */
public final class PriceFormatter {

    private PriceFormatter() {
    }

    /**
     * API'den String olarak gelen fiyat/yüzde değerini güvenli şekilde double'a çevirir.
     */
    public static double parseDoubleSafe(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * API'den String olarak gelen tam sayı değerlerini (örn. Metacritic) güvenli şekilde çevirir.
     */
    public static int parseIntSafe(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Fiyatı kullanıcıya gösterilecek biçimde döndürür; 0 ise "ÜCRETSİZ" / "FREE" yazar.
     */
    public static String formatPrice(Context context, double price) {
        if (price <= 0.001) {
            return context.getString(R.string.label_free);
        }
        return formatPriceExact(price);
    }

    /**
     * Fiyatı her zaman USD formatında ($9.99) döndürür.
     */
    public static String formatPriceExact(double price) {
        return String.format(Locale.US, "$%.2f", Math.max(0.0, price));
    }

    /**
     * İndirim oranını tam sayıya yuvarlayıp yerel biçimde (-%75 / -75%) döndürür.
     */
    public static String formatDiscount(Context context, double savings) {
        int rounded = (int) Math.round(savings);
        return context.getString(R.string.label_discount_format, rounded);
    }

    /**
     * Milisaniye cinsinden zaman damgasını cihazın diline uygun tarih-saat metnine çevirir.
     */
    public static String formatDateTime(long timestampMillis) {
        DateFormat formatter = DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM,
                DateFormat.SHORT,
                Locale.getDefault()
        );
        return formatter.format(new Date(timestampMillis));
    }
}
