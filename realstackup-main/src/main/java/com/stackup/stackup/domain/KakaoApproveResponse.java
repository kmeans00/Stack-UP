package com.stackup.stackup.domain;

import lombok.Data;

    @Data
    public class KakaoApproveResponse {
        private String aid;
        private String tid;
        private String cid;
        private String partner_order_id;
        private String partner_user_id;
        private String payment_method_type;
        private Amount amount;
        private String item_name;
        private int quantity;
        private String created_at;
        private String approved_at;

}
