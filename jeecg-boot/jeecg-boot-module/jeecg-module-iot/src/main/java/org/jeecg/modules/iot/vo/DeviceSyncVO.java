package org.jeecg.modules.iot.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 设备同步请求 VO（View Object）
 *
 * 【用途】
 * 前端创建/编辑设备时提交的请求体，包含需要在本地数据库和 ThingsBoard 同步的字段。
 *
 * 【与 Entity 的区别】
 * - Entity（IotDevice）：映射数据库表，包含所有字段（含系统字段如 createTime, delFlag）
 * - VO（DeviceSyncVO）：面向前端接口，只包含业务字段，避免暴露系统内部字段
 */
@Data
@Schema(name = "DeviceSyncVO", description = "设备同步请求对象")
public class DeviceSyncVO {

    /** 设备 ID（编辑时传入，新增时为空） */
    @Schema(description = "设备 ID（编辑时传入）")
    private String id;

    /** 设备名称（必填，唯一） */
    @Schema(description = "设备名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /** 设备类型（必填，如 temperature-sensor） */
    @Schema(description = "设备类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    /** 设备标签（可选） */
    @Schema(description = "设备标签")
    private String label;

    /** 安装位置 */
    @Schema(description = "安装位置")
    private String location;

    /** 设备负责人 */
    @Schema(description = "负责人")
    private String owner;

    /** 设备描述 */
    @Schema(description = "设备描述")
    private String description;

    /** 是否同步到 ThingsBoard（默认 true） */
    @Schema(description = "是否同步到 ThingsBoard")
    private Boolean syncToTB = true;
}
