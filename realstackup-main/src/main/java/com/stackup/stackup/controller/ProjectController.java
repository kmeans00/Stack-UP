package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Project;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ProjectController {
    @Autowired
    private MainMapper mainMapper;

    @GetMapping("/project")
    public String showProject(Model model, HttpSession session) {
        
        List<Project> projects=mainMapper.findAllProjects();
        model.addAttribute("projects", projects);

        String userId=((User) session.getAttribute("loginUser")).getUserId();

        List<Project> myProjects=mainMapper.myProjects(userId);
        model.addAttribute("myProjects", myProjects);

        List<Project> appliedProjects=mainMapper.myApplyProjects(userId);
        model.addAttribute("appliedProjects", appliedProjects);

        return "project";
    }
}
