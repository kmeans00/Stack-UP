package com.stackup.stackup.service;

import com.stackup.stackup.domain.User;
import com.stackup.stackup.mapper.MainMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final MainMapper userMapper;

    public User getUserById(String userId) {
        return userMapper.selectUserById(userId);
    }

    // 유저 정보 업데이트
    public void updateUserProfile(User user) {
        userMapper.updateUserById(user);  // MyBatis의 updateUserById 메서드 호출
    }
}
