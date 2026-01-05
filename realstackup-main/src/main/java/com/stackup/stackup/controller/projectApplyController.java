package com.stackup.stackup.controller;

import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class projectApplyController {
    @Autowired
    private MainMapper mainMapper;

    @PostMapping("/projectApply")
    public String applyProject(@RequestParam("paWriterId") String paWriterId,
                               @RequestParam("paPjNum") int paPjNum,
                               HttpSession session) {

        String paUserId = ((User) session.getAttribute("loginUser")).getUserId();

        // 실제 DB insert
        mainMapper.applyProject(paUserId, paWriterId, paPjNum);

        return "redirect:/projectContent?pjNum=" + paPjNum;
    }

}
