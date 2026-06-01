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
import org.dromara.yy.domain.YyChannelSyncLog;
import org.dromara.yy.domain.bo.YyChannelSyncLogBo;
import org.dromara.yy.domain.vo.YyChannelSyncLogVo;
import org.dromara.yy.mapper.YyChannelSyncLogMapper;
import org.dromara.yy.service.IYyChannelSyncLogService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 影约云渠道同步日志Service业务层处理
 */
@RequiredArgsConstructor
@Service
public class YyChannelSyncLogServiceImpl implements IYyChannelSyncLogService {

    private final YyChannelSyncLogMapper baseMapper;

    @Override
    public YyChannelSyncLogVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<YyChannelSyncLogVo> queryPageList(YyChannelSyncLogBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<YyChannelSyncLog> lqw = buildQueryWrapper(bo);
        Page<YyChannelSyncLogVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<YyChannelSyncLogVo> queryList(YyChannelSyncLogBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<YyChannelSyncLog> buildQueryWrapper(YyChannelSyncLogBo bo) {
        LambdaQueryWrapper<YyChannelSyncLog> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getStoreId() != null, YyChannelSyncLog::getStoreId, bo.getStoreId());
        lqw.eq(StringUtils.isNotBlank(bo.getChannelType()), YyChannelSyncLog::getChannelType, bo.getChannelType());
        lqw.like(StringUtils.isNotBlank(bo.getApiName()), YyChannelSyncLog::getApiName, bo.getApiName());
        lqw.like(StringUtils.isNotBlank(bo.getRequestId()), YyChannelSyncLog::getRequestId, bo.getRequestId());
        lqw.eq(StringUtils.isNotBlank(bo.getSuccess()), YyChannelSyncLog::getSuccess, bo.getSuccess());
        lqw.eq(StringUtils.isNotBlank(bo.getRetryable()), YyChannelSyncLog::getRetryable, bo.getRetryable());
        lqw.orderByDesc(YyChannelSyncLog::getCreateTime);
        lqw.orderByDesc(YyChannelSyncLog::getId);
        return lqw;
    }

    @Override
    public Boolean insertByBo(YyChannelSyncLogBo bo) {
        YyChannelSyncLog add = BeanUtil.toBean(bo, YyChannelSyncLog.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(YyChannelSyncLogBo bo) {
        YyChannelSyncLog update = BeanUtil.toBean(bo, YyChannelSyncLog.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(YyChannelSyncLog entity) {
        // 预留唯一性、渠道授权、订单状态流转等业务校验。
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<YyChannelSyncLog> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }
}
