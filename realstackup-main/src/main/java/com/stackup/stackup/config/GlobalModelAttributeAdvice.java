package com.stackup.stackup.config;

import com.stackup.stackup.domain.Company;
import com.stackup.stackup.domain.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributeAdvice {

    @ModelAttribute
    public void addUserOrCompanyToModel(HttpSession session, Model model) {
        User loginUser = (User) session.getAttribute("loginUser");
        Company loginCompany = (Company) session.getAttribute("loginCompany");

        if (loginUser != null) {
            model.addAttribute("user", loginUser);
        } else if (loginCompany != null) {
            model.addAttribute("company", loginCompany);
        }
    }
}
