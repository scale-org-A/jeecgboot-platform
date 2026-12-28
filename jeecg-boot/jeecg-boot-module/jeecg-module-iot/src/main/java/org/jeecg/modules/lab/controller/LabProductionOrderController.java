package org.jeecg.modules.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.lab.entity.LabProductionOrder;
import org.jeecg.modules.lab.service.ILabProductionOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Tag(name = "排产管理-生产订单")
@RestController
@RequestMapping("/lab/productionOrder")
public class LabProductionOrderController {

    @Autowired
    private ILabProductionOrderService labProductionOrderService;

    @Operation(summary = "生产订单-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<LabProductionOrder>> queryPageList(LabProductionOrder order,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HttpServletRequest req) {
        QueryWrapper<LabProductionOrder> queryWrapper = QueryGenerator.initQueryWrapper(order, req.getParameterMap());
        queryWrapper.eq("del_flag", 0);
        queryWrapper.orderByDesc("create_time");
        Page<LabProductionOrder> page = new Page<>(pageNo, pageSize);
        IPage<LabProductionOrder> pageList = labProductionOrderService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @Operation(summary = "生产订单-根据ID查询")
    @GetMapping(value = "/queryById")
    public Result<LabProductionOrder> queryById(@RequestParam(name = "id") String id) {
        LabProductionOrder order = labProductionOrderService.getById(id);
        if (order == null) return Result.error("订单不存在");
        return Result.OK(order);
    }

    @Operation(summary = "生产订单-新增")
    @PostMapping(value = "/add")
    public Result<LabProductionOrder> add(@RequestBody LabProductionOrder order) {
        if (order.getOrderName() == null || order.getOrderName().trim().isEmpty()) {
            return Result.error("订单名称不能为空");
        }
        labProductionOrderService.save(order);
        return Result.OK("订单创建成功", order);
    }

    @Operation(summary = "生产订单-编辑")
    @PutMapping(value = "/edit")
    public Result<LabProductionOrder> edit(@RequestBody LabProductionOrder order) {
        if (order.getId() == null) return Result.error("订单ID不能为空");
        labProductionOrderService.updateById(order);
        return Result.OK("订单更新成功", order);
    }

    @Operation(summary = "生产订单-删除")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        List<String> idList = Arrays.asList(id.split(","));
        for (String oid : idList) {
            LabProductionOrder order = labProductionOrderService.getById(oid.trim());
            if (order != null) {
                order.setDelFlag(1);
                labProductionOrderService.updateById(order);
            }
        }
        return Result.OK("订单删除成功");
    }

    @Operation(summary = "生产订单-开始生产")
    @PostMapping(value = "/startProduction")
    public Result<String> startProduction(@RequestBody Map<String, Object> params) {
        try {
            labProductionOrderService.startProduction(String.valueOf(params.get("id")));
            return Result.OK("订单开始生产");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "生产订单-完成")
    @PostMapping(value = "/complete")
    public Result<String> complete(@RequestBody Map<String, Object> params) {
        try {
            labProductionOrderService.completeOrder(String.valueOf(params.get("id")));
            return Result.OK("订单已完成");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "生产订单-取消")
    @PostMapping(value = "/cancel")
    public Result<String> cancel(@RequestBody Map<String, Object> params) {
        try {
            labProductionOrderService.cancelOrder(String.valueOf(params.get("id")));
            return Result.OK("订单已取消");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "生产订单-标记异常")
    @PostMapping(value = "/markException")
    public Result<String> markException(@RequestBody Map<String, Object> params) {
        try {
            labProductionOrderService.markException(String.valueOf(params.get("id")), (String) params.get("exceptionDesc"));
            return Result.OK("已标记异常");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
