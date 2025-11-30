package org.example.containermanagementsystem.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "Company name cannot be empty")
    @Column(columnDefinition = "VARCHAR(40) NOT NULL")
    private String name;

    @NotEmpty(message = "License number cannot be empty")
    @Column(columnDefinition = "VARCHAR(30) NOT NULL UNIQUE")
    private String licenseNumber;

    @NotEmpty(message = "City cannot be empty")
    @Column(columnDefinition = "VARCHAR(25) NOT NULL")
    private String city;
}

