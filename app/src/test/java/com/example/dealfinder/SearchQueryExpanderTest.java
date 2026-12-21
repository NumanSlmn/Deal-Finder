package com.example.dealfinder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.dealfinder.util.SearchQueryExpander;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Akıllı arama için sorgu genişletme kuralları.
 */
public class SearchQueryExpanderTest {

    @Test
    public void fifa_findsNewSeriesName() {
        List<String> q = SearchQueryExpander.expand("fifa");
        assertEquals("fifa", q.get(0));
        assertTrue(q.contains("EA SPORTS FC"));
    }

    @Test
    public void fm_expandsToFootballManager_withFullYear() {
        assertEquals(Arrays.asList("FM", "Football Manager"), SearchQueryExpander.expand("FM"));
        List<String> q = SearchQueryExpander.expand("fm 24");
        assertEquals("fm 24", q.get(0));
        assertTrue(q.contains("Football Manager 2024"));
        assertTrue(q.contains("Football Manager 24"));
    }

    @Test
    public void shortYear_isExpandedForFullTitles() {
        List<String> q = SearchQueryExpander.expand("football manager 24");
        assertTrue(q.contains("football manager 2024"));
    }

    @Test
    public void multiWordAlias_isMatched() {
        assertTrue(SearchQueryExpander.expand("ETS 2").contains("Euro Truck Simulator 2"));
    }

    @Test
    public void unknownQuery_isKeptAsIs() {
        assertEquals(Collections.singletonList("Hollow Knight"), SearchQueryExpander.expand("  Hollow   Knight "));
    }

    @Test
    public void queriesAreLimited_andEmptyIsSafe() {
        assertTrue(SearchQueryExpander.expand("fifa 23").size() <= SearchQueryExpander.MAX_QUERIES);
        assertTrue(SearchQueryExpander.expand("   ").isEmpty());
        assertTrue(SearchQueryExpander.expand(null).isEmpty());
    }

    @Test
    public void turkishDotlessI_isNormalized() {
        assertEquals("fifa", SearchQueryExpander.normalize("FIFA"));
        assertEquals("fifa", SearchQueryExpander.normalize("fıfa"));
        assertEquals("fifa", SearchQueryExpander.normalize("FİFA"));
    }
}
