package org.jeecg.modules.vform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * VForm 填报数据实体类
 *
 * 【原理解释】
 * 本实体类映射本地数据库中的 vform_data 表，用于存储用户通过渲染页
 * 提交的表单数据。由于表单字段由设计器动态决定，无法用固定列存储，
 * 因此整体以 JSON 字符串形式存入 form_data 字段（LONGTEXT）。
 *
 * 【关联关系】
 * - designId 外键关联 vform_design.id，表示该条数据来自哪个表单设计
 * - 一个表单设计可对应多条填报数据（1:N）
 */
@Data
@TableName("vform_data")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "vform_data", description = "VForm 填报数据表")
public class VformData implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID（雪花算法） */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键 ID")
    private String id;

    /** 关联的表单设计 ID（vform_design.id） */
    @Schema(description = "表单设计 ID")
    private String designId;

    /** 填报数据 JSON（动态字段，整体存储） */
    @Schema(description = "填报数据 JSON")
    private String formData;

    // ===== 通用字段 =====

    /** 创建人（填报人） */
    @Schema(description = "填报人")
    private String createBy;

    /** 创建时间（填报时间） */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "填报时间")
    private Date createTime;

    /** 删除标志：0-正常, 1-已删除 */
    @TableField("del_flag")
    @Schema(description = "删除标志（0-正常, 1-已删除）")
    private Integer delFlag;
}
