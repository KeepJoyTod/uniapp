package org.dromara.yy.channel.wechat;

import org.dromara.yy.channel.YyChannelAdapter;
import org.dromara.yy.domain.bo.YyChannelOrderQuery;
import org.dromara.yy.domain.vo.YyChannelOrderVo;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 微信生态渠道适配器占位实现
 */
@Component
public class WechatChannelAdapter implements YyChannelAdapter {

    @Override
    public String channelType() {
        return "WECHAT";
    }

    @Override
    public List<YyChannelOrderVo> searchList(YyChannelOrderQuery query) {
        YyChannelOrderVo order = orderDetail("WX-MOCK-ORDER");
        order.setCustomerName("微信客户");
        order.setCustomerPhone("13700000000");
        return List.of(order);
    }

    @Override
    public YyChannelOrderVo orderDetail(String externalOrderId) {
        YyChannelOrderVo order = new YyChannelOrderVo();
        order.setChannelType(channelType());
        order.setExternalOrderId(externalOrderId);
        order.setExternalStatus("RESERVED");
        order.setAmount(BigDecimal.ZERO);
        order.setSyncStatus("PENDING");
        order.setRawPayload("{\"message\":\"微信生态接口已预留，等待公众号/小程序/支付配置\"}");
        return order;
    }
}
