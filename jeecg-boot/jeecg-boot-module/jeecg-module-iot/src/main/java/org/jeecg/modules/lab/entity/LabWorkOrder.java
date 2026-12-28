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
 * 工单实体类
 * 工单进度跟踪与异常管理
 */
@Data
@TableName("lab_work_order")
@Schema(name = "lab_work_order", description = "工单表")
public class LabWorkOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private String id;

    @Schema(description = "工单编号")
    private String workOrderNo;

    @Schema(description = "关联订单ID")
    private String orderId;

    @Schema(description = "工序名称")
    private String processName;

    @Schema(description = "工序序号")
    private Integer processSeq;

    @Schema(description = "负责人")
    private String assignedTo;

    @Schema(description = "工作站/设备")
    private String workstation;

    @Schema(description = "计划工时(小时)")
    private BigDecimal planHours;

    @Schema(description = "实际工时(小时)")
    private BigDecimal actualHours;

    @Schema(description = "计划数量")
    private Integer planQuantity;

    @Schema(description = "完成数量")
    private Integer completedQuantity;

    @Schema(description = "不良数量")
    private Integer defectQuantity;

    @Schema(description = "状态：0-待执行,1-执行中,2-已完成,3-异常暂停")
    private Integer status;

    @Schema(description = "进度百分比(0-100)")
    private Integer progress;

    @Schema(description = "异常类型")
    private String exceptionType;

    @Schema(description = "异常描述")
    private String exceptionDesc;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "开始时间")
    private Date startTime;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "结束时间")
    private Date endTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新人")
    private String updateBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "删除标志：0-正常,1-已删除")
    private Integer delFlag;
}
