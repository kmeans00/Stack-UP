package com.stackup.stackup.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ITnewsPageController {

    @GetMapping("/ITnews")
    public String showITnewsPage() {
        return "ITnews";
    }
}
