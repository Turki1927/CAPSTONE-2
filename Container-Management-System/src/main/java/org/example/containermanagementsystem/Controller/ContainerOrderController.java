package org.example.containermanagementsystem.Controller;

import lombok.RequiredArgsConstructor;
import org.example.containermanagementsystem.Api.ApiResponse;
import org.example.containermanagementsystem.Model.ContainerOrder;
import org.example.containermanagementsystem.Service.ContainerOrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/v1/container-order")
@RequiredArgsConstructor
public class ContainerOrderController {

    private final ContainerOrderService containerOrderService;

    // -----------------------------------------
    // CREATE ORDER
    // -----------------------------------------
    @PostMapping("/create")
    public ResponseEntity createOrder(@Valid @RequestBody ContainerOrder order, Errors errors) {

        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }

        int result = containerOrderService.createOrder(order);

        switch (result) {
            case 1:
                return ResponseEntity.status(400).body(new ApiResponse("User not found"));
            case 2:
                return ResponseEntity.status(400).body(new ApiResponse("Container not found"));
            case 3:
                return ResponseEntity.status(400).body(new ApiResponse("Container is not available"));
            case 4:
                return ResponseEntity.status(400).body(new ApiResponse("No available driver"));
            case 5:
                return ResponseEntity.status(400).body(new ApiResponse("Invalid date range"));
            case 6:
                return ResponseEntity.status(400).body(new ApiResponse("Insufficient balance"));
            case 7:
                return ResponseEntity.status(200).body(new ApiResponse("Order created successfully"));
            default:
                return ResponseEntity.status(400).body(new ApiResponse("Unknown error"));
        }
    }

    // -----------------------------------------
    // ACCEPT ORDER
    // -----------------------------------------
    @PutMapping("/accept/{orderId}")
    public ResponseEntity acceptOrder(@PathVariable Integer orderId) {

        int result = containerOrderService.acceptOrder(orderId);

        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("Order not found"));
        }
        if(result==3){
            return ResponseEntity.status(400).body(new ApiResponse("the order must be Pending"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Order accepted"));
    }

    // -----------------------------------------
    // REJECT ORDER
    // -----------------------------------------
    @PutMapping("/reject/{orderId}")
    public ResponseEntity rejectOrder(@PathVariable Integer orderId) {

        int result = containerOrderService.rejectOrder(orderId);

        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("Order not found"));
        }
        if(result==3){
            return ResponseEntity.status(400).body(new ApiResponse("the order must be Pending"));
        }


        return ResponseEntity.status(200).body(new ApiResponse("Order rejected"));
    }

    // -----------------------------------------
    // COMPLETE ORDER
    // -----------------------------------------
    @PutMapping("/complete/{orderId}")
    public ResponseEntity completeOrder(@PathVariable Integer orderId) {

        int result = containerOrderService.completeOrder(orderId);

        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("Order not found"));
        }
        if(result==3){
            return ResponseEntity.status(400).body(new ApiResponse("the order must be Accepted"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Order completed"));
    }

    // User Return Request
    @PutMapping("/request-return/{orderId}")
    public ResponseEntity requestReturn(@PathVariable Integer orderId) {

        int result = containerOrderService.requestReturn(orderId);

        if (result == 1)
            return ResponseEntity.status(400).body(new ApiResponse("Order not found"));

        if (result == 2)
            return ResponseEntity.status(400).body(new ApiResponse("Order must be completed before requesting return"));

        return ResponseEntity.status(200).body(new ApiResponse("Return request submitted"));
    }

    // Driver confirm for return
    @PutMapping("/confirm-return/{orderId}")
    public ResponseEntity confirmReturn(@PathVariable Integer orderId) {

        int result = containerOrderService.confirmReturn(orderId);

        if (result == 1)
            return ResponseEntity.status(400).body(new ApiResponse("Order not found"));

        if (result == 2)
            return ResponseEntity.status(400).body(new ApiResponse("Order is not in ReturnRequested status"));

        return ResponseEntity.status(200).body(new ApiResponse("Container returned successfully"));
    }


    @PutMapping("/check-maintenance/{containerId}")
    public ResponseEntity checkMaintenance(@PathVariable Integer containerId) {

        int result = containerOrderService.checkContainerMaintenance(containerId);

        if (result == 1)
            return ResponseEntity.status(400).body(new ApiResponse("Container not found"));

        if (result == 2)
            return ResponseEntity.status(200).body(new ApiResponse("Container usage is acceptable"));

        return ResponseEntity.status(200).body(new ApiResponse("Container moved to Maintenance"));
    }


    @PutMapping("/extend/{orderId}/{days}")
    public ResponseEntity<?> extendOrder(@PathVariable Integer orderId, @PathVariable int days) {

        int result = containerOrderService.extendOrder(orderId, days);

        if (result == 0)
            return ResponseEntity.status(400).body(new ApiResponse("Days must be greater than 0"));

        if (result == 1)
            return ResponseEntity.status(400).body(new ApiResponse("Order not found"));

        if (result == 2)
            return ResponseEntity.status(400).body(new ApiResponse("Order status does not allow extension"));

        if (result == 3)
            return ResponseEntity.status(400).body(new ApiResponse("Container not found"));

        if (result == 4)
            return ResponseEntity.status(400).body(new ApiResponse("User not found"));

        if (result == 5)
            return ResponseEntity.status(400).body(new ApiResponse("Insufficient balance"));

        return ResponseEntity.status(200).body(new ApiResponse("Order extended successfully"));
    }

    @GetMapping("/remaining-days/{orderId}")
    public ResponseEntity getRemainingDays(@PathVariable Integer orderId) {

        int result = containerOrderService.getRemainingDays(orderId);

        // Order not found
        if (result == -1) {
            return ResponseEntity.status(400).body(new ApiResponse("Order not found"));
        }

        // Rental expired
        if (result == 0) {
            return ResponseEntity.status(200).body(new ApiResponse("The rental period has ended"));
        }

        // Only 1 day left
        if (result == 1) {
            return ResponseEntity.status(200).body(new ApiResponse("1 day left until rental ends"));
        }

        // Multiple days left
        return ResponseEntity.status(200).body(new ApiResponse(result + " days left until rental ends"));
    }





    @GetMapping("/late-fee/{orderId}")
    public ResponseEntity<?> getLateFee(@PathVariable Integer orderId) {

        String message = containerOrderService.calculateLateFee(orderId);

        if (message.equals("Order not found")) {
            return ResponseEntity.status(400).body(new ApiResponse("Order not found"));

        } else if (message.equals("Container not found")) {
            return ResponseEntity.status(400).body(new ApiResponse("Container not found"));

        } else if (message.equals("Late fee can only be calculated for completed orders")) {
            return ResponseEntity.status(400).body(new ApiResponse("Late fee can only be calculated for completed orders"));

        } else if (message.equals("No late fee. Rental is still active.")) {
            return ResponseEntity.status(200).body(new ApiResponse("No late fee. Rental is still active."));

        } else {
            // Success case
            return ResponseEntity.status(200).body(new ApiResponse(message));
        }
    }





    @GetMapping("/driver-overdue/{driverId}")
    public ResponseEntity<?> getDriverOverdue(@PathVariable Integer driverId) {

        List<ContainerOrder> overdue = containerOrderService.getDriverOverdueOrders(driverId);

        // Driver not found
        if (overdue == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Driver not found"));
        }

        // No overdue orders for this driver
        if (overdue.isEmpty()) {
            return ResponseEntity.status(200).body(new ApiResponse("No overdue orders for this driver"));
        }

        // Success
        return ResponseEntity.status(200).body(overdue);
    }






    @GetMapping("/driver/next-return/{driverId}")
    public ResponseEntity<?> getNextReturn(@PathVariable Integer driverId) {

        String message = containerOrderService.getNextReturnDateForDriver(driverId);

        if (message.equals("Driver not found")) {
            return ResponseEntity.status(400).body(new ApiResponse("Driver not found"));
        }
        else if (message.equals("No upcoming returns for this driver")) {
            return ResponseEntity.status(200).body(new ApiResponse("No upcoming returns for this driver"));
        }
        else {
            return ResponseEntity.status(200).body(new ApiResponse(message));
        }
    }



    // -----------------------------------------
    // GET ORDER BY ID
    // -----------------------------------------
    @GetMapping("/get/{id}")
    public ResponseEntity getOrderById(@PathVariable Integer id) {
        return ResponseEntity.status(200).body(containerOrderService.getOrderById(id));
    }

    // -----------------------------------------
    // GET ALL ORDERS
    // -----------------------------------------
    @GetMapping("/get")
    public ResponseEntity getAllOrders() {
        return ResponseEntity.status(200).body(containerOrderService.getAllOrders());
    }
}
