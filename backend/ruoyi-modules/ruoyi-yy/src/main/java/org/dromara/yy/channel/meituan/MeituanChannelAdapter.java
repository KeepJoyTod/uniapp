package org.dromara.yy.channel.meituan;

import org.dromara.yy.channel.YyChannelAdapter;
import org.dromara.yy.domain.bo.YyChannelOrderQuery;
import org.dromara.yy.domain.vo.YyChannelOrderVo;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 美团渠道适配器占位实现
 */
@Component
public class MeituanChannelAdapter implements YyChannelAdapter {

    @Override
    public String channelType() {
        return "MEITUAN";
    }

    @Override
    public List<YyChannelOrderVo> searchList(YyChannelOrderQuery query) {
        YyChannelOrderVo order = orderDetail("MT-MOCK-ORDER");
        order.setCustomerName("美团客户");
        order.setCustomerPhone("13900000000");
        return List.of(order);
    }

    @Override
    public YyChannelOrderVo orderDetail(String externalOrderId) {
        YyChannelOrderVo order = new YyChannelOrderVo();
        order.setChannelType(channelType());
        order.setExternalOrderId(externalOrderId);
        order.setExternalStatus("UNOPENED");
        order.setAmount(BigDecimal.ZERO);
        order.setSyncStatus("MOCK");
        order.setRawPayload("{\"message\":\"美团核销工具未开通，当前为 adapter 占位数据\"}");
        return order;
    }
}
