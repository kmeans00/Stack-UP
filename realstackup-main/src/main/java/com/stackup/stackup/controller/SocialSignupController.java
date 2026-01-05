package com.stackup.stackup.controller;

import com.stackup.stackup.auth.CustomUserDetails;
import com.stackup.stackup.domain.SignupForm;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.util.RespCodeUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;

@Controller
@RequiredArgsConstructor
public class SocialSignupController {

    private final MainMapper mainMapper;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/social/signup")
    public String socialSignupForm(@RequestParam(value = "userId", required = false) String userId,
                                   @RequestParam(value = "provider", required = false) String provider,
                                   @RequestParam(value = "email", required = false) String email,
                                   Model model) {
        if (userId == null || provider == null) {
            return "redirect:/"; // 또는 에러 페이지
        }
        model.addAttribute("userId", userId);
        model.addAttribute("provider", provider);
        model.addAttribute("email", email);
        return "socialsignup"; // Thymeleaf 템플릿 이름
    }

    @PostMapping("/social/signup")
    public String socialSignup(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String userGen,
            @RequestParam(required = false) String userBirth,
            @RequestParam(required = false) String userTel1,
            @RequestParam(required = false) String userTel2,
            @RequestParam(required = false) String userTel3,
            @RequestParam(required = false) String postcode,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String detailAddress,
            @RequestParam(required = false) String extraAddress,
            @RequestParam(required = false) String userEmailId,
            @RequestParam(required = false) String userEmailDomain,
            @RequestParam(required = false) String provider,
            RedirectAttributes redirectAttributes,
            HttpSession session
    ) {
        // 폼 데이터 복원용
        SignupForm form = new SignupForm();
        form.setUserId(userId);
        form.setUserName(userName);
        form.setUserGen(userGen);
        form.setUserBirth(userBirth);
        form.setUserTel1(userTel1);
        form.setUserTel2(userTel2);
        form.setUserTel3(userTel3);
        form.setPostcode(postcode);
        form.setAddress(address);
        form.setDetailAddress(detailAddress);
        form.setExtraAddress(extraAddress);
        form.setUserEmailId(userEmailId);
        form.setUserEmailDomain(userEmailDomain);

        String userTel = userTel1 + userTel2 + userTel3;
        form.setUserTel(userTel);

        String userAddr = postcode + " " + address + " " + detailAddress + " " + extraAddress;
        form.setUserAddr(userAddr);

        String userEmail = userEmailId + "@" + userEmailDomain;
        form.setUserEmail(userEmail);

        // 유효성 검사
        if (userName == null || userName.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000007"));
            redirectAttributes.addFlashAttribute("errorField", "userName");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/social/signup?userId=" + userId + "&provider=" + provider;
        }

        if (userGen == null || userGen.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000008"));
            redirectAttributes.addFlashAttribute("errorField", "userGen");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/social/signup?userId=" + userId + "&provider=" + provider;
        }

        if (userBirth == null || userBirth.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000009"));
            redirectAttributes.addFlashAttribute("errorField", "userBirth");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/social/signup?userId=" + userId + "&provider=" + provider;
        }

        if (!userTel.matches("^01[016789]\\d{3,4}\\d{4}$")) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000010"));
            redirectAttributes.addFlashAttribute("errorField", "userTel");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/social/signup?userId=" + userId + "&provider=" + provider;
        }

        if (userAddr == null || userAddr.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000011"));
            redirectAttributes.addFlashAttribute("errorField", "userAddr");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/social/signup?userId=" + userId + "&provider=" + provider;
        }

        if (userEmailId == null || userEmailId.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000012"));
            redirectAttributes.addFlashAttribute("errorField", "userEmailId");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/social/signup?userId=" + userId + "&provider=" + provider;
        }

        if (userEmailDomain == null || userEmailDomain.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000013"));
            redirectAttributes.addFlashAttribute("errorField", "userEmailDomain");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/social/signup?userId=" + userId + "&provider=" + provider;
        }

        // 유저 객체 생성 및 저장
        User user = new User();
        user.setUserId(userId);
        user.setUserPwd("SOCIAL_USER_NO_PASSWORD");
        user.setUserName(userName);
        user.setUserGen(userGen);
        user.setUserBirth(userBirth);
        user.setUserTel(userTel);
        user.setUserAddr(userAddr);
        user.setUserEmail(userEmail);
        user.setUserCd(1); // 개인회원
        user.setProvider(provider);

        mainMapper.insertSocialUser(user);
        return "redirect:/signup/success";
    }
}