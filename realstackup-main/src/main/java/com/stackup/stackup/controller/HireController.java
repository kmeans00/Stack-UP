package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Hire;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Controller
public class HireController {
    @Autowired
    private MainMapper mainMapper;

    @GetMapping("/hire")
    public String showHire(Model model, HttpSession session) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String today = sdf.format(new Date()).replace("-", "");

        List<Hire> ingHires = mainMapper.findAllHiresIng(today);
        List<Hire> endHires = mainMapper.findAllHiresEnd(today);

        User loginUser = (User) session.getAttribute("loginUser");
        String userId = (loginUser != null) ? loginUser.getUserId() : null;

        // 날짜 포맷 변환 및 회사 규모 주입
        ingHires.forEach(hire -> {
            hire.setHrEndDt(formatDate(hire.getHrEndDt()));
            String coSize = mainMapper.findCoSize(hire.getHrCoIdFk());
            String bNm= mainMapper.findBNm(hire.getHrCoIdFk());
            hire.setCoSize(coSize);
            hire.setBNm(bNm);
            if (userId != null) {
                int checked = mainMapper.checkHireApplied(userId, hire.getHrCoIdFk(), hire.getHrNum());
                hire.setCheckedHire(checked);
            } else {
                hire.setCheckedHire(0);
            }
        });

        endHires.forEach(hire -> {
            hire.setHrEndDt(formatDate(hire.getHrEndDt()));
            String coSize = mainMapper.findCoSize(hire.getHrCoIdFk());
            String bNm= mainMapper.findBNm(hire.getHrCoIdFk());
            hire.setCoSize(coSize);
            hire.setBNm(bNm);
        });

        model.addAttribute("ingHires", ingHires);
        model.addAttribute("endHires", endHires);
        return "hire";
    }

    private String formatDate(String yyyymmdd) {
        return yyyymmdd.substring(0, 4) + "-" + yyyymmdd.substring(4, 6) + "-" + yyyymmdd.substring(6, 8);
    }
}
