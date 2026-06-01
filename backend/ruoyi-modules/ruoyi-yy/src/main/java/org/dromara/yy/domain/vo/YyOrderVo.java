package org.dromara.yy.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.yy.domain.YyOrder;
import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 影约云预约订单视图对象 yy_order
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = YyOrder.class)
public class YyOrderVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 租户编号
     */
    private String tenantId;

    @ExcelProperty(value = "门店ID")
    /**
     * 门店ID
     */
    private Long storeId;

    @ExcelProperty(value = "订单编号")
    /**
     * 订单编号
     */
    private String orderNo;

    @ExcelProperty(value = "客户姓名")
    /**
     * 客户姓名
     */
    private String customerName;

    @ExcelProperty(value = "客户手机号")
    /**
     * 客户手机号
     */
    private String customerPhone;

    @ExcelProperty(value = "订单来源")
    /**
     * 订单来源
     */
    private String source;

    @ExcelProperty(value = "预约方式")
    /**
     * 预约方式
     */
    private String bookingMethod;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "下单时间")
    /**
     * 下单时间
     */
    private Date orderTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "到店时间")
    /**
     * 到店时间
     */
    private Date arrivalTime;

    @ExcelProperty(value = "订单状态")
    /**
     * 订单状态
     */
    private String status;

    @ExcelProperty(value = "工位")
    /**
     * 工位
     */
    private String workstationNo;

    @ExcelProperty(value = "外部订单号")
    /**
     * 外部订单号
     */
    private String externalOrderId;

    @ExcelProperty(value = "备注")
    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @ExcelProperty(value = "更新时间")
    private Date updateTime;
}
