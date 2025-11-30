package org.example.containermanagementsystem.Service;

import lombok.RequiredArgsConstructor;
import org.example.containermanagementsystem.Model.User;
import org.example.containermanagementsystem.Repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void addUser(User user) {
        userRepository.save(user);
    }

    public boolean updateUser(Integer id, User user) {
        User oldUser = userRepository.findUserById(id);

        if (oldUser == null) {
            return false;
        }

        oldUser.setName(user.getName());
        oldUser.setEmail(user.getEmail());
        oldUser.setPassword(user.getPassword());
        oldUser.setPhoneNumber(user.getPhoneNumber());
        oldUser.setCity(user.getCity());
        oldUser.setBalance(user.getBalance());

        userRepository.save(oldUser);
        return true;
    }

    public boolean deleteUser(Integer id) {
        User user = userRepository.findUserById(id);

        if (user == null) {
            return false;
        }

        userRepository.delete(user);
        return true;
    }


    public int rechargeBalance(Integer userId, double amount) {

        User user = userRepository.findUserById(userId);

        if (user == null) {
            return 1; // User not found
        }

        if (amount <= 0) {
            return 2; // invalid amount
        }

        // Increase balance
        user.setBalance(user.getBalance() + amount);
        userRepository.save(user);

        return 3; // success
    }









    public User getUserById(Integer id) {
        return userRepository.findUserById(id);
    }
}
