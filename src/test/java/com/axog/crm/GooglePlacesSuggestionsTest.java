package com.axog.crm;

import com.axog.crm.service.GoogleMapsService;
import com.axog.crm.service.SettingsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class GooglePlacesSuggestionsTest {

    @Autowired
    private GoogleMapsService googleMapsService;

    @Autowired
    private SettingsService settingsService;

    @Test
    public void testGetPlaceSuggestions() {
        assertNotNull(googleMapsService, "GoogleMapsService should be injected");

        List<GoogleMapsService.PlaceSuggestion> suggestions = googleMapsService.getPlaceSuggestions("Kothrud");
        assertNotNull(suggestions);
        assertFalse(suggestions.isEmpty(), "Suggestions for 'Kothrud' should not be empty");

        GoogleMapsService.PlaceSuggestion first = suggestions.get(0);
        assertNotNull(first.getPlaceId(), "PlaceId should not be null");
        assertNotNull(first.getMainText(), "MainText should not be null");
        assertTrue(first.getMainText().toLowerCase().contains("kothrud") || first.getDescription().toLowerCase().contains("kothrud"));

        // Verify caching: second call should return identical cached list
        List<GoogleMapsService.PlaceSuggestion> cached = googleMapsService.getPlaceSuggestions("Kothrud");
        assertSame(suggestions, cached, "Repeated call should return cached list instance");
    }

    @Test
    public void testGetPlaceDetail() {
        List<GoogleMapsService.PlaceSuggestion> suggestions = googleMapsService.getPlaceSuggestions("Wakad");
        assertNotNull(suggestions);
        if (!suggestions.isEmpty()) {
            String placeId = suggestions.get(0).getPlaceId();
            if (placeId != null && !placeId.startsWith("osm_")) {
                GoogleMapsService.PlaceDetail detail = googleMapsService.getPlaceDetail(placeId);
                assertNotNull(detail, "Place detail should not be null");
                assertNotNull(detail.getLatitude(), "Latitude should not be null");
                assertNotNull(detail.getLongitude(), "Longitude should not be null");
                assertNotNull(detail.getDistrict(), "District should not be null");
                assertNotNull(detail.getState(), "State should not be null");
            }
        }
    }

    @Test
    public void testReverseGeocode() {
        // Coordinates of Kothrud, Pune: 18.5074, 73.8077
        GoogleMapsService.PlaceDetail detail = googleMapsService.reverseGeocode(18.5074, 73.8077);
        if (detail != null) {
            assertNotNull(detail.getState(), "State should be identified");
            assertEquals("Maharashtra", detail.getState());
        }
    }
}
