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
import org.dromara.yy.domain.YyPhotoAsset;
import org.dromara.yy.domain.bo.YyPhotoAssetBo;
import org.dromara.yy.domain.vo.YyPhotoAssetVo;
import org.dromara.yy.mapper.YyPhotoAssetMapper;
import org.dromara.yy.service.IYyPhotoAssetService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 影约云底片Service业务层处理
 */
@RequiredArgsConstructor
@Service
public class YyPhotoAssetServiceImpl implements IYyPhotoAssetService {

    private final YyPhotoAssetMapper baseMapper;

    @Override
    public YyPhotoAssetVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<YyPhotoAssetVo> queryPageList(YyPhotoAssetBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<YyPhotoAsset> lqw = buildQueryWrapper(bo);
        Page<YyPhotoAssetVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<YyPhotoAssetVo> queryList(YyPhotoAssetBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<YyPhotoAsset> buildQueryWrapper(YyPhotoAssetBo bo) {
        LambdaQueryWrapper<YyPhotoAsset> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getStoreId() != null, YyPhotoAsset::getStoreId, bo.getStoreId());
        lqw.eq(bo.getAlbumId() != null, YyPhotoAsset::getAlbumId, bo.getAlbumId());
        lqw.like(StringUtils.isNotBlank(bo.getFileName()), YyPhotoAsset::getFileName, bo.getFileName());
        lqw.eq(StringUtils.isNotBlank(bo.getIsSelected()), YyPhotoAsset::getIsSelected, bo.getIsSelected());
        lqw.eq(StringUtils.isNotBlank(bo.getVisible()), YyPhotoAsset::getVisible, bo.getVisible());
        lqw.orderByAsc(YyPhotoAsset::getSort);
        lqw.orderByAsc(YyPhotoAsset::getId);
        return lqw;
    }

    @Override
    public Boolean insertByBo(YyPhotoAssetBo bo) {
        YyPhotoAsset add = BeanUtil.toBean(bo, YyPhotoAsset.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(YyPhotoAssetBo bo) {
        YyPhotoAsset update = BeanUtil.toBean(bo, YyPhotoAsset.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(YyPhotoAsset entity) {
        // 预留唯一性、渠道授权、订单状态流转等业务校验。
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<YyPhotoAsset> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }
}
