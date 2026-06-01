package org.dromara.yy.service;

import org.dromara.yy.domain.vo.YyPriorityFeatureVo;

import java.util.List;

/**
 * 影约云元数据服务
 */
public interface IYyMetaService {

    /**
     * 标红优先功能清单
     */
    List<YyPriorityFeatureVo> listPriorityFeatures();
}
