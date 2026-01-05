package com.stackup.stackup.auth;

import com.stackup.stackup.domain.Company;
import com.stackup.stackup.mapper.MainMapper;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomCompanySuccessHandler implements AuthenticationSuccessHandler {

    private final MainMapper mainMapper;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        CustomCompanyDetails details = (CustomCompanyDetails) authentication.getPrincipal();
        Company company = mainMapper.findByCoId(details.getUsername());

        HttpSession session = request.getSession();
        session.setAttribute("loginCompany", company);

        // 💥 유저 로그인 세션 제거
        session.removeAttribute("loginUser");

        System.out.println("Company saved in session: " + company.getCoId());

        response.sendRedirect("/comain");  // ✅ Controller에 맞춤
    }
}
