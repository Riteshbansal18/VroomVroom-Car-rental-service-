package com.vrromvrrom.vroomvrrom.controller;

import com.vrromvrrom.vroomvrrom.model.Booking;
import com.vrromvrrom.vroomvrrom.model.Car;
import com.vrromvrrom.vroomvrrom.service.BookingService;
import com.vrromvrrom.vroomvrrom.service.CarService;
import com.vrromvrrom.vroomvrrom.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CarService carService;

    @GetMapping
    public String showBookings(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        return "booking/list";
    }

    @GetMapping("/{id}")
    public String showBookingDetail(@PathVariable Long id, Model model) throws Exception {
        model.addAttribute("booking", bookingService.getBookingById(id));
        return "booking/detail";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("booking", new Booking());
        model.addAttribute("customers", customerService.getAllCustomers());
        model.addAttribute("cars", carService.getAvailableCars());
        return "booking/form";
    }

    @GetMapping("/delete/{id}")
    public String deleteBooking(@PathVariable Long id, Model model) {
        try {
            bookingService.deleteBooking(id);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "redirect:/bookings";
    }
    @GetMapping("/car-stats")
    public String showCarStats(Model model) {
        model.addAttribute("carStats", bookingService.getCarStats());
        return "booking/car-stats";
    }
    @GetMapping("/revenue")
    public String showRevenue(Model model) {
        model.addAttribute("revenueData", bookingService.getTotalRevenue());
        return "booking/revenue";
    }

    @GetMapping("/user-stats")
    public String showUserStats(Model model) {
        model.addAttribute("userStats", bookingService.getUserStats());
        return "booking/user-stats";
    }

    @PostMapping
    public String tryAddBooking(@ModelAttribute Booking booking, Model model) throws Exception {
        Long customerId = booking.getCustomer().getId();
        Long carId = booking.getCar().getId();
        LocalDate startDate = booking.getStartDate();
        LocalDate endDate = booking.getEndDate();
        int quantity = booking.getQuantity();

        Car car = carService.getCarById(carId).orElseThrow(() -> new Exception("Car not found"));

        List<Booking> conflictingBookings = bookingService.findConflictingBookings(carId, startDate, endDate);

        int totalBookedQuantity = conflictingBookings.stream()
                .mapToInt(Booking::getQuantity)
                .sum();

        if (totalBookedQuantity + quantity > car.getTotalQuantity()) {
            Booking lastConflict = conflictingBookings.stream()
                    .max(Comparator.comparing(Booking::getEndDate))
                    .orElseThrow(() -> new Exception("Conflict data invalid"));

            LocalDate suggestedStart = lastConflict.getEndDate().plusDays(1);
            long requestedDays = ChronoUnit.DAYS.between(startDate, endDate);
            LocalDate suggestedEnd = suggestedStart.plusDays(requestedDays);

            booking.setStartDate(suggestedStart);
            booking.setEndDate(suggestedEnd);

            model.addAttribute("error", "Not enough cars available for selected dates. Suggested alternative dates: "
                    + suggestedStart + " to " + suggestedEnd);
            model.addAttribute("booking", booking);
            model.addAttribute("customers", customerService.getAllCustomers());
            model.addAttribute("cars", carService.getAllCars());

            model.addAttribute("cars", carService.getAvailableCars());
            return "booking/form";
        }

        bookingService.addBooking(customerId, carId, quantity, startDate, endDate);
        return "redirect:/bookings";
    }
}
