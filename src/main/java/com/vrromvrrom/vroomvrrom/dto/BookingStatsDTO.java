package com.vrromvrrom.vroomvrrom.dto;

public class BookingStatsDTO {
    private String name;
    private double value;

    public BookingStatsDTO(String name, double value) {
        this.name = name;
        this.value = value;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
}
