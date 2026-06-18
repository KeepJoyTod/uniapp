package com.amberstudio.admin;

import com.amberstudio.common.ApiResponse;
import com.amberstudio.brand.Store;
import com.amberstudio.brand.StoreRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/stores")
@RequiredArgsConstructor
public class AdminStoreController {

    private final StoreRepository storeRepository;

    @GetMapping
    public ApiResponse<List<Store>> list() {
        return ApiResponse.ok(storeRepository.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Store> get(@PathVariable Long id) {
        return storeRepository.findById(id)
                .map(ApiResponse::ok)
                .orElse(ApiResponse.fail(404, "门店不存在"));
    }

    @PostMapping
    public ApiResponse<Store> create(@RequestBody Store store) {
        return ApiResponse.ok(storeRepository.save(store));
    }

    @PutMapping("/{id}")
    public ApiResponse<Store> update(@PathVariable Long id, @RequestBody Store store) {
        Store existing = storeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("门店不存在"));
        existing.setName(store.getName());
        existing.setAddress(store.getAddress());
        existing.setProvince(store.getProvince());
        existing.setCity(store.getCity());
        existing.setDistrict(store.getDistrict());
        existing.setPhone(store.getPhone());
        existing.setContactWechat(store.getContactWechat());
        existing.setLongitude(store.getLongitude());
        existing.setLatitude(store.getLatitude());
        existing.setBusinessHours(store.getBusinessHours());
        existing.setStatus(store.getStatus());
        existing.setImageUrl(store.getImageUrl());
        existing.setSortOrder(store.getSortOrder());
        existing.setHidden(store.getHidden());
        return ApiResponse.ok(storeRepository.save(existing));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<Store> updateStatus(@PathVariable Long id, @RequestBody StatusReq req) {
        Store store = storeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("门店不存在"));
        store.setStatus(req.getStatus());
        return ApiResponse.ok(storeRepository.save(store));
    }

    @PatchMapping("/{id}/hidden")
    public ApiResponse<Store> toggleHidden(@PathVariable Long id, @RequestBody HiddenReq req) {
        Store store = storeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("门店不存在"));
        store.setHidden(req.getHidden());
        return ApiResponse.ok(storeRepository.save(store));
    }

    @Data
    public static class StatusReq { private String status; }

    @Data
    public static class HiddenReq { private Boolean hidden; }
}