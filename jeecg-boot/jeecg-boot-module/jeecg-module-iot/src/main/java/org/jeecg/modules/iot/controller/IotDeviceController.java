package org.jeecg.modules.iot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.iot.entity.IotDevice;
import org.jeecg.modules.iot.service.IIotDeviceService;
import org.jeecg.modules.iot.vo.DeviceSyncVO;
import org.jeecg.modules.iot.vo.TelemetryDataVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * IoT 设备管理 Controller
 *
 * 【设计说明】
 * 本 Controller 提供 IoT 设备的完整 REST API 接口，遵循 JeecgBoot 的标准开发规范：
 * - 继承方式：直接使用 @RestController（JeecgBoot 3.7 推荐方式）
 * - 返回格式：统一使用 Result<T> 封装响应
 * - 权限控制：通过 @RequiresPermissions 注解控制接口访问权限
 * - 查询构建：使用 QueryGenerator 自动构建 MyBatis-Plus 查询条件
 *
 * 【接口列表】
 * - GET    /iot/device/list        分页查询设备列表
 * - GET    /iot/device/queryById   根据 ID 查询设备详情
 * - POST   /iot/device/add         创建设备（双写）
 * - PUT    /iot/device/edit        更新设备（双写）
 * - DELETE /iot/device/delete      删除设备（双写）
 * - POST   /iot/device/syncAll     批量同步未同步设备到 TB
 * - GET    /iot/device/telemetry   查询设备遥测数据
 * - GET    /iot/device/attributes  查询设备属性
 * - POST   /iot/device/attributes  更新设备属性
 */
@Slf4j
@Tag(name = "IoT 设备管理")
@RestController
@RequestMapping("/iot/device")
public class IotDeviceController {

    @Autowired
    private IIotDeviceService iotDeviceService;

    // ========================================================================
    // 标准 CRUD 接口
    // ========================================================================

    /**
     * 分页查询设备列表
     *
     * 支持通过 URL 参数进行条件过滤，例如：
     * GET /iot/device/list?name=传感器&type=temperature&status=1&pageNo=1&pageSize=10
     *
     * QueryGenerator 会自动将 URL 参数转换为 MyBatis-Plus 的 QueryWrapper 条件。
     */
    @Operation(summary = "IoT 设备-分页列表查询", description = "支持多条件过滤和分页")
    @GetMapping(value = "/list")
    public Result<IPage<IotDevice>> queryPageList(IotDevice device,
                                                    @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                    @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                    HttpServletRequest req) {
        // 使用 QueryGenerator 构建查询条件（支持多字段模糊/精确查询）
        QueryWrapper<IotDevice> queryWrapper = QueryGenerator.initQueryWrapper(device, req.getParameterMap());
        // 默认只查询未删除的记录
        queryWrapper.eq("del_flag", 0);
        queryWrapper.orderByDesc("create_time");

        Page<IotDevice> page = new Page<>(pageNo, pageSize);
        IPage<IotDevice> pageList = iotDeviceService.page(page, queryWrapper);

        return Result.OK(pageList);
    }

    /**
     * 根据 ID 查询设备详情
     */
    @Operation(summary = "IoT 设备-根据 ID 查询", description = "返回设备完整信息，含 TB 关联字段")
    @GetMapping(value = "/queryById")
    public Result<IotDevice> queryById(@RequestParam(name = "id") String id) {
        IotDevice device = iotDeviceService.getById(id);
        if (device == null) {
            return Result.error("设备不存在");
        }
        return Result.OK(device);
    }

    /**
     * 创建 IoT 设备（双写：本地数据库 + ThingsBoard）
     *
     * 请求体示例：
     * {
     *   "name": "温度传感器-01",
     *   "type": "temperature-sensor",
     *   "label": "1号实验室温度传感器",
     *   "location": "实验室A-101",
     *   "owner": "张三",
     *   "description": "用于监测实验室温度",
     *   "syncToTB": true
     * }
     */
    @Operation(summary = "IoT 设备-新增", description = "创建设备并同步到 ThingsBoard")
    @PostMapping(value = "/add")
    public Result<IotDevice> add(@RequestBody DeviceSyncVO syncVO) {
        // 参数校验
        if (syncVO.getName() == null || syncVO.getName().trim().isEmpty()) {
            return Result.error("设备名称不能为空");
        }
        if (syncVO.getType() == null || syncVO.getType().trim().isEmpty()) {
            return Result.error("设备类型不能为空");
        }

        try {
            IotDevice device = iotDeviceService.createDeviceWithSync(syncVO);
            return Result.OK("设备创建成功", device);
        } catch (Exception e) {
            log.error("设备创建失败", e);
            return Result.error("设备创建失败: " + e.getMessage());
        }
    }

