package com.stackup.stackup.controller;

import com.stackup.stackup.domain.Interest;
import com.stackup.stackup.service.InterestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/interest")
public class InterestController {

    private final InterestService interestService;

    // 즐겨찾기 추가 요청 처리
    @PostMapping("/add")
    public ResponseEntity<Void> addInterest(@RequestBody Interest interest) {
        interestService.addInterest(interest);
        return ResponseEntity.ok().build(); // 상태 코드 200 OK 응답
    }

    @PostMapping("/delete")
    public ResponseEntity<Void> deleteInterest(@RequestBody Interest interest) {
        interestService.deleteInterest(interest); // 새 메서드 호출
        return ResponseEntity.ok().build();
    }

}
