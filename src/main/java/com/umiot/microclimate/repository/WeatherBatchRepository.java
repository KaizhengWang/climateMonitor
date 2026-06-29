package com.umiot.microclimate.repository;

import com.umiot.microclimate.entity.WeatherBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WeatherBatchRepository extends JpaRepository<WeatherBatch, String> {

    List<WeatherBatch> findByDeviceTidOrderByReceivedAtDesc(String deviceTid);

    WeatherBatch findTopByDeviceTidOrderByReceivedAtDesc(String deviceTid);
}
