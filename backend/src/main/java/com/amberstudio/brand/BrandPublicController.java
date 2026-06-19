package com.amberstudio.brand;

import com.amberstudio.common.ApiResponse;
import com.amberstudio.product.Product;
import com.amberstudio.product.ProductCategory;
import com.amberstudio.product.ProductCategoryRepository;
import com.amberstudio.product.ProductRepository;
import com.amberstudio.product.ProductSku;
import com.amberstudio.product.ProductSkuRepository;
import com.amberstudio.schedule.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
    private final ScheduleService scheduleService;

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
            stores = storeRepository.searchVisibleStores(keyword);
        } else {
            stores = storeRepository.findByHiddenFalseOrderBySortOrderAsc();
        }
        return ApiResponse.ok(stores);
    }

    @GetMapping("/stores/{id}/products")
    public ApiResponse<Map<String, Object>> getStoreProducts(@PathVariable Long id) {
        Store store = storeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("门店不存在"));
        List<Product> products = productRepository.findByStoreIdAndStatusOrderBySortOrderAsc(id, "ACTIVE");
        List<ProductCategory> categories = productCategoryRepository.findByStatusOrderBySortOrderAsc("ACTIVE");
        List<Map<String, Object>> productItems = products.stream()
                .map(this::toProductCard)
                .toList();
        List<Map<String, Object>> categoryItems = categories.stream()
                .map(category -> toCategoryCard(category, productItems))
                .filter(category -> ((Integer) category.get("productCount")) > 0)
                .toList();

        return ApiResponse.ok(Map.of(
                "store", toStoreCard(store),
                "categories", categoryItems,
                "products", productItems
        ));
    }

    @GetMapping("/products/{id}")
    public ApiResponse<Map<String, Object>> getProductDetail(@PathVariable Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        List<ProductSku> skus = productSkuRepository.findByProductIdAndStatusOrderByPriceAsc(id, "ACTIVE");
        Store store = product.getStoreId() == null
                ? null
                : storeRepository.findById(product.getStoreId()).orElse(null);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("product", toProductCard(product));
        payload.put("skus", skus);
        if (store != null) {
            payload.put("store", toStoreCard(store));
        }
        return ApiResponse.ok(payload);
    }

    @GetMapping("/products/{id}/skus")
    public ApiResponse<List<ProductSku>> getProductSkus(@PathVariable Long id) {
        List<ProductSku> skus = productSkuRepository.findByProductIdAndStatusOrderByPriceAsc(id, "ACTIVE");
        return ApiResponse.ok(skus);
    }

    @GetMapping("/stores/{id}/slots")
    public ApiResponse<List<ScheduleService.TimeSlot>> getStoreSlots(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long productId) {
        return ApiResponse.ok(scheduleService.getAvailableSlots(id, date));
    }

    private Map<String, Object> toStoreCard(Store store) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("storeId", String.valueOf(store.getId()));
        data.put("id", store.getId());
        data.put("name", safe(store.getName()));
        data.put("province", safe(store.getProvince()));
        data.put("city", safe(store.getCity()));
        data.put("district", safe(store.getDistrict()));
        data.put("address", safe(store.getAddress()));
        data.put("phone", safe(store.getPhone()));
        data.put("contactWechat", safe(store.getContactWechat()));
        data.put("longitude", store.getLongitude());
        data.put("latitude", store.getLatitude());
        data.put("businessHours", safe(store.getBusinessHours()));
        data.put("status", safe(store.getStatus()));
        data.put("storeImage", safe(store.getImageUrl()));
        data.put("imageUrl", safe(store.getImageUrl()));
        data.put("sort", store.getSortOrder());
        data.put("sortOrder", store.getSortOrder());
        return data;
    }

    private Map<String, Object> toCategoryCard(ProductCategory category, List<Map<String, Object>> products) {
        String categoryId = String.valueOf(category.getId());
        int productCount = (int) products.stream()
                .filter(product -> categoryId.equals(product.get("categoryId")))
                .count();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("categoryId", categoryId);
        data.put("id", category.getId());
        data.put("name", safe(category.getName()));
        data.put("icon", safe(category.getIconUrl()));
        data.put("iconUrl", safe(category.getIconUrl()));
        data.put("productCount", productCount);
        return data;
    }

    private Map<String, Object> toProductCard(Product product) {
        List<ProductSku> skus = productSkuRepository.findByProductIdAndStatusOrderByPriceAsc(product.getId(), "ACTIVE");
        ProductSku minSku = skus.isEmpty() ? null : skus.get(0);
        BigDecimal price = minSku == null ? BigDecimal.ZERO : minSku.getPrice();
        BigDecimal originalPrice = minSku == null ? null : minSku.getOriginalPrice();
        Integer includedPhotos = minSku == null ? 0 : minSku.getIncludedPhotos();
        Integer includedRetouch = minSku == null ? 0 : minSku.getIncludedRetouch();
        Integer durationMinutes = minSku == null ? 0 : minSku.getDurationMinutes();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("productId", String.valueOf(product.getId()));
        data.put("id", product.getId());
        data.put("storeId", product.getStoreId() == null ? "" : String.valueOf(product.getStoreId()));
        data.put("categoryId", product.getCategoryId() == null ? "" : String.valueOf(product.getCategoryId()));
        data.put("name", safe(product.getTitle()));
        data.put("title", safe(product.getTitle()));
        data.put("subtitle", safe(product.getDescription()));
        data.put("description", safe(product.getDescription()));
        data.put("coverImage", safe(product.getImageUrl()));
        data.put("imageUrl", safe(product.getImageUrl()));
        data.put("price", price);
        data.put("originalPrice", originalPrice);
        data.put("tag", includedPhotos != null && includedPhotos > 0 ? "含底片" : "门店套餐");
        data.put("includeCount", includedPhotos == null ? 0 : includedPhotos);
        data.put("retouchCount", includedRetouch == null ? 0 : includedRetouch);
        data.put("shootDuration", formatDuration(durationMinutes));
        data.put("applicableCount", "以门店确认为准");
        data.put("makeupService", "以门店实际服务为准");
        data.put("deliveryCycle", "以门店交付通知为准");
        data.put("refundRule", "退款规则将在下单确认页展示，提交预约前请再次核对。");
        data.put("rescheduleRule", "改期需联系门店确认可用档期，规则以下单确认页为准。");
        data.put("status", safe(product.getStatus()));
        data.put("sort", product.getSortOrder());
        data.put("sortOrder", product.getSortOrder());
        return data;
    }

    private String formatDuration(Integer durationMinutes) {
        if (durationMinutes == null || durationMinutes <= 0) {
            return "";
        }
        if (durationMinutes >= 60) {
            int hours = durationMinutes / 60;
            int minutes = durationMinutes % 60;
            return minutes > 0 ? hours + "小时" + minutes + "分钟" : hours + "小时";
        }
        return durationMinutes + "分钟";
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
