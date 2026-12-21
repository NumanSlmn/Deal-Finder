package com.example.dealfinder.data.model;

import static org.junit.Assert.assertEquals;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.junit.Test;

import java.util.List;

/**
 * FreeToGame /games cevabının (snake_case alanlar) modele doğru eşlenmesi.
 */
public class FreeGameParsingTest {

    private static final String SAMPLE = "[{\"id\":466,\"title\":\"Valorant\","
            + "\"thumbnail\":\"https://www.freetogame.com/g/466/thumbnail.jpg\","
            + "\"short_description\":\"A 5v5 tactical shooter.\","
            + "\"game_url\":\"https://www.freetogame.com/open/valorant\","
            + "\"genre\":\"Shooter\",\"platform\":\"PC (Windows)\","
            + "\"publisher\":\"Riot Games\",\"developer\":\"Riot Games\","
            + "\"release_date\":\"2020-06-02\"}]";

    @Test
    public void parsesSnakeCaseFields() {
        List<FreeGame> games = new Gson().fromJson(SAMPLE, new TypeToken<List<FreeGame>>() { }.getType());
        assertEquals(1, games.size());
        FreeGame game = games.get(0);
        assertEquals(466, game.getId());
        assertEquals("Valorant", game.getTitle());
        assertEquals("A 5v5 tactical shooter.", game.getShortDescription());
        assertEquals("https://www.freetogame.com/open/valorant", game.getGameUrl());
        assertEquals("Shooter", game.getGenre());
        assertEquals("Riot Games", game.getPublisher());
    }
}
