package com.umiot.microclimate.dto;

public final class WindDirectionUtil {

    private static final String[] DIRECTIONS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};

    private WindDirectionUtil() {}

    public static String fromIndex(int index) {
        if (index < 0 || index >= DIRECTIONS.length) {
            return "N";
        }
        return DIRECTIONS[index];
    }
}
