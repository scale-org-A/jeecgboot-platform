package org.jeecg.modules.iot.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.config.ThingsBoardConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ThingsBoard REST API 客户端封装
 *
 * 【原理解释】
 * 本类封装了 ThingsBoard 平台的核心 REST API 调用，包括：
 * 1. 认证登录：通过用户名密码获取 JWT Token
 * 2. 设备管理：创建、查询、更新、删除设备
 * 3. 属性管理：读写设备的服务端属性（Server Attributes）
 * 4. 遥测数据：查询设备上报的时序遥测数据
 *
 * 【认证机制】
 * ThingsBoard REST API 采用 JWT（JSON Web Token）认证：
 * - 第一步：POST /api/auth/login 提交用户名密码，获取 JWT Token
 * - 第二步：后续所有 API 请求在 Header 中携带 X-Authorization: Bearer {token}
 * - Token 有过期时间，本类实现了 Token 缓存和自动刷新机制
 *
 * 【线程安全】
 * 使用 ConcurrentHashMap 存储 Token，支持多线程环境下的安全访问。
 */
@Slf4j
@Component
public class ThingsBoardApiClient {

    @Autowired
    private ThingsBoardConfig tbConfig;

    /** Spring RestTemplate，用于发送 HTTP 请求 */
    private final RestTemplate restTemplate = new RestTemplate();

    /** Token 缓存：key 固定为 "jwt"，value 为 Token 字符串 */
    private final Map<String, String> tokenCache = new ConcurrentHashMap<>();

    /** Token 获取时间戳，用于判断是否过期 */
    private volatile long tokenAcquireTime = 0;

    // ========================================================================
    // 认证相关方法
    // ========================================================================

    /**
     * 获取有效的 JWT Token（带缓存和自动刷新）
     *
     * 逻辑：
     * 1. 如果缓存中有 Token 且未过期，直接返回
     * 2. 如果 Token 过期或不存在，调用登录 API 重新获取
     *
     * @return JWT Token 字符串
     */
    public String getValidToken() {
        long now = System.currentTimeMillis();
        // 判断 Token 是否过期（缓存时间 + 有效期 < 当前时间）
        if (tokenCache.containsKey("jwt")
                && (now - tokenAcquireTime) < (tbConfig.getTokenExpire() * 1000L)) {
            return tokenCache.get("jwt");
        }

        // Token 过期或不存在，重新登录获取
        synchronized (this) {
            // 双重检查锁定，避免并发重复登录
            if (tokenCache.containsKey("jwt")
                    && (now - tokenAcquireTime) < (tbConfig.getTokenExpire() * 1000L)) {
                return tokenCache.get("jwt");
            }
            return refreshToken();
        }
    }

    /**
     * 调用 ThingsBoard 登录 API 获取新的 JWT Token
     *
     * API: POST /api/auth/login
     * 请求体: {"username": "...", "password": "..."}
     * 响应体: {"token": "eyJ...", "refreshToken": "..."}
     *
     * @return 新的 JWT Token
     */
    private String refreshToken() {
        String loginUrl = tbConfig.getHost() + "/api/auth/login";

        // 构造登录请求体
        Map<String, String> loginBody = new HashMap<>();
        loginBody.put("username", tbConfig.getUsername());
        loginBody.put("password", tbConfig.getPassword());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(loginBody, headers);

        try {
            log.info("正在登录 ThingsBoard: {}", tbConfig.getHost());
            ResponseEntity<String> response = restTemplate.exchange(
                    loginUrl, HttpMethod.POST, request, String.class);

            JSONObject result = JSON.parseObject(response.getBody());
            String token = result.getString("token");

            // 缓存 Token 并记录获取时间
            tokenCache.put("jwt", token);
            tokenAcquireTime = System.currentTimeMillis();

            log.info("ThingsBoard 登录成功，Token 已缓存，有效期 {} 秒", tbConfig.getTokenExpire());
            return token;
        } catch (Exception e) {
            log.error("ThingsBoard 登录失败: {}", e.getMessage(), e);
            throw new RuntimeException("无法连接 ThingsBoard 服务，请检查配置和网络", e);
        }
    }

