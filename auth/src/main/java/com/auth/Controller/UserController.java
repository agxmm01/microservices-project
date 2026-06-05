package com.auth.Controller;

import com.auth.Model.AuthRequest;
import com.auth.Model.AuthResponse;
import com.auth.Model.UserDto;
import com.auth.Model.UserEntity;
import com.auth.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Author : Agampal Singh
     * <p> Action : Register a new User in the Application.
     * 
     * @param user UserEntity containing registration details
     * @return ResponseEntity with created UserDto
     */
    @PostMapping("/register")
    public ResponseEntity<UserDto> registerUser(@RequestBody UserEntity user) {
        UserDto userDto = userService.saveUser(user);
        return new ResponseEntity<>(userDto, HttpStatus.CREATED);
    }

    /**
     * Author : Agampal Singh
     * <p> Action : Authenticate the user trying to login and generate a JWT Token for him / her
     * 
     * @param authRequest AuthRequest containing username and password
     * @return ResponseEntity with AuthResponse containing JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest authRequest) {
        AuthResponse authResponse = userService.login(authRequest);
        return new ResponseEntity<>(authResponse, HttpStatus.OK);
    }
}
