package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Project;
import com.stackup.stackup.mapper.MainMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ProjectDeleteController {
    @Autowired
    private MainMapper mainMapper;

    @GetMapping("/projectDelete")
    public String deleteProject(@RequestParam int pjNum, Model model) {
        mainMapper.deleteProject(pjNum);
        List<Project> projects=mainMapper.findAllProjects();
        model.addAttribute("projects", projects);
        return "redirect:/project";
    }
}
