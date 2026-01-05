package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Company;
import com.stackup.stackup.domain.Hire;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.service.FileUploadService;
import com.stackup.stackup.util.RespCodeUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.UUID;

@Controller
public class HireRegisterController {

    @Autowired
    private MainMapper mainMapper;

    @Autowired
    private FileUploadService fileUploadService;

    @GetMapping("/hireRegister")
    public String hireRegister(Model model) {
        model.addAttribute("hire", new Hire());
        return "hireRegister";
    }

    @PostMapping("/registerHire")
    public String registerHire(@ModelAttribute Hire hire,
                               @RequestParam("hrEndDt") String hrEndDt,
                               @RequestParam("hrImgFile") MultipartFile hrImgFile,
                               HttpSession session, Model model) throws IOException {

        Company loginCompany = (Company) session.getAttribute("loginCompany");
        if (loginCompany == null) {
            return "redirect:/login";
        }

        model.addAttribute("hire", hire); // 폼 값 유지

        // 유효성 검사 시작
        if (hire.getHrName() == null || hire.getHrName().trim().isEmpty()) {
            model.addAttribute("errorMsgHrName", RespCodeUtil.getMessage("H000001"));
            return "hireRegister";
        }

        if (hrEndDt == null || hrEndDt.trim().isEmpty()) {
            model.addAttribute("errorMsgHrEndDt", RespCodeUtil.getMessage("H000002"));
            return "hireRegister";
        }

        if (hire.getHrSalary() == null || hire.getHrSalary().trim().isEmpty()) {
            model.addAttribute("errorMsgHrSalary", RespCodeUtil.getMessage("H000003"));
            return "hireRegister";
        }

        if (hire.getHrCar() == null || hire.getHrCar().trim().isEmpty()) {
            model.addAttribute("errorMsgHrCar", RespCodeUtil.getMessage("H000004"));
            return "hireRegister";
        }

        if (hire.getHrDate() == null || hire.getHrDate().trim().isEmpty()) {
            model.addAttribute("errorMsgHrDate", RespCodeUtil.getMessage("H000005"));
            return "hireRegister";
        }

        if (hire.getHrApply() == null || hire.getHrApply().trim().isEmpty()) {
            model.addAttribute("errorMsgHrApply", RespCodeUtil.getMessage("H000006"));
            return "hireRegister";
        }

        if (hire.getHrKeyword() == null || hire.getHrKeyword().trim().isEmpty()) {
            model.addAttribute("errorMsgHrKeyword", RespCodeUtil.getMessage("H000007"));
            return "hireRegister";
        }

        // 날짜 포맷 변환 및 설정
        hire.setHrRegDt(LocalDate.now().toString().replaceAll("-", ""));
        hire.setHrEndDt(hrEndDt.replace("-", ""));
        hire.setHrCoIdFk(loginCompany.getCoId());

        // 이미지 저장
        if (!hrImgFile.isEmpty()) {
            String savedPath = fileUploadService.saveHireImage(hrImgFile);
            hire.setHrImg(savedPath);
        }

        // DB 등록
        mainMapper.registerHire(hire);

        return "redirect:/hireContent?hrNum=" + hire.getHrNum();
    }


}
