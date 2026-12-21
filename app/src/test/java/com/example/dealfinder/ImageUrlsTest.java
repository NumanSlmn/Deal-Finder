package com.example.dealfinder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.dealfinder.util.ImageUrls;

import org.junit.Test;

/**
 * Kapak görseli adreslerinin küçültülmesi için birim testleri.
 */
public class ImageUrlsTest {

    private static final String EPIC = "https://cdn1.epicgames.com/spt-assets/abc/game-1a2b3.jpg";
    private static final String STEAM =
            "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/1/capsule_sm_120.jpg";

    @Test
    public void epicImages_areResized() {
        assertEquals(EPIC + "?resize=1&w=360&quality=medium", ImageUrls.forList(EPIC));
        assertEquals(EPIC + "?resize=1&w=1024&quality=medium", ImageUrls.forBanner(EPIC));
    }

    @Test
    public void otherImages_areUnchanged() {
        assertEquals(STEAM, ImageUrls.forList(STEAM));
        assertEquals(STEAM, ImageUrls.forBanner(STEAM));
    }

    @Test
    public void urlsWithExistingQuery_areUnchanged() {
        String withQuery = EPIC + "?h=100";
        assertEquals(withQuery, ImageUrls.forList(withQuery));
    }

    @Test
    public void nullAndEmpty_areSafe() {
        assertNull(ImageUrls.forList(null));
        assertEquals("", ImageUrls.forList(""));
    }
}
