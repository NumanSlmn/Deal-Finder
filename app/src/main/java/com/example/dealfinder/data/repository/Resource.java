package com.example.dealfinder.data.repository;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

/**
 * Ağ ve veri katmanı yanıtlarının durumunu (Yükleniyor, Başarılı, Hata)
 * UI katmanına güvenli biçimde aktaran genel sarmalayıcı (wrapper) sınıf.
 */
public class Resource<T> {

    public enum Status {
        LOADING,
        SUCCESS,
        ERROR
    }

    private final Status status;

    @Nullable
    private final T data;

    @StringRes
    private final int errorMessageResId;

    private Resource(Status status, @Nullable T data, @StringRes int errorMessageResId) {
        this.status = status;
        this.data = data;
        this.errorMessageResId = errorMessageResId;
    }

    public static <T> Resource<T> loading(@Nullable T data) {
        return new Resource<>(Status.LOADING, data, 0);
    }

    public static <T> Resource<T> success(@Nullable T data) {
        return new Resource<>(Status.SUCCESS, data, 0);
    }

    public static <T> Resource<T> error(@StringRes int errorMessageResId, @Nullable T data) {
        return new Resource<>(Status.ERROR, data, errorMessageResId);
    }

    public Status getStatus() {
        return status;
    }

    @Nullable
    public T getData() {
        return data;
    }

    @StringRes
    public int getErrorMessageResId() {
        return errorMessageResId;
    }
}
