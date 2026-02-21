package com.adminPanel.portfolio.controller;

import com.adminPanel.portfolio.dto.ApiResponse;
import com.adminPanel.portfolio.dto.LoginRequest;
import com.adminPanel.portfolio.dto.VerifyOtpRequest;
import com.adminPanel.portfolio.security.CustomUserDetailsService;
import com.adminPanel.portfolio.security.JwtUtil;
import com.adminPanel.portfolio.service.LoginService;
import com.adminPanel.portfolio.service.OtpService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class LoginController {

    private final LoginService loginService;
    private final JwtUtil jwtUtil;
    private final OtpService otpService;
    private final CustomUserDetailsService userDetailsService;

    public LoginController(LoginService loginService, JwtUtil jwtUtil,
                           OtpService otpService, CustomUserDetailsService userDetailsService) {
        this.loginService = loginService;
        this.jwtUtil = jwtUtil;
        this.otpService = otpService;
        this.userDetailsService = userDetailsService;
    }


    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Void>> login(@Valid @RequestBody
                                                       LoginRequest loginRequest){
        loginService.login(loginRequest.getUsername(),loginRequest.getPassword());
        return ResponseEntity.ok(
                ApiResponse.success("OTP sent successfully", null)
        );
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<Map<String, String>>> verifyOtp(
            @RequestBody VerifyOtpRequest request) {

        otpService.verifyOtp(
                request.getUsername(),
                request.getOtp()
        );

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(request.getUsername());

        String token = jwtUtil.generateToken(userDetails);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Login successful",
                        Map.of("token", token)
                )
        );
    }

}
