package com.example.dealfinder.data.remote;

import com.example.dealfinder.util.Constants;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Retrofit2 ve OkHttp istemcisini tekil (Singleton) olarak sağlayan yardımcı sınıf.
 */
public final class RetrofitClient {

    private static volatile ApiService apiServiceInstance;

    private RetrofitClient() {
    }

    /**
     * Uygulama boyunca tek bir ApiService örneği döndürür.
     */
    public static ApiService getApiService() {
        if (apiServiceInstance == null) {
            synchronized (RetrofitClient.class) {
                if (apiServiceInstance == null) {
                    // CheapShark API için tanımlayıcı User-Agent başlığı ve zaman aşımı ayarları
                    OkHttpClient okHttpClient = new OkHttpClient.Builder()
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

                    Retrofit retrofit = new Retrofit.Builder()
                            .baseUrl(Constants.BASE_URL)
                            .client(okHttpClient)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();

                    apiServiceInstance = retrofit.create(ApiService.class);
                }
            }
        }
        return apiServiceInstance;
    }
}
