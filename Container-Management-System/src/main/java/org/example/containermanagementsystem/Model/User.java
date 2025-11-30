package org.example.containermanagementsystem.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotEmpty(message = "Username cannot be empty")
    @Column(columnDefinition = "VARCHAR(30) NOT NULL")
    private String name;

    @NotEmpty(message = "Email cannot be empty")
    @Email
    @Column(columnDefinition = "VARCHAR(40) NOT NULL UNIQUE")
    private String email;

    @NotEmpty(message = "Password cannot be empty")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&]).{8,}$",
            message = "Password must be at least 8 characters long and contain letters, digits, and special symbols")
    @Column(columnDefinition = "VARCHAR(20) NOT NULL")
    private String password;

    @NotEmpty(message = "Phone number cannot be empty")
    @Pattern(regexp = "^05\\d{8}$", message = "Phone number must start with 05 and be 10 digits long")
    @Column(columnDefinition = "VARCHAR(15) NOT NULL UNIQUE")
    private String phoneNumber;


    @NotEmpty(message = "City cannot be empty")
    @Column(columnDefinition = "VARCHAR(25) NOT NULL")
    private String city;

    @PositiveOrZero(message = "Balance cannot be negative")
    @Column(columnDefinition = "DOUBLE DEFAULT 0")
    private Double balance;
}
