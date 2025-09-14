package com.vrromvrrom.vroomvrrom.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vrromvrrom.vroomvrrom.model.Car;
import com.vrromvrrom.vroomvrrom.repository.CarRepository;

@Service
public class CarService {

    @Autowired
    private CarRepository carRepository;

    public List<Car> getAllCars() {
        return carRepository.findAll();
    }
    public Car add(Car car) {
        return carRepository.save(car);
    }
    public List<Car> getAvailableCars() {
        return carRepository.findByAvailableTrue();
    }
    public Optional<Car> getCarById(Long id) {
        return carRepository.findById(id);
    }

    public Car addCar(Car car) {
        return carRepository.save(car);
    }

    public Car updateCar(Long id, Car carDetails) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Car not found with id " + id));

        car.setModel(carDetails.getModel());
        car.setBrand(carDetails.getBrand());
        car.setBasePricePerDay(carDetails.getBasePricePerDay());
        car.setTotalQuantity(carDetails.getTotalQuantity());

         car.setAvailable(carDetails.isAvailable());

        return carRepository.save(car);
    }
    public void deleteCar(Long id) {
        carRepository.deleteById(id);
    }
}
