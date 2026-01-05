package com.stackup.stackup.domain;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Comment {
    private int cmId;                  // 댓글 아이디
    private int boardNum;              // 게시글 번호
    private LocalDateTime cmRegDt;     // 댓글 작성일
    private String cmContent;          // 댓글 내용
    private int userType;              // 사용자 분류 (개인 1 / 기업 2 / 관리자 3)
    private String cmWriteId;          // 댓글 작성자 아이디
    private String cmWriteName;        // 댓글 작성자 이름
    private String profileImg;         // 회원 프로필 이미지 경로
}