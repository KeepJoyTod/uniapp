package org.dromara.yy.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.yy.domain.YyChannelPlugin;
import org.dromara.yy.domain.YyOrder;
import org.dromara.yy.domain.YyPhotoAsset;
import org.dromara.yy.domain.YyStore;
import org.dromara.yy.domain.vo.YyDashboardOverviewVo;
import org.dromara.yy.mapper.YyChannelPluginMapper;
import org.dromara.yy.mapper.YyOrderMapper;
import org.dromara.yy.mapper.YyPhotoAlbumMapper;
import org.dromara.yy.mapper.YyPhotoAssetMapper;
import org.dromara.yy.mapper.YyStoreMapper;
import org.dromara.yy.service.IYyDashboardService;
import org.springframework.stereotype.Service;

/**
 * 影约云首页概况Service业务层处理
 */
@RequiredArgsConstructor
@Service
public class YyDashboardServiceImpl implements IYyDashboardService {

    private final YyStoreMapper storeMapper;
    private final YyOrderMapper orderMapper;
    private final YyPhotoAlbumMapper photoAlbumMapper;
    private final YyPhotoAssetMapper photoAssetMapper;
    private final YyChannelPluginMapper channelPluginMapper;

    @Override
    public YyDashboardOverviewVo overview() {
        YyDashboardOverviewVo overview = new YyDashboardOverviewVo();
        overview.setStoreTotal(storeMapper.selectCount(Wrappers.lambdaQuery(YyStore.class)));
        overview.setBusinessStoreTotal(storeMapper.selectCount(
            Wrappers.lambdaQuery(YyStore.class).eq(YyStore::getStatus, "0")));
        overview.setOrderTotal(orderMapper.selectCount(Wrappers.lambdaQuery(YyOrder.class)));
        overview.setPendingOrderTotal(orderMapper.selectCount(
            Wrappers.lambdaQuery(YyOrder.class).eq(YyOrder::getStatus, "PENDING")));
        overview.setArrivedOrderTotal(orderMapper.selectCount(
            Wrappers.lambdaQuery(YyOrder.class).eq(YyOrder::getStatus, "ARRIVED")));
        overview.setCompletedOrderTotal(orderMapper.selectCount(
            Wrappers.lambdaQuery(YyOrder.class).eq(YyOrder::getStatus, "COMPLETED")));
        overview.setAlbumTotal(photoAlbumMapper.selectCount(Wrappers.lambdaQuery()));
        overview.setSelectedAssetTotal(photoAssetMapper.selectCount(
            Wrappers.lambdaQuery(YyPhotoAsset.class).eq(YyPhotoAsset::getIsSelected, "1")));
        overview.setChannelPluginTotal(channelPluginMapper.selectCount(Wrappers.lambdaQuery(YyChannelPlugin.class)));
        overview.setUnopenedChannelPluginTotal(channelPluginMapper.selectCount(
            Wrappers.lambdaQuery(YyChannelPlugin.class).eq(YyChannelPlugin::getAuthStatus, "UNOPENED")));
        return overview;
    }
}
