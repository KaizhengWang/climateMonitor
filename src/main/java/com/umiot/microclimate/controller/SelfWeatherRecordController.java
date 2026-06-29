package com.umiot.microclimate.controller;

import com.umiot.microclimate.entity.SelfWeatherRecord;
import com.umiot.microclimate.entity.WeatherBatch;
import com.umiot.microclimate.entity.WeatherSample;
import com.umiot.microclimate.repository.SelfWeatherRecordRepository;
import com.umiot.microclimate.repository.WeatherBatchRepository;
import com.umiot.microclimate.repository.WeatherSampleRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/api/self-stations")
public class SelfWeatherRecordController {

    private final SelfWeatherRecordRepository repository;
    private final WeatherSampleRepository sampleRepo;
    private final WeatherBatchRepository batchRepo;

    public SelfWeatherRecordController(SelfWeatherRecordRepository repository,
                                        WeatherSampleRepository sampleRepo,
                                        WeatherBatchRepository batchRepo) {
        this.repository = repository;
        this.sampleRepo = sampleRepo;
        this.batchRepo = batchRepo;
    }

    @GetMapping
    public List<String> devicesCompat() {
        List<String> tids = sampleRepo.findDistinctDeviceTids();
        if (!tids.isEmpty()) return tids;
        return repository.findDistinctDeviceIds();
    }

    @GetMapping("/devices")
    public List<String> devices() {
        List<String> tids = sampleRepo.findDistinctDeviceTids();
        if (!tids.isEmpty()) return tids;
        return repository.findDistinctDeviceIds();
    }

    @GetMapping("/history/{deviceId}")
    public List<Map<String, Object>> history(@PathVariable String deviceId) {
        String tid = deviceId.contains(":") ? deviceId.replace(":", "") : deviceId;
        List<WeatherSample> samples = sampleRepo.findByDeviceTidOrderBySampleTsDesc(tid);
        if (!samples.isEmpty()) {
            List<Map<String, Object>> result = new ArrayList<>();
            for (WeatherSample s : samples) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("temperature", s.getTempC());
                m.put("humidity", s.getHumPct());
                m.put("windSpeed", s.getWindMps());
                m.put("windDirection", s.getWindDirText());
                m.put("pressure", s.getPressureHpa());
                m.put("radiation", s.getSolarRadWm2());
                m.put("recordTime", s.getReceivedAt() != null ? s.getReceivedAt().toString() : null);
                result.add(m);
            }
            return result;
        }

        List<SelfWeatherRecord> records = repository.findByDeviceIdOrderByRecordTimeDesc(deviceId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (SelfWeatherRecord r : records) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("temperature", r.getTemperature());
            m.put("humidity", r.getHumidity());
            m.put("windSpeed", r.getWindSpeed());
            m.put("windDirection", r.getWindDirection());
            m.put("pressure", r.getPressure());
            m.put("radiation", r.getRadiation());
            m.put("soc", r.getSoc());
            m.put("recordTime", r.getRecordTime() != null ? r.getRecordTime().toString() : null);
            m.put("gps", r.getGps());
            m.put("batteryAlarm", r.getBatteryAlarm());
            m.put("networkAlarm", r.getNetworkAlarm());
            m.put("storageAlarm", r.getStorageAlarm());
            m.put("watchdogAlarm", r.getWatchdogAlarm());
            result.add(m);
        }
        return result;
    }

    @GetMapping("/latest/{deviceId}")
    public Map<String, Object> latest(@PathVariable String deviceId) {
        String tid = deviceId.contains(":") ? deviceId.replace(":", "") : deviceId;
        WeatherSample sample = sampleRepo.findTopByDeviceTidOrderBySampleTsDesc(tid);
        WeatherBatch batch = batchRepo.findTopByDeviceTidOrderByReceivedAtDesc(tid);

        if (sample != null) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("temperature", sample.getTempC());
            m.put("humidity", sample.getHumPct());
            m.put("windSpeed", sample.getWindMps());
            m.put("windDirection", sample.getWindDirText());
            m.put("pressure", sample.getPressureHpa());
            m.put("radiation", sample.getSolarRadWm2());
            m.put("recordTime", sample.getReceivedAt() != null ? sample.getReceivedAt().toString() : null);
            if (batch != null) {
                m.put("soc", batch.getSocPct());
                m.put("batteryAlarm", batch.getAlarmPower());
                m.put("networkAlarm", batch.getAlarmNetwork());
                m.put("storageAlarm", batch.getAlarmStorage());
                m.put("watchdogAlarm", batch.getAlarmWatchdog());
            }
            return m;
        }

        SelfWeatherRecord r = repository.findTopByDeviceIdOrderByRecordTimeDesc(deviceId);
        if (r != null) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("temperature", r.getTemperature());
            m.put("humidity", r.getHumidity());
            m.put("windSpeed", r.getWindSpeed());
            m.put("windDirection", r.getWindDirection());
            m.put("pressure", r.getPressure());
            m.put("radiation", r.getRadiation());
            m.put("soc", r.getSoc());
            m.put("recordTime", r.getRecordTime() != null ? r.getRecordTime().toString() : null);
            m.put("gps", r.getGps());
            m.put("batteryAlarm", r.getBatteryAlarm());
            m.put("networkAlarm", r.getNetworkAlarm());
            m.put("storageAlarm", r.getStorageAlarm());
            m.put("watchdogAlarm", r.getWatchdogAlarm());
            return m;
        }
        return null;
    }

    @GetMapping("/latest")
    public List<Map<String, Object>> latestAll() {
        List<String> deviceIds = sampleRepo.findDistinctDeviceTids();
        if (deviceIds.isEmpty()) {
            return Collections.emptyList();
        }
        return deviceIds.stream().map(tid -> latest(tid)).filter(Objects::nonNull).toList();
    }

    @GetMapping("/samples/{tid}")
    public List<WeatherSample> samples(@PathVariable String tid) {
        return sampleRepo.findByDeviceTidOrderBySampleTsDesc(tid);
    }

    @GetMapping("/batches/{tid}")
    public List<WeatherBatch> batches(@PathVariable String tid) {
        return batchRepo.findByDeviceTidOrderByReceivedAtDesc(tid);
    }

    @GetMapping("/batches/latest/{tid}")
    public WeatherBatch latestBatch(@PathVariable String tid) {
        return batchRepo.findTopByDeviceTidOrderByReceivedAtDesc(tid);
    }
}
