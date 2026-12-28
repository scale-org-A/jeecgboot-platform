package org.jeecg.modules.iot.controller;

import com.alibaba.fastjson2.JSONObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.config.ThingsBoardConfig;
import org.jeecg.modules.iot.service.impl.ThingsBoardApiClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * IoT 仪表盘 Controller
 *
 * 【设计说明】
 * 本 Controller 提供 ThingsBoard 仪表盘相关的前端集成接口，包括：
 * 1. 获取仪表盘嵌入 URL（含 Token 注入，实现免登录访问）
 * 2. 获取 ThingsBoard 中的仪表盘列表
 * 3. 获取仪表盘中的设备列表
 *
 * 【iframe 嵌入原理】
 * ThingsBoard 仪表盘可以通过 iframe 嵌入到第三方页面中。
 * 为了实现免登录访问，有两种方式：
 * 方式一：使用 Public Dashboard（公共仪表盘，无需认证）
 * 方式二：通过 JWT Token 注入（本方案采用此方式）
 *   - 后端获取有效的 JWT Token
 *   - 前端在 iframe URL 中通过参数传递 Token
 *   - ThingsBoard 验证 Token 后直接展示仪表盘
 *
 * 【安全说明】
 * - Token 由后端统一管理，前端不直接存储 TB 凭据
 * - Token 有过期时间，前端定期调用本接口刷新
 * - 生产环境建议配置 HTTPS 防止 Token 泄露
 */
@Slf4j
@Tag(name = "IoT 仪表盘管理")
@RestController
@RequestMapping("/iot/dashboard")
public class IotDashboardController {

    @Autowired
    private ThingsBoardApiClient tbApiClient;

    @Autowired
    private ThingsBoardConfig tbConfig;

    /**
     * 获取仪表盘嵌入 URL
     *
     * 返回包含 JWT Token 的完整 iframe URL，前端可直接用于 iframe 的 src 属性。
     *
     * 请求示例：GET /iot/dashboard/embedUrl?dashboardId=xxx
     *
     * 返回示例：
     * {
     *   "url": "http://localhost:9090/dashboard/xxx?accessToken=eyJ...",
     *   "expiresIn": 3600
     * }
     */
    @Operation(summary = "获取仪表盘嵌入 URL", description = "返回含 Token 的 iframe URL，实现免登录嵌入")
    @GetMapping(value = "/embedUrl")
    public Result<Map<String, Object>> getEmbedUrl(@RequestParam(name = "dashboardId") String dashboardId) {
        try {
            // 获取有效的 JWT Token
            String token = tbApiClient.getValidToken();

            // 构造 iframe URL
            // 注意：ThingsBoard 3.x 支持通过 accessToken 参数传递 Token
            String tbHost = getTbHostFromConfig();
            String embedUrl = tbHost + "/dashboard/" + dashboardId + "?accessToken=" + token;

            Map<String, Object> result = new HashMap<>();
            result.put("url", embedUrl);
            result.put("dashboardId", dashboardId);
            result.put("expiresIn", 3600); // Token 有效期（秒）

            return Result.OK(result);
        } catch (Exception e) {
            log.error("获取仪表盘嵌入 URL 失败", e);
            return Result.error("获取仪表盘 URL 失败: " + e.getMessage());
        }
    }

    /**
     * 获取 ThingsBoard 中的仪表盘列表
     *
     * API: GET /api/tenant/dashboards?pageSize=10&page=0
     *
     * 返回 TB 租户下所有仪表盘的摘要信息（ID、标题、图片等）。
     */
    @Operation(summary = "获取仪表盘列表", description = "从 ThingsBoard 获取当前租户的仪表盘列表")
    @GetMapping(value = "/list")
    public Result<Object> getDashboardList(
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "page", defaultValue = "0") Integer page) {
        try {
            JSONObject result = tbApiClient.getDashboardList(pageSize, page);
            return Result.OK(result);
        } catch (Exception e) {
            log.error("获取仪表盘列表失败", e);
            return Result.error("获取仪表盘列表失败: " + e.getMessage());
        }
    }

    /**
     * 刷新 ThingsBoard JWT Token
     *
     * 前端可定期调用此接口获取新 Token，用于刷新 iframe 或 API 调用。
     */
    @Operation(summary = "刷新 TB Token", description = "获取新的 ThingsBoard JWT Token")
    @PostMapping(value = "/refreshToken")
    public Result<Map<String, String>> refreshToken() {
        try {
            String token = tbApiClient.getValidToken();
            Map<String, String> result = new HashMap<>();
            result.put("token", token);
            return Result.OK(result);
        } catch (Exception e) {
            log.error("Token 刷新失败", e);
            return Result.error("Token 刷新失败: " + e.getMessage());
        }
    }

    /**
     * 从配置中获取 ThingsBoard 主机地址
     *
     * 注意：实际项目中应通过 @Autowired ThingsBoardConfig 注入获取，
     * 这里为了简化代码直接读取。生产环境请使用注入方式。
     */
    private String getTbHostFromConfig() {
        return tbConfig.getHost();
    }
}
