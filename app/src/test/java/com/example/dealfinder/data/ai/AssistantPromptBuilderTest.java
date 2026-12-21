package com.example.dealfinder.data.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.dealfinder.R;
import com.example.dealfinder.data.local.WatchlistEntity;
import com.example.dealfinder.data.model.Deal;
import com.google.gson.Gson;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Evren Asistan sistem talimatı oluşturucusu ve hata eşlemesi için birim testleri.
 */
public class AssistantPromptBuilderTest {

    private static Deal deal(String title, String sale, String normal, String savings, String metacritic) {
        String json = "{\"title\":\"" + title + "\",\"salePrice\":\"" + sale + "\",\"normalPrice\":\""
                + normal + "\",\"savings\":\"" + savings + "\",\"metacriticScore\":\"" + metacritic + "\"}";
        return new Gson().fromJson(json, Deal.class);
    }

    @Test
    public void emptyData_isMarkedAsUnavailable() {
        String prompt = AssistantPromptBuilder.buildSystemPrompt(null, null);
        assertTrue(prompt.contains("Evren Asistan"));
        assertTrue(prompt.contains("- (boş)"));
        assertTrue(prompt.contains("fırsat listesi şu an alınamadı"));
    }

    @Test
    public void watchlistItem_includesPricesAndTarget() {
        WatchlistEntity item = new WatchlistEntity(
                "1", "Hades", null, 24.99, 12.49, 10.0, null, null, 0L, 0L);
        String prompt = AssistantPromptBuilder.buildSystemPrompt(
                Collections.singletonList(item), Collections.emptyList());
        assertTrue(prompt.contains("- Hades: eklendiğinde $24.99, şimdi $12.49, hedef fiyat $10.00"));
    }

    @Test
    public void deals_includeDiscountAndMetacriticOnlyWhenPresent() {
        List<Deal> deals = new ArrayList<>();
        deals.add(deal("Portal 2", "1.99", "9.99", "80.08", "95"));
        deals.add(deal("Indie Game", "0.00", "4.99", "100", "0"));
        String prompt = AssistantPromptBuilder.buildSystemPrompt(null, deals);
        assertTrue(prompt.contains("- Portal 2: $1.99 (normal $9.99, %80 indirim, Metacritic 95)"));
        assertTrue(prompt.contains("- Indie Game: $0.00 (normal $4.99, %100 indirim)"));
    }

    @Test
    public void deals_areLimitedToMax() {
        List<Deal> deals = new ArrayList<>();
        for (int i = 0; i < AssistantPromptBuilder.MAX_DEALS + 5; i++) {
            deals.add(deal("Game" + i, "1.00", "2.00", "50", "0"));
        }
        String prompt = AssistantPromptBuilder.buildSystemPrompt(null, deals);
        assertTrue(prompt.contains("Game" + (AssistantPromptBuilder.MAX_DEALS - 1) + ":"));
        assertFalse(prompt.contains("Game" + AssistantPromptBuilder.MAX_DEALS + ":"));
    }

    @Test
    public void httpErrors_mapToHelpfulMessages() {
        assertEquals(R.string.assistant_error_auth, AssistantRepository.errorForHttpCode(401));
        assertEquals(R.string.assistant_error_auth, AssistantRepository.errorForHttpCode(403));
        assertEquals(R.string.assistant_error_endpoint, AssistantRepository.errorForHttpCode(404));
        assertEquals(R.string.assistant_error_quota, AssistantRepository.errorForHttpCode(429));
        assertEquals(R.string.assistant_error_generic, AssistantRepository.errorForHttpCode(500));
    }
}
