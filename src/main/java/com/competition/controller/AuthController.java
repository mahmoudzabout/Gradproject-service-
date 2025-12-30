package com.competition.controller;

import com.competition.dto.RegisterRequest;
import com.competition.dto.UserDTO;
import com.competition.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController - Handles authentication and registration endpoints
 * 
 * Endpoint: /auth
 * 
 * @author Competition Platform Team
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Register a new user
     * 
     * POST /auth/register
     * 
     * @param request Registration data (name, username, bio)
     * @return Created user data
     */
    @PostMapping("/register")
    public ResponseEntity<UserDTO> register(@Valid @RequestBody RegisterRequest request) {
        UserDTO user = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }
}
