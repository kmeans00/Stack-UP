package com.stackup.stackup.controller;

import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.service.EmailService;
import com.stackup.stackup.service.VerificationService;
import com.stackup.stackup.util.RespCodeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class EmailController {
    private final MainMapper mainMapper;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final VerificationService verificationService;

    @PostMapping("/find-id")
    public String findUserId(@RequestParam String userName,
                             @RequestParam String userBirth,
                             @RequestParam String userTel,
                             @RequestParam String userEmail,
                             RedirectAttributes redirectAttributes) {

        Map<String, String> formData = Map.of(
                "userName", userName,
                "userBirth", userBirth,
                "userTel", userTel,
                "userEmail", userEmail
        );

        if (userName == null || userName.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000007"));
            redirectAttributes.addFlashAttribute("errorField", "userName");
            redirectAttributes.addFlashAttribute("formData", formData);
            return "redirect:/login#findIdModal";
        }

        if (userBirth == null || userBirth.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000009"));
            redirectAttributes.addFlashAttribute("errorField", "userBirth");
            redirectAttributes.addFlashAttribute("formData", formData);
            return "redirect:/login#findIdModal";
        }

        if (userTel == null || userTel.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000010"));
            redirectAttributes.addFlashAttribute("errorField", "userTel");
            redirectAttributes.addFlashAttribute("formData", formData);
            return "redirect:/login#findIdModal";
        }

        if (userEmail == null || userEmail.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000012"));
            redirectAttributes.addFlashAttribute("errorField", "userEmail");
            redirectAttributes.addFlashAttribute("formData", formData);
            return "redirect:/login#findIdModal";
        }

        // DB 조회
        User user = mainMapper.findUserByInfo(userName, userBirth, userTel, userEmail);

        if (user != null) {
            emailService.sendUserIdEmail(userEmail, user.getUserId());
            redirectAttributes.addFlashAttribute("message", RespCodeUtil.getMessage("E0000001")); // 성공 메시지
        } else {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("E0000002")); // 조회 실패
            redirectAttributes.addFlashAttribute("errorField", "coNoSearch");
        }

        redirectAttributes.addFlashAttribute("formData", formData); // 값 유지
        return "redirect:/login#findIdModal";
    }


    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String userId,
                                @RequestParam String newPassword,
                                @RequestParam String confirmPassword,
                                RedirectAttributes redirectAttributes) {

        if (newPassword == null || newPassword.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000005"));
            redirectAttributes.addFlashAttribute("errorField", "newPassword");
            redirectAttributes.addFlashAttribute("userId", userId);
            return "redirect:/login#resetPswdModal";
        }

        if (confirmPassword == null || confirmPassword.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000014"));
            redirectAttributes.addFlashAttribute("errorField", "confirmPassword");
            redirectAttributes.addFlashAttribute("userId", userId);
            return "redirect:/login#resetPswdModal";
        }

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000006"));
            redirectAttributes.addFlashAttribute("errorField", "notMatch");
            redirectAttributes.addFlashAttribute("userId", userId);
            return "redirect:/login#resetPswdModal";
        }

        String encodedNewPwd = passwordEncoder.encode(newPassword);
        mainMapper.updatePassword(userId, encodedNewPwd);

        redirectAttributes.addFlashAttribute("pswdResult", "비밀번호가 성공적으로 변경되었습니다.");
        redirectAttributes.addFlashAttribute("pswdSuccess", true);
        return "redirect:/login";
    }

    // db 확인 -> 인증 코드 생성 -> 이메일 발송
    @RestController
    @RequiredArgsConstructor
    public class VerificationController {

        private final MainMapper mainMapper; // 사용자 정보 조회용
        private final VerificationService verificationService;
        private final EmailService emailService;

        @PostMapping("/send-verify-code")
        public Map<String, Object> sendVerifyCode(@RequestParam String userId,
                                                  @RequestParam String userEmail) {

            if (userId == null || userId.isBlank()){
                return Map.of("success", false, "message", RespCodeUtil.getMessage("S0000001"));
            }

            if (userEmail == null || userEmail.isBlank()){
                return Map.of("success", false, "message", RespCodeUtil.getMessage("S0000012"));
            }

            // DB에서 사용자 존재 여부 확인
            User user = mainMapper.selectUserById(userId);

            if (user == null || !user.getUserEmail().equals(userEmail)) {
                return Map.of("success", false, "message",  RespCodeUtil.getMessage("E0000005"));
            }

            // 인증 코드 생성 및 Redis에 저장
            String code = verificationService.generateAndSaveCode(userEmail);

            // 이메일 발송
            emailService.sendVerificationCode(userEmail, code);

            return Map.of("success", true);
        }
    }

    @PostMapping("/check-verify-code")
    @ResponseBody
    public Map<String, Object> checkVerifyCode(@RequestParam String userId,
                                               @RequestParam String userEmail,
                                               @RequestParam String code) {
        // DB에서 아이디-이메일 매핑이 유효한지 확인
        User user = mainMapper.selectUserById(userId);

        if (user == null || !user.getUserEmail().equals(userEmail)) {
            return Map.of("success", false, "message",  RespCodeUtil.getMessage("E0000005"));
        }

        // 인증 코드 일치 여부 확인
        boolean isValid = verificationService.validateCode(userEmail, code);

        if (isValid) {
            return Map.of("success", true);
        } else {
            return Map.of("success", false, "message",  RespCodeUtil.getMessage("E0000006"));
        }
    }


}
