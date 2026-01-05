package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Hire;
import com.stackup.stackup.mapper.MainMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Controller
public class HireDeleteController {
    @Autowired
    private MainMapper mainMapper;

    @GetMapping("/hireDelete")
    public String hireDelete(@RequestParam int hrNum, Model model) {
        mainMapper.deleteHireContent(hrNum);

        return "redirect:/hire";
    }

    private String formatDate(String yyyymmdd) {
        return yyyymmdd.substring(0, 4) + "-" + yyyymmdd.substring(4, 6) + "-" + yyyymmdd.substring(6, 8);
    }
}
