package com.amberstudio.selection;

import com.amberstudio.common.ApiResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/admin/selection")
@RequiredArgsConstructor
public class AdminSelectionController {

    private final SelectionService selectionService;
    private final SelectionLinkRepository linkRepository;
    private final SelectionRecordRepository recordRepository;

    /**
     * 生成选片链接
     */
    @PostMapping("/links")
    public ApiResponse<SelectionLink> generateLink(@RequestBody GenerateLinkReq req) {
        SelectionLink link = selectionService.generateLink(
                req.getOrderId(), req.getAlbumId(), req.getCustomerId(),
                req.getProductName(), req.getIncludedPhotos(),
                req.getIncludedRetouch(), req.getExtraPhotoPrice(),
                req.getExpireDays());
        return ApiResponse.ok(link);
    }

    /**
     * 查看选片链接列表
     */
    @GetMapping("/links")
    public ApiResponse<List<SelectionLink>> listLinks(@RequestParam(required = false) Long orderId) {
        if (orderId != null) {
            return ApiResponse.ok(linkRepository.findByOrderId(orderId));
        }
        return ApiResponse.ok(linkRepository.findAll());
    }

    /**
     * 查看选片记录
     */
    @GetMapping("/records")
    public ApiResponse<List<SelectionRecord>> listRecords(@RequestParam(required = false) Long linkId) {
        if (linkId != null) {
            return ApiResponse.ok(recordRepository.findByLinkIdOrderByCreatedAtDesc(linkId));
        }
        return ApiResponse.ok(recordRepository.findAll());
    }

    /**
     * 选片统计
     */
    @GetMapping("/stats")
    public ApiResponse<SelectionService.SelectionStats> getStats(@RequestParam Long orderId) {
        return ApiResponse.ok(selectionService.getStats(orderId));
    }

    @Data
    public static class GenerateLinkReq {
        private Long orderId;
        private Long albumId;
        private Long customerId;
        private String productName;
        private Integer includedPhotos;
        private Integer includedRetouch;
        private BigDecimal extraPhotoPrice;
        private int expireDays = 7;
    }
}