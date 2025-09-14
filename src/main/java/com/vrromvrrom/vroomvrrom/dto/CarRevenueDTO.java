package com.vrromvrrom.vroomvrrom.dto;

public class CarRevenueDTO {
    private Long carId;
    private String carModel;
    private Double revenue;

    public CarRevenueDTO(Long carId, String carModel, Double revenue) {
        this.carId = carId;
        this.carModel = carModel;
        this.revenue = revenue;
    }

    public Long getCarId() { return carId; }
    public String getCarModel() { return carModel; }
    public Double getRevenue() { return revenue; }

    public void setCarId(Long carId) { this.carId = carId; }
    public void setCarModel(String carModel) { this.carModel = carModel; }
    public void setRevenue(Double revenue) { this.revenue = revenue; }
}
