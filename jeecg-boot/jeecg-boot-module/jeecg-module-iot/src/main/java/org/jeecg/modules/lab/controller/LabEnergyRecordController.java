package org.jeecg.modules.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.lab.entity.LabEnergyRecord;
import org.jeecg.modules.lab.service.ILabEnergyRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Tag(name = "能耗管理")
@RestController
@RequestMapping("/lab/energy")
public class LabEnergyRecordController {

    @Autowired
    private ILabEnergyRecordService labEnergyRecordService;

    @Operation(summary = "能耗记录-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<LabEnergyRecord>> queryPageList(LabEnergyRecord record,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HttpServletRequest req) {
        QueryWrapper<LabEnergyRecord> queryWrapper = QueryGenerator.initQueryWrapper(record, req.getParameterMap());
        queryWrapper.eq("del_flag", 0);
        queryWrapper.orderByDesc("record_time");
        Page<LabEnergyRecord> page = new Page<>(pageNo, pageSize);
        IPage<LabEnergyRecord> pageList = labEnergyRecordService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @Operation(summary = "能耗记录-新增")
    @PostMapping(value = "/add")
    public Result<LabEnergyRecord> add(@RequestBody LabEnergyRecord record) {
        labEnergyRecordService.save(record);
        return Result.OK("能耗记录创建成功", record);
    }

    @Operation(summary = "能耗记录-删除")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        List<String> idList = Arrays.asList(id.split(","));
        for (String rid : idList) {
            LabEnergyRecord record = labEnergyRecordService.getById(rid.trim());
            if (record != null) {
                record.setDelFlag(1);
                labEnergyRecordService.updateById(record);
            }
        }
        return Result.OK("能耗记录删除成功");
    }

    @Operation(summary = "能耗-按类型统计")
    @GetMapping(value = "/statsByType")
    public Result<Map<String, Object>> statsByType() {
        Map<String, Object> stats = new LinkedHashMap<>();
        String[] types = {"electricity", "water", "gas", "steam"};
        String[] typeNames = {"电", "水", "气", "蒸汽"};
        BigDecimal totalCost = BigDecimal.ZERO;
        for (int i = 0; i < types.length; i++) {
            List<LabEnergyRecord> records = labEnergyRecordService.list(
                new QueryWrapper<LabEnergyRecord>()
                    .eq("energy_type", types[i])
                    .eq("del_flag", 0));
            BigDecimal typeTotal = records.stream()
                .map(r -> r.getCost() != null ? r.getCost() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put(typeNames[i], typeTotal);
            totalCost = totalCost.add(typeTotal);
        }
        stats.put("总费用", totalCost);
        return Result.OK(stats);
    }

    @Operation(summary = "能耗-今日概览")
    @GetMapping(value = "/todayOverview")
    public Result<Map<String, Object>> todayOverview() {
        Map<String, Object> overview = new LinkedHashMap<>();
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date todayStart = cal.getTime();

        List<LabEnergyRecord> todayRecords = labEnergyRecordService.list(
            new QueryWrapper<LabEnergyRecord>()
                .ge("record_time", todayStart)
                .eq("del_flag", 0));

        BigDecimal totalCost = todayRecords.stream()
            .map(r -> r.getCost() != null ? r.getCost() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        overview.put("记录数", todayRecords.size());
        overview.put("总费用", totalCost);
        overview.put("记录", todayRecords);
        return Result.OK(overview);
    }
}
