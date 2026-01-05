package com.stackup.stackup.service;

import com.stackup.stackup.config.FileUploadProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileUploadService {

    private final FileUploadProperties properties;

    public FileUploadService(FileUploadProperties properties) {
        this.properties = properties;
    }

    // 프로필 이미지
    public String saveProfileImage(MultipartFile file) throws IOException {
        String uploadDir = properties.getProfile();
        Path uploadPath = Paths.get(uploadDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String savedFileName = UUID.randomUUID() + "_" + originalFilename;
        Path filePath = uploadPath.resolve(savedFileName);

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return uploadDir + "/" + savedFileName; // DB에 저장할 상대경로
    }

    // 포트폴리오 파일
    public String savePortfolioFile(MultipartFile file) throws IOException {
        String uploadDir = properties.getPdf(); // 예: portfolio/ 디렉토리
        Path uploadPath = Paths.get(uploadDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String savedFileName = UUID.randomUUID() + "_" + originalFilename;
        Path filePath = uploadPath.resolve(savedFileName);

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return savedFileName; // 상대 경로만 저장 (DB에서 링크 만들기 쉽게)
    }

    public String saveHireImage(MultipartFile file) throws IOException {
        String uploadDir = properties.getHire(); // application.properties에 설정된 경로 사용
        Path uploadPath = Paths.get(uploadDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String savedFileName = UUID.randomUUID() + "_" + originalFilename;
        Path filePath = uploadPath.resolve(savedFileName);

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return "uploads/hireImages/" + savedFileName; // 브라우저에서 접근 가능한 상대 경로
    }

    public String saveLectureImage(MultipartFile file) throws IOException {
        String uploadDir = properties.getLectureImg(); // 예: uploads/lectureimg
        Path uploadPath = Paths.get(uploadDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String savedFileName = UUID.randomUUID() + "_" + originalFilename;
        Path filePath = uploadPath.resolve(savedFileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return "/lectureimg/" + savedFileName; // 브라우저에서 접근 가능한 경로
    }

    public String saveLectureVideo(MultipartFile file) throws IOException {
        String uploadDir = properties.getLectureVideo(); // 예: uploads/video
        Path uploadPath = Paths.get(uploadDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String savedFileName = UUID.randomUUID() + "_" + originalFilename;
        Path filePath = uploadPath.resolve(savedFileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return "/video/" + savedFileName; // 브라우저에서 접근 가능한 경로
    }


}
