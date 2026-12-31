package com.example.ChatSphereX.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity //Tells Hibernate to manage this class as an entity.
@Table(name = "users") //	Maps the class to the users table.
public class User
{
    @Id //	Marks id as the primary key.
    @GeneratedValue(strategy = GenerationType.IDENTITY) //	Configures automatic ID generation.
    private Long id;

    @NotBlank //	Value must not be null, empty or only spaces.
    @Size(min = 3 ,max = 30)
    private String username;

    @NotBlank
    @Email //	Checks whether the value has a valid email format.
    private String email;

    @NotBlank
    @Size(min = 8,max = 100)
    private String password;

    // Default constructor
    public User() {
    }

    // Parameterized constructor
    public User(Long id, String username, String email, String password) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

//- @GeneratedValue tells Hibernate how the ID should be generated.
//        - GenerationType.IDENTITY tells it to use the database's identity-generation mechanism.
//        - MariaDB actually generates the ID.
