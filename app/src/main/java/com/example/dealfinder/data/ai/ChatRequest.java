package com.example.dealfinder.data.ai;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * EVREN (OpenAI uyumlu) /chat/completions uç noktasına gönderilen istek gövdesi.
 */
public class ChatRequest {

    @SerializedName("model")
    private final String model;

    @SerializedName("messages")
    private final List<ChatMessage> messages;

    @SerializedName("temperature")
    private final double temperature;

    @SerializedName("max_tokens")
    private final int maxTokens;

    /**
     * EVREN'deki Qwen modelleri varsayılan olarak yanıttan önce gizli bir akıl yürütme
     * yapar; bu hem süreyi hem kredi tüketimini artırır. Sohbet için kapatılır.
     */
    @SerializedName("chat_template_kwargs")
    private final Map<String, Object> chatTemplateKwargs =
            Collections.singletonMap("enable_thinking", false);

    public ChatRequest(String model, List<ChatMessage> messages, double temperature, int maxTokens) {
        this.model = model;
        this.messages = messages;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
    }
}
