package com.amberstudio.product;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByStoreIdAndStatusOrderBySortOrderAsc(Long storeId, String status);
    List<Product> findByCategoryIdAndStatusOrderBySortOrderAsc(Long categoryId, String status);
}