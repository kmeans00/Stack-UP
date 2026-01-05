package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Company;
import com.stackup.stackup.domain.Hire;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HireContentController {
    @Autowired
    private MainMapper mainMapper;

    @GetMapping("/hireContent")
    public String showHireContent(@RequestParam int hrNum, Model model, HttpSession session) {
        Hire hireContent=mainMapper.showHireContent(hrNum);
        String coId=hireContent.getHrCoIdFk();
        Company companyContent=mainMapper.selectCompanyById(coId);

        String content = hireContent.getHrContent();
        if (content == null || content.trim().equals("<p><br></p>")) {
            hireContent.setHrContent(null); // 혹은 "" 로
        }
        hireContent.setHrEndDt(formatDate(hireContent.getHrEndDt()));

        User loginUser = (User) session.getAttribute("loginUser");
        String userId = (loginUser != null) ? loginUser.getUserId() : null;
        if(userId != null) {
            int checkedHire = mainMapper.checkHireApplied(userId, coId, hireContent.getHrNum());
            hireContent.setCheckedHire(checkedHire);
        }

        model.addAttribute("hireContent", hireContent);
        model.addAttribute("companyContent", companyContent);

        List<User> applicants=mainMapper.findHireApplicant(hireContent.getHrNum());
        model.addAttribute("applicants", applicants);
        return "hireContent";
    }

    private String formatDate(String yyyymmdd) {
        return yyyymmdd.substring(0, 4) + "-" + yyyymmdd.substring(4, 6) + "-" + yyyymmdd.substring(6, 8);
    }
}
