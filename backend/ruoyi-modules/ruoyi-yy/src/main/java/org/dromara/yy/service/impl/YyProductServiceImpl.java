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
import org.dromara.yy.domain.YyProduct;
import org.dromara.yy.domain.bo.YyProductBo;
import org.dromara.yy.domain.vo.YyProductVo;
import org.dromara.yy.mapper.YyProductMapper;
import org.dromara.yy.service.IYyProductService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 影约云产品Service业务层处理
 */
@RequiredArgsConstructor
@Service
public class YyProductServiceImpl implements IYyProductService {

    private final YyProductMapper baseMapper;

    @Override
    public YyProductVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<YyProductVo> queryPageList(YyProductBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<YyProduct> lqw = buildQueryWrapper(bo);
        Page<YyProductVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<YyProductVo> queryList(YyProductBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<YyProduct> buildQueryWrapper(YyProductBo bo) {
        LambdaQueryWrapper<YyProduct> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getStoreId() != null, YyProduct::getStoreId, bo.getStoreId());
        lqw.eq(StringUtils.isNotBlank(bo.getProductType()), YyProduct::getProductType, bo.getProductType());
        lqw.like(StringUtils.isNotBlank(bo.getProductName()), YyProduct::getProductName, bo.getProductName());
        lqw.like(StringUtils.isNotBlank(bo.getAlbumProductName()), YyProduct::getAlbumProductName, bo.getAlbumProductName());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), YyProduct::getStatus, bo.getStatus());
        lqw.orderByAsc(YyProduct::getSort);
        lqw.orderByAsc(YyProduct::getId);
        return lqw;
    }

    @Override
    public Boolean insertByBo(YyProductBo bo) {
        YyProduct add = BeanUtil.toBean(bo, YyProduct.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(YyProductBo bo) {
        YyProduct update = BeanUtil.toBean(bo, YyProduct.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(YyProduct entity) {
        // 预留唯一性、渠道授权、订单状态流转等业务校验。
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<YyProduct> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }
}
