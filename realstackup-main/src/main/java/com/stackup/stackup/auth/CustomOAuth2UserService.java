package com.stackup.stackup.auth;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
/*
    소셜 로그인으로 사용자 정보 받아오기(지금은 id 만)
    세 api가 전부 다른 이름을 쓰고 있어서 필요한게 있으면 나한테 요청해야함
 */

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {
    /**
     * 소셜 로그인 후 사용자 정보를 로딩하고,
     * 공통된 형태의 OAuth2User 객체로 변환해서 반환
     */

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        // 1. 기본 제공 메서드로 소셜 사용자 정보 로드
        OAuth2User oAuth2User = super.loadUser(userRequest);
        // 2. 어떤 소셜 로그인 제공자인지 확인 (google, naver, kakao)
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> originalAttributes = oAuth2User.getAttributes();
        Map<String, Object> attributes = new HashMap<>(); // 수정 가능한 Map
        String userIdAttributeName = "id"; // 기본값

        if ("naver".equals(registrationId)) {
            Map<String, Object> response = (Map<String, Object>) originalAttributes.get("response");
            attributes.putAll(response); // naver는 response 내부의 정보 사용
            userIdAttributeName = "id";
            attributes.put("email", response.get("email")); // email 추가

        } else if ("kakao".equals(registrationId)) {
            Map<String, Object> kakaoAccount = (Map<String, Object>) originalAttributes.get("kakao_account");
            Map<String, Object> profile = (Map<String, Object>) kakaoAccount.get("profile");

            attributes.put("id", originalAttributes.get("id")); // 카카오는 루트에 id
            attributes.put("name", profile.get("nickname"));   // 닉네임 추가
            attributes.put("email", kakaoAccount.get("email")); // email 추가
            userIdAttributeName = "id";

        } else if ("google".equals(registrationId)) {
            attributes.put("id", originalAttributes.get("sub"));        // 고유 ID
            attributes.put("name", originalAttributes.get("name"));     // 이름
            attributes.put("email", originalAttributes.get("email"));
            userIdAttributeName = "id";
        }
        //  DefaultOAuth2User는 Spring Security에서 인증된 사용자 객체로 사용됨
        return new DefaultOAuth2User(
                oAuth2User.getAuthorities(),    // 사용자 권한
                attributes,                     // MAP에 담은 우리가 재정의한 사용자 정보
                userIdAttributeName             // 사용자 식별 키(id)

        );
    }
}
