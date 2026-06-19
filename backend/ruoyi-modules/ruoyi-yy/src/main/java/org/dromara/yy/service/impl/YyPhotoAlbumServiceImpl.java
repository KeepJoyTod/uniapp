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
import org.dromara.yy.domain.YyPhotoAlbum;
import org.dromara.yy.domain.bo.YyPhotoAlbumBo;
import org.dromara.yy.domain.vo.YyPhotoAlbumVo;
import org.dromara.yy.mapper.YyPhotoAlbumMapper;
import org.dromara.yy.service.IYyPhotoAlbumService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 影约云相册Service业务层处理
 */
@RequiredArgsConstructor
@Service
public class YyPhotoAlbumServiceImpl implements IYyPhotoAlbumService {

    private final YyPhotoAlbumMapper baseMapper;

    @Override
    public YyPhotoAlbumVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<YyPhotoAlbumVo> queryPageList(YyPhotoAlbumBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<YyPhotoAlbum> lqw = buildQueryWrapper(bo);
        Page<YyPhotoAlbumVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<YyPhotoAlbumVo> queryList(YyPhotoAlbumBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<YyPhotoAlbum> buildQueryWrapper(YyPhotoAlbumBo bo) {
        LambdaQueryWrapper<YyPhotoAlbum> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getStoreId() != null, YyPhotoAlbum::getStoreId, bo.getStoreId());
        lqw.eq(bo.getOrderId() != null, YyPhotoAlbum::getOrderId, bo.getOrderId());
        lqw.like(StringUtils.isNotBlank(bo.getAlbumName()), YyPhotoAlbum::getAlbumName, bo.getAlbumName());
        lqw.eq(StringUtils.isNotBlank(bo.getSelectionStatus()), YyPhotoAlbum::getSelectionStatus, bo.getSelectionStatus());
        lqw.orderByDesc(YyPhotoAlbum::getId);
        return lqw;
    }

    @Override
    public Boolean insertByBo(YyPhotoAlbumBo bo) {
        YyPhotoAlbum add = BeanUtil.toBean(bo, YyPhotoAlbum.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(YyPhotoAlbumBo bo) {
        YyPhotoAlbum update = BeanUtil.toBean(bo, YyPhotoAlbum.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(YyPhotoAlbum entity) {
        // 预留唯一性、渠道授权、订单状态流转等业务校验。
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<YyPhotoAlbum> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }
}