    // ========================================================================
    // 设备管理 API
    // ========================================================================

    /**
     * 在 ThingsBoard 中创建设备
     *
     * API: POST /api/device
     * 请求体: {"name": "设备名称", "type": "设备类型", "label": "设备标签"}
     * 响应体: 设备完整信息（含 deviceId, createdTime 等）
     *
     * @param name  设备名称（唯一标识）
     * @param type  设备类型（如 "temperature-sensor"）
     * @param label 设备标签（可选，用于显示）
     * @return 创建后的设备 JSON 对象
     */
    public JSONObject createDevice(String name, String type, String label) {
        String url = tbConfig.getHost() + "/api/device";

        Map<String, String> body = new HashMap<>();
        body.put("name", name);
        body.put("type", type);
        if (label != null) {
            body.put("label", label);
        }

        JSONObject result = postWithAuth(url, body);
        log.info("ThingsBoard 设备创建成功: name={}, id={}", name, result.getString("id"));
        return result;
    }

    /**
     * 根据设备 ID 查询设备详情
     *
     * API: GET /api/device/{deviceId}
     *
     * @param deviceId ThingsBoard 设备 ID（UUID 格式）
     * @return 设备详情 JSON
     */
    public JSONObject getDeviceById(String deviceId) {
        String url = tbConfig.getHost() + "/api/device/" + deviceId;
        return getWithAuth(url);
    }

    /**
     * 根据设备名称查询设备
     *
     * API: GET /api/tenant/devices?deviceName={name}
     *
     * @param deviceName 设备名称
     * @return 设备 JSON 对象（未找到返回 null）
     */
    public JSONObject getDeviceByName(String deviceName) {
        String url = tbConfig.getHost() + "/api/tenant/devices?deviceName=" + deviceName;
        try {
            return getWithAuth(url);
        } catch (Exception e) {
            log.warn("设备未找到: {}", deviceName);
            return null;
        }
    }

    /**
     * 删除 ThingsBoard 中的设备
     *
     * API: DELETE /api/device/{deviceId}
     *
     * @param deviceId ThingsBoard 设备 ID
     */
    public void deleteDevice(String deviceId) {
        String url = tbConfig.getHost() + "/api/device/" + deviceId;
        deleteWithAuth(url);
        log.info("ThingsBoard 设备已删除: id={}", deviceId);
    }

    // ========================================================================
    // 属性管理 API
    // ========================================================================

    /**
     * 更新设备的服务端属性（Server Attributes）
     *
     * API: POST /api/plugins/telemetry/DEVICE/{deviceId}/attributes/SERVER_SCOPE
     * 请求体: {"key1": "value1", "key2": "value2"}
     *
     * 服务端属性是存储在 TB 服务端的键值对，不会随遥测数据一起存储，
     * 通常用于存储设备配置、状态等不频繁变化的数据。
     *
     * @param deviceId   设备 ID
     * @param attributes 属性键值对
     */
    public void updateDeviceAttributes(String deviceId, Map<String, Object> attributes) {
        String url = tbConfig.getHost() + "/api/plugins/telemetry/DEVICE/"
                + deviceId + "/attributes/SERVER_SCOPE";
        postWithAuth(url, attributes);
        log.info("设备属性已更新: deviceId={}, keys={}", deviceId, attributes.keySet());
    }

    /**
     * 获取设备的服务端属性
     *
     * API: GET /api/plugins/telemetry/DEVICE/{deviceId}/values/attributes?keys={keys}
     *
     * ThingsBoard 返回格式为 JSON 数组：
     * [{"key":"location","value":"实验室A-101","lastUpdateTs":123456}, ...]
     *
     * 本方法将数组格式转换为更易用的对象格式：
     * {"location":"实验室A-101", ...}
     *
     * @param deviceId 设备 ID
     * @param keys     属性键名列表（逗号分隔）
     * @return 属性值 JSON（键值对格式）
     */
    public JSONObject getDeviceAttributes(String deviceId, String keys) {
        String url = tbConfig.getHost() + "/api/plugins/telemetry/DEVICE/"
                + deviceId + "/values/attributes";
        if (keys != null && !keys.isEmpty()) {
            url += "?keys=" + keys;
        }

        // TB 返回 JSON 数组，需要转换为对象格式
        JSONArray attrArray = getWithAuthArray(url);
        JSONObject result = new JSONObject();
        if (attrArray != null) {
            for (int i = 0; i < attrArray.size(); i++) {
                JSONObject item = attrArray.getJSONObject(i);
                String key = item.getString("key");
                Object value = item.get("value");
                if (key != null) {
                    result.put(key, value);
                }
            }
        }
        return result;
    }

