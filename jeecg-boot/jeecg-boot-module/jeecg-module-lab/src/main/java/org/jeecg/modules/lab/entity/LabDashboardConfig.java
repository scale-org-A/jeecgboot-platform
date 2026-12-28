package org.jeecg.modules.lab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 大屏看板配置实体类
 * 自定义看板、图表组件拖拽配置
 */
@Data
@TableName("lab_dashboard_config")
@Schema(name = "lab_dashboard_config", description = "大屏看板配置表")
public class LabDashboardConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private String id;

    @Schema(description = "看板名称")
    private String dashboardName;

    @Schema(description = "看板类型：overview-总览,device-设备,sample-样品,energy-能耗,production-排产")
    private String dashboardType;

    @Schema(description = "布局配置（JSON：组件位置、大小）")
    private String layoutConfig;

    @Schema(description = "组件配置（JSON：图表类型、数据源、样式）")
    private String widgetConfig;

    @Schema(description = "刷新间隔(秒)")
    private Integer refreshInterval;

    @Schema(description = "是否公开：0-私有,1-公开")
    private Integer isPublic;

    @Schema(description = "排序")
    private Integer sortOrder;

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
