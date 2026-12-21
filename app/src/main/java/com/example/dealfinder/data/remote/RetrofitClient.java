package com.example.dealfinder.data.remote;

import android.content.Context;

import com.example.dealfinder.util.Constants;

import java.io.File;
import java.util.concurrent.TimeUnit;

import okhttp3.Cache;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Retrofit2 ve OkHttp istemcisini tekil (Singleton) olarak sağlayan yardımcı sınıf.
 */
public final class RetrofitClient {

    private static volatile ApiService apiServiceInstance;
    private static volatile FreeToGameService freeToGameInstance;
    private static volatile OkHttpClient httpClient;

    /** API cevaplarının önbellekte geçerli kalacağı süre (saniye). */
    static final int CACHE_MAX_AGE_SECONDS = 120;
    private static final long CACHE_SIZE_BYTES = 10L * 1024 * 1024;
    private static volatile File cacheDir;

    private RetrofitClient() {
    }

    /**
     * Uygulama açılırken çağrılır; HTTP disk önbelleğinin klasörünü belirler.
     */
    public static void init(Context context) {
        cacheDir = new File(context.getApplicationContext().getCacheDir(), "http_api");
    }

    /**
     * CheapShark ve FreeToGame servislerinin paylaştığı HTTP istemcisi
     * (ortak önbellek, zaman aşımı ve User-Agent ayarları).
     */
    private static OkHttpClient getHttpClient() {
        if (httpClient == null) {
            synchronized (RetrofitClient.class) {
                if (httpClient == null) {
                    OkHttpClient.Builder builder = new OkHttpClient.Builder();
                    if (cacheDir != null) {
                        // Aynı veri kısa süre içinde tekrar istenirse ağa gitmeden önbellekten gelir
                        builder.cache(new Cache(cacheDir, CACHE_SIZE_BYTES))
                                .addNetworkInterceptor(chain -> {
                                    okhttp3.Response response = chain.proceed(chain.request());
                                    if (!"GET".equals(chain.request().method()) || !response.isSuccessful()) {
                                        return response;
                                    }
                                    return response.newBuilder()
                                            .removeHeader("Pragma")
                                            .header("Cache-Control", "public, max-age=" + CACHE_MAX_AGE_SECONDS)
                                            .build();
                                });
                    }
                    httpClient = builder
                            .connectTimeout(20, TimeUnit.SECONDS)
                            .readTimeout(20, TimeUnit.SECONDS)
                            .writeTimeout(20, TimeUnit.SECONDS)
                            .addInterceptor(chain -> {
                                Request original = chain.request();
                                Request requestWithHeader = original.newBuilder()
                                        .header("User-Agent", "DealFinder-Android/1.0")
                                        .header("Accept", "application/json")
                                        .build();
                                return chain.proceed(requestWithHeader);
                            })
                            .build();
                }
            }
        }
        return httpClient;
    }

    /**
     * Uygulama boyunca tek bir ApiService (CheapShark) örneği döndürür.
     */
    public static ApiService getApiService() {
        if (apiServiceInstance == null) {
            synchronized (RetrofitClient.class) {
                if (apiServiceInstance == null) {
                    apiServiceInstance = new Retrofit.Builder()
                            .baseUrl(Constants.BASE_URL)
                            .client(getHttpClient())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(ApiService.class);
                }
            }
        }
        return apiServiceInstance;
    }

    /**
     * Ücretsiz (free-to-play) oyunlar için FreeToGame servisini döndürür.
     */
    public static FreeToGameService getFreeToGameService() {
        if (freeToGameInstance == null) {
            synchronized (RetrofitClient.class) {
                if (freeToGameInstance == null) {
                    freeToGameInstance = new Retrofit.Builder()
                            .baseUrl(Constants.FREETOGAME_BASE_URL)
                            .client(getHttpClient())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()
                            .create(FreeToGameService.class);
                }
            }
        }
        return freeToGameInstance;
    }
}
