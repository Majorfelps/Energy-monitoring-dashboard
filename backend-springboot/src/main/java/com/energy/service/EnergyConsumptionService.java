package com.energy.service;

import com.energy.model.EnergyConsumption;
import com.energy.model.Meter;
import com.energy.repository.EnergyConsumptionRepository;
import com.energy.repository.MeterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnergyConsumptionService {

    private final EnergyConsumptionRepository consumptionRepository;
    private final MeterRepository meterRepository;

    public List<Meter> getAllMeters() {
        return meterRepository.findAll();
    }

    public Meter getMeterById(Long id) {
        return meterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meter not found!"));
    }

    public List<EnergyConsumption> getHourlyConsumption(Long meterId, LocalDateTime date) {
        LocalDateTime startOfDay = date.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);

        return consumptionRepository.findByMeterAndPeriod(meterId, startOfDay, endOfDay);
    }

    public Map<Integer, Double> getDailyConsumption(Long meterId, int year, int month) {
        LocalDateTime startOfMonth = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime endOfMonth = startOfMonth.plusMonths(1).minusNanos(1);

        List<EnergyConsumption> consumptions = consumptionRepository.findByMeterAndPeriod(meterId, startOfMonth, endOfMonth);

        // Agrupa por dia e soma
        return consumptions.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getTimestamp().getDayOfMonth(),
                        Collectors.summingDouble(EnergyConsumption::getConsumptionValue)
                ));
    }

    public Map<Integer, Double> getMonthlyConsumption(Long meterId, int year) {
        LocalDateTime startOfYear = LocalDateTime.of(year, 1, 1, 0, 0);
        LocalDateTime endOfYear = startOfYear.plusYears(1).minusNanos(1);

        List<EnergyConsumption> consumptions = consumptionRepository.findByMeterAndPeriod(meterId, startOfYear, endOfYear);

        // Agrupa por mês e soma
        return consumptions.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getTimestamp().getMonthValue(),
                        Collectors.summingDouble(EnergyConsumption::getConsumptionValue)
                ));
    }
}
