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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.jsonwebtoken.Claims;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
//import java.util.HashMap;
import java.util.Map;


@Service
public class AuthService {  


    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RestTemplate restTemplate;
    private final JwtUtil JwtUtil;

    @Value("${services.user.url}")
    private String userServiceUrl;

    public AuthService(UserRepository userRepository, RestTemplate restTemplate, JwtUtil JwtUtil) {
        this.userRepository = userRepository;
        this.restTemplate = restTemplate;
        this.JwtUtil = JwtUtil;// For testing without Spring context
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

    //     RestTemplate restTemplate = new RestTemplate();

    //     String url = "http://localhost:8081/internal/user";

    //     Map<String, String> req = new HashMap<>();
    //     req.put("email", savedUser.getEmail());

    //    try {
    //        restTemplate.postForObject(url, req, String.class);
    //     }catch (Exception e) {
    //             System.out.println("User service call failed: " + e.getMessage());
    //     }     

        notifyUserService(savedUser);

        return new SignupResponse(savedUser.getId());
    }

  private void notifyUserService(User user) {
    Map<String, String> payload = Map.of("email", user.getEmail());
    String url = userServiceUrl + "/internal/user";

    int maxRetries = 3;
    long backoffMs = 200;

    for (int attempt = 1; attempt <= maxRetries; attempt++) {
        try {
            restTemplate.postForObject(url, payload, String.class);
            return; // success, exit
        } catch (HttpServerErrorException e) {
            // 5xx — retryable
            log.warn("User service 5xx on attempt {}/{}: {}", attempt, maxRetries, e.getMessage());
        } catch (ResourceAccessException e) {
            // network error — retryable
            log.warn("User service unreachable on attempt {}/{}: {}", attempt, maxRetries, e.getMessage());
        } catch (HttpClientErrorException e) {
            // 4xx — not retryable, fail immediately
            log.error("User service rejected request (4xx): {}", e.getMessage());
            userRepository.delete(user);
            throw new CustomException(503, "Signup failed: user service rejected request");
        }

        if (attempt < maxRetries) {
            try {
                Thread.sleep(backoffMs * attempt); // 200ms → 400ms → 600ms
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    // all retries exhausted
    log.error("User service unreachable after {} attempts for email={}", maxRetries, user.getEmail());
    userRepository.delete(user);
    throw new CustomException(503, "Signup failed: downstream service unreachable");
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
        //1. Get claims using your util
        Claims claims = JwtUtil.getClaimsFromToken(refreshToken);

        //2. Extract email
        String email = claims.getSubject();

        //3. Fetch user from DB
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        //4. Generate NEW access token
        String newAccessToken = JwtUtil.generateAccessToken(
                user.getEmail(),
                user.getRoles()
        );

        //5. Return response
        return new LoginResponse(newAccessToken, refreshToken);

    } catch (Exception e) {
        throw new CustomException (401, "Invalid credentials");
    }

}

}
