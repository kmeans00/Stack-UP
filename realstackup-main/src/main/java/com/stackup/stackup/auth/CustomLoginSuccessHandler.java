package com.stackup.stackup.auth;

import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
/**
 * 로그인 성공 시 실행되는 커스텀 핸들러
 * - 사용자 정보를 세션에 저장
 * - 로그인 이후 /main 페이지로 리다이렉트
 */
@Component
@RequiredArgsConstructor
public class CustomLoginSuccessHandler implements AuthenticationSuccessHandler {
    // DB에서 사용자 정보를 조회하기 위한 MyBatis Mapper
    private final MainMapper mainMapper;
    /**
     * 로그인 성공 시 호출되는 메서드
     *
     *  request  클라이언트의 요청 객체
     *  response 서버의 응답 객체
     *  authentication 인증 성공 후 인증 객체 (사용자 정보 포함)
     */

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        // 인증 객체에서 로그인한 사용자 정보 꺼내기
        // CustomUserDetails는 UserDetails를 상속한 커스텀 클래스
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        // DB에서 사용자 정보 조회 (id로 User 객체 가져옴)
        User user = mainMapper.findByUserId(userDetails.getUsername());

        // 세션에 로그인 사용자 정보 저장
        HttpSession session = request.getSession();
        session.setAttribute("loginUser", user);
        // 💥 기업 로그인 세션 제거
        session.removeAttribute("loginCompany");

        // 로그인 후 관리자 아이디일 경우 관리자 페이지로, 아닐 경우 main으로 이동
        if(user.getUserId().equals("admin"))
            response.sendRedirect("/managerPage");
        else response.sendRedirect("/main");
    }
}
