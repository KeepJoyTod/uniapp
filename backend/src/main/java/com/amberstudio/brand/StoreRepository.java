package com.amberstudio.brand;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StoreRepository extends JpaRepository<Store, Long> {

    List<Store> findByHiddenFalseAndStatusOrderBySortOrderAsc(String status);

    @Query("SELECT s FROM Store s WHERE s.hidden = false AND s.status = 'OPEN' " +
           "AND (s.name LIKE %:keyword% OR s.city LIKE %:keyword% OR s.address LIKE %:keyword%) " +
           "ORDER BY s.sortOrder ASC")
    List<Store> searchOpenStores(String keyword);

    @Query("SELECT s FROM Store s WHERE s.hidden = false " +
           "AND (s.name LIKE %:keyword% OR s.city LIKE %:keyword% OR s.address LIKE %:keyword%) " +
           "ORDER BY s.sortOrder ASC")
    List<Store> searchVisibleStores(String keyword);

    List<Store> findByHiddenFalseOrderBySortOrderAsc();
}
