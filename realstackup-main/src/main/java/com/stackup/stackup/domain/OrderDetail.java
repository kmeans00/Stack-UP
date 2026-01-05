package com.stackup.stackup.domain;
import lombok.Data;

@Data
public class OrderDetail {
    private int odtPdNum; // 상품 번호
    private String odtOrdNum; // 주문번호 (tid)
}
