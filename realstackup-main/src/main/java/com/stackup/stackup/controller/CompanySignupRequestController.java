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
public class CompanySignupRequestController {
    @Autowired
    private MainMapper mainMapper;

    @GetMapping("/companySignupRequest")
    public String showCompanySignupRequest(Model model){
        List<Company> companiesRequest = mainMapper.findAllCompanyRequest();

        model.addAttribute("companies", companiesRequest);

        return "companySignupRequest";
    }

    @PostMapping("/acceptCompany")
    public String acceptCompany(@RequestParam("coId") String coId, Model model){
        mainMapper.acceptCompany(coId);
        List<Company> companiesRequest = mainMapper.findAllCompanyRequest();

        model.addAttribute("companies", companiesRequest);

        return "redirect:/companySignupRequest";
    }

    @PostMapping("/refuseCompany")
    public String refuseCompany(@RequestParam("coId") String coId, Model model){
        mainMapper.refuseCompany(coId);
        List<Company> companiesRequest = mainMapper.findAllCompanyRequest();
        model.addAttribute("companies", companiesRequest);
        return "redirect:/companySignupRequest";
    }

}
