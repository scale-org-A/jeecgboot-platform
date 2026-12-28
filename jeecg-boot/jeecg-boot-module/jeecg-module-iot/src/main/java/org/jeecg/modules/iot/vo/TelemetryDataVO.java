package org.jeecg.modules.iot.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 遥测数据 VO
 *
 * 【用途】
 * 封装从 ThingsBoard 获取的遥测数据，以统一格式返回给前端。
 *
 * 【数据结构说明】
 * ThingsBoard 遥测数据格式：
 * {
 *   "temperature": [{"ts": 1690000000000, "value": 25.5}],
 *   "humidity": [{"ts": 1690000000000, "value": 60.2}]
 * }
 *
 * 本 VO 将其转换为更友好的结构：
 * - deviceName: 设备名称
 * - keys: 遥测键名列表
 * - data: 每个键对应的时序数据点列表
 */
@Data
@Schema(name = "TelemetryDataVO", description = "遥测数据响应对象")
public class TelemetryDataVO {

    /** 设备名称 */
    @Schema(description = "设备名称")
    private String deviceName;

    /** ThingsBoard 设备 ID */
    @Schema(description = "ThingsBoard 设备 ID")
    private String tbDeviceId;

    /** 遥测键名列表（如 ["temperature", "humidity"]） */
    @Schema(description = "遥测键名列表")
    private List<String> keys;

    /**
     * 遥测数据（键 -> 数据点列表）
     * 每个数据点包含 ts（时间戳）和 value（值）
     */
    @Schema(description = "遥测数据")
    private Map<String, List<TelemetryPoint>> data;

    /**
     * 单个遥测数据点
     */
    @Data
    @Schema(name = "TelemetryPoint", description = "遥测数据点")
    public static class TelemetryPoint {
        /** 时间戳（毫秒） */
        @Schema(description = "时间戳（毫秒）")
        private Long ts;

        /** 测量值 */
        @Schema(description = "测量值")
        private Object value;
    }
}
