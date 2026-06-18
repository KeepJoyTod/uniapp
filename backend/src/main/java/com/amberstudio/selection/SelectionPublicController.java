package com.amberstudio.selection;

import com.amberstudio.common.ApiResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public/selection")
@RequiredArgsConstructor
public class SelectionPublicController {

    private final SelectionService selectionService;

    /**
     * 打开选片链接 — 返回链接信息 + 照片列表
     */
    @GetMapping("/{token}")
    public ApiResponse<SelectionService.SelectionPageData> open(@PathVariable String token) {
        try {
            SelectionService.SelectionPageData data = selectionService.getPageData(token);
            return ApiResponse.ok(data);
        } catch (RuntimeException e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    /**
     * 提交选片
     */
    @PostMapping("/{token}/submit")
    public ApiResponse<SelectionRecord> submit(
            @PathVariable String token,
            @RequestBody SubmitRequest req) {
        try {
            SelectionRecord record = selectionService.submitSelection(
                    token, req.getPhotoIds(), req.getCustomerId());
            return ApiResponse.ok(record);
        } catch (RuntimeException e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    @Data
    public static class SubmitRequest {
        private List<Long> photoIds;
        private Long customerId;
    }
}