package org.example.containermanagementsystem.Controller;

import lombok.RequiredArgsConstructor;
import org.example.containermanagementsystem.Api.ApiResponse;
import org.example.containermanagementsystem.Model.PaymentContainer;
import org.example.containermanagementsystem.Service.PaymentContainerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
public class PaymentContainerController {

    private final PaymentContainerService paymentContainerService;

    // ---------------------------------------------------------
    //  Get all payments for a specific user
    // ---------------------------------------------------------
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserPayments(@PathVariable Integer userId) {

        List<PaymentContainer> payments = paymentContainerService.getPaymentsForUser(userId);

        if (payments == null) {
            return ResponseEntity.status(400).body(new ApiResponse("User not found"));
        }

        if (payments.isEmpty()) {
            return ResponseEntity.status(200).body(new ApiResponse("No payment records found for this user"));
        }

        return ResponseEntity.status(200).body(payments);
    }

    // ---------------------------------------------------------
    // Get payment history for a specific order
    // ---------------------------------------------------------
    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getOrderPayments(@PathVariable Integer orderId) {

        List<PaymentContainer> payments = paymentContainerService.getPaymentsForOrder(orderId);

        if (payments.isEmpty()) {
            return ResponseEntity.status(200).body(new ApiResponse("No payment records found for this order"));
        }

        return ResponseEntity.status(200).body(payments);
    }

    // ---------------------------------------------------------
    // Get ALL payments (for system admin)
    // ---------------------------------------------------------
    @GetMapping("/all")
    public ResponseEntity<?> getAllPayments() {

        List<PaymentContainer> payments = paymentContainerService.getAllPayments();

        if (payments.isEmpty()) {
            return ResponseEntity.status(200).body(new ApiResponse("No payment records found"));
        }

        return ResponseEntity.status(200).body(payments);
    }



    @GetMapping("/send-to-user/{userId}")
    public ResponseEntity sendPaymentsToMyWhatsApp(@PathVariable Integer userId) {

        int result = paymentContainerService.sendPaymentsToMyWhatsApp(userId);

        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("User not found"));
        }

        if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("No payments found for this user"));
        }

        return ResponseEntity.status(200).body(new ApiResponse(" Payments sent to your WhatsApp successfully"));
    }




}
