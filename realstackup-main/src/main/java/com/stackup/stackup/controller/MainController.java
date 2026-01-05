package com.stackup.stackup.controller;

import com.stackup.stackup.auth.CustomUserDetails;
import com.stackup.stackup.domain.Hire;
import com.stackup.stackup.domain.Interest;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class MainController {

    private final MainMapper mainMapper;

    @GetMapping("/main")
    public String mainPage(@AuthenticationPrincipal Object principal,
                           HttpSession session,
                           HttpServletResponse response,
                           Model model) {

        // 캐시 방지 헤더
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        // 로그인 유저
        if (principal instanceof CustomUserDetails userDetails) {
            User user = mainMapper.findByUserId(userDetails.getUsername());
            List<Interest> companies = mainMapper.getInterestsByType(user.getUserId(), 2);
            List<Interest> people = mainMapper.getInterestsByType(user.getUserId(), 1);

            model.addAttribute("user", user);
            model.addAttribute("companies", companies);
            model.addAttribute("people", people);
            model.addAttribute("modifyauth", true);

            Integer countIngHire=mainMapper.countUserRegister(user.getUserId());
            model.addAttribute("countIngHire", countIngHire);

            List<Hire> hires = mainMapper.selectOngoingHiresByUserId(user.getUserId());
            model.addAttribute("hiresByCoId", hires);

            System.out.println("countIngHire: " + countIngHire);
            System.out.println("hires: " + hires);

            model.addAttribute("activeMenu", "home"); // ✅ 홈 강조

            return "main";
        }
        return "redirect:/login";
    }


    @PostMapping("/user")
    public String userPage(@RequestParam("userId") String userId, Model model) {
        // 선택한 유저 ID로 DB에서 유저 정보 조회
        User user = mainMapper.findByUserId(userId);
        if (user != null) {

            List<Interest> companies = mainMapper.getInterestsByType(user.getUserId(), 2);
            List<Interest> people = mainMapper.getInterestsByType(user.getUserId(), 1);
            model.addAttribute("companies", companies);
            model.addAttribute("people", people);
            model.addAttribute("user", user);
            model.addAttribute("modifyauth", false);  // 💡 여기 추가!

            Integer countIngHire=mainMapper.countUserRegister(user.getUserId());
            model.addAttribute("countIngHire", countIngHire);

            List<Hire> hires = mainMapper.selectOngoingHiresByUserId(user.getUserId());
            model.addAttribute("hiresByCoId", hires);

            model.addAttribute("activeMenu", "people"); // ✅ 사람 강조

            System.out.println(user.getUserId()); // 유저 정보 출력 (디버깅용)
            System.out.println(companies);
            System.out.println(people);

            return "main"; // 유저 정보가 담긴 메인 페이지로 리디렉션
        }

        // 유저가 없다면 에러 페이지나 다른 페이지로 리디렉션
        return "redirect:/error";
    }

    @PostMapping("/user/detail")
    public String userPageCnt(@RequestParam("userCnt") String userCnt, Model model) {
        // 선택한 유저 ID로 DB에서 유저 정보 조회
        User user = mainMapper.selectUserByCnt(userCnt);
        if (user != null) {

            List<Interest> companies = mainMapper.getInterestsByType(user.getUserId(), 2);
            List<Interest> people = mainMapper.getInterestsByType(user.getUserId(), 1);
            model.addAttribute("companies", companies);
            model.addAttribute("people", people);
            model.addAttribute("user", user);
            model.addAttribute("modifyauth", false);  // 💡 여기 추가!
            Integer countIngHire=mainMapper.countUserRegister(user.getUserId());
            model.addAttribute("countIngHire", countIngHire);

            List<Hire> hires = mainMapper.selectOngoingHiresByUserId(user.getUserId());
            model.addAttribute("hiresByCoId", hires);

            model.addAttribute("activeMenu", "people"); // ✅ 사람 강조

            System.out.println(user.getUserId()); // 유저 정보 출력 (디버깅용)
            System.out.println(companies);
            System.out.println(people);
            return "main"; // 유저 정보가 담긴 메인 페이지로 리디렉션
        }

        // 유저가 없다면 에러 페이지나 다른 페이지로 리디렉션
        return "redirect:/error";
    }
}
