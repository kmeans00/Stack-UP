package com.stackup.stackup.controller;

import com.stackup.stackup.service.ITnewsAPI;
import org.springframework.boot.CommandLineRunner;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/news")
public class ITnewsController  {

    private final ITnewsAPI iTnewsAPI;

    public ITnewsController(ITnewsAPI iTnewsAPI) {
        this.iTnewsAPI = iTnewsAPI;
    }

    @GetMapping
    public String searchITNews() {
        return iTnewsAPI.searchITNews();
    }
}