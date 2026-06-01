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
import org.dromara.yy.domain.YyChannelProductMapping;
import org.dromara.yy.domain.bo.YyChannelProductMappingBo;
import org.dromara.yy.domain.vo.YyChannelProductMappingVo;
import org.dromara.yy.mapper.YyChannelProductMappingMapper;
import org.dromara.yy.service.IYyChannelProductMappingService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 影约云渠道商品映射Service业务层处理
 */
@RequiredArgsConstructor
@Service
public class YyChannelProductMappingServiceImpl implements IYyChannelProductMappingService {

    private final YyChannelProductMappingMapper baseMapper;

    @Override
    public YyChannelProductMappingVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<YyChannelProductMappingVo> queryPageList(YyChannelProductMappingBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<YyChannelProductMapping> lqw = buildQueryWrapper(bo);
        Page<YyChannelProductMappingVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<YyChannelProductMappingVo> queryList(YyChannelProductMappingBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<YyChannelProductMapping> buildQueryWrapper(YyChannelProductMappingBo bo) {
        LambdaQueryWrapper<YyChannelProductMapping> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getStoreId() != null, YyChannelProductMapping::getStoreId, bo.getStoreId());
        lqw.eq(bo.getProductId() != null, YyChannelProductMapping::getProductId, bo.getProductId());
        lqw.eq(StringUtils.isNotBlank(bo.getChannelType()), YyChannelProductMapping::getChannelType, bo.getChannelType());
        lqw.like(StringUtils.isNotBlank(bo.getExternalProductId()), YyChannelProductMapping::getExternalProductId, bo.getExternalProductId());
        lqw.like(StringUtils.isNotBlank(bo.getExternalName()), YyChannelProductMapping::getExternalName, bo.getExternalName());
        lqw.eq(StringUtils.isNotBlank(bo.getMappingStatus()), YyChannelProductMapping::getMappingStatus, bo.getMappingStatus());
        lqw.orderByDesc(YyChannelProductMapping::getId);
        return lqw;
    }

    @Override
    public Boolean insertByBo(YyChannelProductMappingBo bo) {
        YyChannelProductMapping add = BeanUtil.toBean(bo, YyChannelProductMapping.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(YyChannelProductMappingBo bo) {
        YyChannelProductMapping update = BeanUtil.toBean(bo, YyChannelProductMapping.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(YyChannelProductMapping entity) {
        // 预留唯一性、渠道授权、订单状态流转等业务校验。
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<YyChannelProductMapping> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }
}
