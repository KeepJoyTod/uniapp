package com.amberstudio.brand;

import com.amberstudio.common.ApiResponse;
import com.amberstudio.product.Product;
import com.amberstudio.product.ProductCategory;
import com.amberstudio.product.ProductCategoryRepository;
import com.amberstudio.product.ProductRepository;
import com.amberstudio.product.ProductSku;
import com.amberstudio.product.ProductSkuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class BrandPublicController {

    private final BrandConfigRepository brandConfigRepository;
    private final HomePageContentRepository homePageContentRepository;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductSkuRepository productSkuRepository;

    @GetMapping("/brand/{brandCode}")
    public ApiResponse<BrandConfig> getBrand(@PathVariable String brandCode) {
        return brandConfigRepository.findByBrandCodeAndStatus(brandCode, "ACTIVE")
                .map(ApiResponse::ok)
                .orElse(ApiResponse.fail(404, "品牌不存在"));
    }

    @GetMapping("/pages/home")
    public ApiResponse<List<HomePageContent>> getHomePage(@RequestParam String brandCode) {
        List<HomePageContent> blocks = homePageContentRepository
                .findByBrandCodeAndStatusOrderBySortOrderAsc(brandCode, "VISIBLE");
        return ApiResponse.ok(blocks);
    }

    @GetMapping("/stores")
    public ApiResponse<List<Store>> getStores(
            @RequestParam(required = false) String brandCode,
            @RequestParam(required = false) String keyword) {
        List<Store> stores;
        if (keyword != null && !keyword.isBlank()) {
            stores = storeRepository.searchOpenStores(keyword);
        } else {
            stores = storeRepository.findByHiddenFalseAndStatusOrderBySortOrderAsc("OPEN");
        }
        return ApiResponse.ok(stores);
    }

    @GetMapping("/stores/{id}/products")
    public ApiResponse<Map<String, Object>> getStoreProducts(@PathVariable Long id) {
        List<Product> products = productRepository.findByStoreIdAndStatusOrderBySortOrderAsc(id, "ACTIVE");
        List<ProductCategory> categories = productCategoryRepository.findByStatusOrderBySortOrderAsc("ACTIVE");

        Map<Long, List<Product>> grouped = products.stream()
                .collect(Collectors.groupingBy(Product::getCategoryId));

        return ApiResponse.ok(Map.of(
                "categories", categories,
                "products", grouped
        ));
    }

    @GetMapping("/products/{id}")
    public ApiResponse<Map<String, Object>> getProductDetail(@PathVariable Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        List<ProductSku> skus = productSkuRepository.findByProductIdAndStatusOrderByPriceAsc(id, "ACTIVE");
        return ApiResponse.ok(Map.of(
                "product", product,
                "skus", skus
        ));
    }

    @GetMapping("/products/{id}/skus")
    public ApiResponse<List<ProductSku>> getProductSkus(@PathVariable Long id) {
        List<ProductSku> skus = productSkuRepository.findByProductIdAndStatusOrderByPriceAsc(id, "ACTIVE");
        return ApiResponse.ok(skus);
    }
}