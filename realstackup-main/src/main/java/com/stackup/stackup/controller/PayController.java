// 카카오페이 요청 컨트롤러
package com.stackup.stackup.controller;

import com.stackup.stackup.auth.CustomUserDetails;
import com.stackup.stackup.domain.KakaoApproveResponse;
import com.stackup.stackup.domain.KakaoReadyResponse;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.service.PayService;
import com.stackup.stackup.util.RespCodeUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor

public class PayController {
    private final PayService payService;
    private final MainMapper mainMapper;

    @PostMapping("/pay")
    public String kakaoPayRequest(@RequestParam String pdName,
                                  @RequestParam int pdPrice,
                                  @RequestParam int pdNum,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {

        String userId = ((CustomUserDetails) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal()).getUsername();

        // 이미 결제한 경우 결제 차단
        int ifPay = mainMapper.checkPay(userId, pdNum);
        if (ifPay > 0) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("P0000001"));
            redirectAttributes.addFlashAttribute("errorField", "pay");
            log.warn("이미 결제한 강의입니다. userId: {}, pdNum: {}", userId, pdNum);
            return "redirect:lecture"; // 중복 결제 방지 페이지로 리다이렉트
        }
        session.setAttribute("userId", userId);
        KakaoReadyResponse response = payService.kakaoPayReady(pdName, pdPrice);
        session.setAttribute("tid", response.getTid());
        session.setAttribute("pdNum", pdNum);
        return "redirect:" + response.getNextRedirectPcUrl();

    }

    @PostMapping("/pay/multi") // 다건
    public String payMultiple(@RequestParam("pdNums") List<Integer> pdNums,
                              @RequestParam("pdNames") List<String> pdNames,
                              @RequestParam("pdPrices") List<Integer> pdPrices,
                              HttpSession session) {
        String userId = ((CustomUserDetails) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal()).getUsername();

        int total = pdPrices.stream().mapToInt(i -> i).sum();
        String mergedNames = String.join(", ", pdNames);

        session.setAttribute("userId", userId);
        session.setAttribute("pdNums", pdNums);

        KakaoReadyResponse res = payService.kakaoPayReady(mergedNames, total);
        session.setAttribute("tid", res.getTid());

        return "redirect:" + res.getNextRedirectPcUrl();
    }

    @PostMapping("/payment/success")
    public String paymentSuccess(@RequestParam("pg_token") String pgToken, HttpSession session) {
        String userId = ((CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getUsername();
        String tid = (String) session.getAttribute("tid");

        log.info("✅ 결제 승인 시작 - userId: {}, tid: {}", userId, tid);

        KakaoApproveResponse response = payService.approveResponse(pgToken, tid);

        // 단건 or 다건 분기
        Object pdNumObj = session.getAttribute("pdNum");
        Object pdNumsObj = session.getAttribute("pdNums");

        if (pdNumObj != null) {
            int pdNum = (int) pdNumObj;
            payService.orderData(response, userId, pdNum);
        } else if (pdNumsObj != null) {
            List<Integer> pdNums = (List<Integer>) pdNumsObj;
            payService.orderMultipleData(response, userId, pdNums);
        }
        return "redirect:/order/success";
    }
}
