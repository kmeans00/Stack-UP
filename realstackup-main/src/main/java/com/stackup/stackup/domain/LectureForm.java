package com.stackup.stackup.domain;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class LectureForm {
    private int pdNum;
    private String pdName;
    private String pdCat;
    private String pdContent;
    private int pdPrice;
    private String pdPro;
    private MultipartFile pdImg;
    private MultipartFile pdVideo;
}
