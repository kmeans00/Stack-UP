package com.stackup.stackup.domain;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Board {
    private int boardNum;                // 게시글 번호
    private String boardName;            // 게시글 이름
    private LocalDateTime boardRegDate;  // 게시글 작성일
    private String boardContent;         // 게시글 내용
    private String boardImg;             // 게시글 이미지
    private int boardLikeCnt;            // 게시글 좋아요 수
    private int boardClickCnt;           // 게시글 조회수
    private String coId;                 // 기업회원 아이디
    private String userId;               // 개인회원 아이디
    private String boardWriter;          // 게시글 작성자
    private String profileImg;           // 회원 프로필 이미지 경로
    private int boardUserType;           // 작성자 유형(1=일반, 2=기업)
}