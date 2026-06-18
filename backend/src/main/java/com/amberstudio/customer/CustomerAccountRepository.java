package com.amberstudio.customer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerAccountRepository extends JpaRepository<CustomerAccount, Long> {
    Optional<CustomerAccount> findByOpenid(String openid);
    Optional<CustomerAccount> findByPhoneHash(String phoneHash);
}