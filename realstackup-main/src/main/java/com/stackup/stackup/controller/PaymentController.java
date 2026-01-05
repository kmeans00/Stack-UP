package com.stackup.stackup.controller;

import com.stackup.stackup.domain.KakaoApproveResponse;
import com.stackup.stackup.service.PayService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/payment")
public class PaymentController {

    private final PayService payService;

    @GetMapping("/success")
    public String paymentSuccess(@RequestParam("pg_token") String pgToken, HttpSession session, Model model) {
        String tid = (String) session.getAttribute("tid");
        if (tid == null) return "redirect:/error";

        // 카카오페이 결제 승인
        KakaoApproveResponse response = payService.approveResponse(pgToken, tid);
        model.addAttribute("result", response);

        // 세션에서 유저 정보 및 강의 번호 가져오기
        String userId = (String) session.getAttribute("userId");
        List<Integer> pdNums = (List<Integer>) session.getAttribute("pdNums");
        Integer pdNum = (Integer) session.getAttribute("pdNum"); // 단건용

        // 다건 결제 처리
        if (userId != null && pdNums != null && !pdNums.isEmpty()) {
            payService.orderMultipleData(response, userId, pdNums);
        }

        // 단건 결제 처리 (예외적 경우도 커버)
        if (userId != null && pdNum != null) {
            payService.orderData(response, userId, pdNum);
        }

        return "paysuccess";
    }

    @GetMapping("/cancel")
    public String paymentCancel() {
        return "paymentCancel";
    }

    @GetMapping("/fail")
    public String paymentFail() {
        return "paymentFail";
    }
}
