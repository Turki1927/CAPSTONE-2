package org.example.containermanagementsystem.Controller;

import lombok.RequiredArgsConstructor;
import org.example.containermanagementsystem.Api.ApiResponse;
import org.example.containermanagementsystem.Model.User;
import org.example.containermanagementsystem.Service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/get")
    public ResponseEntity getAllUsers() {
        return ResponseEntity.status(200).body(userService.getAllUsers());
    }

    @PostMapping("/add")
    public ResponseEntity addUser(@Valid @RequestBody User user, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }

        userService.addUser(user);
        return ResponseEntity.status(200).body(new ApiResponse("User added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity updateUser(@PathVariable Integer id, @Valid @RequestBody User user, Errors errors) {

        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }

        boolean isUpdated = userService.updateUser(id, user);

        if (isUpdated) {
            return ResponseEntity.status(200).body(new ApiResponse("User updated successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("User not found"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity deleteUser(@PathVariable Integer id) {

        boolean isDeleted = userService.deleteUser(id);

        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("User deleted successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("User not found"));
    }





    @PutMapping("/recharge/{userId}/{amount}")
    public ResponseEntity<?> rechargeBalance(
            @PathVariable Integer userId,
            @PathVariable double amount) {

        int result = userService.rechargeBalance(userId, amount);

        if (result == 1) {
            return ResponseEntity.status(400).body(new ApiResponse("User not found"));
        }
        else if (result == 2) {
            return ResponseEntity.status(400).body(new ApiResponse("Amount must be greater than 0"));
        }
        else { // result
            return ResponseEntity.status(200).body(new ApiResponse("Balance recharged successfully"));
        }
    }







    @GetMapping("/get-id/{id}")
    public ResponseEntity getUserById(@PathVariable Integer id) {
        return ResponseEntity.status(200).body(userService.getUserById(id));
    }
}
