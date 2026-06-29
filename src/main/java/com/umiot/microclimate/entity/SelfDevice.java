package com.umiot.microclimate.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "self_device")
public class SelfDevice {

    @Id
    private String deviceId;

    private String tid;
    private String fwVersion;
    private LocalDateTime lastSeenAt;
    private Long lastSeq;
    private Long lastAck;
}
