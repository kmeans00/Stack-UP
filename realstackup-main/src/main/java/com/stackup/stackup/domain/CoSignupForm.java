package com.stackup.stackup.domain;

import lombok.Data;

@Data
public class CoSignupForm {
    private String bNo;          // 사업자등록번호
    private String bNm;          // 상호명
    private String bstt;         // 사업자 상태
    private String taxtype;      // 과세유형
    private String startDt;      // 개업일자
    private String enddt;        // 폐업일자
    private String cno;          // 법인등록번호
    private String pNm;          // 대표자명
    private String bAdr;         // 사업장 주소
    private String coId;         // 아이디 (PK)
    private String coPwd;        // 비밀번호
    private String coRepwd;      // 비밀번호
    private String coEmail;      // 회사 이메일
    private String bTel;         // 회사 전화번호
    private String fax;          // 팩스번호
    private String coSize;       // 기업규모
    private String postcode;
    private String address;
    private String detailAddress;
    private String extraAddress;
}