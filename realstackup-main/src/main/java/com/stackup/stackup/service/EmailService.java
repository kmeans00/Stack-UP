package com.stackup.stackup.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;

    public void sendUserIdEmail(String to, String userId) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("STACK UP 아이디 찾기 결과");
        message.setText("요청하신 아이디는 다음과 같습니다: " + userId);
        mailSender.send(message);
    }

    public void sendVerificationCode(String toEmail, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("[STACK UP] 인증코드 안내");
        message.setText("안녕하세요!\n\n비밀번호 재설정을 위한 인증코드는 다음과 같습니다:\n\n👉 " + code + "\n\n5분 안에 입력해주세요.");
        mailSender.send(message);
    }

}
