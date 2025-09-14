package com.vrromvrrom.vroomvrrom.service;

import com.vrromvrrom.vroomvrrom.model.Booking;
import com.vrromvrrom.vroomvrrom.model.Car;
import com.vrromvrrom.vroomvrrom.model.Customer;
import com.vrromvrrom.vroomvrrom.repository.BookingRepository;
import com.vrromvrrom.vroomvrrom.repository.CarRepository;
import com.vrromvrrom.vroomvrrom.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CarRepository carRepository;

    // Existing method: Get all bookings
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public void deleteBooking(Long id) throws Exception {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new Exception("Booking not found"));
        bookingRepository.delete(booking);
    }

    public Booking getBookingById(Long id) throws Exception {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new Exception("Booking not found"));
    }

    // Existing method: Find conflicting bookings (without quantity sum)
    public List<Booking> findConflictingBookings(Long carId, LocalDate startDate, LocalDate endDate) {
        return bookingRepository.findAll().stream()
                .filter(b -> b.getCar().getId().equals(carId))
                .filter(b -> !b.getStatus().equals("CANCELLED"))
                .filter(b -> !(endDate.isBefore(b.getStartDate()) || startDate.isAfter(b.getEndDate())))
                .collect(Collectors.toList());
    }

    // Updated method: Add booking with quantity conflict checking
    public Booking addBooking(Long userId, Long carId, int quantity, LocalDate startDate, LocalDate endDate) throws Exception {
        Customer customer = customerRepository.findById(userId)
                .orElseThrow(() -> new Exception("Customer not found"));

        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new Exception("Car not found"));

        if (startDate.isAfter(endDate) || startDate.isEqual(endDate)) {
            throw new Exception("End date must be after start date");
        }

        List<Booking> conflictingBookings = findConflictingBookings(carId, startDate, endDate);
        int totalBookedQuantity = conflictingBookings.stream().mapToInt(Booking::getQuantity).sum();

        if (totalBookedQuantity + quantity > car.getTotalQuantity()) {
            throw new Exception("Not enough cars of this model available for selected dates.");
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate);
        BigDecimal totalPrice = car.getBasePricePerDay()
                .multiply(BigDecimal.valueOf(days))
                .multiply(BigDecimal.valueOf(quantity));

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setCar(car);
        booking.setQuantity(quantity);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setTotalPrice(totalPrice.doubleValue());
        booking.setStatus("BOOKED");

        return bookingRepository.save(booking);
    }

    public Map<String, Object> getTotalRevenue() {
        double revenue = bookingRepository.findAll().stream()
                .filter(b -> b.getStatus().equals("BOOKED"))
                .mapToDouble(Booking::getTotalPrice)
                .sum();

        Map<String, Object> map = new HashMap<>();
        map.put("totalRevenue", revenue);
        return map;
    }

    public List<Map<String, Object>> getCarStats() {
        Map<Car, Long> carCount = bookingRepository.findAll().stream()
                .filter(b -> b.getStatus().equals("BOOKED"))
                .collect(Collectors.groupingBy(Booking::getCar, Collectors.counting()));

        return carCount.entrySet().stream().map(entry -> {
            Map<String, Object> m = new HashMap<>();
            m.put("carId", entry.getKey().getId());
            m.put("carModel", entry.getKey().getModel());
            m.put("bookingCount", entry.getValue());
            double revenue = bookingRepository.findAll().stream()
                    .filter(b -> b.getStatus().equals("BOOKED") && b.getCar().equals(entry.getKey()))
                    .mapToDouble(Booking::getTotalPrice)
                    .sum();
            m.put("revenue", revenue);
            return m;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getUserStats() {
        Map<Customer, Long> userCount = bookingRepository.findAll().stream()
                .filter(b -> b.getStatus().equals("BOOKED"))
                .collect(Collectors.groupingBy(Booking::getCustomer, Collectors.counting()));

        return userCount.entrySet().stream().map(entry -> {
            Map<String, Object> m = new HashMap<>();
            m.put("userId", entry.getKey().getId());
            m.put("userName", entry.getKey().getName());
            m.put("bookingCount", entry.getValue());
            double totalSpent = bookingRepository.findAll().stream()
                    .filter(b -> b.getStatus().equals("BOOKED") && b.getCustomer().equals(entry.getKey()))
                    .mapToDouble(Booking::getTotalPrice)
                    .sum();
            m.put("totalSpent", totalSpent);
            return m;
        }).collect(Collectors.toList());
    }
}
