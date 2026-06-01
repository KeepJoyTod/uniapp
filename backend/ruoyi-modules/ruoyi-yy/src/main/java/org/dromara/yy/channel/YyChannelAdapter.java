package org.dromara.yy.channel;

import org.dromara.yy.domain.bo.YyChannelOrderQuery;
import org.dromara.yy.domain.vo.YyChannelOrderVo;
import org.dromara.yy.domain.vo.YyChannelWebhookResultVo;

import java.util.List;

/**
 * 渠道插件适配器
 */
public interface YyChannelAdapter {

    /**
     * 渠道类型
     */
    String channelType();

    /**
     * 查询渠道订单列表
     */
    List<YyChannelOrderVo> searchList(YyChannelOrderQuery query);

    /**
     * 查询渠道订单详情
     */
    YyChannelOrderVo orderDetail(String externalOrderId);

    /**
     * 处理渠道 webhook 回调
     */
    default YyChannelWebhookResultVo handleWebhook(String payload) {
        YyChannelWebhookResultVo result = new YyChannelWebhookResultVo();
        result.setChannelType(channelType());
        result.setEventName("UNSUPPORTED");
        result.setProcessed(false);
        result.setMessage("当前渠道暂未实现 webhook 处理");
        result.setRawPayload(payload);
        return result;
    }
}
