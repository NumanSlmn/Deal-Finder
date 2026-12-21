package com.example.dealfinder.data.ai;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

/**
 * OpenAI uyumlu sohbet API'sindeki tek bir mesajı temsil eder.
 * role: "system", "user" veya "assistant".
 */
public class ChatMessage {

    public static final String ROLE_SYSTEM = "system";
    public static final String ROLE_USER = "user";
    public static final String ROLE_ASSISTANT = "assistant";

    @SerializedName("role")
    private final String role;

    @SerializedName("content")
    private final String content;

    public ChatMessage(@NonNull String role, @NonNull String content) {
        this.role = role;
        this.content = content;
    }

    @NonNull
    public String getRole() {
        return role;
    }

    @NonNull
    public String getContent() {
        return content == null ? "" : content;
    }

    public boolean isUser() {
        return ROLE_USER.equals(role);
    }
}
