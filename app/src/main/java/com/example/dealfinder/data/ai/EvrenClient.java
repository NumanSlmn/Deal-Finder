package com.example.dealfinder.data.ai;

import androidx.annotation.Nullable;

import com.example.dealfinder.BuildConfig;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * EVREN API istemcisini tekil (Singleton) olarak oluşturur.
 * Anahtar, adres ve model BuildConfig üzerinden local.properties'ten gelir.
 */
public final class EvrenClient {

    private static volatile EvrenApiService instance;

    private EvrenClient() {
    }

    /** Anahtar, adres ve model tanımlıysa true döner. */
    public static boolean isConfigured() {
        return !BuildConfig.EVREN_API_KEY.trim().isEmpty()
                && !BuildConfig.EVREN_BASE_URL.trim().isEmpty()
                && !BuildConfig.EVREN_MODEL.trim().isEmpty();
    }

    public static String getModel() {
        return BuildConfig.EVREN_MODEL.trim();
    }

    /** Yapılandırma eksikse null döner. */
    @Nullable
    public static EvrenApiService getService() {
        if (!isConfigured()) {
            return null;
        }
        if (instance == null) {
            synchronized (EvrenClient.class) {
                if (instance == null) {
                    String baseUrl = BuildConfig.EVREN_BASE_URL.trim();
                    if (!baseUrl.endsWith("/")) {
                        baseUrl = baseUrl + "/";
                    }
                    String apiKey = BuildConfig.EVREN_API_KEY.trim();

                    OkHttpClient client = new OkHttpClient.Builder()
                            .connectTimeout(20, TimeUnit.SECONDS)
                            // Dil modelleri yanıtı üretirken zaman alabilir
                            .readTimeout(90, TimeUnit.SECONDS)
                            .writeTimeout(20, TimeUnit.SECONDS)
                            .addInterceptor(chain -> {
                                Request original = chain.request();
                                Request withAuth = original.newBuilder()
                                        .header("Authorization", "Bearer " + apiKey)
                                        .header("Content-Type", "application/json")
                                        .build();
                                return chain.proceed(withAuth);
                            })
                            .build();

                    instance = new Retrofit.Builder()
                            .baseUrl(baseUrl)
                            .client(client)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(EvrenApiService.class);
                }
            }
        }
        return instance;
    }
}
