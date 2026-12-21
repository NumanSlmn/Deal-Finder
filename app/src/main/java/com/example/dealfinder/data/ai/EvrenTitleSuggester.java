package com.example.dealfinder.data.ai;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.WorkerThread;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Response;

/**
 * Hiç sonuç vermeyen bir aramayı EVREN'e sorarak, kullanıcının kastettiği
 * oyunların resmi PC başlıklarını bulur (ör. "ulti futbol" -> "EA SPORTS FC 26").
 */
public final class EvrenTitleSuggester {

    /** En fazla kaç başlık önerisi kullanılacağı. */
    static final int MAX_TITLES = 3;

    private EvrenTitleSuggester() {
    }

    /**
     * Arka plan thread'inde çağrılmalıdır. EVREN ayarlı değilse veya hata olursa boş liste döner.
     */
    @WorkerThread
    @NonNull
    public static List<String> suggestTitles(@NonNull String query) {
        EvrenApiService service = EvrenClient.getService();
        if (service == null) {
            return Collections.emptyList();
        }
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage(ChatMessage.ROLE_SYSTEM,
                "Bir PC oyun mağazası arama asistanısın. Kullanıcının arama metninin hangi PC "
                        + "oyunlarını kastettiğini bul: kısaltmaları, eski seri adlarını, yazım "
                        + "hatalarını ve Türkçe takma adları çöz. Yalnızca Steam/Epic/GOG'da geçen "
                        + "resmi İngilizce başlıkları yaz, en fazla " + MAX_TITLES + " tane, her satıra "
                        + "bir başlık. Açıklama, numara veya işaret ekleme. Emin değilsen YOK yaz."));
        messages.add(new ChatMessage(ChatMessage.ROLE_USER, query));
        try {
            Response<ChatResponse> response = service.createChatCompletion(
                    new ChatRequest(EvrenClient.getModel(), messages, 0.2, 80)).execute();
            if (!response.isSuccessful() || response.body() == null) {
                return Collections.emptyList();
            }
            return parseTitles(response.body().getFirstContent());
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /** Model çıktısındaki satırları temiz başlık listesine çevirir. */
    @NonNull
    static List<String> parseTitles(@Nullable String content) {
        List<String> titles = new ArrayList<>();
        if (content == null) {
            return titles;
        }
        for (String line : content.split("\n")) {
            String t = line.trim()
                    .replaceAll("^([-*•]|\\d+[.)])\\s*", "")
                    .replace("**", "")
                    .replaceAll("^[\"'“”]+|[\"'“”]+$", "")
                    .trim();
            if (t.isEmpty() || t.equalsIgnoreCase("YOK") || t.length() > 80) {
                continue;
            }
            if (!titles.contains(t)) {
                titles.add(t);
            }
            if (titles.size() == MAX_TITLES) {
                break;
            }
        }
        return titles;
    }
}
