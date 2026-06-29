package com.umiot.microclimate.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OtaStatusDTO {
    private String type;

    @JsonProperty("device_id")
    private String deviceId;

    private String version;
    private String status;
    private String message;
}
