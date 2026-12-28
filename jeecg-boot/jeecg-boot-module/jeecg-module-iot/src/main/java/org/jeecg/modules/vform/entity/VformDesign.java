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
 * VForm 表单设计实体类
 *
 * 【原理解释】
 * 本实体类映射本地数据库中的 vform_design 表，用于持久化 VForm3 拖拽
 * 表单设计器产出的表单定义（JSON 格式）。设计态保存后，任何用户都可
 * 通过「填报」功能加载该 JSON 渲染表单，实现设计态 -> 运行态的闭环。
 *
 * 【字段说明】
 * - id: 主键（雪花算法生成）
 * - formName: 表单名称（业务侧显示）
 * - formJson: 表单设计 JSON（VForm3 的 formJson 结构，LONGTEXT 存储）
 * - remark: 表单用途备注
 */
@Data
@TableName("vform_design")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "vform_design", description = "VForm 表单设计表")
public class VformDesign implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID（雪花算法） */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键 ID")
    private String id;

    /** 表单名称 */
    @Schema(description = "表单名称")
    private String formName;

    /** 表单设计 JSON（VForm3 formJson 完整结构） */
    @Schema(description = "表单设计 JSON")
    private String formJson;

    /** 备注 */
    @Schema(description = "备注")
    private String remark;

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
