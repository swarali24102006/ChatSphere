package com.example.ChatSphereX.Repository;

import com.example.ChatSphereX.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long>
{
    Optional<User> findByUsernameOrEmail(String username ,String email); //Spring Data JPA automatically creates the database query for us.
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}

//- UserRepository: Our repository interface.
//- JpaRepository: An interface provided by Spring Data JPA.
// - User: The Entity this repository will manage.
//- Long: The data type of the primary key (id).


//Spring Data JPA generates the required database query and returns the matching user inside an Optional.
//
//Why Optional<User>?
//
//Because the email might not exist. Instead of returning null, the method can return an empty Optional.


//3. How does Spring understand these method names?
//This is an important feature of Spring Data JPA called Query Method Derivation.
//
//Spring reads the method name and generates the appropriate query.