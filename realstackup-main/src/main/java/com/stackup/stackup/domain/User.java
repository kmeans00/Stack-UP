package com.stackup.stackup.domain;

import lombok.Data;

// 자바에서 쓸 디비 컬럼 모음
// 따로 처리를 해놔서 이런 식으로 사용하면 스프링부트가 알아서 user_id = userId 라고 인식함
@Data
public class User {
    private String userId;
    private int userCnt;
    private String userPwd;
    private String userName;
    private String userGen;
    private String userBirth;
    private String userTel;
    private String userAddr;
    private String userEmail;
    private int userCd;
    private String userImg;
    private String userCmt;
    private String userIntro;
    private String userEdu;
    private String userExp;
    private String userSkill;
    private String userCf;
    private String userPf;
    private int userState;
    private String provider; // google, kakao, naver 중 하나
    private String userRegDate;
}
