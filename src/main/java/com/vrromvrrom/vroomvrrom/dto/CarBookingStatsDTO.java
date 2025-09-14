package com.vrromvrrom.vroomvrrom.dto;

public class CarBookingStatsDTO {
    private Long carId;
    private String carModel;
    private Long totalBookings;

    public CarBookingStatsDTO(Long carId, String carModel, Long totalBookings) {
        this.carId = carId;
        this.carModel = carModel;
        this.totalBookings = totalBookings;
    }

    public Long getCarId() { return carId; }
    public String getCarModel() { return carModel; }
    public Long getTotalBookings() { return totalBookings; }

    public void setCarId(Long carId) { this.carId = carId; }
    public void setCarModel(String carModel) { this.carModel = carModel; }
    public void setTotalBookings(Long totalBookings) { this.totalBookings = totalBookings; }
}
