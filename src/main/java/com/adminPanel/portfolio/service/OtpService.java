package com.adminPanel.portfolio.service;

import com.adminPanel.portfolio.dto.OtpCacheData;
import com.adminPanel.portfolio.exception.AuthenticationFailedException;
import com.adminPanel.portfolio.model.User;
import com.adminPanel.portfolio.repository.UserRepository;
import com.adminPanel.portfolio.service.sms.EmailSender;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.TimeUnit;

@Service
public class OtpService {

    private static final int MAX_ATTEMPTS = 2;
    private static final long OTP_TTL_SECONDS = 60;

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final EmailSender emailSender;
    private final UserRepository userRepository;

    public OtpService(RedisTemplate<String, Object> redisTemplate,
                      ObjectMapper objectMapper, EmailSender emailSender,
                      UserRepository userRepository) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.emailSender = emailSender;
        this.userRepository = userRepository;
    }

    private String key(String username) {
        return "otp:login:" + username;
    }

    // 🔹 Generate & store OTP
    public String generateOtp(String username) {

        String otp = String.valueOf(
                (int) (Math.random() * 900000) + 100000
        );

        OtpCacheData data = new OtpCacheData(otp);

        redisTemplate.opsForValue()
                .set(key(username), data, OTP_TTL_SECONDS, TimeUnit.SECONDS);

        // 🔹 Fetch user phone number
        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new AuthenticationFailedException("User not found"));

        // 🔹 Send SMS
        emailSender.sendOtp(user.getEmail(), otp);

        return otp;
    }


    public void verifyOtp(String username, String inputOtp) {

        String redisKey = key(username);

        Object cached = redisTemplate.opsForValue().get(redisKey);

        // ⏱ OTP expired or never generated
        if (cached == null) {
            throw new AuthenticationFailedException(
                    "OTP expired. Please login again.");
        }

        OtpCacheData data = objectMapper.convertValue(
                cached,
                OtpCacheData.class
        );

        // ❌ Wrong OTP
        if (!data.getOtp().equals(inputOtp)) {

            data.incrementAttempts();

            // 🚫 Attempts exceeded
            if (data.getAttempts() >= MAX_ATTEMPTS) {
                redisTemplate.delete(redisKey);
                throw new AuthenticationFailedException(
                        "OTP attempts exceeded. Please login again.");
            }

            // 🔄 Update attempts, keep SAME TTL
            redisTemplate.opsForValue().set(
                    redisKey,
                    data,
                    redisTemplate.getExpire(redisKey),
                    TimeUnit.SECONDS
            );

            throw new AuthenticationFailedException("Invalid OTP");
        }

        // ✅ OTP correct
        redisTemplate.delete(redisKey);
    }

}

