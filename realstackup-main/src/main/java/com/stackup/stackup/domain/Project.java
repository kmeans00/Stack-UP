package com.stackup.stackup.domain;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class Project {
    private int pjNum;               // 프로젝트 번호 (PK)
    private String pjUserId;        // 작성자 ID
    private String pjTitle;         // 프로젝트 제목
    private String pjKeyword;       // 키워드 (쉼표 구분된 문자열)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date pjStartDt;         // 시작 등록 일시
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date pjEndDt;           // 시작 등록 일시
    private String pjContent;       // 프로젝트 내용
    private String pjDay;           // 기간 (예: "30일" 또는 숫자만 저장하면 int도 가능)
    private Integer pjPn;               // 모집 인원 수
}
