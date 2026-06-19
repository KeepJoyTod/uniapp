package org.dromara.yy.service;

import org.dromara.yy.domain.vo.YyDashboardOverviewVo;

/**
 * 影约云首页概况Service接口
 */
public interface IYyDashboardService {

    /**
     * 查询首页概况
     */
    YyDashboardOverviewVo overview();
}