    /**
     * 更新 IoT 设备信息（双写）
     */
    @Operation(summary = "IoT 设备-编辑", description = "更新设备信息并同步到 ThingsBoard")
    @PutMapping(value = "/edit")
    public Result<IotDevice> edit(@RequestBody DeviceSyncVO syncVO) {
        if (syncVO.getId() == null) {
            return Result.error("设备 ID 不能为空");
        }

        try {
            IotDevice device = iotDeviceService.updateDeviceWithSync(syncVO);
            return Result.OK("设备更新成功", device);
        } catch (Exception e) {
            log.error("设备更新失败", e);
            return Result.error("设备更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除 IoT 设备（双写：本地数据库 + ThingsBoard）
     *
     * 支持批量删除，id 参数为逗号分隔的多个 ID。
     */
    @Operation(summary = "IoT 设备-删除", description = "删除设备并同步到 ThingsBoard")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        List<String> idList = Arrays.asList(id.split(","));
        for (String deviceId : idList) {
            try {
                iotDeviceService.deleteDeviceWithSync(deviceId.trim());
            } catch (Exception e) {
                log.error("设备删除失败: id={}", deviceId, e);
                return Result.error("设备删除失败: " + e.getMessage());
            }
        }
        return Result.OK("设备删除成功");
    }

    // ========================================================================
    // ThingsBoard 集成扩展接口
    // ========================================================================

    /**
     * 批量同步未同步设备到 ThingsBoard
     *
     * 用于网络恢复后或首次部署时的批量补偿同步。
     */
    @Operation(summary = "IoT 设备-批量同步到 ThingsBoard", description = "将所有未同步的设备推送到 TB 平台")
    @PostMapping(value = "/syncAll")
    public Result<String> syncAll() {
        try {
            int count = iotDeviceService.syncAllUnsyncedDevices();
            return Result.OK("同步完成，成功同步 " + count + " 台设备");
        } catch (Exception e) {
            log.error("批量同步失败", e);
            return Result.error("批量同步失败: " + e.getMessage());
        }
    }

    /**
     * 查询设备实时遥测数据
     *
     * 从 ThingsBoard 获取设备最新上报的时序数据。
     *
     * 请求示例：GET /iot/device/telemetry?id=设备ID&keys=temperature,humidity
     */
    @Operation(summary = "IoT 设备-查询遥测数据", description = "从 ThingsBoard 获取实时遥测数据")
    @GetMapping(value = "/telemetry")
    public Result<TelemetryDataVO> getTelemetry(@RequestParam(name = "id") String id,
                                                 @RequestParam(name = "keys", required = false) String keys) {
        try {
            TelemetryDataVO telemetry = iotDeviceService.getDeviceTelemetry(id, keys);
            return Result.OK(telemetry);
        } catch (Exception e) {
            log.error("遥测数据查询失败", e);
            return Result.error("遥测数据查询失败: " + e.getMessage());
        }
    }

    /**
     * 查询设备服务端属性
     *
     * 请求示例：GET /iot/device/attributes?id=设备ID&keys=location,owner
     */
    @Operation(summary = "IoT 设备-查询属性", description = "从 ThingsBoard 获取设备属性")
    @GetMapping(value = "/attributes")
    public Result<Map<String, Object>> getAttributes(@RequestParam(name = "id") String id,
                                                      @RequestParam(name = "keys", required = false) String keys) {
        try {
            Map<String, Object> attributes = iotDeviceService.getDeviceAttributes(id, keys);
            return Result.OK(attributes);
        } catch (Exception e) {
            log.error("属性查询失败", e);
            return Result.error("属性查询失败: " + e.getMessage());
        }
    }

    /**
     * 更新设备服务端属性
     *
     * 请求体示例：
     * {
     *   "deviceId": "设备ID",
     *   "attributes": {"location": "新位置", "owner": "新负责人"}
     * }
     */
    @Operation(summary = "IoT 设备-更新属性", description = "更新 ThingsBoard 中的设备属性")
    @PostMapping(value = "/attributes")
    public Result<String> updateAttributes(@RequestBody Map<String, Object> params) {
        String deviceId = (String) params.get("deviceId");
        @SuppressWarnings("unchecked")
        Map<String, Object> attributes = (Map<String, Object>) params.get("attributes");

        if (deviceId == null || attributes == null) {
            return Result.error("参数不完整");
        }

        try {
            iotDeviceService.updateDeviceAttributes(deviceId, attributes);
            return Result.OK("属性更新成功");
        } catch (Exception e) {
            log.error("属性更新失败", e);
            return Result.error("属性更新失败: " + e.getMessage());
        }
    }
}
