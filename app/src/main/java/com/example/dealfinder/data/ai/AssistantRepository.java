package com.example.dealfinder.data.ai;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.dealfinder.R;
import com.example.dealfinder.data.local.AppDatabase;
import com.example.dealfinder.data.local.WatchlistDao;
import com.example.dealfinder.data.local.WatchlistEntity;
import com.example.dealfinder.data.model.Deal;
import com.example.dealfinder.data.remote.RetrofitClient;
import com.example.dealfinder.util.Constants;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Response;

/**
 * EVREN yapay zeka asistanıyla konuşmayı yöneten Repository.
 * Her istekte takip listesi ve güncel fırsatlar sistem talimatına eklenir,
 * böylece asistan uygulamanın kendi verisine dayanarak yanıt verir.
 */
public class AssistantRepository {

    /** Modele gönderilecek en fazla geçmiş mesaj sayısı (istek boyutunu sınırlar). */
    private static final int MAX_HISTORY = 12;

    public interface Callback {
        void onSuccess(@NonNull String reply);

        void onError(@StringRes int messageResId);
    }

    private static volatile AssistantRepository instance;

    private final WatchlistDao watchlistDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private AssistantRepository(Context context) {
        watchlistDao = AppDatabase.getInstance(context.getApplicationContext()).watchlistDao();
    }

    public static AssistantRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (AssistantRepository.class) {
                if (instance == null) {
                    instance = new AssistantRepository(context);
                }
            }
        }
        return instance;
    }

    public boolean isConfigured() {
        return EvrenClient.isConfigured();
    }

    /**
     * Sohbet geçmişini EVREN'e gönderir. Callback arka plan thread'inden çağrılır.
     */
    public void sendMessage(@NonNull List<ChatMessage> conversation, @NonNull Callback callback) {
        EvrenApiService service = EvrenClient.getService();
        if (service == null) {
            callback.onError(R.string.assistant_error_not_configured);
            return;
        }
        List<ChatMessage> snapshot = new ArrayList<>(conversation);

        executor.execute(() -> {
            List<WatchlistEntity> watchlist = watchlistDao.getAllWatchlistSync();
            List<Deal> deals = fetchTopDealsQuietly();

            List<ChatMessage> messages = new ArrayList<>();
            messages.add(new ChatMessage(
                    ChatMessage.ROLE_SYSTEM,
                    AssistantPromptBuilder.buildSystemPrompt(watchlist, deals)
            ));
            int from = Math.max(0, snapshot.size() - MAX_HISTORY);
            messages.addAll(snapshot.subList(from, snapshot.size()));

            ChatRequest request = new ChatRequest(EvrenClient.getModel(), messages, 0.7, 800);
            try {
                Response<ChatResponse> response = service.createChatCompletion(request).execute();
                if (!response.isSuccessful()) {
                    callback.onError(errorForHttpCode(response.code()));
                    return;
                }
                ChatResponse body = response.body();
                String reply = body == null ? null : body.getFirstContent();
                if (reply == null || reply.trim().isEmpty()) {
                    callback.onError(R.string.assistant_error_empty);
                } else {
                    callback.onSuccess(reply.trim());
                }
            } catch (SocketTimeoutException e) {
                callback.onError(R.string.error_timeout);
            } catch (IOException e) {
                callback.onError(R.string.assistant_error_network);
            } catch (RuntimeException e) {
                callback.onError(R.string.assistant_error_generic);
            }
        });
    }

    /** Fırsat listesini getirir; alınamazsa asistan yine de çalışsın diye null döner. */
    @Nullable
    private List<Deal> fetchTopDealsQuietly() {
        try {
            Response<List<Deal>> response = RetrofitClient.getApiService().getDeals(
                    null,
                    null,
                    null,
                    AssistantPromptBuilder.MAX_DEALS,
                    Constants.SORT_BY_SAVINGS,
                    Constants.ON_SALE_FLAG
            ).execute();
            return response.isSuccessful() ? response.body() : null;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    @StringRes
    static int errorForHttpCode(int code) {
        if (code == 401 || code == 403) {
            return R.string.assistant_error_auth;
        }
        if (code == 404) {
            return R.string.assistant_error_endpoint;
        }
        if (code == 429) {
            return R.string.assistant_error_quota;
        }
        return R.string.assistant_error_generic;
    }
}
