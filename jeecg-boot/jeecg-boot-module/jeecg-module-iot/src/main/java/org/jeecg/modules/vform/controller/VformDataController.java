package org.jeecg.modules.vform.controller;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.modules.vform.entity.VformData;
import org.jeecg.modules.vform.entity.VformDesign;
import org.jeecg.modules.vform.service.IVformDataService;
import org.jeecg.modules.vform.service.IVformDesignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * VForm 填报数据管理 Controller
 *
 * 【设计说明】
 * 本 Controller 提供表单填报数据的入库与查询接口：
 * - 填报页提交时，动态表单数据整体序列化为 JSON 存入 vform_data.form_data
 * - 通过 design_id 关联表单设计，实现"哪个表单收了哪些数据"的可追溯性
 *
 * 【接口列表】
 * - GET    /vform/data/list       分页查询填报数据（按 designId 过滤）
 * - GET    /vform/data/queryById  根据 ID 查询填报详情
 * - POST   /vform/data/add        提交填报数据入库
 * - DELETE /vform/data/delete     删除填报数据（逻辑删除）
 */
@Slf4j
@Tag(name = "VForm 填报数据管理")
@RestController
@RequestMapping("/vform/data")
public class VformDataController {

    @Autowired
    private IVformDataService vformDataService;

    @Autowired
    private IVformDesignService vformDesignService;

    /**
     * 分页查询填报数据
     *
     * 请求示例：GET /vform/data/list?designId=表单设计ID&pageNo=1&pageSize=10
     */
    @Operation(summary = "填报数据-分页列表查询", description = "按表单设计 ID 过滤")
    @GetMapping(value = "/list")
    public Result<IPage<VformData>> queryPageList(@RequestParam(name = "designId") String designId,
                                                  @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                  @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        QueryWrapper<VformData> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("design_id", designId);
        queryWrapper.eq("del_flag", 0);
        queryWrapper.orderByDesc("create_time");

        Page<VformData> page = new Page<>(pageNo, pageSize);
        IPage<VformData> pageList = vformDataService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 根据 ID 查询填报详情
     */
    @Operation(summary = "填报数据-根据 ID 查询", description = "返回填报数据 JSON")
    @GetMapping(value = "/queryById")
    public Result<VformData> queryById(@RequestParam(name = "id") String id) {
        VformData data = vformDataService.getById(id);
        if (data == null || Integer.valueOf(1).equals(data.getDelFlag())) {
            return Result.error("填报数据不存在");
        }
        return Result.OK(data);
    }

    /**
     * 提交填报数据入库
     *
     * 请求体示例：
     * {
     *   "designId": "表单设计 ID",
     *   "formData": { "name": "张三", "age": 25, ... }   // 动态字段对象
     * }
     *
     * formData 为设计器动态生成的字段，无法用固定实体接收，
     * 故以 Map 接收后整体序列化为 JSON 字符串存储。
     */
    @Operation(summary = "填报数据-新增", description = "表单填报提交入库")
    @PostMapping(value = "/add")
    public Result<VformData> add(@RequestBody Map<String, Object> params, HttpServletRequest req) {
        String designId = (String) params.get("designId");
        Object formDataObj = params.get("formData");
        if (designId == null || designId.trim().isEmpty()) {
            return Result.error("表单设计 ID 不能为空");
        }
        if (formDataObj == null) {
            return Result.error("填报数据不能为空");
        }
        // 校验关联的表单设计存在且未删除
        VformDesign design = vformDesignService.getById(designId);
        if (design == null || Integer.valueOf(1).equals(design.getDelFlag())) {
            return Result.error("关联的表单设计不存在或已删除");
        }

        VformData data = new VformData();
        data.setDesignId(designId.trim());
        data.setFormData(JSON.toJSONString(formDataObj));
        data.setCreateBy(JwtUtil.getUserNameByToken(req));
        data.setCreateTime(new Date());
        data.setDelFlag(0);
        vformDataService.save(data);
        return Result.OK("填报提交成功", data);
    }

    /**
     * 删除填报数据（逻辑删除，支持批量，逗号分隔）
     */
    @Operation(summary = "填报数据-删除", description = "逻辑删除，支持批量")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        List<String> idList = Arrays.asList(id.split(","));
        for (String dataId : idList) {
            VformData data = new VformData();
            data.setId(dataId.trim());
            data.setDelFlag(1);
            vformDataService.updateById(data);
        }
        return Result.OK("填报数据删除成功");
    }
}
