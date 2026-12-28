package org.jeecg.modules.iot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.iot.entity.IotDevice;
import org.jeecg.modules.iot.vo.DeviceSyncVO;
import org.jeecg.modules.iot.vo.TelemetryDataVO;

import java.util.List;
import java.util.Map;

/**
 * IoT 设备服务接口
 *
 * 【设计说明】
 * 继承 MyBatis-Plus 的 IService，获得标准 CRUD 服务能力。
 * 同时定义 IoT 特有的业务方法，如设备同步、遥测数据查询等。
 */
public interface IIotDeviceService extends IService<IotDevice> {

    /**
     * 创建 IoT 设备（双写：本地数据库 + ThingsBoard）
     *
     * 流程：
     * 1. 在本地数据库插入设备元数据记录
     * 2. 调用 ThingsBoard API 在 TB 平台创建对应设备
     * 3. 将 TB 返回的设备 ID 回写到本地记录
     *
     * @param syncVO 设备同步请求对象（包含设备名称、类型、标签等）
     * @return 创建后的设备实体（含 tbDeviceId）
     */
    IotDevice createDeviceWithSync(DeviceSyncVO syncVO);

    /**
     * 更新 IoT 设备信息（双写）
     *
     * @param syncVO 设备更新请求对象
     * @return 更新后的设备实体
     */
    IotDevice updateDeviceWithSync(DeviceSyncVO syncVO);

    /**
     * 删除 IoT 设备（双写：本地数据库 + ThingsBoard）
     *
     * 流程：
     * 1. 调用 ThingsBoard API 删除 TB 平台中的设备
     * 2. 在本地数据库执行逻辑删除
     *
     * @param id 本地设备 ID
     */
    void deleteDeviceWithSync(String id);

    /**
     * 将本地未同步的设备批量同步到 ThingsBoard
     *
     * @return 同步成功的设备数量
     */
    int syncAllUnsyncedDevices();

    /**
     * 查询设备的实时遥测数据
     *
     * 从 ThingsBoard 平台获取设备最新上报的遥测数据。
     *
     * @param deviceId 本地设备 ID
     * @param keys     遥测键名（如 "temperature,humidity"），为空则获取所有
     * @return 遥测数据 VO
     */
    TelemetryDataVO getDeviceTelemetry(String deviceId, String keys);

    /**
     * 查询设备的服务端属性
     *
     * @param deviceId 本地设备 ID
     * @param keys     属性键名（逗号分隔）
     * @return 属性键值对
     */
    Map<String, Object> getDeviceAttributes(String deviceId, String keys);

    /**
     * 更新设备的服务端属性
     *
     * @param deviceId   本地设备 ID
     * @param attributes 属性键值对
     */
    void updateDeviceAttributes(String deviceId, Map<String, Object> attributes);
}
