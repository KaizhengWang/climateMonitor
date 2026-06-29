package com.umiot.microclimate.repository;

import com.umiot.microclimate.entity.WeatherSample;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface WeatherSampleRepository extends JpaRepository<WeatherSample, Long> {

    List<WeatherSample> findByDeviceTidOrderBySampleTsDesc(String deviceTid);

    WeatherSample findTopByDeviceTidOrderBySampleTsDesc(String deviceTid);

    @Query("select distinct s.deviceTid from WeatherSample s where s.deviceTid is not null order by s.deviceTid")
    List<String> findDistinctDeviceTids();
}
