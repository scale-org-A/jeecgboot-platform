package org.jeecg.modules.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.lab.entity.*;
import org.jeecg.modules.lab.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

/**
 * 大屏数据聚合 Controller
 * 为可视化大屏提供一站式数据接口，聚合设备、样品、排产、能耗数据
 */
@Slf4j
@Tag(name = "大屏数据聚合")
@RestController
@RequestMapping("/lab/dashboard")
public class LabDashboardController {

    @Autowired
    private ILabSampleService labSampleService;

    @Autowired
    private ILabProductionOrderService labProductionOrderService;

    @Autowired
    private ILabWorkOrderService labWorkOrderService;

    @Autowired
    private ILabEnergyRecordService labEnergyRecordService;

    @Autowired
    private ILabDashboardConfigService labDashboardConfigService;

    @Operation(summary = "大屏-总览数据")
    @GetMapping(value = "/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new LinkedHashMap<>();

        // 样品统计
        Map<String, Long> sampleStats = new LinkedHashMap<>();
        String[] sampleStatusNames = {"待入库", "在库", "测试中", "已出库", "已报废"};
        for (int i = 0; i < 5; i++) {
            long count = labSampleService.count(
                new QueryWrapper<LabSample>().eq("status", i).eq("del_flag", 0));
            sampleStats.put(sampleStatusNames[i], count);
        }
        data.put("样品统计", sampleStats);

        // 订单统计
        Map<String, Long> orderStats = new LinkedHashMap<>();
        String[] orderStatusNames = {"待排产", "生产中", "已完成", "已取消", "异常"};
        for (int i = 0; i < 5; i++) {
            long count = labProductionOrderService.count(
                new QueryWrapper<LabProductionOrder>().eq("status", i).eq("del_flag", 0));
            orderStats.put(orderStatusNames[i], count);
        }
        data.put("订单统计", orderStats);

        // 工单统计
        Map<String, Long> workOrderStats = new LinkedHashMap<>();
        String[] woStatusNames = {"待执行", "执行中", "已完成", "异常暂停"};
        for (int i = 0; i < 4; i++) {
            long count = labWorkOrderService.count(
                new QueryWrapper<LabWorkOrder>().eq("status", i).eq("del_flag", 0));
            workOrderStats.put(woStatusNames[i], count);
        }
        data.put("工单统计", workOrderStats);

        // 能耗统计
        BigDecimal totalCost = labEnergyRecordService.list(
            new QueryWrapper<LabEnergyRecord>().eq("del_flag", 0)).stream()
            .map(r -> r.getCost() != null ? r.getCost() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("能耗总费用", totalCost);

        return Result.OK(data);
    }

    @Operation(summary = "大屏-进行中订单列表")
    @GetMapping(value = "/activeOrders")
    public Result<List<LabProductionOrder>> activeOrders() {
        List<LabProductionOrder> orders = labProductionOrderService.list(
            new QueryWrapper<LabProductionOrder>()
                .in("status", Arrays.asList(0, 1, 4))
                .eq("del_flag", 0)
                .orderByDesc("priority")
                .orderByDesc("create_time"));
        return Result.OK(orders);
    }

    @Operation(summary = "大屏-最新样品动态")
    @GetMapping(value = "/recentSamples")
    public Result<List<LabSample>> recentSamples(
            @RequestParam(name = "limit", defaultValue = "10") Integer limit) {
        List<LabSample> samples = labSampleService.list(
            new QueryWrapper<LabSample>()
                .eq("del_flag", 0)
                .orderByDesc("create_time")
                .last("LIMIT " + limit));
        return Result.OK(samples);
    }

    @Operation(summary = "大屏-能耗趋势")
    @GetMapping(value = "/energyTrend")
    public Result<Map<String, Object>> energyTrend(
            @RequestParam(name = "days", defaultValue = "7") Integer days) {
        Map<String, Object> trend = new LinkedHashMap<>();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -days);
        Date startDate = cal.getTime();

        List<LabEnergyRecord> records = labEnergyRecordService.list(
            new QueryWrapper<LabEnergyRecord>()
                .ge("record_time", startDate)
                .eq("del_flag", 0)
                .orderByAsc("record_time"));

        // 按日期和类型分组
        Map<String, Map<String, BigDecimal>> grouped = new LinkedHashMap<>();
        for (LabEnergyRecord r : records) {
            String date = new java.text.SimpleDateFormat("yyyy-MM-dd").format(r.getRecordTime());
            grouped.computeIfAbsent(date, k -> new LinkedHashMap<>());
            String type = r.getEnergyType();
            BigDecimal cost = r.getCost() != null ? r.getCost() : BigDecimal.ZERO;
            grouped.get(date).merge(type, cost, BigDecimal::add);
        }
        trend.put("data", grouped);
        return Result.OK(trend);
    }

    @Operation(summary = "大屏-看板配置列表")
    @GetMapping(value = "/configList")
    public Result<List<LabDashboardConfig>> configList() {
        List<LabDashboardConfig> configs = labDashboardConfigService.list(
            new QueryWrapper<LabDashboardConfig>()
                .eq("del_flag", 0)
                .eq("is_public", 1)
                .orderByAsc("sort_order"));
        return Result.OK(configs);
    }

    @Operation(summary = "大屏-看板配置-新增/更新")
    @PostMapping(value = "/configSave")
    public Result<LabDashboardConfig> configSave(@RequestBody LabDashboardConfig config) {
        if (config.getId() != null) {
            labDashboardConfigService.updateById(config);
        } else {
            labDashboardConfigService.save(config);
        }
        return Result.OK("保存成功", config);
    }
}
