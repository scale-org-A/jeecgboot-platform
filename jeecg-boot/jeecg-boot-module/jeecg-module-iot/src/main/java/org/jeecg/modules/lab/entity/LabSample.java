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
 * 样品管理实体类
 * 覆盖：入库、测试、跟踪、出库、报废、溯源全流程
 */
@Data
@TableName("lab_sample")
@Schema(name = "lab_sample", description = "样品管理表")
public class LabSample implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private String id;

    @Schema(description = "样品编号")
    private String sampleCode;

    @Schema(description = "样品名称")
    private String sampleName;

    @Schema(description = "样品类型")
    private String sampleType;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "规格型号")
    private String specification;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "样品来源")
    private String source;

    @Schema(description = "状态：0-待入库,1-在库,2-测试中,3-已出库,4-已报废")
    private Integer status;

    @Schema(description = "存放位置")
    private String storageLocation;

    @Schema(description = "保管人")
    private String custodian;

    @Schema(description = "测试项目")
    private String testItem;

    @Schema(description = "测试结果")
    private String testResult;

    @Schema(description = "测试人")
    private String testOperator;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "测试时间")
    private Date testTime;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "出库时间")
    private Date outboundTime;

    @Schema(description = "出库原因")
    private String outboundReason;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "报废时间")
    private Date scrapTime;

    @Schema(description = "报废原因")
    private String scrapReason;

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
