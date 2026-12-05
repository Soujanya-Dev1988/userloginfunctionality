package com.soujanya.loginapp;

import java.util.List;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
public class UserController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/api/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @PostMapping("/api/login")
    public String login(@RequestBody LoginRequest request) {
        User user = userRepository.findByUsername(request.username());

        if (user == null) {
            return "Wrong username or password";
        }

        if (passwordEncoder.matches(request.password(), user.getPassword())) {
            return "Login successful";
        }

        return "Wrong username or password";
    }

    @PostMapping("/api/signup")
    public String signup(@RequestBody LoginRequest request) {
        User existing = userRepository.findByUsername(request.username());

        if (existing != null) {
            return "Username already taken";
        }

        String hashedPassword = passwordEncoder.encode(request.password());
        User newUser = new User(request.username(), hashedPassword);
        userRepository.save(newUser);
        return "Sign up successful";
    }

    @PostMapping("/api/details")
    public String saveDetails(@RequestBody DetailsRequest request) {
        User user = userRepository.findByUsername(request.username());

        if (user == null) {
            return "User not found";
        }

        if (!request.phone().matches("[0-9]{3}-[0-9]{3}-[0-9]{4}")) {
            return "Phone number must look like 309-776-6751";
        }

        user.updateDetails(request.firstName(), request.lastName(), request.address(), request.phone());
        userRepository.save(user);

        return "Details saved successfully";
    }
}
