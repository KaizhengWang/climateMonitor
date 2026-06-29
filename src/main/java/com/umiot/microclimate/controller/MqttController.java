package com.umiot.microclimate.controller;

import com.umiot.microclimate.entity.WeatherBatch;
import com.umiot.microclimate.entity.WeatherSample;
import com.umiot.microclimate.repository.WeatherSampleRepository;
import com.umiot.microclimate.service.WeatherMqttService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mqtt")
public class MqttController {

    private final WeatherMqttService weatherService;
    private final WeatherSampleRepository sampleRepo;

    public MqttController(WeatherMqttService weatherService, WeatherSampleRepository sampleRepo) {
        this.weatherService = weatherService;
        this.sampleRepo = sampleRepo;
    }

    @GetMapping("/station")
    public Map<String, Object> getStationWeather() {
        Map<String, Object> result = new LinkedHashMap<>();

        List<String> tids = sampleRepo.findDistinctDeviceTids();
        for (String tid : tids) {
            WeatherSample sample = weatherService.getLatestSample(tid);
            WeatherBatch batch = weatherService.getLatestBatch(tid);
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("tid", tid);
            if (sample != null) {
                entry.put("temperature", sample.getTempC());
                entry.put("humidity", sample.getHumPct());
                entry.put("windSpeed", sample.getWindMps());
                entry.put("windDirection", sample.getWindDirText());
                entry.put("pressure", sample.getPressureHpa());
                entry.put("radiation", sample.getSolarRadWm2());
                entry.put("receivedAt", sample.getReceivedAt() != null ? sample.getReceivedAt().toString() : null);
            }
            if (batch != null) {
                entry.put("soc", batch.getSocPct());
                entry.put("batteryVoltage", batch.getBatteryVoltageV());
                entry.put("alarmPower", batch.getAlarmPower());
                entry.put("alarmNetwork", batch.getAlarmNetwork());
                entry.put("alarmStorage", batch.getAlarmStorage());
                entry.put("alarmWatchdog", batch.getAlarmWatchdog());
            }
            result.put(tid, entry);
        }
        return result;
    }
}
