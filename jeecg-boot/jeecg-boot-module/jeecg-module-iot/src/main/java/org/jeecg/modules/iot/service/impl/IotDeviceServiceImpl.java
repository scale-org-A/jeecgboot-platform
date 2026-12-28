package org.jeecg.modules.iot.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.iot.entity.IotDevice;
import org.jeecg.modules.iot.mapper.IotDeviceMapper;
import org.jeecg.modules.iot.service.IIotDeviceService;
import org.jeecg.modules.iot.vo.DeviceSyncVO;
import org.jeecg.modules.iot.vo.TelemetryDataVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * IoT 设备服务实现类
 *
 * 【核心设计 - 双写同步机制】
 * 本类实现了 JeecgBoot 本地数据库与 ThingsBoard 平台之间的设备数据双写同步：
 *
 * 创建流程：
 *   1. 在本地 MySQL 数据库插入设备元数据（名称、类型、位置等）
 *   2. 调用 ThingsBoard REST API 在 TB 平台创建同名设备
 *   3. 将 TB 返回的设备 ID（tbDeviceId）回写到本地记录
 *   4. 更新同步状态为"已同步"
 *
 * 删除流程：
 *   1. 调用 ThingsBoard REST API 删除 TB 平台中的设备
 *   2. 在本地数据库执行逻辑删除（del_flag = 1）
 *
 * 查询流程：
 *   - 设备列表从本地数据库查询（快速响应）
 *   - 遥测数据/属性从 ThingsBoard 实时获取（保证数据新鲜度）
 *
 * 【异常处理】
 * - 如果 ThingsBoard 不可用，本地操作仍然成功，syncStatus 标记为未同步
 * - 提供 syncAllUnsyncedDevices() 方法用于网络恢复后批量补偿同步
 */
