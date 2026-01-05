package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Interest;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class PeopleController {

    private final MainMapper mainMapper; // ✨ DB 접근을 위한 의존성 주입

    @GetMapping({"/people", "/copeople"})
    public String peoplePage(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(name = "search", required = false) String search,
                             Model model,
                             HttpSession session,
                             HttpServletRequest request) {

        int pageSize = 15;
        int offset = (page - 1) * pageSize;
        String uri = request.getRequestURI();

        List<User> userList;
        int totalUsers;

        if (search != null && !search.isBlank()) {
            userList = mainMapper.searchUsers(search, offset, pageSize);
            totalUsers = mainMapper.countSearchedUsers(search);
            model.addAttribute("search", search);
        } else {
            userList = mainMapper.getUsersByPage(offset, pageSize);
            totalUsers = mainMapper.countUsers();
        }

        // ⭐ 본인 제외 처리 (세션 있는 경우에만)
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser != null) {
            userList = userList.stream()
                    .filter(user -> !user.getUserId().equals(loginUser.getUserId()))
                    .collect(Collectors.toList());
        }

        int totalPages = (int) Math.ceil((double) totalUsers / pageSize);

        model.addAttribute("userList", userList);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);

        if (uri.equals("/people") && loginUser != null) {
            List<Interest> bookmarkedPeople = mainMapper.getInterestsByType(loginUser.getUserId(), 1);
            Set<Integer> bookmarkedCntList = bookmarkedPeople.stream()
                    .map(Interest::getItCnt)
                    .collect(Collectors.toSet());

            userList.sort(Comparator.comparing((User u) -> !bookmarkedCntList.contains(u.getUserCnt())));
            model.addAttribute("loginUser", loginUser);
            model.addAttribute("bookmarkedCntList", bookmarkedCntList);
        }

        model.addAttribute("activeMenu", "people"); // ✅ 사람 강조
        return "people";
    }

}
