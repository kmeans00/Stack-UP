package com.stackup.stackup.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FSignupController {
    @GetMapping("/fsignup")
    public String signup() {

        return "fsignup";
    }
}
