package org.example.containermanagementsystem.Model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "Driver name cannot be empty")
    @Column(columnDefinition = "VARCHAR(35) NOT NULL")
    private String name;

    @NotEmpty(message = "Phone cannot be empty")
    @Column(columnDefinition = "VARCHAR(15) NOT NULL")
    private String phone;

    @NotNull(message = "Availability must be provided")
    @Column(columnDefinition = "BOOLEAN NOT NULL")
    private Boolean isAvailable;

    @NotNull(message = "Company id cannot be null")
    @Column(columnDefinition = "INT NOT NULL")
    private Integer companyId;
}
