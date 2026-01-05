package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Project;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.util.RespCodeUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Date;

@Controller
public class ProjectRegisterController {
    @Autowired
    private MainMapper mainMapper;

    @GetMapping("/projectRegister")
    public String showProjectRegister(HttpSession session, Model model) {
        model.addAttribute("project", new Project());
        return "projectRegister";
    }

    @PostMapping("/registerProject")
    public String registerProject(@ModelAttribute Project project, HttpSession session, Model model) {
        String userId = (String) ((User) session.getAttribute("loginUser")).getUserId();
        project.setPjUserId(userId);

        model.addAttribute("project", project);

        // 제목 유효성 검사
        if (project.getPjTitle() == null || project.getPjTitle().trim().isEmpty()) {
            model.addAttribute("errorMsgTitle", RespCodeUtil.getMessage("PJ000004"));
            return "projectRegister";
        }

        // 내용 유효성 검사
        if (project.getPjContent() == null || project.getPjContent().trim().isEmpty()
                || project.getPjContent().trim().equals("<p><br></p>")) {
            model.addAttribute("errorMsgContent", RespCodeUtil.getMessage("PJ000003"));
            return "projectRegister";
        }

        // 날짜 유효성 검사
        if (project.getPjStartDt() == null) {
            model.addAttribute("errorMsgStartDate", RespCodeUtil.getMessage("PJ000005"));
            return "projectRegister";
        }

        if (project.getPjEndDt() == null) {
            model.addAttribute("errorMsgEndDate", RespCodeUtil.getMessage("PJ000006"));
            return "projectRegister";
        }

        Date startDate = project.getPjStartDt();
        Date endDate = project.getPjEndDt();
        Date today = new Date();

        if (startDate.before(today)) {
            model.addAttribute("errorMsgStartDate", RespCodeUtil.getMessage("PJ000001"));
            return "projectRegister";
        }

        if (endDate.before(startDate)) {
            model.addAttribute("errorMsgEndDate", RespCodeUtil.getMessage("PJ000002"));
            return "projectRegister";
        }
        if (project.getPjPn() == null || project.getPjPn() <= 0) {
            model.addAttribute("errorMsgPn", RespCodeUtil.getMessage("PJ000008"));
            return "projectRegister";
        }

        // 기간 유효성 검사
        if (project.getPjDay() == null || Integer.parseInt(project.getPjDay() )<= 0) {
            model.addAttribute("errorMsgDay", RespCodeUtil.getMessage("PJ000007"));
            return "projectRegister";
        }



        // 키워드 유효성 검사
        if (project.getPjKeyword() == null || project.getPjKeyword().trim().isEmpty()) {
            model.addAttribute("errorMsgKeyword", RespCodeUtil.getMessage("PJ000009"));
            return "projectRegister";
        }

        mainMapper.registerProject(project);

        return "redirect:/projectContent?pjNum=" + project.getPjNum();
    }
}