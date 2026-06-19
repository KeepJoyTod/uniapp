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
import org.dromara.yy.domain.YyStore;
import org.dromara.yy.domain.bo.YyStoreBo;
import org.dromara.yy.domain.vo.YyStoreVo;
import org.dromara.yy.mapper.YyStoreMapper;
import org.dromara.yy.service.IYyStoreService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 影约云门店Service业务层处理
 */
@RequiredArgsConstructor
@Service
public class YyStoreServiceImpl implements IYyStoreService {

    private final YyStoreMapper baseMapper;

    @Override
    public YyStoreVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<YyStoreVo> queryPageList(YyStoreBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<YyStore> lqw = buildQueryWrapper(bo);
        Page<YyStoreVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<YyStoreVo> queryList(YyStoreBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<YyStore> buildQueryWrapper(YyStoreBo bo) {
        LambdaQueryWrapper<YyStore> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getStoreCode()), YyStore::getStoreCode, bo.getStoreCode());
        lqw.like(StringUtils.isNotBlank(bo.getStoreName()), YyStore::getStoreName, bo.getStoreName());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), YyStore::getStatus, bo.getStatus());
        lqw.like(StringUtils.isNotBlank(bo.getAddress()), YyStore::getAddress, bo.getAddress());
        lqw.orderByAsc(YyStore::getSort);
        lqw.orderByAsc(YyStore::getId);
        return lqw;
    }

    @Override
    public Boolean insertByBo(YyStoreBo bo) {
        YyStore add = BeanUtil.toBean(bo, YyStore.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(YyStoreBo bo) {
        YyStore update = BeanUtil.toBean(bo, YyStore.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(YyStore entity) {
        // 预留唯一性、渠道授权、订单状态流转等业务校验。
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<YyStore> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }
}
