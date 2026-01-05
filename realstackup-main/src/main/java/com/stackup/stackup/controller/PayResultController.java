package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Order;
import com.stackup.stackup.domain.Product;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class PayResultController {

    private final MainMapper mainMapper;

    // 1️⃣ 결제내역 전체 페이지
    @GetMapping("/payresult")
    public String getPayResultPage(HttpSession session, Model model) {
        User loginUser = (User) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/main";
        }

        String userId = loginUser.getUserId(); // 이렇게 안전하게 꺼내기
        List<Order> orders = mainMapper.getOrdersByUserId(userId);
        model.addAttribute("orders", orders);

        return "payresult";
    }

    // 2️⃣ 특정 결제번호의 강의 상세 목록 (AJAX)
    @GetMapping("/payresult/detail")
    @ResponseBody
    public List<Product> getPayDetail(@RequestParam("tid") String tid) {
        return mainMapper.getProductsByTid(tid);
    }
}
