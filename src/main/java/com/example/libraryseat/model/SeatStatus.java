package com.example.libraryseat.model;

public enum SeatStatus {
    AVAILABLE("空闲"),
    RESERVED("已预约"),
    OCCUPIED("使用中"),
    MAINTENANCE("维护中");

    private final String label;

    SeatStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
