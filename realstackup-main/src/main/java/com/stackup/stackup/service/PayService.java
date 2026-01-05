package com.stackup.stackup.service;

import com.stackup.stackup.config.KakaoPayProperties;
import com.stackup.stackup.domain.KakaoApproveResponse;
import com.stackup.stackup.domain.KakaoReadyResponse;
import com.stackup.stackup.domain.Order;
import com.stackup.stackup.domain.OrderDetail;
import com.stackup.stackup.mapper.MainMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PayService {
    private final KakaoPayProperties properties;
    private final RestTemplate restTemplate = new RestTemplate();
    private final MainMapper orderMapper;

    private KakaoReadyResponse kakaoReadyResponse;

    public KakaoReadyResponse kakaoPayReady(String itemName, int totalAmount) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "SECRET_KEY " + properties.getSecretKey());
        headers.setContentType(MediaType.APPLICATION_JSON);

        // ✅ itemName 정제
        if (itemName == null || itemName.trim().isEmpty()) {
            itemName = "STACKUP 강의";
        }

        // 줄바꿈 제거
        itemName = itemName.replaceAll("[\\r\\n]+", " ");

        // 특수문자 및 이모지 제거 (한글/영어/숫자/공백만 허용)
        itemName = itemName.replaceAll("[^\\p{L}\\p{N}\\p{Zs}]", "");

        // 최대 길이 100자 제한
        if (itemName.length() > 100) {
            itemName = itemName.substring(0, 100);
        }

        Map<String, Object> params = new HashMap<>();
        params.put("cid", properties.getCid());
        params.put("partner_order_id", "ORDER1234");
        params.put("partner_user_id", "userId");
        params.put("item_name", itemName);
        params.put("quantity", 1);
        params.put("total_amount", totalAmount);
        params.put("tax_free_amount", 0);
        params.put("approval_url", properties.getApprovalUrl());
        params.put("cancel_url", properties.getCancelUrl());
        params.put("fail_url", properties.getFailUrl());

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(params, headers);

        kakaoReadyResponse = restTemplate.postForObject(
                "https://open-api.kakaopay.com/online/v1/payment/ready",
                requestEntity,
                KakaoReadyResponse.class
        );

        return kakaoReadyResponse;
    }

    public KakaoApproveResponse approveResponse(String pgToken, String tid) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("cid", properties.getCid());
        parameters.put("tid", tid);
        parameters.put("partner_order_id", "ORDER1234");
        parameters.put("partner_user_id", "userId");
        parameters.put("pg_token", pgToken);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "SECRET_KEY " + properties.getSecretKey());
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(parameters, headers);

        return restTemplate.postForObject(
                "https://open-api.kakaopay.com/online/v1/payment/approve",
                requestEntity,
                KakaoApproveResponse.class
        );
    }

    public void orderData(KakaoApproveResponse res, String userId, int productNum) {
        // 중복 tid 방지
        if (orderMapper.checkTidExists(res.getTid()) == 0) {
            Order order = new Order();
            order.setTid(res.getTid());
            order.setOrdTot(res.getAmount().getTotal());
            order.setOrdUserId(userId);
            orderMapper.insertOrder(order);
            log.info("💾 단건 주문 저장됨: {}", order);
        } else {
            log.info("❗이미 존재하는 tid로 단건 주문 생략: {}", res.getTid());
        }

        OrderDetail detail = new OrderDetail();
        detail.setOdtPdNum(productNum);
        detail.setOdtOrdNum(res.getTid());
        orderMapper.insertOrderDetail(detail);
        log.info("📦 단건 주문 상세 저장됨: {}", detail);
    }

    public void orderMultipleData(KakaoApproveResponse res, String userId, List<Integer> pdNums) {
        // 중복 tid 방지
        if (orderMapper.checkTidExists(res.getTid()) == 0) {
            Order order = new Order();
            order.setTid(res.getTid());
            order.setOrdTot(res.getAmount().getTotal());
            order.setOrdUserId(userId);
            orderMapper.insertOrder(order);
            log.info("💾 다건 주문 저장됨: {}", order);
        } else {
            log.info("❗이미 존재하는 tid로 다건 주문 생략: {}", res.getTid());
        }

        Set<Integer> uniquePdNums = new HashSet<>(pdNums);
        for (int pdNum : uniquePdNums) {
            if (orderMapper.checkPay(userId, pdNum) > 0) {
                log.warn("⚠ 이미 결제된 강의로 주문 상세 생략: userId={}, pdNum={}", userId, pdNum);
                continue;
            }

            OrderDetail detail = new OrderDetail();
            detail.setOdtPdNum(pdNum);
            detail.setOdtOrdNum(res.getTid());
            orderMapper.insertOrderDetail(detail);
            log.info("📦 다건 주문 상세 저장됨: {}", detail);
        }
    }
}
