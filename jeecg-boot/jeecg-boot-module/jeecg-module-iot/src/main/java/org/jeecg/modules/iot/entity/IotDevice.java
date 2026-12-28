package org.jeecg.modules.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * IoT 设备实体类
 *
 * 【原理解释】
 * 本实体类映射本地数据库中的 iot_device 表，用于存储设备的元数据信息。
 * 同时通过 tbDeviceId 字段关联 ThingsBoard 平台中的设备实体，实现双写同步。
 *
 * 【双写策略】
 * - 本地数据库：存储业务相关的设备元数据（名称、类型、位置、负责人等）
 * - ThingsBoard：存储 IoT 平台相关的设备实体（用于数据采集和可视化）
 * - 通过 tbDeviceId 字段建立两个系统之间的关联关系
 *
 * 【字段说明】
 * - id: 本地主键（雪花算法生成）
 * - tbDeviceId: ThingsBoard 平台中的设备 ID（UUID 格式）
 * - tbDeviceName: ThingsBoard 平台中的设备名称（与本地 name 保持一致）
 */
@Data
@TableName("iot_device")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "iot_device", description = "IoT 设备表")
public class IotDevice implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 本地主键 ID（雪花算法） */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键 ID")
    private String id;

    /** 设备名称（业务侧） */
    @Excel(name = "设备名称", width = 15)
    @Schema(description = "设备名称")
    private String name;

    /** 设备类型（如 temperature-sensor, humidity-sensor 等） */
    @Excel(name = "设备类型", width = 15)
    @Schema(description = "设备类型")
    private String type;

    /** 设备标签/别名（用于显示） */
    @Excel(name = "设备标签", width = 15)
    @Schema(description = "设备标签")
    private String label;

    /** 设备所在位置 */
    @Excel(name = "安装位置", width = 15)
    @Schema(description = "安装位置")
    private String location;

    /** 设备负责人 */
    @Excel(name = "负责人", width = 15)
    @Schema(description = "负责人")
    private String owner;

    /** 设备描述 */
    @Schema(description = "设备描述")
    private String description;

    /** 设备状态：0-离线, 1-在线, 2-故障, 3-维护中 */
    @Excel(name = "设备状态", width = 10, dicCode = "device_status")
    @Schema(description = "设备状态（0-离线, 1-在线, 2-故障, 3-维护中）")
    private Integer status;

    // ===== ThingsBoard 关联字段 =====

    /** ThingsBoard 平台中的设备 ID（UUID） */
    @Schema(description = "ThingsBoard 设备 ID")
    private String tbDeviceId;

    /** ThingsBoard 平台中的设备名称 */
    @Schema(description = "ThingsBoard 设备名称")
    private String tbDeviceName;

    /** ThingsBoard 设备类型 */
    @Schema(description = "ThingsBoard 设备类型")
    private String tbDeviceType;

    /** 是否已同步到 ThingsBoard：0-未同步, 1-已同步 */
    @Schema(description = "同步状态（0-未同步, 1-已同步）")
    private Integer syncStatus;

    // ===== 通用字段 =====

    /** 创建人 */
    @Schema(description = "创建人")
    private String createBy;

    /** 创建时间 */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private Date createTime;

    /** 更新人 */
    @Schema(description = "更新人")
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private Date updateTime;

    /** 删除标志：0-正常, 1-已删除 */
    @TableField("del_flag")
    @Schema(description = "删除标志（0-正常, 1-已删除）")
    private Integer delFlag;
}
