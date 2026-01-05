package com.stackup.stackup.domain;

import lombok.Data;

@Data
public class BoardLikes {
    private int likeId;
    private int boardNum;   // 게시글 번호
    private String userId;  // 개인회원 ID
    private String coId;    // 기업회원 ID
}
