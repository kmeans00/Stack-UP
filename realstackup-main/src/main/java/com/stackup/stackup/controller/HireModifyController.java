package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Company;
import com.stackup.stackup.domain.Hire;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;


@Controller
public class HireModifyController {
    @Autowired
    private MainMapper mainMapper;

    @Autowired
    private FileUploadService fileUploadService;

    @GetMapping("/hireModify")
    public String hireModify(@RequestParam int hrNum, Model model) {
        Hire hire = mainMapper.showHireContent(hrNum);

        String hrEndDt = hire.getHrEndDt();
        if (hrEndDt != null && hrEndDt.length() == 8) {
            hrEndDt = hrEndDt.substring(0, 4) + "-" + hrEndDt.substring(4, 6) + "-" + hrEndDt.substring(6, 8);
        }

        hire.setHrEndDt(hrEndDt);

        model.addAttribute("originImg", hire.getHrImg());

        model.addAttribute("hire", hire);

        return "hireModify";
    }

    @PostMapping("/modifyHire")
    public String modifyHire(@ModelAttribute("hire") Hire hire, @RequestParam int hrNum,
                             @RequestParam String hrEndDt, @RequestParam("hrImgFile") MultipartFile hrImgFile,
                             @RequestParam("originImg") String originImg,Model model) throws IllegalStateException, IOException {
        hire.setHrEndDt(hrEndDt.replace("-", ""));

        // 이미지 저장 처리
        if (!hrImgFile.isEmpty()) {
            String savedPath = fileUploadService.saveHireImage(hrImgFile);
            hire.setHrImg(savedPath);
        }else{
            hire.setHrImg(originImg);
        }

        mainMapper.modifyHireContent(hire);

        return "redirect:/hireContent?hrNum=" + hire.getHrNum();
    }

    private String formatDate(String yyyymmdd) {
        return yyyymmdd.substring(0, 4) + "-" + yyyymmdd.substring(4, 6) + "-" + yyyymmdd.substring(6, 8);
    }

}
