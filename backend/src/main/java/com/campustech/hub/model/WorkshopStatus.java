package com.campustech.hub.model;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;

public enum WorkshopStatus {
    SCHEDULED("PROGRAMADO"),
    IN_PROGRESS("EN_CURSO"),
    COMPLETED("FINALIZADO"),
    CANCELED("CANCELADO");

    @EnumeratedValue
    private final String code;

    WorkshopStatus(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    public static WorkshopStatus fromCode(String code){
        for (WorkshopStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }

        throw new IllegalArgumentException("Invalid workshop status");
    }
}
