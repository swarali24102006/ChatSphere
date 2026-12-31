package com.example.ChatSphereX.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice 	//Handles exceptions from all REST controllers.
public class GlobalExceptionHandler
{
    @ExceptionHandler(IllegalArgumentException.class) //	Specifies which exception this method handles.
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException e)
    {
        String message = e.getMessage();

        if(message.equals("Username already exists") || message.equals("Email already exists"))
        {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(message);
        }
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(message);
    }
}
