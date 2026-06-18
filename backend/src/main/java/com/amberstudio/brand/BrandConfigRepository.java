package com.amberstudio.brand;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BrandConfigRepository extends JpaRepository<BrandConfig, Long> {
    Optional<BrandConfig> findByBrandCodeAndStatus(String brandCode, String status);
    Optional<BrandConfig> findByBrandCode(String brandCode);
}