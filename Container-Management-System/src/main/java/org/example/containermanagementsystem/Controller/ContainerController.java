package org.example.containermanagementsystem.Controller;

import lombok.RequiredArgsConstructor;
import org.example.containermanagementsystem.Api.ApiResponse;
import org.example.containermanagementsystem.Model.Container;
import org.example.containermanagementsystem.Service.ContainerService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/container")
@RequiredArgsConstructor
public class ContainerController {

    private final ContainerService containerService;

    @GetMapping("/get")
    public ResponseEntity getAllContainers() {
        return ResponseEntity.status(200).body(containerService.getAllContainers());
    }

    @PostMapping("/add")
    public ResponseEntity addContainer(@Valid @RequestBody Container container, Errors errors) {

        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(new ApiResponse(errors.getFieldError().getDefaultMessage()));
        }

        int result = containerService.addContainer(container);

        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("Company not found"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Container added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity updateContainer(@PathVariable Integer id, @Valid @RequestBody Container container, Errors errors) {

        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(new ApiResponse(errors.getFieldError().getDefaultMessage()));
        }

        int result = containerService.updateContainer(id, container);

        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("Container not found"));
        }

        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("Company not found"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Container updated successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity deleteContainer(@PathVariable Integer id) {

        int result = containerService.deleteContainer(id);

        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("Container not found"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Container deleted successfully"));
    }




    @GetMapping("/company-summary/{companyId}")
    public ResponseEntity<?> getCompanySummary(@PathVariable Integer companyId) {

        String message = containerService.getCompanyContainerStats(companyId);

        if (message.equals("Company not found")) {
            return ResponseEntity.status(400).body(new ApiResponse("Company not found"));
        }

        return ResponseEntity.status(200).body(new ApiResponse(message));
    }






    @GetMapping("/get-id/{id}")
    public ResponseEntity getById(@PathVariable Integer id) {
        Container container = containerService.getById(id);

        if (container == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Container not found"));
        }

        return ResponseEntity.status(200).body(container);
    }
}
