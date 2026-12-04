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
}
