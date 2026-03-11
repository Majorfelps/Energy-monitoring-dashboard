package com.energy.simulator;

import com.energy.model.EnergyConsumption;
import com.energy.model.Meter;
import com.energy.repository.EnergyConsumptionRepository;
import com.energy.repository.MeterRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import org.springframework.messaging.simp.SimpMessagingTemplate;

@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class MeterDataSimulator {

    private final MeterRepository meterRepository;
    private final EnergyConsumptionRepository consumptionRepository;
    private final Random random = new Random();
    private final SimpMessagingTemplate messagingTemplate;

    @PostConstruct
    public void init() {
        if (meterRepository.count() == 0) {
            log.info("Nenhum medidor encontrado. Criando medidores fictícios...");
            meterRepository.save(new Meter(null, "Medidor Principal", "Fábrica A - 1º Andar", LocalDateTime.now()));
            meterRepository.save(new Meter(null, "Medidor Secundário", "Fábrica A - Galpão Externo", LocalDateTime.now()));
        }
    }

    @Scheduled(fixedRate = 5000)
    public void generateConsumptionData() {
        List<Meter> meters = meterRepository.findAll();

        for (Meter meter : meters) {
            // Gera um consumo aleatório entre 0.5 e 5.0 (ex: kWh)
            double consumption = 0.5 + (4.5 * random.nextDouble());

            EnergyConsumption record = new EnergyConsumption(
                    null,
                    consumption,
                    LocalDateTime.now(),
                    meter
            );

            consumptionRepository.save(record);
            messagingTemplate.convertAndSend("/topic/consumption", record);
            
            // Log comentado para não floodar o console
            // log.info("Consumo gerado para medidor [{}]: {}", meter.getName(), consumption);
        }
    }
}
