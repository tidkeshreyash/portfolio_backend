package com.adminPanel.portfolio.dto;

public class OtpCacheData {

    private String otp;
    private int attempts;

    // ✅ REQUIRED for Jackson
    public OtpCacheData() {
    }

    public OtpCacheData(String otp) {
        this.otp = otp;
        this.attempts = 0;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public void incrementAttempts() {
        this.attempts++;
    }
}
