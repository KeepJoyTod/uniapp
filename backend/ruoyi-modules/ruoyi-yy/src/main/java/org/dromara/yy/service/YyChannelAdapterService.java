package org.dromara.yy.service;

import org.dromara.common.core.exception.ServiceException;
import org.dromara.yy.channel.YyChannelAdapter;
import org.dromara.yy.domain.bo.YyChannelOrderQuery;
import org.dromara.yy.domain.vo.YyChannelOrderVo;
import org.dromara.yy.domain.vo.YyChannelWebhookResultVo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 渠道适配器调度服务
 */
@Service
public class YyChannelAdapterService {

    private final Map<String, YyChannelAdapter> adapters;

    public YyChannelAdapterService(List<YyChannelAdapter> adapters) {
        this.adapters = adapters.stream()
            .collect(Collectors.toMap(adapter -> normalize(adapter.channelType()), Function.identity()));
    }

    /**
     * 查询渠道订单列表
     */
    public List<YyChannelOrderVo> searchList(String channelType, YyChannelOrderQuery query) {
        query.setChannelType(normalize(channelType));
        return getAdapter(channelType).searchList(query);
    }

    /**
     * 查询渠道订单详情
     */
    public YyChannelOrderVo orderDetail(String channelType, String externalOrderId) {
        return getAdapter(channelType).orderDetail(externalOrderId);
    }

    /**
     * 处理渠道 webhook 回调
     */
    public YyChannelWebhookResultVo handleWebhook(String channelType, String payload) {
        return getAdapter(channelType).handleWebhook(payload);
    }

    private YyChannelAdapter getAdapter(String channelType) {
        YyChannelAdapter adapter = adapters.get(normalize(channelType));
        if (adapter == null) {
            throw new ServiceException("渠道插件未实现: " + channelType);
        }
        return adapter;
    }

    private static String normalize(String channelType) {
        return channelType == null ? "" : channelType.toUpperCase(Locale.ROOT);
    }
}
