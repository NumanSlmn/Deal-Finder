package com.example.dealfinder.ui.assistant;

import androidx.annotation.NonNull;

/**
 * Sohbet ekranında gösterilen tek bir balon.
 * ERROR tipi yalnızca ekranda görünür, modele gönderilmez.
 */
public class ChatItem {

    public enum Type {
        USER,
        ASSISTANT,
        ERROR
    }

    private final Type type;
    private final String text;

    public ChatItem(@NonNull Type type, @NonNull String text) {
        this.type = type;
        this.text = text;
    }

    @NonNull
    public Type getType() {
        return type;
    }

    @NonNull
    public String getText() {
        return text;
    }
}
