package com.stackup.stackup.service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.Getter;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Service;

@Service
public class EACrawl {

    private WebDriver driver;
    @Getter
    private List<Map<String, String>> keywords = new ArrayList<>();

    public void crawlKeywords() {
        String os = System.getProperty("os.name").toLowerCase();
        System.out.println("OS: " + os);

        if (os.contains("win")) {
            System.setProperty("webdriver.chrome.driver", "C:\\MY\\App\\chromedriver.exe");
        } else if (os.contains("mac")) {
            System.setProperty("webdriver.chrome.driver", "/Users/seonu2000/Documents/chromedriver-mac-arm64/chromedriver");
        } else {
            throw new RuntimeException("지원하지 않는 OS입니다: " + os);
        }

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--disable-gpu");
        options.addArguments("--disable-images");
        options.addArguments("--disable-extensions");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        driver = new ChromeDriver(options);

        try {
            keywords.clear(); // 기존 데이터 초기화

            driver.get("https://linkareer.com/list/activity?filterBy_interestIDs=13&filterType=INTEREST&orderBy_direction=DESC&orderBy_field=CREATED_AT&page=1");

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            wait.until(ExpectedConditions.presenceOfElementLocated(By.className("activity-list-card-item-wrapper")));

            List<WebElement> activityItems = driver.findElements(By.className("activity-list-card-item-wrapper"));

            for (WebElement item : activityItems) {
                Map<String, String> keywordData = extractKeywordData(item);
                keywords.add(keywordData);
            }

        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }

    private Map<String, String> extractKeywordData(WebElement item) {
        Map<String, String> keywordData = new HashMap<>();

        try {
            WebElement linkElement = item.findElement(By.className("image-link"));
            String link = linkElement.getAttribute("href");
            keywordData.put("link", link);
        } catch (Exception e) {
            keywordData.put("link", "N/A");
        }

        try {
            WebElement contentElement = item.findElement(By.className("card-content"));
            WebElement titleElement = contentElement.findElement(By.className("activity-title"));
            String title = titleElement.getText();
            keywordData.put("title", title);
        } catch (Exception e) {
            keywordData.put("title", "N/A");
        }

        try {
            WebElement cardContent = item.findElement(By.className("card-content"));
            List<WebElement> allDivs = cardContent.findElements(By.tagName("div"));

            if (allDivs.size() >= 3) {
                String ddayText = allDivs.get(2).getText().trim();
                String dday = ddayText.split("\n")[0];
                keywordData.put("dday", dday);
                keywordData.put("ddayStyle", getDdayStyle(dday));
            } else {
                keywordData.put("dday", "N/A");
                keywordData.put("ddayStyle", "default");
            }
        } catch (Exception e) {
            keywordData.put("dday", "N/A");
            keywordData.put("ddayStyle", "default");
        }

        return keywordData;
    }

    private String getDdayStyle(String rawDday) {
        if (rawDday == null) return "default";

        String dday = rawDday.trim().toLowerCase();

        if (dday.equals("d-day") || dday.equals("0") || dday.contains("오늘")) {
            return "danger";
        }

        if (dday.matches("^d-\\d+$")) {
            try {
                int days = Integer.parseInt(dday.substring(2));
                if (days <= 7) return "warning";
            } catch (NumberFormatException e) {
                return "default";
            }
        }

        return "default";
    }

}
