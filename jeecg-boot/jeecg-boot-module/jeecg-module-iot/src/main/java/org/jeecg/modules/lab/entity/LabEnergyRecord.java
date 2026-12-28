package org.jeecg.modules.lab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 能耗记录实体类
 * 实时能耗数据采集与统计
 */
@Data
@TableName("lab_energy_record")
@Schema(name = "lab_energy_record", description = "能耗记录表")
public class LabEnergyRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private String id;

    @Schema(description = "关联设备ID")
    private String deviceId;

    @Schema(description = "设备名称")
    private String deviceName;

    @Schema(description = "能耗类型：electricity-电,water-水,gas-气,steam-蒸汽")
    private String energyType;

    @Schema(description = "读数")
    private BigDecimal readingValue;

    @Schema(description = "单位")
    private String unit;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "记录时间")
    private Date recordTime;

    @Schema(description = "统计周期：hour-小时,day-日,month-月")
    private String periodType;

    @Schema(description = "费用(元)")
    private BigDecimal cost;

    @Schema(description = "创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "删除标志：0-正常,1-已删除")
    private Integer delFlag;
}
