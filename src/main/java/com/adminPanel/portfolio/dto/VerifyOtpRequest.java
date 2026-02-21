package com.adminPanel.portfolio.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyOtpRequest {
    private String username;
    private String otp;
}