@Slf4j
@Service
public class IotDeviceServiceImpl extends ServiceImpl<IotDeviceMapper, IotDevice>
        implements IIotDeviceService {

    @Autowired
    private ThingsBoardApiClient tbApiClient;

    // ========================================================================
    // 设备创建（双写）
    // ========================================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public IotDevice createDeviceWithSync(DeviceSyncVO syncVO) {
        // 1. 构建本地设备实体
        IotDevice device = new IotDevice();
        device.setName(syncVO.getName());
        device.setType(syncVO.getType());
        device.setLabel(syncVO.getLabel());
        device.setLocation(syncVO.getLocation());
        device.setOwner(syncVO.getOwner());
        device.setDescription(syncVO.getDescription());
        device.setStatus(0); // 初始状态：离线
        device.setSyncStatus(0); // 初始同步状态：未同步

        // 2. 插入本地数据库
        this.save(device);
        log.info("本地设备记录已创建: id={}, name={}", device.getId(), device.getName());

        // 3. 同步到 ThingsBoard（如果启用）
        if (Boolean.TRUE.equals(syncVO.getSyncToTB())) {
            try {
                syncDeviceToThingsBoard(device);
            } catch (Exception e) {
                log.warn("设备同步到 ThingsBoard 失败（本地记录已创建）: name={}, error={}",
                        device.getName(), e.getMessage());
                // 不抛出异常，本地记录已保存，后续可手动补偿同步
            }
        }

        return device;
    }

    // ========================================================================
    // 设备更新（双写）
    // ========================================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public IotDevice updateDeviceWithSync(DeviceSyncVO syncVO) {
        // 1. 查询本地设备记录
        IotDevice device = this.getById(syncVO.getId());
        if (device == null) {
            throw new RuntimeException("设备不存在: id=" + syncVO.getId());
        }

        // 2. 更新本地字段
        device.setName(syncVO.getName());
        device.setType(syncVO.getType());
        device.setLabel(syncVO.getLabel());
        device.setLocation(syncVO.getLocation());
        device.setOwner(syncVO.getOwner());
        device.setDescription(syncVO.getDescription());
        this.updateById(device);

        // 3. 如果已同步到 TB，同时更新 TB 中的设备属性
        if (device.getSyncStatus() != null && device.getSyncStatus() == 1
                && device.getTbDeviceId() != null) {
            try {
                Map<String, Object> attributes = new HashMap<>();
                attributes.put("location", syncVO.getLocation());
                attributes.put("owner", syncVO.getOwner());
                attributes.put("label", syncVO.getLabel());
                tbApiClient.updateDeviceAttributes(device.getTbDeviceId(), attributes);
                log.info("ThingsBoard 设备属性已更新: tbDeviceId={}", device.getTbDeviceId());
            } catch (Exception e) {
                log.warn("更新 ThingsBoard 设备属性失败: {}", e.getMessage());
            }
        }

        return device;
    }

    // ========================================================================
    // 设备删除（双写）
    // ========================================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDeviceWithSync(String id) {
        IotDevice device = this.getById(id);
        if (device == null) {
            throw new RuntimeException("设备不存在: id=" + id);
        }

        // 1. 如果已同步到 TB，先删除 TB 中的设备
        if (device.getSyncStatus() != null && device.getSyncStatus() == 1
                && device.getTbDeviceId() != null) {
            try {
                tbApiClient.deleteDevice(device.getTbDeviceId());
                log.info("ThingsBoard 设备已删除: tbDeviceId={}", device.getTbDeviceId());
            } catch (Exception e) {
                log.warn("删除 ThingsBoard 设备失败（本地仍会删除）: {}", e.getMessage());
            }
        }

        // 2. 本地逻辑删除
        this.removeById(id);
        log.info("本地设备记录已删除: id={}", id);
    }

    // ========================================================================
    // 批量同步
    // ========================================================================

    @Override
    public int syncAllUnsyncedDevices() {
        // 查询所有未同步的设备
        List<IotDevice> unsyncedDevices = this.list(
                new LambdaQueryWrapper<IotDevice>()
                        .eq(IotDevice::getSyncStatus, 0)
                        .eq(IotDevice::getDelFlag, 0)
        );

        int successCount = 0;
        for (IotDevice device : unsyncedDevices) {
            try {
                syncDeviceToThingsBoard(device);
                successCount++;
            } catch (Exception e) {
                log.error("设备同步失败: name={}, error={}", device.getName(), e.getMessage());
            }
        }

        log.info("批量同步完成: 总计 {} 台, 成功 {} 台", unsyncedDevices.size(), successCount);
        return successCount;
    }

    // ========================================================================
    // 遥测数据查询
    // ========================================================================

    @Override
    public TelemetryDataVO getDeviceTelemetry(String deviceId, String keys) {
        IotDevice device = this.getById(deviceId);
        if (device == null || device.getTbDeviceId() == null) {
            throw new RuntimeException("设备不存在或未同步到 ThingsBoard");
        }

        TelemetryDataVO vo = new TelemetryDataVO();
        vo.setDeviceName(device.getName());
        vo.setTbDeviceId(device.getTbDeviceId());

        // 从 ThingsBoard 获取遥测数据
        JSONObject telemetryJson = tbApiClient.getTelemetryData(device.getTbDeviceId(), keys);

        // 解析 TB 响应格式：{"temperature": [{"ts": 123, "value": 25.5}], ...}
        Map<String, List<TelemetryDataVO.TelemetryPoint>> dataMap = new LinkedHashMap<>();
        List<String> keyList = new ArrayList<>();

        for (String key : telemetryJson.keySet()) {
            keyList.add(key);
            JSONArray pointsArray = telemetryJson.getJSONArray(key);
            List<TelemetryDataVO.TelemetryPoint> points = new ArrayList<>();

            if (pointsArray != null) {
                for (int i = 0; i < pointsArray.size(); i++) {
                    JSONObject point = pointsArray.getJSONObject(i);
                    TelemetryDataVO.TelemetryPoint tp = new TelemetryDataVO.TelemetryPoint();
                    tp.setTs(point.getLong("ts"));
                    tp.setValue(point.get("value"));
                    points.add(tp);
                }
            }
            dataMap.put(key, points);
        }

        vo.setKeys(keyList);
        vo.setData(dataMap);
        return vo;
    }

    // ========================================================================
    // 属性管理
    // ========================================================================

    @Override
    public Map<String, Object> getDeviceAttributes(String deviceId, String keys) {
        IotDevice device = this.getById(deviceId);
        if (device == null || device.getTbDeviceId() == null) {
            throw new RuntimeException("设备不存在或未同步到 ThingsBoard");
        }

        JSONObject attrJson = tbApiClient.getDeviceAttributes(device.getTbDeviceId(), keys);
        return attrJson.toJavaObject(Map.class);
    }

    @Override
    public void updateDeviceAttributes(String deviceId, Map<String, Object> attributes) {
        IotDevice device = this.getById(deviceId);
        if (device == null || device.getTbDeviceId() == null) {
            throw new RuntimeException("设备不存在或未同步到 ThingsBoard");
        }

        tbApiClient.updateDeviceAttributes(device.getTbDeviceId(), attributes);
    }

    // ========================================================================
    // 私有方法：将本地设备同步到 ThingsBoard
    // ========================================================================

    /**
     * 在 ThingsBoard 中创建设备，并将返回的 tbDeviceId 回写到本地记录
     */
    private void syncDeviceToThingsBoard(IotDevice device) {
        // 调用 TB API 创建设备
        JSONObject tbDevice = tbApiClient.createDevice(
                device.getName(),
                device.getType(),
                device.getLabel()
        );

        // 提取 TB 设备 ID（TB 返回格式：{"id": {"entityType": "DEVICE", "id": "uuid"}}）
        JSONObject idObj = tbDevice.getJSONObject("id");
        String tbDeviceId = idObj != null ? idObj.getString("id") : tbDevice.getString("id");

        // 回写 TB 关联信息到本地数据库
        device.setTbDeviceId(tbDeviceId);
        device.setTbDeviceName(device.getName());
        device.setTbDeviceType(device.getType());
        device.setSyncStatus(1); // 标记为已同步
        this.updateById(device);

        // 同步设备属性到 TB
        Map<String, Object> attributes = new HashMap<>();
        if (device.getLocation() != null) attributes.put("location", device.getLocation());
        if (device.getOwner() != null) attributes.put("owner", device.getOwner());
        if (device.getDescription() != null) attributes.put("description", device.getDescription());
        if (!attributes.isEmpty()) {
            tbApiClient.updateDeviceAttributes(tbDeviceId, attributes);
        }

        log.info("设备已成功同步到 ThingsBoard: name={}, tbDeviceId={}", device.getName(), tbDeviceId);
    }
}

