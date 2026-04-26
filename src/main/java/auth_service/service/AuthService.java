package auth_service.service;

import auth_service.model.User;
import auth_service.repository.UserRepository;
import auth_service.security.JwtUtil;
import auth_service.dto.LoginRequest;
import auth_service.dto.LoginResponse;
import auth_service.dto.RefreshRequest;
import auth_service.dto.SignupRequest;
import auth_service.dto.SignupResponse;
import auth_service.exception.CustomException;
import auth_service.util.PasswordUtil;
import io.jsonwebtoken.Claims;

import java.util.List;
import org.springframework.stereotype.Service;


@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public SignupResponse signup(SignupRequest request) {
        // Check if email already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use");
        }

        // Hash the password
        String hashedPassword = PasswordUtil.encodePassword(request.getPassword());

        // Create and save the new user
        User newUser = new User();
        newUser.setEmail(request.getEmail());
        newUser.setPassword(hashedPassword);
        newUser.setRoles(List.of("USER")); // Default role
        newUser.setActive(true);
        newUser.setCreatedAt(java.time.Instant.now());
        newUser.setUpdatedAt(null);
        newUser.setDeletedAt(null);
        User savedUser = userRepository.save(newUser);

        return new SignupResponse(savedUser.getId());
    }


    public LoginResponse login(LoginRequest request) {

    // 1. find user by email
    User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new CustomException(404, "User not found"));

    // 2. check password
    boolean isMatch = PasswordUtil.matches(
            request.getPassword(),
            user.getPassword()                                                                                                          
    );
    
    if (!isMatch) {
        throw new CustomException (401, "Invalid credentials");
    }

    // 3. generate tokens (TEMPORARY)
    // String accessToken = java.util.UUID.randomUUID().toString();
    // String refreshToken = java.util.UUID.randomUUID().toString();

    // 3. generate tokens (REAL JWT)
    String accessToken = JwtUtil.generateAccessToken(user.getEmail(), user.getRoles());
    String refreshToken = JwtUtil.generateRefreshToken(user.getEmail()); 

    // 4. return response
    return new LoginResponse(accessToken, refreshToken);
    }
    
    public LoginResponse refreshToken(RefreshRequest request) {

    String refreshToken = request.getRefreshToken();

    try {
        // 🔥 1. Get claims using your util
        Claims claims = JwtUtil.getClaimsFromToken(refreshToken);

        // 🔥 2. Extract email
        String email = claims.getSubject();

        // 🔥 3. Fetch user from DB
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 🔥 4. Generate NEW access token
        String newAccessToken = JwtUtil.generateAccessToken(
                user.getEmail(),
                user.getRoles()
        );

        // 🔥 5. Return response
        return new LoginResponse(newAccessToken, refreshToken);

    } catch (Exception e) {
        throw new CustomException (401, "Invalid credentials");
    }

}

}
