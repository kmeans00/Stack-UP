package com.stackup.stackup.auth;

import com.stackup.stackup.domain.Company;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.Collections;

public class CustomCompanyDetails implements UserDetails {
    private final Company company;

    public CustomCompanyDetails(Company company) {
        this.company = company;
    }

    public Company getCompany() {
        return company;
    }

    @Override
    public Collection getAuthorities() {
        return Collections.emptyList();
    }

    @Override
    public String getPassword() {
        return company.getCoPwd();
    }

    @Override
    public String getUsername() {
        return company.getCoId();
    }


    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
