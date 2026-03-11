package com.energy.repository;

import com.energy.model.EnergyConsumption;
import com.energy.model.Meter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class EnergyConsumptionRepositoryTest {

    @Autowired
    private EnergyConsumptionRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveConsumption() {

        Meter meter = new Meter();
        meter.setName("Meter 1");
        meter.setLocation("Test Location");

        entityManager.persist(meter);

        EnergyConsumption consumption = new EnergyConsumption();
        consumption.setMeter(meter);
        consumption.setConsumptionValue(20.0);
        consumption.setTimestamp(LocalDateTime.now());

        repository.save(consumption);

        List<EnergyConsumption> result = repository.findAll();

        assertEquals(1, result.size());
    }
}
