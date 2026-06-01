package org.dromara.yy.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.yy.domain.bo.YyPhotoAlbumBo;
import org.dromara.yy.domain.vo.YyPhotoAlbumVo;

import java.util.Collection;
import java.util.List;

/**
 * 影约云相册Service接口
 */
public interface IYyPhotoAlbumService {

    /**
     * 查询客片相册
     */
    YyPhotoAlbumVo queryById(Long id);

    /**
     * 分页查询客片相册
     */
    TableDataInfo<YyPhotoAlbumVo> queryPageList(YyPhotoAlbumBo bo, PageQuery pageQuery);

    /**
     * 查询客片相册列表
     */
    List<YyPhotoAlbumVo> queryList(YyPhotoAlbumBo bo);

    /**
     * 新增客片相册
     */
    Boolean insertByBo(YyPhotoAlbumBo bo);

    /**
     * 修改客片相册
     */
    Boolean updateByBo(YyPhotoAlbumBo bo);

    /**
     * 校验并批量删除客片相册
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
