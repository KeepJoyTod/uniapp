package org.dromara.yy.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.yy.domain.bo.YyOrderBo;
import org.dromara.yy.domain.vo.YyOrderVo;

import java.util.Collection;
import java.util.List;

/**
 * 影约云预约订单Service接口
 */
public interface IYyOrderService {

    /**
     * 查询预约订单
     */
    YyOrderVo queryById(Long id);

    /**
     * 分页查询预约订单
     */
    TableDataInfo<YyOrderVo> queryPageList(YyOrderBo bo, PageQuery pageQuery);

    /**
     * 查询预约订单列表
     */
    List<YyOrderVo> queryList(YyOrderBo bo);

    /**
     * 新增预约订单
     */
    Boolean insertByBo(YyOrderBo bo);

    /**
     * 修改预约订单
     */
    Boolean updateByBo(YyOrderBo bo);

    /**
     * 校验并批量删除预约订单
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
