package com.example.ChatSphereX.Controller;

import com.example.ChatSphereX.Entity.User;
import com.example.ChatSphereX.Service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController
{
    @Autowired()
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody User user)
    {
        User savedUser = userService.registerUser(user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User registered successfully Username : "
                       +savedUser.getUsername()
                        +"Email : "+savedUser.getEmail()
                );

    }
    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestBody User user)
    {
        User logggedUser = userService.loginUser(user.getUsername(), user.getPassword());

        return ResponseEntity.ok("Login Successful! Welcome "+logggedUser.getUsername());
    }
}
