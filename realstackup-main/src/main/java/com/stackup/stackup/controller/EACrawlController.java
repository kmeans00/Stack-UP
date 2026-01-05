package com.stackup.stackup.controller;

import com.stackup.stackup.service.EACrawl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class EACrawlController implements CommandLineRunner {

    @Autowired
    private EACrawl eACrawl;

    private List<Map<String, String>> cachedKeywords; // 저장된 크롤링 결과

    @GetMapping("/EACrawl")
    public List<Map<String, String>> getCrawledData() {
        return cachedKeywords != null ? cachedKeywords : List.of(); // null 체크
    }

    @Override
    public void run(String... args) {
        System.out.println("🔄 서버 시작 - EA 크롤링 실행 중...");
        eACrawl.crawlKeywords();
        cachedKeywords = eACrawl.getKeywords();
        System.out.println("✅ EA 크롤링 완료 ");

    }

    /*
    @Scheduled(cron = "0 37 19 * * *", zone="Asia/Seoul")
        public void scheduledCrawl() {
        System.out.println("⏰ 자정 도달 - 자동 크롤링 시작");
        eACrawl.crawlKeywords();
        cachedKeywords = eACrawl.getKeywords();
        System.out.println("✅ 크롤링 완료 ");
    }
    */
}
