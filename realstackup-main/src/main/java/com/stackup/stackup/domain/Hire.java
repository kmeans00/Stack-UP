package com.stackup.stackup.domain;

import lombok.Data;

@Data
public class Hire {
    private int hrNum;              //채용공고 번호
    private String hrName;          //채용공고 제목
    private String hrRegDt;         //채용공고 등록일
    private String hrEndDt;         //채용공고 마감일
    private String hrSalary;        //채용공고 급여
    private String hrContent;       //채용공고 내용
    private String hrImg;           //채용공고 사진
    private String hrCoIdFk;        //채용 기업 아이디
    private String hrCar;           //채용 경력
    private String hrDate;          //근무 시간
    private String hrApply;         //지원 방식
    private String hrKeyword;       //공고 키워드
    private String coSize;          //회사 규모
    private String bNm;             //회사 이름
    private int checkedHire;        //일반 회원 한정 지원 여부
    private int applyCount;         // 지원자 수
}
