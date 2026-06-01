package org.dromara.yy.channel.douyin;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.dromara.yy.domain.vo.YyChannelApiResultVo;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 抖音开放平台 HTTP 客户端。
 */
public class DouyinOpenApiClient {

    public static final String DEFAULT_BASE_URL = "https://open.douyin.com";
    public static final String CLIENT_TOKEN_PATH = "/oauth/client_token/";
    public static final String SERVICE_STATUS_PATH = "/aweme/v2/creator/service_market/user/service/status";
    public static final String PURCHASE_LIST_PATH = "/market/service/user/purchase/list/";

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String baseUrl;

    public DouyinOpenApiClient(ObjectMapper objectMapper, String baseUrl) {
        this.objectMapper = objectMapper;
        this.baseUrl = blankToDefault(baseUrl, DEFAULT_BASE_URL);
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    }

    public YyChannelApiResultVo clientToken(String clientKey, String clientSecret) {
        YyChannelApiResultVo result = baseResult("client_token", CLIENT_TOKEN_PATH);
        try {
            Map<String, String> body = new LinkedHashMap<>();
            body.put("client_key", clientKey);
            body.put("client_secret", clientSecret);
            body.put("grant_type", "client_credential");

            HttpRequest request = HttpRequest.newBuilder()
                .uri(uri(CLIENT_TOKEN_PATH))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body), StandardCharsets.UTF_8))
                .build();
            return execute(result, request, "POST client_token，client_secret 已脱敏");
        } catch (Exception ex) {
            return fail(result, "生成 client_token 请求失败: " + ex.getMessage());
        }
    }

    public YyChannelApiResultVo serviceStatus(String clientToken, String openId, String serviceId, String serviceModeId) {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("open_id", openId);
        params.put("service_id", serviceId);
        params.put("service_mode_id", serviceModeId);
        return getWithToken("service_status", SERVICE_STATUS_PATH, clientToken, params);
    }

    public YyChannelApiResultVo purchaseList(String clientToken, String openId, String serviceId, String serviceModeId) {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("open_id", openId);
        params.put("service_id", serviceId);
        params.put("service_mode_id", serviceModeId);
        return getWithToken("purchase_list", PURCHASE_LIST_PATH, clientToken, params);
    }

    public String extractClientAccessToken(String rawResponse) {
        if (rawResponse == null || rawResponse.isBlank()) {
            return "";
        }
        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            String direct = firstText(root, "client_access_token", "access_token");
            return direct == null ? "" : direct;
        } catch (Exception ignored) {
            return "";
        }
    }

    private YyChannelApiResultVo getWithToken(String apiName, String path, String clientToken, Map<String, String> params) {
        YyChannelApiResultVo result = baseResult(apiName, path);
        try {
            URI uri = uri(path + "?" + toQuery(params));
            HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(20))
                .header("access-token", clientToken)
                .GET()
                .build();
            return execute(result, request, "GET " + path + "，access-token 已脱敏");
        } catch (Exception ex) {
            return fail(result, apiName + " 请求失败: " + ex.getMessage());
        }
    }

    private YyChannelApiResultVo execute(YyChannelApiResultVo result, HttpRequest request, String requestSummary)
        throws IOException, InterruptedException {
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        result.setRequestSummary(requestSummary);
        result.setRawResponse(response.body());
        result.setSuccess(response.statusCode() >= 200 && response.statusCode() < 300 && isOpenApiSuccess(response.body()));
        result.setMessage(result.getSuccess() ? "接口请求成功" : "接口已返回，请检查 rawResponse 中的 err_no/code/message");
        return result;
    }

    private boolean isOpenApiSuccess(String rawResponse) {
        if (rawResponse == null || rawResponse.isBlank()) {
            return false;
        }
        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            JsonNode errNo = root.findValue("err_no");
            JsonNode code = root.findValue("code");
            if (errNo != null && errNo.asInt(-1) != 0) {
                return false;
            }
            return code == null || code.asInt(0) == 0;
        } catch (Exception ignored) {
            return false;
        }
    }

    private YyChannelApiResultVo baseResult(String apiName, String path) {
        YyChannelApiResultVo result = new YyChannelApiResultVo();
        result.setChannelType("DOUYIN");
        result.setApiName(apiName);
        result.setEndpoint(baseUrl + path);
        result.setSuccess(false);
        return result;
    }

    private YyChannelApiResultVo fail(YyChannelApiResultVo result, String message) {
        result.setSuccess(false);
        result.setMessage(message);
        return result;
    }

    private URI uri(String path) {
        return URI.create(baseUrl + path);
    }

    private static String toQuery(Map<String, String> params) {
        StringBuilder query = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (query.length() > 0) {
                query.append('&');
            }
            query.append(encode(entry.getKey())).append('=').append(encode(entry.getValue()));
        }
        return query.toString();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    private static String blankToDefault(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private static String firstText(JsonNode node, String... fieldNames) {
        if (node == null || node.isNull()) {
            return null;
        }
        for (String fieldName : fieldNames) {
            JsonNode value = node.findValue(fieldName);
            if (value != null && value.isValueNode()) {
                return value.asText();
            }
        }
        return null;
    }
}
