package com.stackup.stackup.controller;

import com.stackup.stackup.mapper.MainMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ManagerPageController {
    private final MainMapper mainMapper;

    public ManagerPageController(MainMapper mainMapper) {
        this.mainMapper = mainMapper;
    }

    @GetMapping("/managerPage")
    public String showManagerPage(Model model) {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(7);
        LocalDate endDate = today.minusDays(1);

        List<LocalDate> last7Days = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            last7Days.add(startDate.plusDays(i));
        }

        // 일반회원 가입자 수
        List<Map<String, Object>> userResult = mainMapper.sevenDaysUserRegister();
        Map<LocalDate, Integer> userMap = new HashMap<>();
        for (Map<String, Object> row : userResult) {
            Object dateObj = row.get("date");
            Object countObj = row.get("count");

            if (dateObj != null && countObj != null) {
                LocalDate date = ((Date) dateObj).toLocalDate();
                userMap.put(date, ((Number) countObj).intValue());
            }
        }

        List<String> userLabels = new ArrayList<>();
        List<Integer> userValues = new ArrayList<>();
        for (LocalDate date : last7Days) {
            userLabels.add(date.toString());
            userValues.add(userMap.getOrDefault(date, 0));
        }
        model.addAttribute("userLabels", userLabels);
        model.addAttribute("userValues", userValues);

        //일반 회원 성별 회원수
        Map<String, Object> genderCount = mainMapper.totalUserGenderCount();
        int male = genderCount.get("male") != null ? ((Number) genderCount.get("male")).intValue() : 0;
        int female = genderCount.get("female") != null ? ((Number) genderCount.get("female")).intValue() : 0;


        model.addAttribute("maleCount", male);
        model.addAttribute("femaleCount", female);

        //기업 규모별 회원 수
        Map<String, Object> coSizeCount = mainMapper.totalCompanySizeCount();
        Map<String, Object> sizeCount = mainMapper.totalCompanySizeCount();

        int large = sizeCount.get("large") != null ? ((Number) sizeCount.get("large")).intValue() : 0;
        int medium = sizeCount.get("medium") != null ? ((Number) sizeCount.get("medium")).intValue() : 0;
        int small = sizeCount.get("small") != null ? ((Number) sizeCount.get("small")).intValue() : 0;


        model.addAttribute("large", large);
        model.addAttribute("medium", medium);
        model.addAttribute("small", small);

        // 기업회원 가입자 수
        List<Map<String, Object>> coResult = mainMapper.sevenDaysCompanyRegister();
        Map<LocalDate, Integer> coMap = new HashMap<>();
        for (Map<String, Object> row : coResult) {
            Object dateObj = row.get("date");
            Object countObj = row.get("count");

            if (dateObj != null && countObj != null) {
                LocalDate date = ((Date) dateObj).toLocalDate();
                coMap.put(date, ((Number) countObj).intValue());
            }
        }

        List<String> coLabels = new ArrayList<>();
        List<Integer> coValues = new ArrayList<>();
        for (LocalDate date : last7Days) {
            coLabels.add(date.toString());
            coValues.add(coMap.getOrDefault(date, 0));
        }
        model.addAttribute("coLabels", coLabels);
        model.addAttribute("coValues", coValues);


        // 수익 계산
        Integer tProfit = mainMapper.todayTotalProfit();
        Integer yProfit = mainMapper.yesterdayTotalProfit();
        Integer bProfit = mainMapper.beforeYesterdayTotalProfit();

        int todayTotalProfit = tProfit !=null ? tProfit : 0;
        int yesterdayTotalProfit = yProfit != null ? yProfit : 0;
        int beforeYesterdayTotalProfit = bProfit != null ? bProfit : 0;

        int profitRate = 0;
        if (beforeYesterdayTotalProfit != 0) {
            profitRate = (yesterdayTotalProfit - beforeYesterdayTotalProfit) * 100 / beforeYesterdayTotalProfit;
        } else if(yesterdayTotalProfit==0){
            profitRate = 0;
        } else {
            profitRate=9999;
        }

        model.addAttribute("todayTotalProfit",todayTotalProfit);
        System.out.println("todayTotalProfit:"+todayTotalProfit);
        model.addAttribute("yesterdayTotalProfit", yesterdayTotalProfit);
        model.addAttribute("beforeYesterdayTotalProfit", beforeYesterdayTotalProfit);
        model.addAttribute("profitRate", profitRate);

        List<Map<String, Object>> weekTotalProfit = mainMapper.weekTotalProfit();
        int weekTotalProfitAmount = 0;
        Map<LocalDate, Integer> profitMap = new HashMap<>();

        for (Map<String, Object> row : weekTotalProfit) {
            Object dateObj = row.get("date");
            Object amountObj = row.get("amount");

            if (dateObj != null && amountObj != null) {
                LocalDate date = ((Date) dateObj).toLocalDate();
                int amount = ((Number) amountObj).intValue();
                profitMap.put(date, amount);
                weekTotalProfitAmount += amount;
            }
        }

        List<String> profitLabels = new ArrayList<>();
        List<Integer> profitValues = new ArrayList<>();
        for (LocalDate date : last7Days) {
            profitLabels.add(date.toString());
            profitValues.add(profitMap.getOrDefault(date, 0));
        }

        model.addAttribute("weekTotalProfitAmount", weekTotalProfitAmount);
        model.addAttribute("todayDate",today);
        model.addAttribute("endDate", endDate);
        model.addAttribute("profitLabels", profitLabels);
        model.addAttribute("profitValues", profitValues);

        System.out.println(profitLabels);
        System.out.println(profitValues);
        return "manager";
    }
}
