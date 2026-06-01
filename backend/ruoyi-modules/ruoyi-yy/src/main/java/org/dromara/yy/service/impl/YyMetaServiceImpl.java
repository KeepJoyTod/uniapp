package org.dromara.yy.service.impl;

import org.dromara.yy.domain.vo.YyPriorityFeatureVo;
import org.dromara.yy.service.IYyMetaService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 影约云元数据服务实现
 */
@Service
public class YyMetaServiceImpl implements IYyMetaService {

    private static final List<YyPriorityFeatureVo> PRIORITY_FEATURES = List.of(
        new YyPriorityFeatureVo(
            "B-029",
            "预约订单",
            "预约订单列表",
            "P0-1",
            "优先开发",
            "订单列表、来源筛选、状态流转、导出与明细",
            "src/views/yy/order/index.vue",
            "先补可筛选的订单主列表"
        ),
        new YyPriorityFeatureVo(
            "B-002",
            "首页看板",
            "预约概况",
            "P0-2",
            "优先开发",
            "订单状态、时段工位、趋势聚合",
            "src/views/yy/dashboard/index.vue",
            "先做聚合看板"
        ),
        new YyPriorityFeatureVo(
            "B-008",
            "门店管理",
            "门店卡片",
            "P0-3",
            "优先开发",
            "门店状态、本月订单、待服务单、地址资料",
            "src/views/yy/store/index.vue",
            "先做门店 CRUD + 卡片指标"
        ),
        new YyPriorityFeatureVo(
            "B-022",
            "产品配置",
            "在线选片配置",
            "P0-4",
            "优先开发",
            "选片单价、入册产品、渠道产品映射",
            "src/views/yy/product/index.vue",
            "并入产品管理一起交付"
        ),
        new YyPriorityFeatureVo(
            "C-020",
            "底片/选片",
            "底片列表",
            "P0-5",
            "优先开发",
            "相册、底片、选片状态、公开分享入口",
            "src/views/yy/photo/index.vue",
            "后台先可管理客片与底片"
        ),
        new YyPriorityFeatureVo(
            "B-026",
            "渠道插件",
            "抖音产品",
            "P0-6",
            "优先开发",
            "服务市场已购查询、购买明细、订单事件 webhook、同步日志",
            "src/views/yy/channel/douyin/index.vue",
            "先做服务市场平台应用插件骨架与 mock adapter"
        ),
        new YyPriorityFeatureVo(
            "B-027",
            "渠道插件",
            "美团产品",
            "P0-7",
            "优先开发",
            "未开通态、核销占位、商品映射、同步日志",
            "src/views/yy/channel/meituan/index.vue",
            "先做同一套插件抽象"
        ),
        new YyPriorityFeatureVo(
            "B-030",
            "微信生态",
            "公众号通知 / 小程序预约",
            "P1-1",
            "接口预留",
            "公众号通知、H5/小程序预约、微信支付、企微客户联系",
            "src/views/yy/wechat/index.vue",
            "先做接口壳和配置页，真实 SDK 后接入"
        )
    );

    @Override
    public List<YyPriorityFeatureVo> listPriorityFeatures() {
        return PRIORITY_FEATURES;
    }
}
