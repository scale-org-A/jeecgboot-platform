package org.jeecg.modules.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.lab.entity.LabWorkOrder;
import org.jeecg.modules.lab.service.ILabWorkOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Tag(name = "排产管理-工单")
@RestController
@RequestMapping("/lab/workOrder")
public class LabWorkOrderController {

    @Autowired
    private ILabWorkOrderService labWorkOrderService;

    @Operation(summary = "工单-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<LabWorkOrder>> queryPageList(LabWorkOrder workOrder,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HttpServletRequest req) {
        QueryWrapper<LabWorkOrder> queryWrapper = QueryGenerator.initQueryWrapper(workOrder, req.getParameterMap());
        queryWrapper.eq("del_flag", 0);
        queryWrapper.orderByAsc("process_seq");
        Page<LabWorkOrder> page = new Page<>(pageNo, pageSize);
        IPage<LabWorkOrder> pageList = labWorkOrderService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @Operation(summary = "工单-根据订单ID查询")
    @GetMapping(value = "/listByOrderId")
    public Result<List<LabWorkOrder>> listByOrderId(@RequestParam(name = "orderId") String orderId) {
        List<LabWorkOrder> list = labWorkOrderService.list(
            new QueryWrapper<LabWorkOrder>()
                .eq("order_id", orderId)
                .eq("del_flag", 0)
                .orderByAsc("process_seq"));
        return Result.OK(list);
    }

    @Operation(summary = "工单-根据ID查询")
    @GetMapping(value = "/queryById")
    public Result<LabWorkOrder> queryById(@RequestParam(name = "id") String id) {
        LabWorkOrder wo = labWorkOrderService.getById(id);
        if (wo == null) return Result.error("工单不存在");
        return Result.OK(wo);
    }

    @Operation(summary = "工单-新增")
    @PostMapping(value = "/add")
    public Result<LabWorkOrder> add(@RequestBody LabWorkOrder workOrder) {
        labWorkOrderService.save(workOrder);
        return Result.OK("工单创建成功", workOrder);
    }

    @Operation(summary = "工单-编辑")
    @PutMapping(value = "/edit")
    public Result<LabWorkOrder> edit(@RequestBody LabWorkOrder workOrder) {
        if (workOrder.getId() == null) return Result.error("工单ID不能为空");
        labWorkOrderService.updateById(workOrder);
        return Result.OK("工单更新成功", workOrder);
    }

    @Operation(summary = "工单-删除")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        List<String> idList = Arrays.asList(id.split(","));
        for (String wid : idList) {
            LabWorkOrder wo = labWorkOrderService.getById(wid.trim());
            if (wo != null) {
                wo.setDelFlag(1);
                labWorkOrderService.updateById(wo);
            }
        }
        return Result.OK("工单删除成功");
    }

    @Operation(summary = "工单-开始执行")
    @PostMapping(value = "/startWork")
    public Result<String> startWork(@RequestBody Map<String, Object> params) {
        try {
            labWorkOrderService.startWork(String.valueOf(params.get("id")));
            return Result.OK("工单开始执行");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "工单-完成")
    @PostMapping(value = "/completeWork")
    public Result<String> completeWork(@RequestBody Map<String, Object> params) {
        try {
            int completedQty = params.get("completedQty") != null ? Integer.parseInt(String.valueOf(params.get("completedQty"))) : 0;
            int defectQty = params.get("defectQty") != null ? Integer.parseInt(String.valueOf(params.get("defectQty"))) : 0;
            labWorkOrderService.completeWork(String.valueOf(params.get("id")), completedQty, defectQty);
            return Result.OK("工单完成");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "工单-标记异常")
    @PostMapping(value = "/markException")
    public Result<String> markException(@RequestBody Map<String, Object> params) {
        try {
            labWorkOrderService.markException(String.valueOf(params.get("id")),
                    (String) params.get("exceptionType"), (String) params.get("exceptionDesc"));
            return Result.OK("已标记异常");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
