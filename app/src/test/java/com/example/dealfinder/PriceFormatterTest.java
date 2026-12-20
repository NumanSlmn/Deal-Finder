package com.example.dealfinder;

import static org.junit.Assert.assertEquals;

import com.example.dealfinder.util.PriceFormatter;

import org.junit.Test;

/**
 * Fiyat dönüştürme ve biçimlendirme yardımcı sınıfı için birim testleri.
 */
public class PriceFormatterTest {

    @Test
    public void parseDoubleSafe_handlesValidAndInvalidStrings() {
        assertEquals(19.99, PriceFormatter.parseDoubleSafe("19.99"), 0.0001);
        assertEquals(0.0, PriceFormatter.parseDoubleSafe(null), 0.0001);
        assertEquals(0.0, PriceFormatter.parseDoubleSafe(""), 0.0001);
        assertEquals(0.0, PriceFormatter.parseDoubleSafe("abc"), 0.0001);
    }

    @Test
    public void parseIntSafe_handlesMetacriticStrings() {
        assertEquals(91, PriceFormatter.parseIntSafe("91"));
        assertEquals(0, PriceFormatter.parseIntSafe("0"));
        assertEquals(0, PriceFormatter.parseIntSafe(null));
        assertEquals(0, PriceFormatter.parseIntSafe("invalid"));
    }

    @Test
    public void formatPriceExact_formatsUsdCorrectly() {
        assertEquals("$4.99", PriceFormatter.formatPriceExact(4.99));
        assertEquals("$0.00", PriceFormatter.formatPriceExact(0.0));
        assertEquals("$0.00", PriceFormatter.formatPriceExact(-2.5));
    }
}
