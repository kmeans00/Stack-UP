package com.stackup.stackup.auth;

import com.stackup.stackup.domain.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Spring Security에서 사용하는 사용자 정보 구현체 (UserDetails)
 * - 인증된 사용자 정보를 담는 클래스
 * - DB에서 조회한 User 객체를 바탕으로 구성
 */
public class CustomUserDetails implements UserDetails {

    // 실제 로그인한 사용자 정보를 담고 있는 객체 (DB에서 가져온 User)
    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    // 외부에서 원본 User 객체를 꺼낼 수 있도록 getter 제공
    public User getUser() {
        return user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.emptyList();
    }

    // 로그인 시 입력한 일반회원 비밀번호
    @Override
    public String getPassword() {
        return user.getUserPwd();
    }

    // 로그인 시 입력한 일반회원 아이디
    @Override
    public String getUsername() {
        return user.getUserId();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}