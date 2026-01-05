package com.stackup.stackup.domain;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BoardPost {
    private int boardNum;                // 게시글 번호 (오토인크리먼트)
    private String boardName;            // 제목
    private String boardContent;         // 내용
    private String boardImg;             // 이미지 경로 (null 가능)

    private LocalDateTime boardRegDate;  // 작성일
    private int boardClickCnt;           // 조회수
    private int boardLikeCnt;            // 좋아요 수
    private int commentCnt;              // 댓글 수

    private String boardWriter;          // 작성자 이름
    private String userType;             // 사용자 타입 (1-개인/2-기업/3-관리자)
    private String userId;               // 개인 회원 아이디
    private String coId;                 // 기업 회원 아이디

    private String profileImg;           // 회원 프로필 이미지 경로
}
