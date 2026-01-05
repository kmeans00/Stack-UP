package com.stackup.stackup.controller;

import com.stackup.stackup.domain.HireApply;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HireApplyController {
    @Autowired
    private MainMapper mainMapper;

    @PostMapping("/hireApply")
    public String hireApply(@RequestParam int hireNum, HttpSession session,
                            @RequestParam String hrBNm) {
        System.out.println("loginUser: " + session.getAttribute("loginUser"));
        System.out.println("userId: " + ((User)session.getAttribute("loginUser")).getUserId());

        String userId= ((User)session.getAttribute("loginUser")).getUserId();
        String coId=mainMapper.findCoIdByBNm(hrBNm);

        mainMapper.applyHire(userId, coId, hireNum);

        return "redirect:/hire";
    }

    @PostMapping("/hireContentApply")
    public String hireContentApply(@RequestParam int hireNum, HttpSession session,
                            @RequestParam String hrBNm) {
        System.out.println("loginUser: " + session.getAttribute("loginUser"));
        System.out.println("userId: " + ((User)session.getAttribute("loginUser")).getUserId());

        String userId= ((User)session.getAttribute("loginUser")).getUserId();
        String coId=mainMapper.findCoIdByBNm(hrBNm);

        mainMapper.applyHire(userId, coId, hireNum);

        return "redirect:/hireContent?hrNum=" + hireNum;
    }
}
