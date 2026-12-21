package com.example.dealfinder.data.ai;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * EVREN yapay zeka platformunun OpenAI uyumlu sohbet uç noktası.
 * Taban adres (base URL) local.properties içindeki evren.baseUrl değeridir.
 */
public interface EvrenApiService {

    @POST("chat/completions")
    Call<ChatResponse> createChatCompletion(@Body ChatRequest request);
}