    /**
     * 获取租户仪表盘列表
     *
     * API: GET /api/tenant/dashboards?pageSize={pageSize}&page={page}
     *
     * @param pageSize 每页数量
     * @param page     页码（从 0 开始）
     * @return 仪表盘列表分页数据
     */
    public JSONObject getDashboardList(int pageSize, int page) {
        String url = tbConfig.getHost() + "/api/tenant/dashboards?pageSize="
                + pageSize + "&page=" + page;
        return getWithAuth(url);
    }

    // ========================================================================
    // 遥测数据 API
    // ========================================================================

    /**
     * 查询设备的遥测数据（时序数据）
     *
     * API: GET /api/plugins/telemetry/DEVICE/{deviceId}/values/timeseries?keys={keys}
     *
     * 遥测数据是设备按时间序列上报的测量值，如温度、湿度、电压等。
     * 每条数据包含时间戳和对应的测量值。
     *
     * @param deviceId 设备 ID
     * @param keys     遥测键名（如 "temperature,humidity"）
     * @return 遥测数据 JSON，格式如 {"temperature": [{"ts": 123456, "value": 25.5}]}
     */
    public JSONObject getTelemetryData(String deviceId, String keys) {
        String url = tbConfig.getHost() + "/api/plugins/telemetry/DEVICE/"
                + deviceId + "/values/timeseries?keys=" + keys;
        return getWithAuth(url);
    }

    /**
     * 查询指定时间范围的遥测数据
     *
     * API: GET /api/plugins/telemetry/DEVICE/{deviceId}/values/timeseries?keys={keys}&startTs={start}&endTs={end}
     *
     * @param deviceId 设备 ID
     * @param keys     遥测键名
     * @param startTs  起始时间戳（毫秒）
     * @param endTs    结束时间戳（毫秒）
     * @return 时间范围内的遥测数据
     */
    public JSONObject getTelemetryDataByTimeRange(String deviceId, String keys,
                                                    long startTs, long endTs) {
        String url = tbConfig.getHost() + "/api/plugins/telemetry/DEVICE/"
                + deviceId + "/values/timeseries?keys=" + keys
                + "&startTs=" + startTs + "&endTs=" + endTs;
        return getWithAuth(url);
    }

    // ========================================================================
    // HTTP 请求工具方法（带 JWT 认证）
    // ========================================================================

    /**
     * 发送带 JWT 认证的 GET 请求（返回 JSON 对象）
     */
    private JSONObject getWithAuth(String url) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Authorization", "Bearer " + getValidToken());
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, request, String.class);
        return JSON.parseObject(response.getBody());
    }

    /**
     * 发送带 JWT 认证的 GET 请求（返回 JSON 数组）
     * 用于处理 ThingsBoard 返回数组格式的接口（如属性查询）
     */
    private JSONArray getWithAuthArray(String url) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Authorization", "Bearer " + getValidToken());
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, request, String.class);
        return JSON.parseArray(response.getBody());
    }

    /**
     * 发送带 JWT 认证的 POST 请求
     */
    private JSONObject postWithAuth(String url, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Authorization", "Bearer " + getValidToken());
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Object> request = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.POST, request, String.class);

        // POST 请求可能返回空响应体（如属性更新）
        if (response.getBody() == null || response.getBody().isEmpty()) {
            return new JSONObject();
        }
        return JSON.parseObject(response.getBody());
    }

    /**
     * 发送带 JWT 认证的 DELETE 请求
     */
    private void deleteWithAuth(String url) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Authorization", "Bearer " + getValidToken());
        HttpEntity<Void> request = new HttpEntity<>(headers);

        restTemplate.exchange(url, HttpMethod.DELETE, request, String.class);
    }
}

