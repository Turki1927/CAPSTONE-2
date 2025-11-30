package org.example.containermanagementsystem.Repository;

import org.example.containermanagementsystem.Model.PaymentContainer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentContainerRepository extends JpaRepository<PaymentContainer, Integer> {

    PaymentContainer findPaymentContainerById(Integer id);

    List<PaymentContainer> findByUserId(Integer userId);

    List<PaymentContainer> findByContainerOrderId(Integer orderId);


}
