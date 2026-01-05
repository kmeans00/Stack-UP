package com.stackup.stackup.service;

import com.stackup.stackup.domain.Company;
import com.stackup.stackup.mapper.MainMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyService {
    private final MainMapper companyMapper;

    public Company getCompanyById(String coId) {
        return companyMapper.selectCompanyById(coId);
    }

    // 유저 정보 업데이트
    public void updateCompany(Company company) {
        companyMapper.updateCompany(company);  // MyBatis의 updateUserById 메서드 호출
    }

}
