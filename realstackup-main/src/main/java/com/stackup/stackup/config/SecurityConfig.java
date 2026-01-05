package com.stackup.stackup.config;

import com.stackup.stackup.auth.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.firewall.HttpFirewall;
import org.springframework.security.web.firewall.StrictHttpFirewall;


/**
 * Spring Security 전체 설정 클래스, 보안 설정
 * - 인증, 인가, 로그인/로그아웃, OAuth2 설정 등 포함
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    // 소셜 로그인 사용자 정보를 처리하는 커스텀 서비스
    private final CustomOAuth2UserService customOAuth2UserService;
    // 로그인 성공 시 실행되는 커스텀 핸들러
    private final CustomLoginSuccessHandler loginSuccessHandler;
    private final CustomCompanySuccessHandler customCompanySuccessHandler;
    private final CustomUserDetailsService customUserDetailsService;
    private final CustomCompanyDetailsService customCompanyDetailsService;

    private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

    // 비밀번호 암호화 하려면 여기서 해야함 시간남으면 수진이가 하겠지...
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ✅ 기업 로그인 필터 체인 - 먼저 정의
    @Bean
    @Order(1)
    // Spring Security가 내부적으로 인증을 구성할 때 사용하는 객체인 AuthenticationManagerBuilder를 꺼냄. -> 이 객체를 통해 인증 제공자 설정 가능.
    // 기업 로그인 전용 UserDetailsService 설정 → 기업 정보를 어떻게 불러올지 정의
    // passwordEncoder()는 비밀번호 암호화 방식 설정 (지금은 NoOpPasswordEncoder → 암호화 X)
    public SecurityFilterChain companySecurityFilter(HttpSecurity http) throws Exception {
            AuthenticationManagerBuilder authBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
            authBuilder.userDetailsService(customCompanyDetailsService).passwordEncoder(passwordEncoder());

        http
                .securityMatcher("/cologin", "/comain", "/cologinProc")  // 기업 로그인 관련 경로만 매칭
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin())
                        .cacheControl(Customizer.withDefaults())
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/cologin",               // 기업 로그인 페이지 허용
                                "/cosignup",              // 회원가입 허용
                                "/cosignup/idCheck",      // 아이디 중복확인
                                "/comain",                // 기업 메인 페이지
                                "/css/**", "/js/**", "/images/**"
                                , "/admin/encrypt-company-password", "/admin/encrypt-user-password"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/cologin")          // 기업 로그인 페이지
                        .loginProcessingUrl("/cologinProc")  // 로그인 처리 URL
                        .usernameParameter("coId")
                        .passwordParameter("coPwd")
                        .successHandler(customCompanySuccessHandler)
                        .failureUrl("/cologin?error=true")
                );

        return http.build();
    }

    // 로그인 방식 설정
    @Bean
    @Order(2)
    public SecurityFilterChain userSecurityFilter(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        authBuilder.userDetailsService(customUserDetailsService).passwordEncoder(passwordEncoder());

        http
                /**
                    CSRF 보안 설정 비활성화 (테스트용)
                    CSRF: 사이트간 요청 위조
                    웹 애플리케이션 취약점 중 하나로 사용자가 자신의 의지와 무관하게 공격자가 의도한 행동을 하여
                    특정 웹페이지를 보안에 취약하게 한다거나 수정, 삭제 등의 작업을 하게 만드는 공격방법을 의미
                    스프링부트에 기본으로 들어있음 우리는 로컬에서 작업해서 필요가 없지만 실제로는 있어야함
                 */
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin())
                        .cacheControl(Customizer.withDefaults())
                )
                // 여기는 인가 설정
                .authorizeHttpRequests(auth -> auth
                        // 로그인 없이 접근할 수 있는 경로

                                // 수정 후
                                .requestMatchers(
                                        "/", "/login", "/signup", "/signup/**",
                                        "/social/signup", "/social/signup/**",
                                        "/cosignup", "/cosignup/**", "/css/**", "/js/**", "/images/**",
                                        "/lecture", "/lecture/detail/**", "/pay", "/pay/**", "/payresult", "/payresult/detail", "/EACrawl", "/ExActivity", "/newsCrawl", "/ITnews",
                                        "/managerPage", "/userManagement", "/deleteUser", "/companyManagement", "/lectureregister", "/lecturemodify", "/lecture/edit/**", "/lecture/update/**",
                                        "/deleteCompany", "/companySignupRequest", "/acceptComany", "/refuseCompany",
                                        "/project", "/projectRegister", "/registerProject", "/projectContent",
                                        "projectModify", "/modifyProject", "/fsignup","/hireRegister","/registerHire",
                                        "/uploadTemplate", "/mypage", "/comypage", "/reset-password",
                                        "/board", "/board/**","/chart", "fsignup", "/find-id", "/send-verify-code", "check-verify-code",
                                        "/hireApply" , "/admin/encrypt-company-password", "/admin/encrypt-user-password"
                                ).permitAll()

                                .anyRequest().authenticated()
                        )
                // 일반 로그인 설정
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/loginProc")   // 포워드 사용 시큐리티 필터를 거치지 않고 먼저 작동하게끔 했음
                        .usernameParameter("userId")
                        .passwordParameter("userPwd")
                        .successHandler(loginSuccessHandler)
                        .failureUrl("/login?error=true")
                )
                // 소셜 로그인 설정
                .oauth2Login(oauth -> oauth
                        .loginPage("/login")
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(customOAuth2UserService)
                        )
                        .successHandler(oAuth2LoginSuccessHandler)

                )
                // 로그아웃 설정, 로그아웃 시 인증정보와 세션 쿠키 삭제
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                );

        return http.build();
    }

    @Bean
    public HttpFirewall allowSemicolonHttpFirewall() {
        StrictHttpFirewall firewall = new StrictHttpFirewall();
        firewall.setAllowSemicolon(true);  // 이게 핵심!
        return firewall;
    }
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring()
                .requestMatchers("/uploads/**", "/static/**", "/css/**", "/js/**", "/images/**");
    }

}