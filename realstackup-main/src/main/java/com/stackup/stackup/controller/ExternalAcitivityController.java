package com.stackup.stackup.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ExternalAcitivityController {

    @GetMapping("/ExActivity")
    public String showExActivityPage() {
        return "ExternalActivity";
    }
}
