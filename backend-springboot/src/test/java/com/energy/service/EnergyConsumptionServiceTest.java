package com.energy.service;

import com.energy.model.EnergyConsumption;
import com.energy.model.Meter;
import com.energy.repository.EnergyConsumptionRepository;
import com.energy.repository.MeterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnergyConsumptionServiceTest {

    @Mock
    private EnergyConsumptionRepository consumptionRepository;

    @Mock
    private MeterRepository meterRepository;

    @InjectMocks
    private EnergyConsumptionService service;

    private Meter meter;
    private EnergyConsumption cons1;
    private EnergyConsumption cons2;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.of(2023, 10, 15, 12, 0);
        meter = new Meter(1L, "Test Meter", "Location 1", now);
        cons1 = new EnergyConsumption(1L, 10.5, now, meter);
        // Consumo do mesmo dia, algumas horas depois
        cons2 = new EnergyConsumption(2L, 20.0, now.plusHours(2), meter);
    }

    @Test
    void shouldReturnMeterById() {
        when(meterRepository.findById(1L)).thenReturn(Optional.of(meter));
        
        Meter result = service.getMeterById(1L);
        
        assertNotNull(result);
        assertEquals("Test Meter", result.getName());
    }

    @Test
    void shouldAggregateDailyConsumption() {
        List<EnergyConsumption> consumptions = Arrays.asList(cons1, cons2);
        
        when(consumptionRepository.findByMeterAndPeriod(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(consumptions);

        // Testando a agregação diária (soma dos valores para o dia 15)
        Map<Integer, Double> result = service.getDailyConsumption(1L, 2023, 10);

        assertEquals(1, result.size());
        assertEquals(30.5, result.get(15)); // 10.5 + 20.0 no dia 15
    }

    @Test
    void shouldAggregateMonthlyConsumption() {
        // Adicionando consumo em meses diferentes para o teste
        EnergyConsumption cons3 = new EnergyConsumption(3L, 50.0, now.plusMonths(1), meter); // Mês 11
        
        when(consumptionRepository.findByMeterAndPeriod(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(cons1, cons2, cons3));

        Map<Integer, Double> result = service.getMonthlyConsumption(1L, 2023);

        assertEquals(2, result.size());
        assertEquals(30.5, result.get(10)); // Total mês 10
        assertEquals(50.0, result.get(11)); // Total mês 11
    }
}
