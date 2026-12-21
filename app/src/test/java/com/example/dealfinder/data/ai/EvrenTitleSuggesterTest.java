package com.example.dealfinder.data.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

/**
 * EVREN'in döndürdüğü başlık listesinin temizlenmesi.
 */
public class EvrenTitleSuggesterTest {

    @Test
    public void stripsNumbersBulletsQuotesAndBold() {
        String content = "1. **EA SPORTS FC 26**\n- \"Football Manager 2024\"\n* FIFA 23\n";
        assertEquals(Arrays.asList("EA SPORTS FC 26", "Football Manager 2024", "FIFA 23"),
                EvrenTitleSuggester.parseTitles(content));
    }

    @Test
    public void ignoresNoneAnswerAndLimitsCount() {
        assertTrue(EvrenTitleSuggester.parseTitles("YOK").isEmpty());
        assertTrue(EvrenTitleSuggester.parseTitles(null).isEmpty());
        assertEquals(EvrenTitleSuggester.MAX_TITLES,
                EvrenTitleSuggester.parseTitles("A\nB\nC\nD\nE").size());
    }

    @Test
    public void removesDuplicatesAndBlankLines() {
        assertEquals(Arrays.asList("Hades"), EvrenTitleSuggester.parseTitles("Hades\n\nHades\n"));
    }
}
