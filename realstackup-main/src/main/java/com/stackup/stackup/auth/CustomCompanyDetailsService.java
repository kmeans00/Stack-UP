package com.stackup.stackup.auth;

import com.stackup.stackup.domain.Company;
import com.stackup.stackup.mapper.MainMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomCompanyDetailsService implements UserDetailsService {

    private final MainMapper mainMapper;

    @Override
    public CustomCompanyDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Company company = mainMapper.findByCoId(username);
        if (company == null) {
            throw new UsernameNotFoundException("회사 계정을 찾을 수 없습니다.");
        }
        return new CustomCompanyDetails(company);
    }
}