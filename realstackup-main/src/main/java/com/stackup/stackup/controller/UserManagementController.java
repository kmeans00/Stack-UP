package com.stackup.stackup.controller;

import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.domain.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class UserManagementController {

    @Autowired
    private MainMapper mainMapper;

    @GetMapping("/userManagement")
    public String showUserManagementPage(Model model) {
        List<User> users = mainMapper.findAllUsers();

        model.addAttribute("users", users);

        return "userManagement";
    }

    @PostMapping("/deleteUser")
    public String deleteUser(@RequestParam("userId") String userId, Model model, HttpSession session) {
        // 1. 관심 정보 먼저 삭제
        mainMapper.deleteUserInterestsByUserId(userId);

        // 2. 결제 상세목록 삭제
        mainMapper.deleteOrderDetailsByUserId(userId);

        // 3. 결제 목록 삭제
        mainMapper.deleteOrdersByUserId(userId);

        // 4. 유저가 작성한 프로젝트 삭제
        mainMapper.deleteProjectsByUserId(userId);

        // 5. 유저가 작성한 댓글 삭제
        mainMapper.deleteCommentsByUserId(userId);

        // 6. 유저가 작성한 글 삭제
        mainMapper.deleteBoardsByUserId(userId);

        // 7. 사용자 삭제
        mainMapper.deleteUserById(userId);

        List<User> users = mainMapper.findAllUsers();
        model.addAttribute("users", users);

        return "redirect:/userManagement";
    }
}
