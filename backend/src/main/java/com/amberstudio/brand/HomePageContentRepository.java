package com.amberstudio.brand;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HomePageContentRepository extends JpaRepository<HomePageContent, Long> {
    List<HomePageContent> findByBrandCodeAndStatusOrderBySortOrderAsc(String brandCode, String status);
}