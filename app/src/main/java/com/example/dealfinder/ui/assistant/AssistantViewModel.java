package com.example.dealfinder.ui.assistant;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.dealfinder.R;
import com.example.dealfinder.data.ai.AssistantRepository;
import com.example.dealfinder.data.ai.ChatMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * Evren Asistan sohbet ekranının durumunu (mesajlar, yükleniyor) tutan ViewModel.
 * Ekran döndürülse bile sohbet korunur.
 */
public class AssistantViewModel extends AndroidViewModel {

    private final AssistantRepository repository;
    private final List<ChatItem> items = new ArrayList<>();
    private final MutableLiveData<List<ChatItem>> itemsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>(false);

    public AssistantViewModel(@NonNull Application application) {
        super(application);
        repository = AssistantRepository.getInstance(application);
        items.add(new ChatItem(
                ChatItem.Type.ASSISTANT,
                application.getString(R.string.assistant_welcome)
        ));
        publish();
    }

    public LiveData<List<ChatItem>> getItems() {
        return itemsLiveData;
    }

    public LiveData<Boolean> isLoading() {
        return loadingLiveData;
    }

    public boolean isConfigured() {
        return repository.isConfigured();
    }

    /** Kullanıcı henüz bir şey sormadıysa öneri çipleri gösterilir. */
    public boolean hasUserMessages() {
        for (ChatItem item : items) {
            if (item.getType() == ChatItem.Type.USER) {
                return true;
            }
        }
        return false;
    }

    public void send(@NonNull String rawText) {
        String text = rawText.trim();
        if (text.isEmpty() || Boolean.TRUE.equals(loadingLiveData.getValue())) {
            return;
        }
        items.add(new ChatItem(ChatItem.Type.USER, text));
        publish();
        loadingLiveData.setValue(true);

        repository.sendMessage(buildConversation(), new AssistantRepository.Callback() {
            @Override
            public void onSuccess(@NonNull String reply) {
                addFromBackground(new ChatItem(ChatItem.Type.ASSISTANT, reply));
            }

            @Override
            public void onError(int messageResId) {
                addFromBackground(new ChatItem(
                        ChatItem.Type.ERROR,
                        getApplication().getString(messageResId)
                ));
            }
        });
    }

    public void clearConversation() {
        if (Boolean.TRUE.equals(loadingLiveData.getValue())) {
            return;
        }
        ChatItem welcome = items.get(0);
        items.clear();
        items.add(welcome);
        publish();
    }

    /** Karşılama ve hata balonları hariç, modele gönderilecek sohbet geçmişi. */
    private List<ChatMessage> buildConversation() {
        List<ChatMessage> conversation = new ArrayList<>();
        for (int i = 1; i < items.size(); i++) {
            ChatItem item = items.get(i);
            if (item.getType() == ChatItem.Type.USER) {
                conversation.add(new ChatMessage(ChatMessage.ROLE_USER, item.getText()));
            } else if (item.getType() == ChatItem.Type.ASSISTANT) {
                conversation.add(new ChatMessage(ChatMessage.ROLE_ASSISTANT, item.getText()));
            }
        }
        return conversation;
    }

    private void addFromBackground(ChatItem item) {
        // Repository callback'i arka plan thread'inden gelir; listeyi ana thread'de değiştir
        android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        main.post(() -> {
            items.add(item);
            publish();
            loadingLiveData.setValue(false);
        });
    }

    private void publish() {
        itemsLiveData.setValue(new ArrayList<>(items));
    }
}
