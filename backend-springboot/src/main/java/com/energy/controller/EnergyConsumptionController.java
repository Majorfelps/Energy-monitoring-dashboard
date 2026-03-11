package com.energy.controller;

import com.energy.model.EnergyConsumption;
import com.energy.model.Meter;
import com.energy.service.EnergyConsumptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EnergyConsumptionController {

    private final EnergyConsumptionService service;

    @GetMapping("/meters")
    public ResponseEntity<List<Meter>> getAllMeters() {
        return ResponseEntity.ok(service.getAllMeters());
    }

    @GetMapping("/consumption/hourly/{meterId}")
    public ResponseEntity<List<EnergyConsumption>> getHourlyConsumption(
            @PathVariable Long meterId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        return ResponseEntity.ok(service.getHourlyConsumption(meterId, date.atStartOfDay()));
    }

    @GetMapping("/consumption/daily/{meterId}")
    public ResponseEntity<Map<Integer, Double>> getDailyConsumption(
            @PathVariable Long meterId,
            @RequestParam int year,
            @RequestParam int month) {
        
        return ResponseEntity.ok(service.getDailyConsumption(meterId, year, month));
    }

    @GetMapping("/consumption/monthly/{meterId}")
    public ResponseEntity<Map<Integer, Double>> getMonthlyConsumption(
            @PathVariable Long meterId,
            @RequestParam int year) {
        
        return ResponseEntity.ok(service.getMonthlyConsumption(meterId, year));
    }
}
