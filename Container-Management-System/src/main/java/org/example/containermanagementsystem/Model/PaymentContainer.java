package org.example.containermanagementsystem.Model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class PaymentContainer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "User id cannot be null")
    @Column(columnDefinition = "INT NOT NULL")
    private Integer userId;

    @NotNull(message = "Container order id cannot be null")
    @Column(columnDefinition = "INT NOT NULL")
    private Integer containerOrderId;

    @Positive(message = "Amount must be positive")
    @Column(columnDefinition = "DOUBLE NOT NULL")
    private Double amount;

    private LocalDate date;
}
