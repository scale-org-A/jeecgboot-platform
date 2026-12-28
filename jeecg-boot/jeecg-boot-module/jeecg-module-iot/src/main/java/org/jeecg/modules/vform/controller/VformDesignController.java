package org.jeecg.modules.vform.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.modules.vform.entity.VformDesign;
import org.jeecg.modules.vform.service.IVformDesignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * VForm 表单设计管理 Controller
 *
 * 【设计说明】
 * 本 Controller 提供表单设计（拖拽设计器产出的 JSON）的持久化接口，
 * 使表单设计从"浏览器 localStorage 演示级"升级为"数据库持久化生产级"：
 * - 表单设计全平台共享：任何用户登录后可查看、编辑、填报
 * - 设计与填报关联：vform_data.design_id -> vform_design.id
 *
 * 【接口列表】
 * - GET    /vform/design/list       分页查询表单设计列表
 * - GET    /vform/design/all        查询全部表单（下拉选择用）
 * - GET    /vform/design/queryById  根据 ID 查询（含完整 JSON）
 * - POST   /vform/design/add        新建表单（名称+备注）
 * - PUT    /vform/design/edit       更新表单（名称/备注/设计 JSON）
 * - DELETE /vform/design/delete     删除表单（逻辑删除）
 */
@Slf4j
@Tag(name = "VForm 表单设计管理")
@RestController
@RequestMapping("/vform/design")
public class VformDesignController {

    @Autowired
    private IVformDesignService vformDesignService;

    /**
     * 分页查询表单设计列表
     */
    @Operation(summary = "表单设计-分页列表查询", description = "支持多条件过滤和分页")
    @GetMapping(value = "/list")
    public Result<IPage<VformDesign>> queryPageList(VformDesign design,
                                                    @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                    @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                    HttpServletRequest req) {
        QueryWrapper<VformDesign> queryWrapper = QueryGenerator.initQueryWrapper(design, req.getParameterMap());
        queryWrapper.eq("del_flag", 0);
        queryWrapper.orderByDesc("create_time");

        Page<VformDesign> page = new Page<>(pageNo, pageSize);
        IPage<VformDesign> pageList = vformDesignService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 查询全部表单设计（仅名称和 ID，供下拉选择）
     */
    @Operation(summary = "表单设计-查询全部", description = "返回全部未删除的表单（轻量字段）")
    @GetMapping(value = "/all")
    public Result<List<VformDesign>> queryAll() {
        QueryWrapper<VformDesign> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("del_flag", 0);
        // 下拉场景不需要大字段，避免传输整个表单 JSON
        queryWrapper.select("id", "form_name", "remark", "create_by", "create_time");
        queryWrapper.orderByDesc("create_time");
        return Result.OK(vformDesignService.list(queryWrapper));
    }

    /**
     * 根据 ID 查询表单设计（含完整设计 JSON，供设计器/渲染器加载）
     */
    @Operation(summary = "表单设计-根据 ID 查询", description = "返回完整设计 JSON")
    @GetMapping(value = "/queryById")
    public Result<VformDesign> queryById(@RequestParam(name = "id") String id) {
        VformDesign design = vformDesignService.getById(id);
        if (design == null || Integer.valueOf(1).equals(design.getDelFlag())) {
            return Result.error("表单设计不存在");
        }
        return Result.OK(design);
    }

    /**
     * 新建表单设计（此时无 JSON，后续在设计器保存时通过 edit 接口写入）
     */
    @Operation(summary = "表单设计-新增", description = "创建空表单，返回 ID 供设计器跳转")
    @PostMapping(value = "/add")
    public Result<VformDesign> add(@RequestBody VformDesign design, HttpServletRequest req) {
        if (design.getFormName() == null || design.getFormName().trim().isEmpty()) {
            return Result.error("表单名称不能为空");
        }
        design.setId(null);
        design.setCreateBy(JwtUtil.getUserNameByToken(req));
        design.setCreateTime(new Date());
        design.setDelFlag(0);
        vformDesignService.save(design);
        return Result.OK("表单创建成功", design);
    }

    /**
     * 更新表单设计（设计器保存时提交完整 JSON）
     */
    @Operation(summary = "表单设计-编辑", description = "更新名称/备注/设计 JSON")
    @PutMapping(value = "/edit")
    public Result<VformDesign> edit(@RequestBody VformDesign design, HttpServletRequest req) {
        if (design.getId() == null || design.getId().trim().isEmpty()) {
            return Result.error("表单 ID 不能为空");
        }
        design.setUpdateBy(JwtUtil.getUserNameByToken(req));
        design.setUpdateTime(new Date());
        vformDesignService.updateById(design);
        return Result.OK("表单保存成功", design);
    }

    /**
     * 删除表单设计（逻辑删除，支持批量，逗号分隔）
     */
    @Operation(summary = "表单设计-删除", description = "逻辑删除，支持批量")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        List<String> idList = Arrays.asList(id.split(","));
        for (String designId : idList) {
            VformDesign design = new VformDesign();
            design.setId(designId.trim());
            design.setDelFlag(1);
            vformDesignService.updateById(design);
        }
        return Result.OK("表单删除成功");
    }
}
