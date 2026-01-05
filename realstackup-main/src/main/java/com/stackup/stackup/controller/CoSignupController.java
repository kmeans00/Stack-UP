package com.stackup.stackup.controller;

import com.stackup.stackup.domain.CoSignupForm;
import com.stackup.stackup.domain.Company;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.util.RespCodeUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.crypto.password.PasswordEncoder;

@Controller
@RequiredArgsConstructor
public class CoSignupController {

    private final MainMapper mainMapper;
    // 비밀번호 암호화를 위한 빈 주입
    private final PasswordEncoder passwordEncoder;

    // GET 회원가입 페이지 요청
    @GetMapping("/cosignup")
    public String signupPage() {
        return "cosignup";
    }

    // POST 회원가입 처리
    @PostMapping("/cosignup")
    public String coSignup(
            @RequestParam(required = false) String coId,
            @RequestParam(required = false) String coPwd,
            @RequestParam(required = false) String coRepwd,
            @RequestParam(required = false) String pNm,
            @RequestParam(required = false) String startDt,
            @RequestParam(required = false) String postcode,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String detailAddress,
            @RequestParam(required = false) String extraAddress,
            @RequestParam(required = false) String coEmail,
            @RequestParam(required = false) String bTel,
            @RequestParam(required = false) String fax,
            @RequestParam(required = false) String coSize,
            @RequestParam(required = false) String bNo,
            @RequestParam(required = false) String bNm,
            @RequestParam(required = false) String bstt,
            @RequestParam(required = false) String taxtype,
            @RequestParam(required = false) String enddt,
            @RequestParam(required = false) String cno,
            @RequestParam(required = false) String bAdr,
            RedirectAttributes redirectAttributes,
            HttpSession session
    ) { // 세션 추가

        // CoSignupForm 객체 생성 및 폼 데이터 세팅
        CoSignupForm form = new CoSignupForm();
        form.setCoId(coId);
        form.setCoPwd(coPwd);
        form.setCoRepwd(coRepwd);
        form.setPNm(pNm);
        form.setStartDt(startDt);
        form.setPostcode(postcode);
        form.setAddress(address);
        form.setDetailAddress(detailAddress);
        form.setExtraAddress(extraAddress);
        form.setCoEmail(coEmail);
        form.setBTel(bTel);
        form.setFax(fax);
        form.setCoSize(coSize);
        form.setBNo(bNo);
        form.setBNm(bNm);
        form.setBstt(bstt);
        form.setTaxtype(taxtype);
        form.setEnddt(enddt);
        form.setCno(cno);
        form.setBAdr(bAdr);

        // 아이디 입력 확인
        if (coId == null || coId.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000004"));
            redirectAttributes.addFlashAttribute("errorField", "coId");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }

        // 아이디 중복확인 하지 않은 경우
        String validatedCoId = (String) session.getAttribute("validatedCoId");
        if (validatedCoId == null || !validatedCoId.equals(coId)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000014"));
            redirectAttributes.addFlashAttribute("errorField", "coId");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }

        // 아이디 중복 체크
        if (mainMapper.isCoIdDuplicate(coId)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("S0000003"));
            redirectAttributes.addFlashAttribute("errorField", "coId");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }

        // 비밀번호 입력 확인
        if (coPwd == null || coPwd.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000005"));
            redirectAttributes.addFlashAttribute("errorField", "coPwd");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }

        // 비밀번호 일치 확인
        if (!coPwd.equals(coRepwd)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000010"));
            redirectAttributes.addFlashAttribute("errorField", "coPwd");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }
        // 여기서 비밀번호 암호화
        String encodedPwd = passwordEncoder.encode(coPwd);

        // 사업자등록번호 입력 확인
        if (bNo == null || bNo.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000015"));
            redirectAttributes.addFlashAttribute("errorField", "bNo");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }

        // 대표자명 확인
        if (pNm == null || pNm.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000001"));
            redirectAttributes.addFlashAttribute("errorField", "pNm");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }

        // 개업일자 확인
        if (startDt == null || startDt.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000002"));
            redirectAttributes.addFlashAttribute("errorField", "startDt");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }

        // 사업장 주소 확인
        if (bAdr == null || bAdr.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000003"));
            redirectAttributes.addFlashAttribute("errorField", "bAdr");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }

        // 이메일 입력 확인
        if (coEmail == null || coEmail.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000006"));
            redirectAttributes.addFlashAttribute("errorField", "coEmail");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }

