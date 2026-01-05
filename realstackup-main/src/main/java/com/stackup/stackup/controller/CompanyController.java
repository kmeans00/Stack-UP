package com.stackup.stackup.controller;

import com.stackup.stackup.auth.CustomCompanyDetails;
import com.stackup.stackup.domain.Company;
import com.stackup.stackup.domain.Interest;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.service.CompanyService;
import com.stackup.stackup.service.FileUploadService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;
    private final FileUploadService fileUploadService;

    // 포트폴리오 경로 (파일 저장 폴더)
    private final String portfolioDir = "uploads/portfolio/";
    private final MainMapper mainMapper;

    @GetMapping("/updateCompany")
    public String getCompanyProfile(Model model, @SessionAttribute("loginCompany") Company loginCompany) {
        Company company = companyService.getCompanyById(loginCompany.getCoId());
        model.addAttribute("company", company);
        return "comain";  // 기업 마이페이지
    }

    @PostMapping("/updateCompany")
    public String updateCompany(@RequestParam(value = "coSize", required = false) String coSize,
                                @RequestParam(value = "PNm", required = false) String pNm,
                                @RequestParam(value = "BNo", required = false) String bNo,
                                @RequestParam(value = "coSlogan", required = false) String coSlogan,
                                @RequestParam(value = "bAdr", required = false) String bAdr,
                                @RequestParam(value = "coContent", required = false) String coContent,
                                @RequestParam(value = "coLogo", required = false) MultipartFile coLogo,
                                @RequestParam(value = "bTel", required = false) String bTel,
                                @RequestParam(value = "coEmail", required = false) String coEmail,
                                @RequestParam(value = "fax", required = false) String fax,
                                @RequestParam(value = "BNm", required = false) String BNm,
                                @SessionAttribute("loginCompany") Company loginCompany,
                                HttpSession session,
                                Model model) {

        Company company = companyService.getCompanyById(loginCompany.getCoId());

        if (coSize != null) company.setCoSize(coSize);
        if (pNm != null) company.setPNm(pNm);
        if (bNo != null) company.setBNo(bNo);
        if (coSlogan != null) company.setCoSlogan(coSlogan);
        if (bAdr != null) company.setBAdr(bAdr);
        if (coContent != null) company.setCoContent(coContent);
        if (bTel != null) company.setBTel(bTel);
        if (coEmail != null) company.setCoEmail(coEmail);
        if (fax != null) company.setFax(fax);
        if (BNm != null) company.setBNm(BNm);


        if (coLogo != null && !coLogo.isEmpty()) {
            try {
                String path = fileUploadService.saveProfileImage(coLogo);
                company.setCoLogo(path);
            } catch (IOException e) {
                e.printStackTrace();
                model.addAttribute("error", "프로필 이미지 업로드 중 오류가 발생했습니다.");
                return "comain";
            }
        }

        companyService.updateCompany(company);
        session.setAttribute("loginCompany", company);

        return "redirect:/comain";  // 기업 메인 페이지로 리디렉션
    }
    // 기업 리스트 페이지 - 개인회원, 기업회원 공통 처리
    @GetMapping({"/company", "/cocompany"})
    public String companyPage(@RequestParam(defaultValue = "1") int page,
                              @RequestParam(name = "search", required = false) String search,
                              Model model,
                              HttpSession session,
                              HttpServletRequest request) {

        String uri = request.getRequestURI();
        int pageSize = 15;
        int offset = (page - 1) * pageSize;

        List<Company> companyList;
        int totalCompanies;

        if (search != null && !search.isBlank()) {
            companyList = mainMapper.searchCompanies(search, offset, pageSize);
            totalCompanies = mainMapper.countSearchedCompanies(search);
            model.addAttribute("search", search);

            // 🔧 검색 결과에서도 자기 자신 제거
            Company loginCompany = (Company) session.getAttribute("loginCompany");
            if (loginCompany != null) {
                String myCoId = loginCompany.getCoId();
                companyList = companyList.stream()
                        .filter(c -> !c.getCoId().equals(myCoId))
                        .collect(Collectors.toList());

                totalCompanies = companyList.size();
            }
        }
        else {
            companyList = mainMapper.getCompanyByPage(offset, pageSize);
            totalCompanies = mainMapper.countCompany();
        }



        // 🔻 1. 로그인 기업 정보 가져오기
        Company loginCompany = (Company) session.getAttribute("loginCompany");
        String myCoId = loginCompany != null ? loginCompany.getCoId() : null;

// 🔻 2. 검색 유무에 따라 DB 호출
        if (search != null && !search.isBlank()) {
            companyList = mainMapper.searchCompanies(search, offset, pageSize);
            totalCompanies = mainMapper.countSearchedCompanies(search);
            model.addAttribute("search", search);
        } else {
            companyList = mainMapper.getCompanyByPage(offset, pageSize);
            totalCompanies = mainMapper.countCompany();
        }

// ✅ 로그인 기업 제외
        if (myCoId != null) {
            companyList = companyList.stream()
                    .filter(c -> !c.getCoId().equals(myCoId))
                    .collect(Collectors.toList());
            // ✅ totalCompanies는 DB 기준으로 유지
        }

// 페이지 수 계산 (전체 기준)
        int totalPages = (int) Math.ceil((double) totalCompanies / pageSize);

// 👇 모델에 전달
        model.addAttribute("companyList", companyList);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);

        // 개인 회원인 경우만 북마크 정렬
        if (uri.equals("/company")) {
            User loginUser = (User) session.getAttribute("loginUser");
            if (loginUser != null) {
                String loginUserId = loginUser.getUserId();

                List<Interest> bookmarkedCompany = mainMapper.getInterestsByType(loginUserId, 2);
                Set<Integer> bookmarkedCoCntList = bookmarkedCompany.stream()
                        .map(Interest::getItCnt)
                        .collect(Collectors.toSet());

                companyList.sort(Comparator.comparing((Company c) -> !bookmarkedCoCntList.contains(c.getCoCnt())));

                model.addAttribute("bookmarkedCoCntList", bookmarkedCoCntList);
            }
        }

        // 디버깅 로그
        System.out.println("🏢 기업 리스트 (페이지: " + page + ") 🔽");
        for (Company company : companyList) {
            System.out.println("🏷️ ID: " + company.getCoId());
            System.out.println("📞 TEL: " + company.getBTel());
            System.out.println("📧 EMAIL: " + company.getCoEmail());
            System.out.println("----------------------------------");
        }

        model.addAttribute("activeMenu", "company"); // ✅ 사람 강조
        return "company";
    }


}
