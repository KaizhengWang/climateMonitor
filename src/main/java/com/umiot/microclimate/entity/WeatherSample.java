package com.umiot.microclimate.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "weather_sample", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"deviceTid", "seq"})
})
public class WeatherSample {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String deviceTid;
    private String batchId;
    private Integer seq;
    private Long sampleTs;
    private String sampleTsType;
    private Double tempC;
    private Double humPct;
    private Double windMps;
    private Integer windDirIdx;
    private String windDirText;
    private Integer solarRadWm2;
    private Double pressureHpa;
    private LocalDateTime receivedAt;
}
