package com.stackup.stackup.controller;

import com.stackup.stackup.auth.CustomUserDetails;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.util.RespCodeUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;

@Controller
@RequiredArgsConstructor
public class LoginController {

    // 디비 연동 매퍼
    private final MainMapper mainMapper;
    // 비밀번호 인코더
    private final PasswordEncoder passwordEncoder;

    // GET 로그인 페이지 요청
    @GetMapping("/login")
    public String loginForm(HttpSession session) {
        session.invalidate(); // ✅ 세션 강제 초기화 (뒤로가기 방지)
        SecurityContextHolder.clearContext(); // ✅ 시큐리티 인증도 제거
        return "login";
    }

    // POST 로그인 시도 처리
    @PostMapping("/login")
    public String login(@RequestParam String userId,
                        @RequestParam String userPwd,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {

        // id 검사
        if (userId == null || userId.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("L0000001"));
            redirectAttributes.addFlashAttribute("errorField", "userId");
            return "redirect:/login";
        }
        // 비밀번호 검사
        if (userPwd == null || userPwd.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("L0000002"));
            redirectAttributes.addFlashAttribute("errorField", "userPwd");
            return "redirect:/login";
        }
        User user = mainMapper.findByUserId(userId);

        if (user == null) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("L0000003"));
            redirectAttributes.addFlashAttribute("errorField", "userId");
            return "redirect:/login";
        }

        // 소셜 로그인 사용자 차단
        if ("SOCIAL_USER_NO_PASSWORD".equals(user.getUserPwd())) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("L0000006"));
            redirectAttributes.addFlashAttribute("errorField", "social");
            return "redirect:/login";
        }

        // 비밀번호 일치 확인 (암호화된 값 비교)
        if (!passwordEncoder.matches(userPwd, user.getUserPwd())) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("L0000003"));
            redirectAttributes.addFlashAttribute("errorField", "userId");
            return "redirect:/login";
        }

        // 로그인 시도 성공 시 Spring Security가 작동하여 로그인 처리
        return "forward:/loginProc";
    }


    // 로그아웃 처리
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();   // 세션 초기화
        SecurityContextHolder.clearContext();   // 시큐리티 인증 정보 제거
        return "redirect:/login";
    }
}
