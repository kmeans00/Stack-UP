package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Company;
import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import com.stackup.stackup.util.RespCodeUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // 👉 Logger 설정
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.regex.Pattern;

@Controller
@RequiredArgsConstructor
@Slf4j // 👉 Logger 어노테이션
public class MypageController {

    // 비밀번호 암호화
    private final PasswordEncoder passwordEncoder;
    private final MainMapper mainMapper;

    @GetMapping("/mypage")
    public String mypageForm() {
        return "mypage";
    }

    @GetMapping("/comypage")
    public String comypageForm() { return "comypage";}


    @PostMapping("/checkPassword")
    public String checkPassword(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String userPwd,
            @RequestParam(required = false) String coId,
            @RequestParam(required = false) String coPwd,
            RedirectAttributes redirectAttributes) {

        // 개인회원 비밀번호 검증
        if (userId != null) {
            if (userPwd == null || userPwd.isBlank()) {
                redirectAttributes.addFlashAttribute("passwordError", RespCodeUtil.getMessage("S0000005")); // "비밀번호를 입력해주세요"
                redirectAttributes.addFlashAttribute("openModal", true);
                return "redirect:/main";
            }

            User user = mainMapper.findByUserId(userId);
            if (user == null || !passwordEncoder.matches(userPwd, user.getUserPwd())) {
                redirectAttributes.addFlashAttribute("passwordError", RespCodeUtil.getMessage("S0000006")); // "비밀번호가 일치하지 않습니다"
                redirectAttributes.addFlashAttribute("openModal", true);
                return "redirect:/main";
            }

            return "redirect:/mypage";
        }

        // 기업회원 비밀번호 검증
        if (coId != null) {
            if (coPwd == null || coPwd.isBlank()) {
                redirectAttributes.addFlashAttribute("passwordError", RespCodeUtil.getMessage("S0000005")); // "비밀번호를 입력해주세요"
                redirectAttributes.addFlashAttribute("openModal", true);
                return "redirect:/comain";
            }

            Company company = mainMapper.findByCoId(coId);
            if (company == null || !passwordEncoder.matches(coPwd, company.getCoPwd())) {
                redirectAttributes.addFlashAttribute("passwordError", RespCodeUtil.getMessage("S0000006")); // "비밀번호가 일치하지 않습니다"
                redirectAttributes.addFlashAttribute("openModal", true);
                return "redirect:/comain";
            }

            return "redirect:/comypage";
        }


        redirectAttributes.addFlashAttribute("passwordError", "비정상적인 요청입니다.");
        return "redirect:/";
    }



    @PostMapping("/mypage/save")
    public String modifyUser(
            @RequestParam String userName,
            @RequestParam String userEmail,
            @RequestParam String userTel,
            @RequestParam String userAddr,
            @RequestParam String userBirth,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        User sessionUser = (User) session.getAttribute("loginUser");
        if (sessionUser == null) {
            return "redirect:/login";
        }

        // 유효성 검사
        if (userName == null || userName.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("M0000001")); // 이름 에러
            redirectAttributes.addFlashAttribute("errorField", "userName");
            return "redirect:/mypage";
        }

