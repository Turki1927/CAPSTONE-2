package org.example.containermanagementsystem.Controller;

import lombok.RequiredArgsConstructor;
import org.example.containermanagementsystem.Api.ApiResponse;
import org.example.containermanagementsystem.Model.Driver;
import org.example.containermanagementsystem.Service.DriverService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/driver")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @GetMapping("/get")
    public ResponseEntity getAllDrivers() {
        return ResponseEntity.status(200).body(driverService.getAllDrivers());
    }

    @PostMapping("/add")
    public ResponseEntity addDriver(@Valid @RequestBody Driver driver, Errors errors) {

        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }

        int result = driverService.addDriver(driver);

        if (result == 1) {
            return ResponseEntity.status(200).body(new ApiResponse("Driver added successfully"));
        } else if (result == 3) {
            return ResponseEntity.status(400).body(new ApiResponse("Company not found"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Unknown error"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity updateDriver(@PathVariable Integer id,
                                       @Valid @RequestBody Driver driver,
                                       Errors errors) {

        if (errors.hasErrors()) {
            return ResponseEntity.status(400)
                    .body(errors.getFieldError().getDefaultMessage());
        }

        int result = driverService.updateDriver(id, driver);

        if (result == 1) {
            return ResponseEntity.status(200).body(new ApiResponse("Driver updated successfully"));
        } else if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("Driver not found"));
        } else if (result == 3) {
            return ResponseEntity.status(400).body(new ApiResponse("Company not found"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Unknown error"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity deleteDriver(@PathVariable Integer id) {

        int result = driverService.deleteDriver(id);

        if (result == 1) {
            return ResponseEntity.status(200).body(new ApiResponse("Driver deleted successfully"));
        } else if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("Driver not found"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Unknown error"));
    }

    @GetMapping("/get-id/{id}")
    public ResponseEntity getDriverById(@PathVariable Integer id) {
        return ResponseEntity.status(200).body(driverService.getDriverById(id));
    }
}
