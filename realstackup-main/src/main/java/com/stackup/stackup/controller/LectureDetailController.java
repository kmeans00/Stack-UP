package com.stackup.stackup.controller;

import com.stackup.stackup.auth.CustomUserDetails;
import com.stackup.stackup.domain.Product;
import com.stackup.stackup.mapper.MainMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class LectureDetailController {

    private final MainMapper mainMapper;

    @GetMapping("/lecture/detail/{pdNum}")
    public String showLectureDetail(@PathVariable int pdNum,
                                    @AuthenticationPrincipal CustomUserDetails userDetails,
                                    Model model) {
        // 1. 강의 상세 정보
        Product lecture = mainMapper.findLectureByPdNum(pdNum);
        model.addAttribute("lecture", lecture);

        // 2. 로그인 여부 확인
        if (userDetails != null) {
            String userId = userDetails.getUsername();

            // 3. 해당 강의 구매 여부
            int isPaid = mainMapper.checkPay(userId, pdNum);
            if (isPaid > 0) {
                model.addAttribute("checkPayLecture", List.of(pdNum));
            } else {
                model.addAttribute("checkPayLecture", List.of());
            }

            // 4. 내가 결제한 강의 전체 리스트
            List<Integer> paidPdNums = mainMapper.checkPayLecture(userId);
            List<Product> allLectures = mainMapper.getAllLectures();
            List<Product> myLectures = allLectures.stream()
                    .filter(p -> paidPdNums.contains(p.getPdNum()))
                    .toList();

            model.addAttribute("myLectures", myLectures);
        } else {
            // 비로그인 사용자
            model.addAttribute("checkPayLecture", List.of());
            model.addAttribute("myLectures", List.of());
        }

        return "lectureDetail"; // lectureDetail.html 뷰 반환
    }
}
