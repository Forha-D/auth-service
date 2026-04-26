package auth_service.controller;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import auth_service.dto.ApiResponse;

@RestController
//@RequestMapping("/user")
public class UserController {

    @GetMapping("user/hello")
    public String userHello() {
    return "Hello USER";
    }
    
    @GetMapping("admin/hello")
    public String adminHello() {
    return "Hello ADMIN";
    }

    @GetMapping("/profile")
   public ApiResponse<String> getProfile(Authentication authentication) {

    String email = authentication.getName();

    return new ApiResponse<>(
            200,
            "User fetched successfully",
            email
    );
}
}