package com.amberstudio.admin;

import com.amberstudio.common.ApiResponse;
import com.amberstudio.customer.Order;
import com.amberstudio.customer.OrderRepository;
import com.amberstudio.customer.Album;
import com.amberstudio.customer.AlbumRepository;
import com.amberstudio.customer.Photo;
import com.amberstudio.customer.PhotoRepository;
import com.amberstudio.customer.AlbumService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderRepository orderRepository;
    private final AlbumRepository albumRepository;
    private final PhotoRepository photoRepository;
    private final AlbumService albumService;

    @GetMapping
    public ApiResponse<Page<Order>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {

        Page<Order> orders;
        if (status != null && !status.isBlank()) {
            orders = orderRepository.findByOrderStatusOrderByCreatedAtDesc(
                    status, PageRequest.of(page, size));
        } else {
            orders = orderRepository.findAll(PageRequest.of(page, size));
        }
        return ApiResponse.ok(orders);
    }

    @GetMapping("/{id}")
    public ApiResponse<Order> get(@PathVariable Long id) {
        return orderRepository.findById(id)
                .map(ApiResponse::ok)
                .orElse(ApiResponse.fail(404, "订单不存在"));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<Order> updateStatus(@PathVariable Long id, @RequestBody StatusReq req) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        order.setOrderStatus(req.getStatus());
        return ApiResponse.ok(orderRepository.save(order));
    }

    @GetMapping("/{id}/album")
    public ApiResponse<Album> getAlbum(@PathVariable Long id) {
        List<Album> albums = albumRepository.findByOrderId(id);
        if (albums.isEmpty()) {
            return ApiResponse.fail(404, "相册不存在");
        }
        return ApiResponse.ok(albums.get(0));
    }

    @GetMapping("/{id}/photos")
    public ApiResponse<List<Photo>> getPhotos(@PathVariable Long id) {
        List<Album> albums = albumRepository.findByOrderId(id);
        if (albums.isEmpty()) {
            return ApiResponse.ok(List.of());
        }
        return ApiResponse.ok(photoRepository.findByAlbumIdAndDeletedFalseOrderBySortOrderAsc(albums.get(0).getId()));
    }

    @PostMapping("/{id}/photos")
    public ApiResponse<List<Photo>> uploadPhotos(
            @PathVariable Long id,
            @RequestParam("files") List<MultipartFile> files) {

        List<Album> albums = albumRepository.findByOrderId(id);
        if (albums.isEmpty()) {
            return ApiResponse.fail(404, "相册不存在");
        }
        List<Photo> uploaded = albumService.uploadPhotos(albums.get(0).getId(), files);
        return ApiResponse.ok(uploaded);
    }

    @Data
    public static class StatusReq { private String status; }
}