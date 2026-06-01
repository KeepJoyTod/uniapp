package org.dromara.yy.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.yy.domain.bo.YyChannelOrderQuery;
import org.dromara.yy.domain.vo.YyChannelApiResultVo;
import org.dromara.yy.domain.vo.YyChannelOrderVo;
import org.dromara.yy.domain.vo.YyChannelWebhookResultVo;
import org.dromara.yy.service.YyChannelAdapterService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 影约云渠道插件统一入口
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/yy/channel")
public class YyChannelController {

    private final YyChannelAdapterService yyChannelAdapterService;

    /**
     * 查询渠道订单列表
     */
    @SaCheckPermission("yy:channel:list")
    @GetMapping("/{channelType}/orders")
    public R<List<YyChannelOrderVo>> searchList(@PathVariable String channelType, YyChannelOrderQuery query) {
        return R.ok(yyChannelAdapterService.searchList(channelType, query));
    }

    /**
     * 查询渠道订单详情
     */
    @SaCheckPermission("yy:channel:list")
    @GetMapping("/{channelType}/orders/{externalOrderId}")
    public R<YyChannelOrderVo> orderDetail(@PathVariable String channelType, @PathVariable String externalOrderId) {
        return R.ok(yyChannelAdapterService.orderDetail(channelType, externalOrderId));
    }

    /**
     * 接收渠道 webhook 回调。
     */
    @SaIgnore
    @PostMapping("/{channelType}/webhook")
    public R<YyChannelWebhookResultVo> webhook(@PathVariable String channelType, @RequestBody(required = false) String payload) {
        return R.ok(yyChannelAdapterService.handleWebhook(channelType, payload));
    }

    /**
     * 渠道 client_token 联调。
     */
    @SaCheckPermission("yy:channel:list")
    @GetMapping("/{channelType}/client-token")
    public R<YyChannelApiResultVo> clientToken(@PathVariable String channelType, YyChannelOrderQuery query) {
        return R.ok(yyChannelAdapterService.clientToken(channelType, query));
    }

    /**
     * 查询服务市场已购状态。
     */
    @SaCheckPermission("yy:channel:list")
    @GetMapping("/{channelType}/service-status")
    public R<YyChannelApiResultVo> serviceStatus(@PathVariable String channelType, YyChannelOrderQuery query) {
        return R.ok(yyChannelAdapterService.serviceStatus(channelType, query));
    }

    /**
     * 查询服务市场购买明细。
     */
    @SaCheckPermission("yy:channel:list")
    @GetMapping("/{channelType}/purchase-list")
    public R<YyChannelApiResultVo> purchaseList(@PathVariable String channelType, YyChannelOrderQuery query) {
        return R.ok(yyChannelAdapterService.purchaseList(channelType, query));
    }
}
