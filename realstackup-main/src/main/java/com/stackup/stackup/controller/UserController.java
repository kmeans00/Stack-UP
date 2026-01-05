package com.stackup.stackup.controller;

import com.stackup.stackup.domain.User;
import com.stackup.stackup.service.FileUploadService;
import com.stackup.stackup.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final FileUploadService fileUploadService;

    // 포트폴리오 경로 (파일 저장 폴더)
    private final String portfolioDir = "uploads/portfolio/";

    @GetMapping("/updateProfile")
    public String getProfile(Model model, @SessionAttribute("loginUser") User loginUser) {
        User user = userService.getUserById(loginUser.getUserId());
        model.addAttribute("user", user);
        return "main";
    }

    @PostMapping("/updateProfile")
    public String updateProfile(@RequestParam(value = "userName", required = false) String userName,
                                @RequestParam(value = "userTel", required = false) String userTel,
                                @RequestParam(value = "userAddr", required = false) String userAddr,
                                @RequestParam(value = "userEmail", required = false) String userEmail,
                                @RequestParam(value = "userBirth", required = false) String userBirth,
                                @RequestParam(value = "userCmt", required = false) String userCmt,
                                @RequestParam(value = "userIntro", required = false) String userIntro,
                                @RequestParam(value = "userEdu", required = false) String userEdu,
                                @RequestParam(value = "userExp", required = false) String userExp,
                                @RequestParam(value = "userSkill", required = false) String userSkill,
                                @RequestParam(value = "userCf", required = false) String userCf,
                                @RequestParam(value = "userImg", required = false) MultipartFile userImg,
                                @RequestParam(value = "userPf", required = false) MultipartFile userPf,
                                @SessionAttribute("loginUser") User loginUser,
                                HttpSession session,
                                Model model ) {

        User user = userService.getUserById(loginUser.getUserId());

        if (userName != null) user.setUserName(userName);
        if (userTel != null) user.setUserTel(userTel);
        if (userAddr != null) user.setUserAddr(userAddr);
        if (userEmail != null) user.setUserEmail(userEmail);
        if (userBirth != null) user.setUserBirth(userBirth);
        if (userCmt != null) user.setUserCmt(userCmt);
        if (userIntro != null) user.setUserIntro(userIntro);
        if (userEdu != null) user.setUserEdu(userEdu);
        if (userExp != null) user.setUserExp(userExp);
        if (userSkill != null) user.setUserSkill(userSkill);
        if (userCf != null) user.setUserCf(userCf);

        if (userImg != null && !userImg.isEmpty()) {
            try {
                String path = fileUploadService.saveProfileImage(userImg);
                user.setUserImg(path);
            } catch (IOException e) {
                e.printStackTrace();
                model.addAttribute("error", "프로필 이미지 업로드 중 오류가 발생했습니다.");
                return "main";
            }
        }

        if (userPf != null && !userPf.isEmpty()) {
            try {
                String pdfPath = fileUploadService.savePortfolioFile(userPf);
                user.setUserPf(pdfPath); // 예: uploads/portfolio/UUID_파일명.pdf
            } catch (IOException e) {
                e.printStackTrace();
                model.addAttribute("error", "포트폴리오 파일 업로드 중 오류가 발생했습니다.");
                return "main";
            }
        }

        userService.updateUserProfile(user);

        session.setAttribute("loginUser", user);

        return "redirect:/main";
    }

    // ✅ 포트폴리오 다운로드용 엔드포인트
    @GetMapping("/downloadPortfolio")
    public ResponseEntity<Resource> downloadPortfolio(@RequestParam("fileName") String fileName) throws MalformedURLException {
        Path filePath = Paths.get(portfolioDir).resolve(fileName).normalize();
        Resource resource = new UrlResource(filePath.toUri());

        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
                .body(resource);
    }

}