        // 전화번호 입력 확인
        if (bTel == null || bTel.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000007"));
            redirectAttributes.addFlashAttribute("errorField", "bTel");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }

        // 팩스번호 확인
        if (fax == null || fax.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000008"));
            redirectAttributes.addFlashAttribute("errorField", "fax");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }

        // 기업규모 확인
        if (coSize == null || coSize.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000009"));
            redirectAttributes.addFlashAttribute("errorField", "coSize");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }

        // Company 객체 생성 및 저장
        // 모든 값이 유효하면 다음 단계로 진행 (DB 저장 등)
        Company company = new Company();
        company.setCoId(coId);          // 아이디
        company.setCoPwd(encodedPwd);        // 비밀번호
        company.setBNo(bNo);            // 사업자등록번호
        company.setBNm(bNm);            // 상호명
        company.setPNm(pNm);            // 대표자명
        company.setStartDt(startDt);    // 개업일자
        company.setBAdr(bAdr);          // 사업장 주소
        company.setCoEmail(coEmail);    // 회사 이메일
        company.setBTel(bTel != null ? bTel.replaceAll("-", "") : "");      // 전화번호 하이픈 제거
        company.setFax(fax != null ? fax.replaceAll("-", "") : "");         // 팩스 하이픈 제거
        company.setCoSize(coSize);      // 기업규모
        company.setBstt(bstt);          // 사업자 상태
        company.setTaxtype(taxtype);    // 과세유형
        company.setEnddt(enddt);        // 폐업일
        company.setCno(cno);            // 법인등록번호

        mainMapper.insertCompany(company);

        // 중복확인 상태 초기화
        session.removeAttribute("validatedCoId");
        return "redirect:/cosignup/success";
    }

    // 회원가입 성공 페이지
    @GetMapping("/cosignup/success")
    public String signupSuccess() {
        return "cosignup_success";
    }

    // 중복확인
    @GetMapping("/cosignup/idCheck")
    public String idCheck(
            @RequestParam("coId") String coId,

            // 아이디 중복확인 처리와 무관하게 다른 필드의 값도 유지하려면
            @RequestParam(required = false) String coPwd,
            @RequestParam(required = false) String coRepwd,
            @RequestParam(required = false) String pNm,
            @RequestParam(required = false) String startDt,
            @RequestParam(required = false) String postcode,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String detailAddress,
            @RequestParam(required = false) String extraAddress,
            @RequestParam(required = false) String coEmail,
            @RequestParam(required = false) String bTel,
            @RequestParam(required = false) String fax,
            @RequestParam(required = false) String coSize,
            @RequestParam(required = false) String bNo,
            @RequestParam(required = false) String bNm,
            @RequestParam(required = false) String bstt,
            @RequestParam(required = false) String taxtype,
            @RequestParam(required = false) String enddt,
            @RequestParam(required = false) String cno,
            @RequestParam(required = false) String bAdr,
            RedirectAttributes redirectAttributes,
            HttpSession session) {

        CoSignupForm form = new CoSignupForm();
        form.setCoId(coId);
        form.setCoPwd(coPwd);
        form.setCoRepwd(coRepwd);
        form.setPNm(pNm);
        form.setStartDt(startDt);
        form.setPostcode(postcode);
        form.setAddress(address);
        form.setDetailAddress(detailAddress);
        form.setExtraAddress(extraAddress);
        form.setCoEmail(coEmail);
        form.setBTel(bTel);
        form.setFax(fax);
        form.setCoSize(coSize);
        form.setBNo(bNo);
        form.setBNm(bNm);
        form.setBstt(bstt);
        form.setTaxtype(taxtype);
        form.setEnddt(enddt);
        form.setCno(cno);
        form.setBAdr(bAdr);

        // 아이디 입력 확인
        if (coId == null || coId.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000004"));
            redirectAttributes.addFlashAttribute("errorField", "coId");
            redirectAttributes.addFlashAttribute("formData", form);
            return "redirect:/cosignup";
        }

        boolean isCoIdDuplicate = mainMapper.isCoIdDuplicate(coId);

        if (isCoIdDuplicate) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000012"));
            redirectAttributes.addFlashAttribute("errorField", "coId");
        } else {
            redirectAttributes.addFlashAttribute("success", RespCodeUtil.getMessage("C0000013"));
            session.setAttribute("validatedCoId", coId); // 중복확인한 ID 저장
        }

        redirectAttributes.addFlashAttribute("formData", form); // 입력값 유지
        return "redirect:/cosignup";
    }
}