package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Project;
import com.stackup.stackup.mapper.MainMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ProjectModifyController {
    @Autowired
    private MainMapper mainMapper;

    @GetMapping("/projectModify")
    public String modifyProject(@RequestParam int pjNum, Model model) {
        Project project = mainMapper.findProjectByNum(pjNum);

        model.addAttribute("project", project);

        return "projectModify";
    }

    @PostMapping("/updateProject")
    public String updateProject(@ModelAttribute Project project, Model model) {
        mainMapper.modifyProject(project);

        return "redirect:/projectContent?pjNum=" + project.getPjNum();
    }

}
