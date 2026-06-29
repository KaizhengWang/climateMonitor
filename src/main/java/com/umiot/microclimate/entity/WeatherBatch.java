package com.umiot.microclimate.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "weather_batch")
public class WeatherBatch {

    @Id
    private String batchId;

    private String deviceTid;
    private Integer seqStart;
    private Integer seqEnd;
    private Integer sampleCount;

    private Double avgTempC;
    private Double avgHumPct;
    private Double avgWindMps;
    private Integer avgWindDirDeg;
    private Double avgPressureHpa;
    private Double avgSolarRadWm2;

    private Double socPct;
    private Double batteryVoltageV;
    private Double batteryCurrentA;
    private Double batteryPowerW;
    private Integer mpptValid;

    private Integer alarmPower;
    private Integer alarmNetwork;
    private Integer alarmStorage;
    private Integer alarmWatchdog;

    private LocalDateTime receivedAt;
}
