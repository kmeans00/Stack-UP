package com.stackup.stackup.controller;

import com.stackup.stackup.domain.SignupForm;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.util.RespCodeUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class SignupController {

    private final MainMapper mainMapper;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String userPwd,
            @RequestParam(required = false) String userRepwd,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String userGen,
            @RequestParam(required = false) String userBirth,
            @RequestParam(required = false) String userTel1,
            @RequestParam(required = false) String userTel2,
            @RequestParam(required = false) String userTel3,
            @RequestParam(required = false) String userAddr,
            @RequestParam(required = false) String postcode,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String detailAddress,
            @RequestParam(required = false) String extraAddress,
            @RequestParam(required = false) String userEmailId,
            @RequestParam(required = false) String userEmailDomain,
            RedirectAttributes redirectAttributes,
            HttpSession session
    ) {
        SignupForm form = new SignupForm();
        form.setUserId(userId);
        form.setUserPwd(userPwd);
        form.setUserRepwd(userRepwd);
        form.setUserName(userName);
        form.setUserGen(userGen);
        form.setUserBirth(userBirth);
        form.setUserTel1(userTel1);
        form.setUserTel2(userTel2);
        form.setUserTel3(userTel3);
        form.setUserAddr(userAddr);
        form.setPostcode(postcode);
        form.setAddress(address);
        form.setDetailAddress(detailAddress);
        form.setExtraAddress(extraAddress);
        form.setUserEmailId(userEmailId);
        form.setUserEmailDomain(userEmailDomain);

        String userTel = userTel1 + userTel2 + userTel3;
        form.setUserTel(userTel);

        String userEmail = userEmailId + "@" + userEmailDomain;
        form.setUserEmail(userEmail);

        if (userId == null || userId.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000001"));
            redirectAttributes.addFlashAttribute("errorField", "userId");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/signup";
        }

        String validatedUserId = (String) session.getAttribute("validatedUserId");
        if (validatedUserId == null || !validatedUserId.equals(userId)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000002"));
            redirectAttributes.addFlashAttribute("errorField", "userId");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/signup";
        }

        if (mainMapper.isUserIdDuplicate(userId)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000003"));
            redirectAttributes.addFlashAttribute("errorField", "userId");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/signup";
        }

        if (userPwd == null || userPwd.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000005"));
            redirectAttributes.addFlashAttribute("errorField", "userPwd");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/signup";
        }

        if (!userPwd.equals(userRepwd)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000006"));
            redirectAttributes.addFlashAttribute("errorField", "userPwd");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/signup";
        }

        if (userName == null || userName.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000007"));
            redirectAttributes.addFlashAttribute("errorField", "userName");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/signup";
        }

        if (userGen == null || userGen.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000008"));
            redirectAttributes.addFlashAttribute("errorField", "userGen");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/signup";
        }

        if (userBirth == null || userBirth.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000009"));
            redirectAttributes.addFlashAttribute("errorField", "userBirth");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/signup";
        }

        if (!userTel.matches("^01[016789]\\d{3,4}\\d{4}$")) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000010"));
            redirectAttributes.addFlashAttribute("errorField", "userTel");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/signup";
        }

        if (userAddr == null || userAddr.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000011"));
            redirectAttributes.addFlashAttribute("errorField", "userAddr");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/signup";
        }

        if (userEmailId == null || userEmailId.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000012"));
            redirectAttributes.addFlashAttribute("errorField", "userEmailId");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/signup";
        }

        if (userEmailDomain == null || userEmailDomain.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000013"));
            redirectAttributes.addFlashAttribute("errorField", "userEmailDomain");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/signup";
        }

        // 🔒 비밀번호 암호화
        String encodedPwd = passwordEncoder.encode(form.getUserPwd());

        User user = new User();
        user.setUserId(form.getUserId());
        user.setUserPwd(encodedPwd); // 암호화 한 비밀번호 주입
        user.setUserName(form.getUserName());
        user.setUserGen(form.getUserGen());
        user.setUserBirth(form.getUserBirth());
        user.setUserTel(form.getUserTel());
        user.setUserAddr(form.getUserAddr());
        user.setUserEmail(form.getUserEmail());

        mainMapper.insertUser(user);

        session.removeAttribute("validatedUserId");
        return "redirect:/signup/success";
    }

    @GetMapping("/signup/success")
    public String signupSuccess() {
        return "signup_success";
    }

    @GetMapping("/signup/idCheck")
    public String idCheck(
            @RequestParam("userId") String userId,
            @RequestParam(required = false) String userPwd,
            @RequestParam(required = false) String userRepwd,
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
            RedirectAttributes redirectAttributes,
            HttpSession session) {

        SignupForm form = new SignupForm();
        form.setUserId(userId);
        form.setUserPwd(userPwd);
        form.setUserRepwd(userRepwd);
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

        if (userId == null || userId.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000001"));
            redirectAttributes.addFlashAttribute("errorField", "userId");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/signup";
        }

        boolean isUserIdDuplicate = mainMapper.isUserIdDuplicate(userId);

        if (isUserIdDuplicate) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000003"));
            redirectAttributes.addFlashAttribute("errorField", "userId");
        } else {
            redirectAttributes.addFlashAttribute("success", RespCodeUtil.getMessage("S0000004"));
            session.setAttribute("validatedUserId", userId);
        }

        redirectAttributes.addFlashAttribute("formData", form);
        return "redirect:/signup";
    }
}
