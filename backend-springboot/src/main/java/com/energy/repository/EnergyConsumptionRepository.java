package com.energy.repository;

import com.energy.model.EnergyConsumption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EnergyConsumptionRepository extends JpaRepository<EnergyConsumption, Long> {

    @Query("SELECT e FROM EnergyConsumption e WHERE e.meter.id = :meterId AND e.timestamp BETWEEN :startDate AND :endDate ORDER BY e.timestamp ASC")
    List<EnergyConsumption> findByMeterAndPeriod(@Param("meterId") Long meterId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
