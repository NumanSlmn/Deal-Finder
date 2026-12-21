package com.example.dealfinder.ui.detail;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Bedava veya fiyatı bilinmeyen oyunlar takip listesine eklenemez.
 */
public class CanTrackPriceTest {

    @Test
    public void paidGameCanBeTracked() {
        assertTrue(DetailViewModel.canTrackPrice(true, 4.99));
    }

    @Test
    public void freeGameCannotBeTracked() {
        assertFalse(DetailViewModel.canTrackPrice(true, 0.0));
    }

    @Test
    public void unknownPriceCannotBeTracked() {
        assertFalse(DetailViewModel.canTrackPrice(false, 19.99));
    }
}
