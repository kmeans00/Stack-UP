package com.stackup.stackup.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

// 인증 코드를 만들어 Redis에 5분 동안 저장하는 서비스
@Service
@RequiredArgsConstructor
public class VerificationService {

    private final RedisTemplate<String, String> redisTemplate;

    private static final String CODE_PREFIX = "verify:";
    private static final int CODE_LENGTH = 6;
    private static final int EXPIRE_SECONDS = 300;

    // 인증코드 생성 및 저장
    public String generateAndSaveCode(String userEmail) {
        String code = generateCode(CODE_LENGTH);
        String redisKey = CODE_PREFIX + userEmail;

        redisTemplate.opsForValue().set(redisKey, code, Duration.ofSeconds(EXPIRE_SECONDS));
        return code;
    }

    private String generateCode(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    public boolean validateCode(String email, String inputCode) {
        String key = "verify:" + email;
        String savedCode = redisTemplate.opsForValue().get(key);

        return savedCode != null && savedCode.equalsIgnoreCase(inputCode); // 대소문자 구분 없음
    }

}
