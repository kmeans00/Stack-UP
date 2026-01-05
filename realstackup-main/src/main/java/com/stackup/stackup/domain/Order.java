package com.stackup.stackup.domain;

import lombok.Data;
@Data
public class Order {
    private String tid; // 결제번호
    private int ordTot; // 총 금액
    private String ordUserId; // 유저 ID
    private String ordDate; // 주문 날짜 (선택)
}
