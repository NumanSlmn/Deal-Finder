package com.example.dealfinder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.dealfinder.data.model.FreeGame;
import com.example.dealfinder.util.FreeGameMatcher;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Aramanın FreeToGame listesinde ücretsiz oyunları bulması.
 */
public class FreeGameMatcherTest {

    private static final List<FreeGame> GAMES = new Gson().fromJson(
            "[{\"id\":1,\"title\":\"Counter-Strike 2\"},"
                    + "{\"id\":2,\"title\":\"VALORANT\"},"
                    + "{\"id\":3,\"title\":\"Apex Legends\"},"
                    + "{\"id\":4,\"title\":\"Warframe\"},"
                    + "{\"id\":5,\"title\":\"Fortnite\"}]",
            new TypeToken<List<FreeGame>>() { }.getType());

    private static List<String> titles(List<FreeGame> games) {
        List<String> out = new ArrayList<>();
        for (FreeGame g : games) {
            out.add(g.getTitle());
        }
        return out;
    }

    @Test
    public void findsByNameIgnoringCaseAndPunctuation() {
        assertEquals(Collections.singletonList("VALORANT"),
                titles(FreeGameMatcher.match(GAMES, Collections.singletonList("valorant"))));
        assertEquals(Collections.singletonList("Counter-Strike 2"),
                titles(FreeGameMatcher.match(GAMES, Collections.singletonList("counter strike 2"))));
        assertEquals(Collections.singletonList("Counter-Strike 2"),
                titles(FreeGameMatcher.match(GAMES, Collections.singletonList("counterstrike"))));
    }

    @Test
    public void matchesExpandedAliasQueries() {
        // "cs2" kendisi eşleşmez ama kısaltma tablosu "Counter-Strike 2" ekler
        assertEquals(Collections.singletonList("Counter-Strike 2"),
                titles(FreeGameMatcher.match(GAMES, Arrays.asList("cs2", "Counter-Strike 2"))));
    }

    @Test
    public void matchesWordPrefixOnly() {
        assertEquals(Collections.singletonList("Apex Legends"),
                titles(FreeGameMatcher.match(GAMES, Collections.singletonList("legends"))));
        // kelime ortası eşleşmez ("frame" → Warframe değil)
        assertTrue(FreeGameMatcher.match(GAMES, Collections.singletonList("frame")).isEmpty());
    }

    @Test
    public void emptyInputsReturnNothing() {
        assertTrue(FreeGameMatcher.match(null, Collections.singletonList("valorant")).isEmpty());
        assertTrue(FreeGameMatcher.match(GAMES, Collections.singletonList("  ")).isEmpty());
    }
}
