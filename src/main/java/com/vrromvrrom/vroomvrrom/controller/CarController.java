package com.vrromvrrom.vroomvrrom.controller;

import com.vrromvrrom.vroomvrrom.model.Car;
import com.vrromvrrom.vroomvrrom.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Optional;

@Controller
@RequestMapping("/cars")
public class CarController {

    @Autowired
    private CarService carService;

    // Show all cars
    @GetMapping
    public String showCarList(Model model) {
        model.addAttribute("cars", carService.getAllCars());
        return "car/list";
    }

    // Show details of one car
    @GetMapping("/{id}")
    public String showCarDetail(@PathVariable Long id, Model model) {
        Optional<Car> car = carService.getCarById(id);
        if (car.isPresent()) {
            model.addAttribute("car", car.get());
            return "car/detail";
        } else {
            return "redirect:/cars"; // Or a not found page
        }
    }
    // Show form to add new car
    @GetMapping("/new")
    public String showNewCarForm(Model model) {
        model.addAttribute("car", new Car());
        return "car/form";
    }

    // Process new car form submission
    @PostMapping("/save")
    public String saveCar(@ModelAttribute("car") Car car) {
        carService.add(car);
        return "redirect:/cars";
    }
    // Show car creation form
    @GetMapping("/form")
    public String showCreateForm(Model model) {
        model.addAttribute("car", new Car());
        return "car/form";
    }

    // Handle car creation POST
    @PostMapping
    public String addCar(@ModelAttribute Car car) {
        // Ensure basePricePerDay is properly set as BigDecimal (Spring will bind automatically if form field is correct)
        carService.addCar(car);
        return "redirect:/cars";
    }

    // Show car edit form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Car> car = carService.getCarById(id);
        if (car.isPresent()) {
            model.addAttribute("car", car.get());
            return "car/form";
        } else {
            return "redirect:/cars"; // Or a not found page
        }
    }

    // Handle car update POST
    @PostMapping("/edit/{id}")
    public String updateCar(@PathVariable Long id, @ModelAttribute Car carDetails) {
        carService.updateCar(id, carDetails);
        return "redirect:/cars";
    }

    // Delete car by ID
    @GetMapping("/delete/{id}")
    public String deleteCar(@PathVariable Long id) {
        carService.deleteCar(id);
        return "redirect:/cars";
    }
}
