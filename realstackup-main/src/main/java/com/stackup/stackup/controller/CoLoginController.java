package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Company;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.util.RespCodeUtil;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cologin")
@RequiredArgsConstructor
public class CoLoginController {

    // 디비 연동 매퍼
    private final MainMapper mainMapper;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public String cologinForm(HttpSession session , HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        session.invalidate();
        return "cologin"; // 로그인 페이지
    }

    // post 요청 들어오면 실행
    // redirectAttributes ->  리다이렉트 시에도 에러 메시지 등 데이터를 유지할 수 있게 도와주는 객체입니다
    @PostMapping
    public String companyLogin(@RequestParam String coId,
                               @RequestParam String coPwd,
                               @RequestParam String BNo,
                               RedirectAttributes redirectAttributes) {

        if (coId == null || coId.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("L0000001"));
            redirectAttributes.addFlashAttribute("errorField", "coId");
            redirectAttributes.addFlashAttribute("formType", "company");
            return "redirect:/cologin"; // ✅ fix
        }

        if (coPwd == null || coPwd.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("L0000002"));
            redirectAttributes.addFlashAttribute("errorField", "coPwd");
            redirectAttributes.addFlashAttribute("formType", "company");
            return "redirect:/cologin"; // ✅ fix
        }

        if (BNo == null || BNo.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("L0000007"));
            redirectAttributes.addFlashAttribute("errorField", "BNo");
            redirectAttributes.addFlashAttribute("formType", "company");
            return "redirect:/cologin"; // ✅ fix
        }

        // 아이디, 비밀번호 일치 사용자 조회
        Company company = mainMapper.findByCoId(coId);

        // 조회 후 맞는 유저 없으면 계정이 없다 출력
        if (company == null) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("L0000003"));
            redirectAttributes.addFlashAttribute("errorField", "coId");
            return "redirect:/cologin";
        }

        // 💥 비밀번호 암호화된 것과 비교
        if (!passwordEncoder.matches(coPwd, company.getCoPwd())) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("L0000003")); // 비밀번호 틀림
            redirectAttributes.addFlashAttribute("errorField", "coPwd");
            return "redirect:/cologin";
        }

        // 💡 추가: 승인되지 않은 기업은 로그인 불가
        if (!"1".equals(company.getCoStatus())) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("L0000008")); // 승인 대기 메시지
                redirectAttributes.addFlashAttribute("errorField", "BNo");
            return "redirect:/cologin";
        }

        return "forward:/cologinProc";
    }


}

