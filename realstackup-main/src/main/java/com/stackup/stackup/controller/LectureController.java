package com.stackup.stackup.controller;

import com.stackup.stackup.auth.CustomUserDetails;
import com.stackup.stackup.domain.Product;
import com.stackup.stackup.mapper.MainMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class LectureController {

    private final MainMapper mainMapper;

    // 강의 목록을 보여주는 메서드
    @GetMapping("/lecture")
    public String showLectures(@RequestParam(value = "category", required = false) String category,
                               @RequestParam(value = "keyword", required = false) String keyword,
                               Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {

        List<Product> lectures;

        // 검색어나 카테고리가 있을 경우 필터된 강의 목록 불러오기
        if ((category != null && !category.isEmpty()) || (keyword != null && !keyword.isEmpty())) {
            lectures = mainMapper.filterLecture(category, keyword);
        } else {
            // 아무 필터도 없으면 전체 목록 출력
            lectures = mainMapper.getAllLectures();
        }

        model.addAttribute("lectures", lectures);

        List<Integer> checkPayLecture = mainMapper.checkPayLecture(userDetails.getUsername());
        model.addAttribute("checkPayLecture", checkPayLecture);

        // 검색 조건 유지용
        model.addAttribute("category", category);
        model.addAttribute("keyword", keyword);

        return "lecture"; // lecture.html 뷰를 반환
    }
}
