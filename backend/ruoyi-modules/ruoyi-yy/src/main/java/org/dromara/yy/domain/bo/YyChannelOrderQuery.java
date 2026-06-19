package org.dromara.yy.domain.bo;

import lombok.Data;

/**
 * 渠道订单查询对象
 */
@Data
public class YyChannelOrderQuery {

    /**
     * 门店ID
     */
    private Long storeId;

    /**
     * 渠道类型
     */
    private String channelType;

    /**
     * 关键字
     */
    private String keyword;

    /**
     * 测试用户 open_id，抖音服务市场沙盒联调用
     */
    private String openId;

    /**
     * 抖音服务ID
     */
    private String serviceId;

    /**
     * 抖音服务模式ID
     */
    private String serviceModeId;
}
