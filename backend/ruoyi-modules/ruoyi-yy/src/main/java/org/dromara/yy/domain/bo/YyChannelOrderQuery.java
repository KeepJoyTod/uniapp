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
}
