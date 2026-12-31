package com.example.ChatSphereX.Service;

import com.example.ChatSphereX.Entity.User;
import com.example.ChatSphereX.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private  UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User registerUser(User user)
    {
        if(userRepository.existsByUsername(user.getUsername()))
        {
            throw new IllegalArgumentException("Username already exists");
        }
        if(userRepository.existsByEmail(user.getEmail()))
        {
            throw new IllegalArgumentException("Email already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    public User loginUser(String usernameOrEmail,String password)
    {
        Optional<User> optionalUser = userRepository.findByUsernameOrEmail(usernameOrEmail,usernameOrEmail);

        if(optionalUser.isEmpty())
        {
            throw new IllegalArgumentException("Invalid username/email");
        }

        User user = optionalUser.get();

        if(!passwordEncoder.matches(password,user.getPassword()))
        {
            throw new IllegalArgumentException("Invalid Password");
        }

        return user;
    }
}