        if (userEmail == null || userEmail.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("M0000002")); // 이메일 에러
            redirectAttributes.addFlashAttribute("errorField", "userEmail");
            return "redirect:/mypage";
        }

        if (userTel == null || userTel.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("M0000003")); // 전화번호 에러
            redirectAttributes.addFlashAttribute("errorField", "userTel");
            return "redirect:/mypage";
        }

        if (userAddr == null || userAddr.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("M0000004")); // 주소 에러
            redirectAttributes.addFlashAttribute("errorField", "userAddr");
            return "redirect:/mypage";
        }

        if (userBirth == null || userBirth.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("M0000005")); // 생일 에러
            redirectAttributes.addFlashAttribute("errorField", "userBirth");
            return "redirect:/mypage";
        }

        // 이메일 형식 확인
        if (!Pattern.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$", userEmail)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("M0000006")); // 이메일 형식 에러
            redirectAttributes.addFlashAttribute("errorField", "userEmail");
            return "redirect:/mypage";
        }

        // 전화번호는 숫자 11자리만 허용
        if (!Pattern.matches("^\\d{11}$", userTel)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("M0000007")); // 전화번호 형식 에러
            redirectAttributes.addFlashAttribute("errorField", "userTel");
            return "redirect:/mypage";
        }

        // 생일은 숫자 8자리 (예: 20000101)
        if (!Pattern.matches("^\\d{8}$", userBirth)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("M0000008")); // 생일 형식 에러
            redirectAttributes.addFlashAttribute("errorField", "userBirth");
            return "redirect:/mypage";
        }

        // 정상 수정 처리
        User updatedUser = new User();
        updatedUser.setUserId(sessionUser.getUserId());
        updatedUser.setUserName(userName);
        updatedUser.setUserEmail(userEmail);
        updatedUser.setUserTel(userTel);
        updatedUser.setUserAddr(userAddr);
        updatedUser.setUserBirth(userBirth);

        log.info("🔄 사용자 정보 수정 요청: {}", updatedUser);
        mainMapper.updateUser(updatedUser);

        // 세션 갱신
        session.setAttribute("loginUser", updatedUser);

        return "redirect:/main";
    }


    @GetMapping("/mypage/delete")
    public String deleteUser(HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");

        if (loginUser == null) {
            return "redirect:/login"; // 세션 없으면 로그인으로
        }

        log.warn("🗑️ 회원 탈퇴 요청 - userId: {}", loginUser.getUserId());

        // 1. 관심 정보 먼저 삭제
        mainMapper.deleteUserInterestsByUserId(loginUser.getUserId());

        // 2. 결제 상세목록 삭제
        mainMapper.deleteOrderDetailsByUserId(loginUser.getUserId());

        // 3. 결제 목록 삭제
        mainMapper.deleteOrdersByUserId(loginUser.getUserId());

        // 4. 유저가 작성한 프로젝트 삭제
        mainMapper.deleteProjectsByUserId(loginUser.getUserId());

        // 5. 유저가 작성한 댓글 삭제
        mainMapper.deleteCommentsByUserId(loginUser.getUserId());

        // 6. 유저가 작성한 글 삭제
        mainMapper.deleteBoardsByUserId(loginUser.getUserId());

        // 7. 사용자 삭제
        mainMapper.deleteUserById(loginUser.getUserId());

        session.invalidate(); // 세션 초기화

        return "redirect:/login"; // 메인 페이지 등으로 리디렉션
    }

    @PostMapping("/mypage/password/change")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/login";
        }

        // ⚠ 입력값 비었을 때 처리
        if (currentPassword == null || currentPassword.isBlank() ||
                newPassword == null || newPassword.isBlank()) {
            redirectAttributes.addFlashAttribute("passwordError", RespCodeUtil.getMessage("M0000012")); // M0000012: 필수 입력값 누락
            return "redirect:/mypage";
        }

        String userId = loginUser.getUserId();
        User user = mainMapper.findByUserId(userId);
        if (user == null || !passwordEncoder.matches(currentPassword, user.getUserPwd())) {
            redirectAttributes.addFlashAttribute("passwordError", RespCodeUtil.getMessage("M0000010")); // M0000010: 현재 비밀번호 불일치
            return "redirect:/mypage";
        }

        String encodedNewPwd = passwordEncoder.encode(newPassword);
        mainMapper.updatePassword(userId, encodedNewPwd);

        redirectAttributes.addFlashAttribute("passwordSuccess", RespCodeUtil.getMessage("M0000011")); // M0000011: 비밀번호 변경 성공
        return "redirect:/mypage";
    }


    @PostMapping("/comypage/save")
    public String modifyCompany(@RequestParam(value = "bNm", required = false) String bNm,
                                @RequestParam(value = "coEmail", required = false) String coEmail,
                                @RequestParam(value = "bTel", required = false) String bTel,
                                @RequestParam(value = "bAdr", required = false) String bAdr,
                                @RequestParam(value = "coSize", required = false) String coSize,
                                @RequestParam(value = "pNm", required = false) String pNm,
                                @RequestParam(value = "bNo", required = false) String bNo,
                                @RequestParam(value = "fax", required = false) String fax,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {

        Company loginCompany = (Company) session.getAttribute("loginCompany");
        if (loginCompany == null) return "redirect:/login";

        // 기존 객체 복사해서 수정 (원본은 유지하고 새로 저장)
        Company updatedCompany = new Company();
        updatedCompany.setCoId(loginCompany.getCoId());

        // 필드 존재 시만 수정
        updatedCompany.setBNm((bNm != null && !bNm.isBlank()) ? bNm : loginCompany.getBNm());
        updatedCompany.setCoEmail((coEmail != null && !coEmail.isBlank()) ? coEmail : loginCompany.getCoEmail());
        updatedCompany.setBTel((bTel != null && !bTel.isBlank()) ? bTel : loginCompany.getBTel());
        updatedCompany.setBAdr((bAdr != null && !bAdr.isBlank()) ? bAdr : loginCompany.getBAdr());
        updatedCompany.setCoSize((coSize != null && !coSize.isBlank()) ? coSize : loginCompany.getCoSize());
        updatedCompany.setPNm((pNm != null && !pNm.isBlank()) ? pNm : loginCompany.getPNm());
        updatedCompany.setBNo((bNo != null && !bNo.isBlank()) ? bNo : loginCompany.getBNo());
        updatedCompany.setFax((fax != null && !fax.isBlank()) ? fax : loginCompany.getFax());
        updatedCompany.setCoLogo(loginCompany.getCoLogo()); // 로고 등 기타 값도 유지할 수 있음

        // 필수값 검증
        if (bNm == null || bNm.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000016"));
            redirectAttributes.addFlashAttribute("errorField", "bNm");
            return "redirect:/comypage";
        }

        if (pNm == null || pNm.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000001"));
            redirectAttributes.addFlashAttribute("errorField", "pNm");
            return "redirect:/comypage";
        }

        if (bNo == null || !Pattern.matches("^\\d{10}$", bNo)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000015")); // 사업자등록번호는 10자리
            redirectAttributes.addFlashAttribute("errorField", "bNo");
            return "redirect:/comypage";
        }

        if (coSize == null || coSize.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000009"));
            redirectAttributes.addFlashAttribute("errorField", "coSize");
            return "redirect:/comypage";
        }

        if (coEmail == null || coEmail.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000006")); // 이메일 필수
            redirectAttributes.addFlashAttribute("errorField", "coEmail");
            return "redirect:/comypage";
        } else if (!Pattern.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$", coEmail)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000017")); // 이메일 형식
            redirectAttributes.addFlashAttribute("errorField", "coEmail");
            return "redirect:/comypage";
        }

        if (bTel == null || bTel.isBlank()) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000007")); // 전화번호 필수
            redirectAttributes.addFlashAttribute("errorField", "bTel");
            return "redirect:/comypage";
        } else if (!Pattern.matches("^\\d{10,11}$", bTel)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000018")); // 전화번호 형식
            redirectAttributes.addFlashAttribute("errorField", "bTel");
            return "redirect:/comypage";
        }

        if (fax != null && !fax.isBlank() && !Pattern.matches("^\\d{9,11}$", fax)) {
            redirectAttributes.addFlashAttribute("error", RespCodeUtil.getMessage("C0000008")); // 팩스 형식
            redirectAttributes.addFlashAttribute("errorField", "fax");
            return "redirect:/comypage";
        }



        log.info("✅ 수정된 기업 정보: {}", updatedCompany);
        mainMapper.updateCompany(updatedCompany);

        session.setAttribute("loginCompany", updatedCompany);
        return "redirect:/comypage";
    }


    @GetMapping("/comypage/delete")
    public String deleteCompany(HttpSession session) {
        Company loginCompany = (Company) session.getAttribute("loginCompany");
        if (loginCompany == null) {
            return "redirect:/login";
        }

        String coId = loginCompany.getCoId();

        log.warn("🗑️ 기업 탈퇴 요청 - coId: {}", coId);

        // 1. 댓글 삭제
        mainMapper.deleteCompanyCommentsByCompanyId(coId);

        // 2. 게시글 삭제
        mainMapper.deleteCompanyBoardsByCompanyId(coId);

        // 3. 공고 삭제
        mainMapper.deleteHireByCompanyId(coId);
        
        // 4. 기업 삭제
        mainMapper.deleteCompanyById(coId);

        session.invalidate();
        return "redirect:/login";
    }

    @PostMapping("/comypage/password/change")
    public String changeCompanyPassword(@RequestParam String currentPassword,
                                        @RequestParam String newPassword,
                                        HttpSession session,
                                        RedirectAttributes redirectAttributes) {
        Company loginCompany = (Company) session.getAttribute("loginCompany");
        if (loginCompany == null) return "redirect:/login";

        Company company = mainMapper.findByCoId(loginCompany.getCoId());
        if (company == null || !passwordEncoder.matches(currentPassword, company.getCoPwd())) {
            redirectAttributes.addFlashAttribute("passwordError", RespCodeUtil.getMessage("M0000010"));
            return "redirect:/comypage";
        }

        String encodedNewPwd = passwordEncoder.encode(newPassword);
        mainMapper.updateCompanyPassword(loginCompany.getCoId(), encodedNewPwd);
        redirectAttributes.addFlashAttribute("passwordSuccess", RespCodeUtil.getMessage("M0000011"));

        return "redirect:/comypage";
    }


}
