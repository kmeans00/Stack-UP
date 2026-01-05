package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Company;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
public class EncryptAdminController {

    private final MainMapper mainMapper;
    private final PasswordEncoder passwordEncoder;

    // 기업 회원 비밀번호 암호화
    @GetMapping("/encrypt-company-password")
    public String encryptCompanyPasswords() {
        List<Company> companies = mainMapper.findAllCompaniesY();
        int count = 0;
        for (Company c : companies) {
            String plainPwd = c.getCoPwd();
            if (plainPwd != null && !plainPwd.startsWith("$2a$") && !plainPwd.startsWith("$2b$")) {
                String encrypted = passwordEncoder.encode(plainPwd);
                c.setCoPwd(encrypted);
                mainMapper.updateCompanyPasswordY(c);
                count++;
            }
        }
        return "기업 비밀번호 암호화 완료 (" + count + "건)";
    }

    // 일반 회원 비밀번호 암호화
    @GetMapping("/encrypt-user-password")
    public String encryptUserPasswords() {
        List<User> users = mainMapper.findAllUsersY();
        int count = 0;
        for (User u : users) {
            String plainPwd = u.getUserPwd();
            if (plainPwd != null && !plainPwd.startsWith("$2a$") && !plainPwd.startsWith("$2b$") && !"SOCIAL_USER_NO_PASSWORD".equals(plainPwd)) {
                String encrypted = passwordEncoder.encode(plainPwd);
                u.setUserPwd(encrypted);
                mainMapper.updateUserPasswordY(u);
                count++;
            }
        }
        return "일반 회원 비밀번호 암호화 완료 (" + count + "건)";
    }
}
