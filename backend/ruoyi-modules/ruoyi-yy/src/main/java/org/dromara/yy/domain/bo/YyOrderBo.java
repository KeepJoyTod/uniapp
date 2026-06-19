package org.dromara.yy.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.yy.domain.YyOrder;
import java.util.Date;

/**
 * 影约云预约订单业务对象 yy_order
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = YyOrder.class, reverseConvertGenerate = false)
public class YyOrderBo extends BaseEntity {

    /**
     * 订单号、客户姓名、手机号、外部订单号关键字
     */
    private String keyword;

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    @NotNull(message = "门店ID不能为空", groups = { AddGroup.class, EditGroup.class })
    /**
     * 门店ID
     */
    private Long storeId;

    @NotBlank(message = "订单编号不能为空", groups = { AddGroup.class, EditGroup.class })
    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 客户姓名
     */
    private String customerName;

    /**
     * 客户手机号
     */
    private String customerPhone;

    /**
     * 订单来源
     */
    private String source;

    /**
     * 预约方式
     */
    private String bookingMethod;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    /**
     * 下单时间
     */
    private Date orderTime;

    /**
     * 下单开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginOrderTime;

    /**
     * 下单结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endOrderTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    /**
     * 到店时间
     */
    private Date arrivalTime;

    /**
     * 到店开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginArrivalTime;

    /**
     * 到店结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endArrivalTime;

    /**
     * 订单状态
     */
    private String status;

    /**
     * 工位
     */
    private String workstationNo;

    /**
     * 外部订单号
     */
    private String externalOrderId;

    /**
     * 备注
     */
    private String remark;
}
