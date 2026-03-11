package com.energy.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MeterTest {

    @Test
    void shouldCreateMeter() {
        Meter meter = new Meter();
        meter.setName("Meter A");
        meter.setLocation("Plant 1");

        assertEquals("Meter A", meter.getName());
        assertEquals("Plant 1", meter.getLocation());
    }
}
