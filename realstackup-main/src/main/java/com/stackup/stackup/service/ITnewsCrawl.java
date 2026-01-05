package com.stackup.stackup.service;

import lombok.Getter;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ITnewsCrawl {

    private WebDriver driver;

    @Getter
    private List<Map<String, String>> itkeywords = new ArrayList<>();

    public void crawlItKeywords() {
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
            itkeywords.clear();
            driver.get("https://news.naver.com/breakingnews/section/105/230");

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

            List<WebElement> newsList = driver.findElements(By.cssSelector("li.sa_item"));
            int count = 0;

            for (WebElement newsItem : newsList) {
                if (count >= 15) break;

                try {
                    WebElement imgElement = newsItem.findElement(By.cssSelector("img"));
                    String newsImg = imgElement.getAttribute("src");
                    if (newsImg == null || newsImg.isBlank()) continue;

                    Map<String, String> newsData = new HashMap<>();
                    newsData.put("newsImg", newsImg);

                    WebElement titleElement = newsItem.findElement(By.cssSelector("strong.sa_text_strong"));
                    newsData.put("newsTitle", titleElement.getText());

                    WebElement descElement = newsItem.findElement(By.cssSelector("div.sa_text_lede"));
                    newsData.put("newsDescription", descElement.getText());

                    WebElement companyElement = newsItem.findElement(By.cssSelector("div.sa_text_press"));
                    newsData.put("newsCompany", companyElement.getText());

                    WebElement linkElement = newsItem.findElement(By.cssSelector("div.sa_text > a"));
                    String newsLink = linkElement.getAttribute("href");
                    newsData.put("newsLink", newsLink);

                    itkeywords.add(newsData);
                    count++;

                } catch (Exception e) {
                    System.out.println("뉴스 항목 스킵: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }
}
