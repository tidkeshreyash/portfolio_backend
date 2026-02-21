package com.adminPanel.portfolio.service.sms;

public interface EmailSender {
    void sendOtp(String email, String otp);
}
