package com.amberstudio.admin;

import com.amberstudio.brand.BrandConfig;
import com.amberstudio.brand.BrandConfigRepository;
import com.amberstudio.brand.HomePageContent;
import com.amberstudio.brand.HomePageContentRepository;
import com.amberstudio.common.ApiResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/decoration")
@RequiredArgsConstructor
public class AdminDecorationController {

    private final BrandConfigRepository brandConfigRepository;
    private final HomePageContentRepository homePageContentRepository;

    // ==================== 品牌配置 ====================

    @GetMapping("/brands")
    public ApiResponse<List<BrandConfig>> listBrands() {
        return ApiResponse.ok(brandConfigRepository.findAll());
    }

    @GetMapping("/brands/{id}")
    public ApiResponse<BrandConfig> getBrand(@PathVariable Long id) {
        return brandConfigRepository.findById(id)
                .map(ApiResponse::ok)
                .orElse(ApiResponse.fail(404, "品牌配置不存在"));
    }

    @PostMapping("/brands")
    public ApiResponse<BrandConfig> createBrand(@RequestBody BrandConfig brand) {
        return ApiResponse.ok(brandConfigRepository.save(brand));
    }

    @PutMapping("/brands/{id}")
    public ApiResponse<BrandConfig> updateBrand(@PathVariable Long id, @RequestBody BrandConfig brand) {
        BrandConfig existing = brandConfigRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("品牌配置不存在"));
        existing.setBrandCode(brand.getBrandCode());
        existing.setName(brand.getName());
        existing.setLogoUrl(brand.getLogoUrl());
        existing.setDescription(brand.getDescription());
        existing.setShareTitle(brand.getShareTitle());
        existing.setShareImageUrl(brand.getShareImageUrl());
        existing.setShareDesc(brand.getShareDesc());
        existing.setThemeColor(brand.getThemeColor());
        existing.setStatus(brand.getStatus());
        return ApiResponse.ok(brandConfigRepository.save(existing));
    }

    @DeleteMapping("/brands/{id}")
    public ApiResponse<Void> deleteBrand(@PathVariable Long id) {
        brandConfigRepository.deleteById(id);
        return ApiResponse.ok("删除成功", null);
    }

    // ==================== 首页装修模块 ====================

    @GetMapping("/home-blocks")
    public ApiResponse<List<HomePageContent>> listBlocks(@RequestParam String brandCode) {
        return ApiResponse.ok(homePageContentRepository.findByBrandCodeAndStatusOrderBySortOrderAsc(brandCode, "VISIBLE"));
    }

    @GetMapping("/home-blocks/all")
    public ApiResponse<List<HomePageContent>> listAllBlocks(@RequestParam String brandCode) {
        List<HomePageContent> all = homePageContentRepository.findAll().stream()
                .filter(b -> brandCode.equals(b.getBrandCode()))
                .toList();
        return ApiResponse.ok(all);
    }

    @PostMapping("/home-blocks")
    public ApiResponse<HomePageContent> createBlock(@RequestBody HomePageContent block) {
        return ApiResponse.ok(homePageContentRepository.save(block));
    }

    @PutMapping("/home-blocks/{id}")
    public ApiResponse<HomePageContent> updateBlock(@PathVariable Long id, @RequestBody HomePageContent block) {
        HomePageContent existing = homePageContentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("模块不存在"));
        existing.setBlockType(block.getBlockType());
        existing.setSortOrder(block.getSortOrder());
        existing.setTitle(block.getTitle());
        existing.setConfigJson(block.getConfigJson());
        existing.setStatus(block.getStatus());
        return ApiResponse.ok(homePageContentRepository.save(existing));
    }

    @PatchMapping("/home-blocks/{id}/status")
    public ApiResponse<HomePageContent> toggleBlockStatus(@PathVariable Long id, @RequestBody StatusReq req) {
        HomePageContent block = homePageContentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("模块不存在"));
        block.setStatus(req.getStatus());
        return ApiResponse.ok(homePageContentRepository.save(block));
    }

    @DeleteMapping("/home-blocks/{id}")
    public ApiResponse<Void> deleteBlock(@PathVariable Long id) {
        homePageContentRepository.deleteById(id);
        return ApiResponse.ok("删除成功", null);
    }

    @Data
    public static class StatusReq { private String status; }
}