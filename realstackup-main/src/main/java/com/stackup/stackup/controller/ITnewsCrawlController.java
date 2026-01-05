package com.stackup.stackup.controller;

import com.stackup.stackup.service.ITnewsCrawl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class ITnewsCrawlController implements CommandLineRunner {

    @Autowired
    private ITnewsCrawl itnewsCrawl;

    @GetMapping("/newsCrawl")
    public List<Map<String, String>> getNewsCrawl() {
        return itnewsCrawl.getItkeywords();
    }

    @Override
    public void run(String... args) {
        System.out.println("🔄 서버 시작 - IT 뉴스 크롤링 실행 중...");
        itnewsCrawl.crawlItKeywords();
        System.out.println("✅ IT 뉴스 크롤링 완료");
    }

}
