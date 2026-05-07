package auth_service.controller;


import auth_service.dto.*;
import auth_service.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    

    @PostMapping("/signup")
     public ResponseEntity<ApiResponse<SignupResponse>> signup(
            @Valid @RequestBody SignupRequest request
    ) {

        SignupResponse response = authService.signup(request);

        ApiResponse<SignupResponse> apiResponse =
                new ApiResponse<>(200, "User registered successfully", response);

        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
        @Valid @RequestBody LoginRequest request
    ) { 

    LoginResponse response = authService.login(request);

    ApiResponse<LoginResponse> apiResponse =
            new ApiResponse<>(200, "Login successful", response);

    return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refresh(@RequestBody RefreshRequest request) {

    LoginResponse response = authService.refreshToken(request);

    return new ApiResponse<>(
            200,
            "Token refreshed successfully",
            response
    );
    }

}
