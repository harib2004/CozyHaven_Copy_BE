package com.hexaware.cozyhaven.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hexaware.cozyhaven.dto.AuthResponse;
import com.hexaware.cozyhaven.dto.LoginRequest;
import com.hexaware.cozyhaven.dto.UserDTO;
import com.hexaware.cozyhaven.entity.User;
import com.hexaware.cozyhaven.service.IUserService;
import com.hexaware.cozyhaven.service.JwtService;

import jakarta.validation.Valid;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private IUserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;
    
    @PostMapping("/register")
    public String registerUser(@Valid @RequestBody User user) { 
        userService.registerUser(user);
        return "User Registered";
    }
    
    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest loginRequest) {
        // 1. Ask the guard to check the credentials
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginRequest.getEmail(), 
                loginRequest.getPassword()
            )
        );

        // 2. If valid, generate the "Key Card" (Token)
        final String jwt = jwtService.generateToken(loginRequest.getEmail());
        
        // 3. Send the card back to the user
        return new AuthResponse(jwt);
    }
    
    @GetMapping("/{userId}")
    public UserDTO getUserById(@PathVariable Integer userId) { 
        User user = userService.getUserById(userId);
        return setDTO(user);
    }

    @GetMapping("/all")
    public List<UserDTO> getAllUsers() {
        List<User> users = userService.getAllUsers();
        List<UserDTO> usersDto = new ArrayList<>();
        for (User user : users) {
            usersDto.add(setDTO(user));
        }
        return usersDto;
    }
    
    @DeleteMapping("/delete/{userId}")
    public String deleteUser(@PathVariable Integer userId) {
        userService.deleteUser(userId);
        return "User with ID " + userId + " deleted";
    }
    
    @PutMapping("/update/{userId}")
    public UserDTO updateUser(@PathVariable Integer userId, @Valid @RequestBody User userDetails) {
        User updatedUser = userService.updateUser(userId, userDetails);
        return setDTO(updatedUser);
    }
    
    private UserDTO setDTO(User user) {
        if (user == null) return null;
        UserDTO dto = new UserDTO();
        dto.setUserId(user.getUserId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setGender(user.getGender());
        dto.setPhone(user.getPhone());
        dto.setAddress(user.getAddress());
        dto.setRole(user.getRole());
        return dto;
    }
}