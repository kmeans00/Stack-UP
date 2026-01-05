package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Product;
import com.stackup.stackup.mapper.MainMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ManageLectureController {

    private final MainMapper mainMapper;

    @GetMapping("/managelecture")
    public String showManageLecturePage(Model model) {
        List<Product> lectures = mainMapper.getAllLectures(); // 모든 강의 조회
        for (Product product : lectures) {
            product.setPdContent(stripHtmlTags(product.getPdContent()));
        }
        model.addAttribute("lectures", lectures);
        return "managelecture"; // templates/managelecture.html
    }

    @PostMapping("/lecture/delete/{pdNum}")
    public String deleteLecture(@PathVariable int pdNum) {
        mainMapper.deleteLecture(pdNum); // 이제는 실제 삭제가 아니라 status 변경
        return "redirect:/managelecture";
    }

    public static String stripHtmlTags(String html) {
        if (html == null) return "";
        return html.replaceAll("<[^>]*>", "")
                .replaceAll("&nbsp;", " ")
                .trim();
    }

}
