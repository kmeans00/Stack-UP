package com.stackup.stackup.controller;

import com.stackup.stackup.auth.CustomCompanyDetails;
import com.stackup.stackup.auth.CustomUserDetails;
import com.stackup.stackup.domain.Company;
import com.stackup.stackup.domain.Hire;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.net.CookieManager;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class CoMainController {

    private final MainMapper mainMapper;

    @GetMapping("/comain")
    public String companyMain(@AuthenticationPrincipal Object principal,
                              HttpSession session,
                              HttpServletResponse response,
                              Model model) {
        // ✅ 캐시 방지 헤더
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // 세션 검사
        Company loginCompany = (Company) session.getAttribute("loginCompany");
        if (loginCompany == null) {
            return "redirect:/cologin";
        }

        if (principal instanceof CustomCompanyDetails companyDetails) {
            Company company = mainMapper.findByCoId(companyDetails.getUsername());
            model.addAttribute("company", company);
            model.addAttribute("modifyauth", true);  // 수정 권한 없음
            System.out.println(company);

            String coId = loginCompany.getCoId();
            System.out.println("coId: " + coId);

            Integer countIngHire=mainMapper.countCompanyRegister(coId);
            model.addAttribute("countIngHire", countIngHire);

            List<Hire> hiresByCoId = mainMapper.getHiresByCompany(loginCompany.getCoId());
            // 각 공고별 지원자 수 조회 및 저장
            for (Hire hire : hiresByCoId) {
                int count = mainMapper.getApplyCountByHrNum(hire.getHrNum());
                hire.setApplyCount(count);
            }

            model.addAttribute("hiresByCoId", hiresByCoId);
            System.out.println("hiresByCoId: " + hiresByCoId);

            model.addAttribute("activeMenu", "home"); // ✅ 홈 강조
            return "comain";
        }

        // 세션에 회사 정보가 없다면, 로그인 페이지로 리디렉션
        System.out.println("세션에 로그인한 회사 정보가 없습니다.");
        return "redirect:/cologin";  // 회사 로그인 페이지로 리디렉션
    }

    @PostMapping("/company/detail")
    public String companyDetailPage(@RequestParam("coId") String coId, Model model) {
        // 선택한 기업 ID로 DB에서 기업 정보 조회
        Company company = mainMapper.findByCoId(coId);
        if (company != null) {
            model.addAttribute("company", company);
            model.addAttribute("modifyauth", false);  // 수정 권한 없음
            System.out.println("선택된 기업: " + company.getCoId()); // 디버깅용 출력
            model.addAttribute("activeMenu", "company"); // ✅ 홈 강조
            return "comain"; // 기업 정보가 담긴 페이지
        }

        // 기업이 없을 경우 에러 처리 또는 리디렉션
        return "redirect:/error";
    }

    @PostMapping("/company/detailCnt")
    public String companyDetailPageCnt(@RequestParam("itCnt") String coCnt, Model model) {
        // 선택한 기업 ID로 DB에서 기업 정보 조회
        Company company = mainMapper.selectCompanyByCnt(coCnt);
        if (company != null) {
            model.addAttribute("company", company);
            model.addAttribute("modifyauth", false);  // 수정 권한 없음
            System.out.println("선택된 기업: " + company.getCoId()); // 디버깅용 출력
            model.addAttribute("activeMenu", "company"); // ✅ 홈 강조
            return "comain"; // 기업 정보가 담긴 페이지
        }

        // 기업이 없을 경우 에러 처리 또는 리디렉션
        return "redirect:/error";
    }


}
