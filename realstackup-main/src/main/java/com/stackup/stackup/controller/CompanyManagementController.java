package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Company;
import com.stackup.stackup.mapper.MainMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class CompanyManagementController {
    @Autowired
    private MainMapper mainMapper;

    @GetMapping("/companyManagement")
    public String showCompanyManagementPage(Model model){
        List<Company> companies = mainMapper.findAllCompanies();
        model.addAttribute("companies", companies);

        return "companyManagement";
    }

    @PostMapping("/deleteCompany")
    public String deleteCompany(@RequestParam("coId") String coId, Model model){
        // 1. 댓글 삭제
        mainMapper.deleteCompanyCommentsByCompanyId(coId);

        // 2. 게시글 삭제
        mainMapper.deleteCompanyBoardsByCompanyId(coId);

        // 3. 공고 삭제
        mainMapper.deleteHireByCompanyId(coId);

        // 4. 기업 삭제
        mainMapper.deleteCompanyById(coId);

        List<Company> companies = mainMapper.findAllCompanies();
        model.addAttribute("companies", companies);
        return "redirect:/companyManagement";
    }
}
