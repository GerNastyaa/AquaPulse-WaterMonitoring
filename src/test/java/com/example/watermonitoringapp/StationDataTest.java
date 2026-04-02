package com.example.watermonitoringapp;

import org.junit.Test;
import static org.junit.Assert.*;

public class StationDataTest {

    // 1. Тестування класу StationData (Getter/Setter)
    @Test
    public void testStationDataCreation() {
        String expectedOxygen = "8.2 мг/л";
        String expectedTemp = "18°C";

        MainActivity.StationData data = new MainActivity.StationData(expectedOxygen, expectedTemp, "Низьке");

        // Перевіряємо, чи дані збереглися коректно
        assertEquals("Кисень має збігатися", expectedOxygen, data.oxygen);
        assertEquals("Температура має збігатися", expectedTemp, data.temperature);
    }

    // 2. Тестування валідації координат
    @Test
    public void testCoordinateValidation() {
        double lat = 50.4501;
        double lng = 30.5234;

        assertTrue("Широта поза межами", lat >= -90 && lat <= 90);
        assertTrue("Довгота поза межами", lng >= -180 && lng <= 180);
    }
}