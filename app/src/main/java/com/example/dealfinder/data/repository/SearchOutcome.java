package com.example.dealfinder.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.dealfinder.data.model.GameSearchResult;

import java.util.List;

/**
 * Akıllı aramanın sonucu: bulunan oyunlar ve aramanın nasıl yorumlandığı.
 */
public class SearchOutcome {

    private final List<GameSearchResult> results;
    @Nullable
    private final String interpretedAs;
    private final boolean fromAi;

    public SearchOutcome(@NonNull List<GameSearchResult> results, @Nullable String interpretedAs, boolean fromAi) {
        this.results = results;
        this.interpretedAs = interpretedAs;
        this.fromAi = fromAi;
    }

    @NonNull
    public List<GameSearchResult> getResults() {
        return results;
    }

    /** Sonuçlar özgün sorgu dışındaki bir sorgudan geldiyse o sorgu(lar); yoksa null. */
    @Nullable
    public String getInterpretedAs() {
        return interpretedAs;
    }

    /** Yorum EVREN yapay zekasından geldiyse true. */
    public boolean isFromAi() {
        return fromAi;
    }
}
