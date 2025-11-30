package org.example.containermanagementsystem.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class ContainerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "User id cannot be null")
    @Column(columnDefinition = "INT NOT NULL")
    private Integer userId;

    @NotNull(message = "Container id cannot be null")
    @Column(columnDefinition = "INT NOT NULL")
    private Integer containerId;

    @Column(columnDefinition = "INT")
    private Integer driverId;

    @NotEmpty(message = "Location cannot be empty")
    @Column(columnDefinition = "VARCHAR(120) NOT NULL")
    private String location;

    @NotNull(message = "Start date cannot be null")
    private LocalDate startDate;

    @NotNull(message = "End date cannot be null")
    private LocalDate endDate;

    @PositiveOrZero(message = "Total price must be zero or positive")
    private Double totalPrice;

//    @NotEmpty(message = "Status cannot be empty")
    @Pattern(
            regexp = "Pending|Accepted|Rejected|Completed|ReturnRequested|Returned",
            message = "Status must be Pending, Accepted, Rejected, Completed, ReturnRequested, or Returned"
    )
    @Column(columnDefinition = "VARCHAR(20) NOT NULL")
    private String status;

    private LocalDate orderDate;

}
