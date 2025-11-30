package org.example.containermanagementsystem.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Container {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "Size cannot be empty")
    @Pattern(regexp = "^(Small|Medium|Large)$", message = "Size must be Small, Medium, or Large")
    @Column(columnDefinition = "VARCHAR(20) NOT NULL")
    private String size;

    @Positive(message = "Price per day must be positive")
    @Column(columnDefinition = "DOUBLE NOT NULL")
    private Double pricePerDay;

    @NotEmpty(message = "Status cannot be empty")
    @Pattern(regexp = "Available|Busy|Maintenance")
    @Column(columnDefinition = "VARCHAR(15) NOT NULL")
    private String status;

    @NotNull(message = "Company id cannot be null")
    @Column(columnDefinition = "INT NOT NULL")
    private Integer companyId;

    @PositiveOrZero
    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer usageCount = 0;

}
