package com.umiot.microclimate.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

import java.util.List;

@Data
public class BatchMessageDTO {
    private String type;
    private String bid;
    private List<Integer> seq;
    private JsonNode avg;
    private JsonNode stat;
    private JsonNode data;
}
