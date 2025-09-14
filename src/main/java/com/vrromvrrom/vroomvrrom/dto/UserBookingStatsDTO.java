package com.vrromvrrom.vroomvrrom.dto;

public class UserBookingStatsDTO {
    private Long userId;
    private String userName;
    private Long totalBookings;

    public UserBookingStatsDTO(Long userId, String userName, Long totalBookings) {
        this.userId = userId;
        this.userName = userName;
        this.totalBookings = totalBookings;
    }

    public Long getUserId() { return userId; }
    public String getUserName() { return userName; }
    public Long getTotalBookings() { return totalBookings; }

    public void setUserId(Long userId) { this.userId = userId; }
    public void setUserName(String userName) { this.userName = userName; }
    public void setTotalBookings(Long totalBookings) { this.totalBookings = totalBookings; }
}
