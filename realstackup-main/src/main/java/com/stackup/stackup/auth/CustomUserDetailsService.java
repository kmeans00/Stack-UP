package com.stackup.stackup.auth;

import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security에서 일반 로그인(소셜 로그인 아님) 처리할 때 사용자 정보 조회
 * 스프링 시큐리티를 사용하기 때문에 일반 로그인 시 스프링 시큐리티가 자체적으로 로그인을 처리하여
 * 로그인 컨트롤러가 필요 없어지는 것을 발견하고 밸리데이션에 문제가 생겨
 * 유저 디테일 객체를 만들어서 디비에 저장된 사용자가 인증 사용자가 될 수 있도록 작성함
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    // 마이바티스 매퍼
    private final MainMapper mainMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = mainMapper.findByUserId(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }
        return new CustomUserDetails(user);
    }
}
