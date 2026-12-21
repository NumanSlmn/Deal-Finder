package com.example.dealfinder.data.repository;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Hedef fiyat kaydedilirken anında bildirim gönderilip gönderilmeyeceği.
 */
public class TargetPriceTest {

    @Test
    public void targetAboveOrEqualCurrent_isReachedImmediately() {
        assertTrue(DealRepository.isTargetAlreadyReached(9.99, 10.00));
        assertTrue(DealRepository.isTargetAlreadyReached(10.00, 10.00));
    }

    @Test
    public void targetBelowCurrent_waitsForPriceDrop() {
        assertFalse(DealRepository.isTargetAlreadyReached(12.49, 10.00));
    }

    @Test
    public void unknownPrice_doesNotNotify() {
        assertFalse(DealRepository.isTargetAlreadyReached(0.0, 10.00));
    }
}
