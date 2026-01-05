package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Project;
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
public class ProjectContentController {
    @Autowired
    private MainMapper mainMapper;

    @GetMapping("/projectContent")
    public String showProjectContent(@RequestParam("pjNum") int pjNum, HttpSession session, Model model) {
        Project project = mainMapper.findProjectByNum(pjNum); // 이 메서드는 직접 작성
        model.addAttribute("project", project);

        boolean pjOwner = ((User) session.getAttribute("loginUser"))
                .getUserId()
                .equals(project.getPjUserId());

        String user_id=((User) session.getAttribute("loginUser")).getUserId();

        int checkedProject=mainMapper.checkProjectApplied(user_id,project.getPjUserId(),pjNum);
        model.addAttribute("checkedProject", checkedProject);

        model.addAttribute("pjOwner", pjOwner);

        List<User> applicants=mainMapper.findProjectApplicant(pjNum);
        model.addAttribute("applicants", applicants);
        return "projectContent";
    }
}
