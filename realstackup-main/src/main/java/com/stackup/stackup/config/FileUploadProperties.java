package com.stackup.stackup.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "file.upload-dir")
public class FileUploadProperties {
    private String profile;
    private String pdf;
    private String hireImages;
    private String lectureImg;
    private String lectureVideo;
    private String board;

    public String getProfile() { return profile; }
    public void setProfile(String profile) { this.profile = profile; }

    public String getPdf() { return pdf; }
    public void setPdf(String pdf) { this.pdf = pdf; }

    public String getHire() { return hireImages; }
    public void setHire(String hireImages) {this.hireImages = hireImages; }

    public String getLectureImg() { return lectureImg; }
    public void setLectureImg(String lectureImg) { this.lectureImg = lectureImg; }

    public String getLectureVideo() { return lectureVideo; }
    public void setLectureVideo(String lectureVideo) { this.lectureVideo = lectureVideo; }

    public String getBoard() { return board; }
    public void setBoard(String board) { this.board = board; }
}
