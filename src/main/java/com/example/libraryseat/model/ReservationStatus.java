package com.example.libraryseat.model;

public enum ReservationStatus {
    RESERVED("已预约"),
    CHECKED_IN("已签到"),
    CANCELLED("已取消"),
    COMPLETED("已完成");

    private final String label;

    ReservationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
