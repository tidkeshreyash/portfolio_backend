package com.adminPanel.portfolio.service;

import com.adminPanel.portfolio.exception.AuthenticationFailedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class LoginService {
    private final AuthenticationManager authenticationManager;
    private final OtpService otpService;

    public LoginService(AuthenticationManager authenticationManager,
                        OtpService otpService) {
        this.authenticationManager = authenticationManager;
        this.otpService = otpService;
    }

    public void login(String username, String password) {
        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    username, password)
                    );

            // If authentication succeeds → generate OTP
            otpService.generateOtp(username);

        } catch (BadCredentialsException ex) {
            throw new AuthenticationFailedException("Invalid username or password");
        }
    }
}
