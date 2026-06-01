package org.dromara.yy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.yy.domain.YyOrder;
import org.dromara.yy.domain.bo.YyOrderBo;
import org.dromara.yy.domain.vo.YyOrderVo;
import org.dromara.yy.mapper.YyOrderMapper;
import org.dromara.yy.service.IYyOrderService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 影约云预约订单Service业务层处理
 */
@RequiredArgsConstructor
@Service
public class YyOrderServiceImpl implements IYyOrderService {

    private final YyOrderMapper baseMapper;

    @Override
    public YyOrderVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<YyOrderVo> queryPageList(YyOrderBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<YyOrder> lqw = buildQueryWrapper(bo);
        Page<YyOrderVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<YyOrderVo> queryList(YyOrderBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<YyOrder> buildQueryWrapper(YyOrderBo bo) {
        LambdaQueryWrapper<YyOrder> lqw = Wrappers.lambdaQuery();
        lqw.and(StringUtils.isNotBlank(bo.getKeyword()), wrapper -> wrapper
            .like(YyOrder::getOrderNo, bo.getKeyword())
            .or()
            .like(YyOrder::getCustomerName, bo.getKeyword())
            .or()
            .like(YyOrder::getCustomerPhone, bo.getKeyword())
            .or()
            .like(YyOrder::getExternalOrderId, bo.getKeyword()));
        lqw.eq(bo.getStoreId() != null, YyOrder::getStoreId, bo.getStoreId());
        lqw.like(StringUtils.isNotBlank(bo.getOrderNo()), YyOrder::getOrderNo, bo.getOrderNo());
        lqw.like(StringUtils.isNotBlank(bo.getCustomerName()), YyOrder::getCustomerName, bo.getCustomerName());
        lqw.like(StringUtils.isNotBlank(bo.getCustomerPhone()), YyOrder::getCustomerPhone, bo.getCustomerPhone());
        lqw.eq(StringUtils.isNotBlank(bo.getSource()), YyOrder::getSource, bo.getSource());
        lqw.eq(StringUtils.isNotBlank(bo.getBookingMethod()), YyOrder::getBookingMethod, bo.getBookingMethod());
        lqw.ge(bo.getBeginOrderTime() != null, YyOrder::getOrderTime, bo.getBeginOrderTime());
        lqw.le(bo.getEndOrderTime() != null, YyOrder::getOrderTime, bo.getEndOrderTime());
        lqw.ge(bo.getBeginArrivalTime() != null, YyOrder::getArrivalTime, bo.getBeginArrivalTime());
        lqw.le(bo.getEndArrivalTime() != null, YyOrder::getArrivalTime, bo.getEndArrivalTime());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), YyOrder::getStatus, bo.getStatus());
        lqw.like(StringUtils.isNotBlank(bo.getExternalOrderId()), YyOrder::getExternalOrderId, bo.getExternalOrderId());
        lqw.orderByDesc(YyOrder::getArrivalTime);
        lqw.orderByDesc(YyOrder::getId);
        return lqw;
    }

    @Override
    public Boolean insertByBo(YyOrderBo bo) {
        YyOrder add = BeanUtil.toBean(bo, YyOrder.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(YyOrderBo bo) {
        YyOrder update = BeanUtil.toBean(bo, YyOrder.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(YyOrder entity) {
        // 预留唯一性、渠道授权、订单状态流转等业务校验。
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<YyOrder> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }
}
