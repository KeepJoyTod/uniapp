package com.amberstudio.admin;

import com.amberstudio.common.ApiResponse;
import com.amberstudio.product.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductRepository productRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductSkuRepository productSkuRepository;

    // ==================== 商品分类 ====================

    @GetMapping("/categories")
    public ApiResponse<List<ProductCategory>> listCategories() {
        return ApiResponse.ok(productCategoryRepository.findAll());
    }

    @PostMapping("/categories")
    public ApiResponse<ProductCategory> createCategory(@RequestBody ProductCategory category) {
        return ApiResponse.ok(productCategoryRepository.save(category));
    }

    @PutMapping("/categories/{id}")
    public ApiResponse<ProductCategory> updateCategory(@PathVariable Long id,
                                                       @RequestBody ProductCategory category) {
        ProductCategory existing = productCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类不存在"));
        existing.setName(category.getName());
        existing.setIconUrl(category.getIconUrl());
        existing.setSortOrder(category.getSortOrder());
        existing.setStatus(category.getStatus());
        return ApiResponse.ok(productCategoryRepository.save(existing));
    }

    // ==================== 商品 ====================

    @GetMapping
    public ApiResponse<List<Product>> list(
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) Long categoryId) {
        if (storeId != null) {
            return ApiResponse.ok(productRepository.findByStoreIdAndStatusOrderBySortOrderAsc(storeId, "ACTIVE"));
        }
        if (categoryId != null) {
            return ApiResponse.ok(productRepository.findByCategoryIdAndStatusOrderBySortOrderAsc(categoryId, "ACTIVE"));
        }
        return ApiResponse.ok(productRepository.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Product> get(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ApiResponse::ok)
                .orElse(ApiResponse.fail(404, "商品不存在"));
    }

    @PostMapping
    public ApiResponse<Product> create(@RequestBody Product product) {
        return ApiResponse.ok(productRepository.save(product));
    }

    @PutMapping("/{id}")
    public ApiResponse<Product> update(@PathVariable Long id, @RequestBody Product product) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        existing.setTitle(product.getTitle());
        existing.setDescription(product.getDescription());
        existing.setImageUrl(product.getImageUrl());
        existing.setCategoryId(product.getCategoryId());
        existing.setStoreId(product.getStoreId());
        existing.setSortOrder(product.getSortOrder());
        return ApiResponse.ok(productRepository.save(existing));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<Product> updateStatus(@PathVariable Long id, @RequestBody StatusReq req) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        product.setStatus(req.getStatus());
        return ApiResponse.ok(productRepository.save(product));
    }

    // ==================== 规格 ====================

    @GetMapping("/{productId}/skus")
    public ApiResponse<List<ProductSku>> listSkus(@PathVariable Long productId) {
        return ApiResponse.ok(productSkuRepository.findByProductIdAndStatusOrderByPriceAsc(productId, "ACTIVE"));
    }

    @PostMapping("/{productId}/skus")
    public ApiResponse<ProductSku> createSku(@PathVariable Long productId, @RequestBody ProductSku sku) {
        sku.setProductId(productId);
        return ApiResponse.ok(productSkuRepository.save(sku));
    }

    @PutMapping("/skus/{id}")
    public ApiResponse<ProductSku> updateSku(@PathVariable Long id, @RequestBody ProductSku sku) {
        ProductSku existing = productSkuRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("规格不存在"));
        existing.setSkuName(sku.getSkuName());
        existing.setPrice(sku.getPrice());
        existing.setOriginalPrice(sku.getOriginalPrice());
        existing.setIncludedPhotos(sku.getIncludedPhotos());
        existing.setIncludedRetouch(sku.getIncludedRetouch());
        existing.setDurationMinutes(sku.getDurationMinutes());
        existing.setExtraPhotoPrice(sku.getExtraPhotoPrice());
        existing.setStock(sku.getStock());
        return ApiResponse.ok(productSkuRepository.save(existing));
    }

    @Data
    public static class StatusReq { private String status; }
}