package org.dromara.yy.channel.douyin;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.dromara.yy.channel.YyChannelAdapter;
import org.dromara.yy.domain.bo.YyChannelOrderQuery;
import org.dromara.yy.domain.vo.YyChannelOrderVo;
import org.dromara.yy.domain.vo.YyChannelWebhookResultVo;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 抖音服务市场平台应用类服务适配器占位实现
 */
@Component
public class DouyinChannelAdapter implements YyChannelAdapter {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String SERVICE_MARKET_ORDER_EVENT = "service_market_order";
    private static final Map<String, String> EVENT_STATUS_TEXT = Map.of(
        "1", "已支付",
        "2", "已接单",
        "3", "已确认实施",
        "4", "用户已确认",
        "5", "已取消"
    );
    private static final Map<String, String> LOCAL_STATUS_MAPPING = Map.of(
        "1", "PAID",
        "2", "ACCEPTED",
        "3", "IMPLEMENT_CONFIRMED",
        "4", "USER_CONFIRMED",
        "5", "CANCELED"
    );

    @Override
    public String channelType() {
        return "DOUYIN";
    }

    @Override
    public List<YyChannelOrderVo> searchList(YyChannelOrderQuery query) {
        YyChannelOrderVo order = orderDetail("DY-MOCK-ORDER");
        order.setCustomerName("抖音客户");
        order.setCustomerPhone("13800000000");
        return List.of(order);
    }

    @Override
    public YyChannelOrderVo orderDetail(String externalOrderId) {
        YyChannelOrderVo order = new YyChannelOrderVo();
        order.setChannelType(channelType());
        order.setExternalOrderId(externalOrderId);
        order.setExternalStatus("UNOPENED");
        order.setAmount(BigDecimal.ZERO);
        order.setSyncStatus("MOCK");
        order.setRawPayload("""
            {
              "integrationType": "SERVICE_MARKET_PLATFORM_APP",
              "message": "抖音服务市场平台应用未开通，当前为 adapter 占位数据",
              "token": "client_key/client_secret -> client_access_token",
              "requiredFields": ["client_key", "client_secret", "service_id", "service_mode_id", "open_id", "test_whitelist", "webhook_url"],
              "statusEndpoint": "GET /aweme/v2/creator/service_market/user/service/status",
              "purchaseListEndpoint": "GET /market/service/user/purchase/list/",
              "webhook": {
                "callback": "POST /yy/channel/DOUYIN/webhook",
                "event": "service_market_order",
                "permission": "market.service.user",
                "states": ["1 支付", "2 接单", "3 确认实施", "4 用户确认", "5 取消"]
              },
              "fallback": "如果确认是普通抖音电商店铺订单，再切换到电商开放平台订单接口"
            }
            """);
        return order;
    }

    @Override
    public YyChannelWebhookResultVo handleWebhook(String payload) {
        YyChannelWebhookResultVo result = new YyChannelWebhookResultVo();
        result.setChannelType(channelType());
        result.setRequiredPermission("market.service.user");
        result.setRawPayload(payload);

        if (payload == null || payload.isBlank()) {
            result.setEventName(SERVICE_MARKET_ORDER_EVENT);
            result.setProcessed(false);
            result.setMessage("抖音服务市场 webhook payload 为空");
            return result;
        }

        try {
            JsonNode root = OBJECT_MAPPER.readTree(payload);
            String eventName = firstText(root, "event", "event_type", "eventType", "msg_type", "type");
            String eventStatus = firstText(root, "event_status", "eventStatus", "order_status", "orderStatus", "status", "status_code", "state");
            String externalOrderId = firstText(root, "order_id", "orderId", "service_order_id", "serviceOrderId", "purchase_id", "purchaseId");

            result.setEventName(eventName == null ? SERVICE_MARKET_ORDER_EVENT : eventName);
            result.setEventStatus(toStatusText(eventStatus));
            result.setExternalOrderId(externalOrderId);
            result.setLocalStatus(LOCAL_STATUS_MAPPING.getOrDefault(eventStatus, "UNKNOWN"));
            result.setProcessed(SERVICE_MARKET_ORDER_EVENT.equalsIgnoreCase(result.getEventName()) || EVENT_STATUS_TEXT.containsKey(eventStatus));
            result.setMessage("已识别抖音服务市场订单事件；真实联调时需校验签名并落库到渠道订单映射与同步日志");
        } catch (Exception ex) {
            result.setEventName(SERVICE_MARKET_ORDER_EVENT);
            result.setProcessed(false);
            result.setMessage("抖音服务市场 webhook payload 解析失败: " + ex.getMessage());
        }
        return result;
    }

    private static String toStatusText(String eventStatus) {
        if (eventStatus == null || eventStatus.isBlank()) {
            return "UNKNOWN";
        }
        return EVENT_STATUS_TEXT.getOrDefault(eventStatus, eventStatus);
    }

    private static String firstText(JsonNode node, String... fieldNames) {
        if (node == null || node.isNull()) {
            return null;
        }
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                for (String fieldName : fieldNames) {
                    if (field.getKey().equalsIgnoreCase(fieldName)) {
                        JsonNode value = field.getValue();
                        return value.isValueNode() ? value.asText() : value.toString();
                    }
                }
            }
            fields = node.fields();
            while (fields.hasNext()) {
                String value = firstText(fields.next().getValue(), fieldNames);
                if (value != null) {
                    return value;
                }
            }
        }
        if (node.isArray()) {
            for (JsonNode item : node) {
                String value = firstText(item, fieldNames);
                if (value != null) {
                    return value;
                }
            }
        }
        return null;
    }
}
