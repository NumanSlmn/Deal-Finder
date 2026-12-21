package com.example.dealfinder.data.ai;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * EVREN (OpenAI uyumlu) /chat/completions yanıt gövdesi.
 * Yalnızca uygulamanın ihtiyaç duyduğu alanlar modellenmiştir.
 */
public class ChatResponse {

    @SerializedName("choices")
    private List<Choice> choices;

    /** İlk seçeneğin asistan mesajı içeriğini döndürür; yoksa null. */
    @Nullable
    public String getFirstContent() {
        if (choices == null || choices.isEmpty()) {
            return null;
        }
        Choice first = choices.get(0);
        if (first == null || first.message == null) {
            return null;
        }
        return first.message.getContent();
    }

    static class Choice {
        @SerializedName("message")
        ChatMessage message;
    }
}
