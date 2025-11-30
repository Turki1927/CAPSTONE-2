package org.example.containermanagementsystem.Service;

import lombok.RequiredArgsConstructor;
import org.example.containermanagementsystem.Model.PaymentContainer;
import org.example.containermanagementsystem.Model.User;
import org.example.containermanagementsystem.Repository.PaymentContainerRepository;
import org.example.containermanagementsystem.Repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentContainerService {

    private final PaymentContainerRepository paymentContainerRepository;
    private final UserRepository userRepository;
    private  final WhatsAppService whatsAppService;


    public void recordPayment(Integer userId, Integer orderId, double amount) {

        PaymentContainer payment = new PaymentContainer();
        payment.setUserId(userId);
        payment.setContainerOrderId(orderId);
        payment.setAmount(amount);
        payment.setDate(LocalDate.now());

        paymentContainerRepository.save(payment);
    }


    public List<PaymentContainer> getPaymentsForUser(Integer userId) {

        User user = userRepository.findUserById(userId);
        if (user == null) {
            return null;  // user not found
        }

        return paymentContainerRepository.findByUserId(userId);
    }


    public List<PaymentContainer> getPaymentsForOrder(Integer orderId) {
        return paymentContainerRepository.findByContainerOrderId(orderId);
    }


    public List<PaymentContainer> getAllPayments() {
        return paymentContainerRepository.findAll();
    }


    public int sendPaymentsToMyWhatsApp(Integer userId) {

        User user = userRepository.findUserById(userId);
        if (user == null) {
            return 1; // user not found
        }

        List<PaymentContainer> payments = paymentContainerRepository.findByUserId(userId);
        if (payments.isEmpty()) {
            return 2; // no payments found
        }


        String to = "966531042894";

        StringBuilder msg = new StringBuilder();
        msg.append("💳 *User Order Summary*\n");
        msg.append("👤 User: ").append(user.getName()).append("\n\n");

        for (PaymentContainer p : payments) {
            msg.append("🆔 Order ID: ").append(p.getContainerOrderId()).append("\n");
            msg.append("💰 Amount: ").append(p.getAmount()).append(" SAR\n");
            msg.append("📅 Date: ").append(p.getDate()).append("\n");
            msg.append("-----------------------------\n");
        }

        whatsAppService.sendMessage(to, msg.toString());
        return 3;
    }






}
