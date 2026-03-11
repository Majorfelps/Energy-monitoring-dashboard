package com.energy.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EnergyConsumptionTest {

    @Test
    void shouldAssociateConsumptionWithMeter() {
        Meter meter = new Meter();
        meter.setId(1L);

        EnergyConsumption consumption = new EnergyConsumption();
        consumption.setConsumptionValue(15.5);
        consumption.setMeter(meter);

        assertEquals(15.5, consumption.getConsumptionValue());
        assertEquals(meter, consumption.getMeter());
    }
}
