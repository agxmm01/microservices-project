package com.auth.Service;

import com.auth.Model.AuthRequest;
import com.auth.Model.AuthResponse;
import com.auth.Model.UserDto;
import com.auth.Model.UserEntity;
import com.auth.Repository.UserRepository;
import com.auth.Util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * Save a new user to the database.
     * Encodes the password before saving.
     * 
     * @param userEntity The user entity to save
     * @return UserDto of the saved user
     */
    public UserDto saveUser(UserEntity userEntity) {
        userEntity.setPassword(passwordEncoder.encode(userEntity.getPassword()));
        UserEntity savedUser = userRepository.save(userEntity);
        log.info("User registered successfully: {}", userEntity.getUserName());
        return convertToDto(savedUser);
    }

    /**
     * Author : Agampal Singh
     * <p> Action : Authenticate user and generate JWT token. </p>
     * <p> This function authenticates the user by checking the username and password. If authentication is successful, it generates a JWT token and returns it in the response. </p>
     * @param authRequest AuthRequest containing username and password
     * @return AuthResponse containing JWT token and email
     * @throws RuntimeException if user not found or password is incorrect
     */
    public AuthResponse login(AuthRequest authRequest) {
        try {
            // Find user by username
            UserEntity user = userRepository.findByUserName(authRequest.getUserName())
                    .orElseThrow(() -> new RuntimeException("User not found: " + authRequest.getUserName()));

            // Validate password
            if (!passwordEncoder.matches(authRequest.getPassword(), user.getPassword())) {
                log.warn("Invalid password attempt for user: {}", authRequest.getUserName());
                throw new RuntimeException("Invalid username or password");
            }

            // Generate JWT token
            String token = jwtUtil.generateToken(user.getUserName());
            log.info("User logged in successfully: {}", user.getUserName());

            return AuthResponse.builder()
                    .email(user.getEmail())
                    .token(token)
                    .build();
        } catch (Exception e) {
            log.error("Authentication failed for user: {}", authRequest.getUserName(), e);
            throw new RuntimeException("Authentication failed: " + e.getMessage());
        }
    }

    /**
     * Author : Agampal Singh
     * <p> Action : Get user details by username. </p>
     * <p> This function retrieves user details based on the provided username. If the user is not found, it throws a RuntimeException. </p>
     * @param userName The username of the user to retrieve
     * @return UserDto containing user details
     * @throws RuntimeException if user not found
     * @return UserDto object
     */
    private UserDto convertToDto(UserEntity savedUser) {
        return UserDto.builder()
                .id(savedUser.getId())
                .email(savedUser.getEmail())
                .userName(savedUser.getUserName())
                .roles(savedUser.getRoles())
                .build();
    }
}
