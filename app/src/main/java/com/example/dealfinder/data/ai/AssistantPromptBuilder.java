package com.example.dealfinder.data.ai;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.dealfinder.data.local.WatchlistEntity;
import com.example.dealfinder.data.model.Deal;

import java.util.List;
import java.util.Locale;

/**
 * Asistanın sistem talimatını, uygulamanın o anki verisiyle (takip listesi ve
 * güncel fırsatlar) zenginleştirerek oluşturur. Saf Java olduğu için birim testi yapılabilir.
 */
public final class AssistantPromptBuilder {

    /** Bağlama eklenecek en fazla fırsat sayısı (istek boyutunu sınırlamak için). */
    static final int MAX_DEALS = 15;

    private AssistantPromptBuilder() {
    }

    @NonNull
    public static String buildSystemPrompt(
            @Nullable List<WatchlistEntity> watchlist,
            @Nullable List<Deal> deals
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append("Sen DealFinder uygulamasının yapay zeka asistanı \"Evren Asistan\"sın. ")
                .append("Kullanıcıya Steam, Epic Games ve GOG'daki indirimli PC oyunları hakkında ")
                .append("yardım edersin: oyun önerirsin, fiyatları karşılaştırırsın ve şimdi almak mı ")
                .append("yoksa beklemek mi daha mantıklı, onu söylersin. ")
                .append("Kısa ve net yanıt ver, kullanıcı hangi dilde yazdıysa o dilde cevap ver. ")
                .append("Fiyatlar ABD doları (USD) cinsindendir. ")
                .append("Aşağıdaki listelerde olmayan fiyatlar hakkında kesin bilgi uydurma; ")
                .append("emin değilsen bunu belirt.\n");

        sb.append("\nKullanıcının takip listesi:\n");
        if (watchlist == null || watchlist.isEmpty()) {
            sb.append("- (boş)\n");
        } else {
            for (WatchlistEntity item : watchlist) {
                sb.append("- ").append(item.getTitle())
                        .append(": eklendiğinde ").append(formatUsd(item.getAddedPrice()))
                        .append(", şimdi ").append(formatUsd(item.getCurrentPrice()));
                if (item.getTargetPrice() != null) {
                    sb.append(", hedef fiyat ").append(formatUsd(item.getTargetPrice()));
                }
                sb.append('\n');
            }
        }

        sb.append("\nŞu anki en büyük indirimler:\n");
        if (deals == null || deals.isEmpty()) {
            sb.append("- (fırsat listesi şu an alınamadı)\n");
        } else {
            int count = Math.min(deals.size(), MAX_DEALS);
            for (int i = 0; i < count; i++) {
                Deal d = deals.get(i);
                sb.append("- ").append(d.getTitle())
                        .append(": ").append(formatUsd(d.getSalePriceValue()))
                        .append(" (normal ").append(formatUsd(d.getNormalPriceValue()))
                        .append(", %").append(Math.round(d.getSavingsValue())).append(" indirim");
                int metacritic = d.getMetacriticScoreInt();
                if (metacritic > 0) {
                    sb.append(", Metacritic ").append(metacritic);
                }
                sb.append(")\n");
            }
        }
        return sb.toString();
    }

    @NonNull
    static String formatUsd(double value) {
        return String.format(Locale.US, "$%.2f", value);
    }
}
