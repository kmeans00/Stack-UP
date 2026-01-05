package com.stackup.stackup.controller;

import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class InstructorChangeController {
    @Autowired
    private MainMapper mainMapper;

    @GetMapping("/instructorChange")
    public String showInstructorChange(Model model) {
        List<User> changeUsers = mainMapper.findAllUsersChange();

        model.addAttribute("changeUsers", changeUsers);

        return "lectureregister";
    }

    @PostMapping("/changeInstructor")
    public String changeInstructor(@RequestParam("userId") String userId, Model model) {
        mainMapper.changeInstructor(userId);

        List<User> changeUsers = mainMapper.findAllUsersChange();
        model.addAttribute("changeUsers", changeUsers);
        return "lectureregister";
    }

    @PostMapping("/refuseInstructor")
    public String refuseInstructor(@RequestParam("userId") String userId, Model model) {
        mainMapper.refuseInstructor(userId);
        List<User> changeUsers = mainMapper.findAllUsersChange();
        model.addAttribute("changeUsers", changeUsers);
        return "lectureregister";
    }

}
