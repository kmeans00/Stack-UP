package com.stackup.stackup.service;

import com.stackup.stackup.domain.Interest;
import com.stackup.stackup.mapper.MainMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InterestService {

    private final MainMapper interestMapper;

    // 즐겨찾기 추가
    public void addInterest(Interest interest) {
        interestMapper.insertInterest(interest);
    }

    // 즐겨찾기 제거
    public void deleteInterest(Interest interest) {
        interestMapper.deleteInterest(interest); // 매퍼 호출
    }

}
