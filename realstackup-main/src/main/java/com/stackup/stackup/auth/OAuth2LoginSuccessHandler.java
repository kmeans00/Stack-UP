package com.stackup.stackup.auth;

import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final MainMapper mainMapper;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        String userId = oauth2User.getAttribute("id").toString();
        String email = oauth2User.getAttribute("email");

        String provider = ((OAuth2AuthenticationToken) authentication).getAuthorizedClientRegistrationId();


        // DB에 user_id 있는지 확인
        User user = mainMapper.findByUserId(userId);

        if (user == null) {
            // 없으면 소셜 회원가입 페이지로 이동 (id 값은 파라미터로 전달)
            response.sendRedirect("/social/signup?userId=" + userId + "&provider=" + provider + "&email=" + URLEncoder.encode(email, StandardCharsets.UTF_8));
            System.out.printf("소셜 로그인 성공: id=%s, provider=%s, email=%s%n", userId, provider, oauth2User.getAttribute("email"));

        } else {
            CustomUserDetails userDetails = new CustomUserDetails(user);
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

            SecurityContextHolder.getContext().setAuthentication(authToken);
            request.getSession().setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
            // 있으면 세션 저장 및 메인 페이지로 이동
            request.getSession().setAttribute("loginUser", user);
            response.sendRedirect("/main");
        }
    }
}
