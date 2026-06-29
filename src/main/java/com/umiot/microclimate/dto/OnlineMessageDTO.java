package com.umiot.microclimate.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OnlineMessageDTO {
    private String type;
    private String id;
    private String tid;
    private String fw;
    private Long seq;
    private Long ack;
    private Long ms;
}
