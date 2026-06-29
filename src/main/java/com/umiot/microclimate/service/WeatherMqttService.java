package com.umiot.microclimate.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.umiot.microclimate.dto.BatchMessageDTO;
import com.umiot.microclimate.dto.OnlineMessageDTO;
import com.umiot.microclimate.dto.OtaStatusDTO;
import com.umiot.microclimate.dto.WindDirectionUtil;
import com.umiot.microclimate.entity.SelfDevice;
import com.umiot.microclimate.entity.WeatherBatch;
import com.umiot.microclimate.entity.WeatherSample;
import com.umiot.microclimate.repository.SelfDeviceRepository;
import com.umiot.microclimate.repository.WeatherBatchRepository;
import com.umiot.microclimate.repository.WeatherSampleRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WeatherMqttService {

    private static final long UNIX_TIME_THRESHOLD = 1600000000L;

    private final SelfDeviceRepository deviceRepo;
    private final WeatherBatchRepository batchRepo;
    private final WeatherSampleRepository sampleRepo;

    private final Map<String, WeatherSample> latestSampleByTid = new ConcurrentHashMap<>();
    private final Map<String, WeatherBatch> latestBatchByTid = new ConcurrentHashMap<>();

    public WeatherMqttService(SelfDeviceRepository deviceRepo,
                              WeatherBatchRepository batchRepo,
                              WeatherSampleRepository sampleRepo) {
        this.deviceRepo = deviceRepo;
        this.batchRepo = batchRepo;
        this.sampleRepo = sampleRepo;
    }

    public void handleOnlineMessage(OnlineMessageDTO msg) {
        SelfDevice device = deviceRepo.findById(msg.getId()).orElse(new SelfDevice());
        device.setDeviceId(msg.getId());
        device.setTid(msg.getTid());
        device.setFwVersion(msg.getFw());
        device.setLastSeq(msg.getSeq());
        device.setLastAck(msg.getAck());
        device.setLastSeenAt(LocalDateTime.now());
        deviceRepo.save(device);
    }

    public void handleBatchMessage(BatchMessageDTO msg) {
        String bid = msg.getBid();
        String deviceTid = extractTidFromBid(bid);

        WeatherBatch batch = new WeatherBatch();
        batch.setBatchId(bid);
        batch.setDeviceTid(deviceTid);
        batch.setReceivedAt(LocalDateTime.now());

        if (msg.getSeq() != null && msg.getSeq().size() >= 3) {
            batch.setSeqStart(msg.getSeq().get(0));
            batch.setSeqEnd(msg.getSeq().get(1));
            batch.setSampleCount(msg.getSeq().get(2));
        }

        parseAvgArray(batch, msg.getAvg());
        parseStatArray(batch, msg.getStat());
        batchRepo.save(batch);
        latestBatchByTid.put(deviceTid, batch);

        List<WeatherSample> samples = parseDataArray(deviceTid, bid, msg.getData());
        if (!samples.isEmpty()) {
            sampleRepo.saveAll(samples);
            WeatherSample latest = samples.get(samples.size() - 1);
            latestSampleByTid.put(deviceTid, latest);
        }

        updateDeviceFromBatch(deviceTid, batch);
    }

    public void handleOtaStatus(OtaStatusDTO msg) {
        System.out.printf("OTA状态: device=%s status=%s message=%s%n",
                msg.getDeviceId(), msg.getStatus(), msg.getMessage());
    }

    public WeatherSample getLatestSample(String deviceTid) {
        return latestSampleByTid.get(deviceTid);
    }

    public WeatherBatch getLatestBatch(String deviceTid) {
        return latestBatchByTid.get(deviceTid);
    }

    private String extractTidFromBid(String bid) {
        if (bid == null) return "";
        int idx = bid.lastIndexOf('_');
        if (idx < 0) return bid;
        int idx2 = bid.lastIndexOf('_', idx - 1);
        if (idx2 < 0) return bid;
        return bid.substring(0, idx2);
    }

    private void parseAvgArray(WeatherBatch batch, JsonNode avg) {
        if (avg == null || !avg.isArray()) return;
        int len = avg.size();
        if (len > 0) batch.setAvgTempC(avg.get(0).asDouble());
        if (len > 1) batch.setAvgHumPct(avg.get(1).asDouble());
        if (len > 2) batch.setAvgWindMps(avg.get(2).asDouble());
        if (len > 3) batch.setAvgWindDirDeg(avg.get(3).asInt());
        if (len > 4) batch.setAvgPressureHpa(avg.get(4).asDouble());
        if (len > 5) batch.setAvgSolarRadWm2(avg.get(5).asDouble());
    }

    private void parseStatArray(WeatherBatch batch, JsonNode stat) {
        if (stat == null || !stat.isArray()) return;
        int len = stat.size();
        if (len > 0) batch.setSocPct(stat.get(0).asDouble());
        if (len > 1) batch.setBatteryVoltageV(stat.get(1).asDouble());
        if (len > 2) batch.setBatteryCurrentA(stat.get(2).asDouble());
        if (len > 3) batch.setBatteryPowerW(stat.get(3).asDouble());
        if (len > 4) batch.setMpptValid(stat.get(4).asInt());
        if (len > 5) batch.setAlarmPower(stat.get(5).asInt());
        if (len > 6) batch.setAlarmNetwork(stat.get(6).asInt());
        if (len > 7) batch.setAlarmStorage(stat.get(7).asInt());
        if (len > 8) batch.setAlarmWatchdog(stat.get(8).asInt());
    }

    private List<WeatherSample> parseDataArray(String deviceTid, String bid, JsonNode data) {
        List<WeatherSample> samples = new ArrayList<>();
        if (data == null || !data.isArray()) return samples;

        LocalDateTime now = LocalDateTime.now();
        for (JsonNode row : data) {
            if (row == null || !row.isArray() || row.size() < 8) continue;

            WeatherSample sample = new WeatherSample();
            sample.setDeviceTid(deviceTid);
            sample.setBatchId(bid);
            sample.setSeq(row.get(0).asInt());

            long rawTs = row.get(1).asLong();
            sample.setSampleTs(rawTs);
            sample.setSampleTsType(rawTs < UNIX_TIME_THRESHOLD ? "UPTIME" : "UNIX");
            if (rawTs >= UNIX_TIME_THRESHOLD) {
                sample.setSampleTs(rawTs);
            } else {
                sample.setSampleTs(rawTs);
            }

            sample.setTempC(row.get(2).asDouble());
            sample.setHumPct(row.get(3).asDouble());
            sample.setWindMps(row.get(4).asDouble());

            int windDirIdx = row.get(5).asInt();
            sample.setWindDirIdx(windDirIdx);
            sample.setWindDirText(WindDirectionUtil.fromIndex(windDirIdx));

            sample.setSolarRadWm2(row.get(6).asInt());
            sample.setPressureHpa(row.get(7).asDouble());
            sample.setReceivedAt(now);

            samples.add(sample);
        }
        return samples;
    }

    private void updateDeviceFromBatch(String deviceTid, WeatherBatch batch) {
        String deviceId = deviceTid.replaceAll("([0-9A-Fa-f]{2})(?!$)", "$1:").toUpperCase();
        SelfDevice device = deviceRepo.findById(deviceId).orElse(null);
        if (device == null) {
            device = new SelfDevice();
            device.setDeviceId(deviceId);
            device.setTid(deviceTid);
        }
        device.setLastSeq(batch.getSeqEnd() != null ? batch.getSeqEnd().longValue() : null);
        device.setLastSeenAt(LocalDateTime.now());
        deviceRepo.save(device);
    }
}
