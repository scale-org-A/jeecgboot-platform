package org.jeecg.modules.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.lab.entity.LabSample;
import org.jeecg.modules.lab.service.ILabSampleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Tag(name = "样品管理")
@RestController
@RequestMapping("/lab/sample")
public class LabSampleController {

    @Autowired
    private ILabSampleService labSampleService;

    @Operation(summary = "样品-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<LabSample>> queryPageList(LabSample sample,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HttpServletRequest req) {
        QueryWrapper<LabSample> queryWrapper = QueryGenerator.initQueryWrapper(sample, req.getParameterMap());
        queryWrapper.eq("del_flag", 0);
        queryWrapper.orderByDesc("create_time");
        Page<LabSample> page = new Page<>(pageNo, pageSize);
        IPage<LabSample> pageList = labSampleService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @Operation(summary = "样品-根据ID查询")
    @GetMapping(value = "/queryById")
    public Result<LabSample> queryById(@RequestParam(name = "id") String id) {
        LabSample sample = labSampleService.getById(id);
        if (sample == null) return Result.error("样品不存在");
        return Result.OK(sample);
    }

    @Operation(summary = "样品-新增")
    @PostMapping(value = "/add")
    public Result<LabSample> add(@RequestBody LabSample sample) {
        if (sample.getSampleName() == null || sample.getSampleName().trim().isEmpty()) {
            return Result.error("样品名称不能为空");
        }
        labSampleService.save(sample);
        return Result.OK("样品创建成功", sample);
    }

    @Operation(summary = "样品-编辑")
    @PutMapping(value = "/edit")
    public Result<LabSample> edit(@RequestBody LabSample sample) {
        if (sample.getId() == null) return Result.error("样品ID不能为空");
        labSampleService.updateById(sample);
        return Result.OK("样品更新成功", sample);
    }

    @Operation(summary = "样品-删除")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        List<String> idList = Arrays.asList(id.split(","));
        for (String sid : idList) {
            LabSample sample = labSampleService.getById(sid.trim());
            if (sample != null) {
                sample.setDelFlag(1);
                labSampleService.updateById(sample);
            }
        }
        return Result.OK("样品删除成功");
    }

    @Operation(summary = "样品-入库")
    @PostMapping(value = "/inbound")
    public Result<String> inbound(@RequestParam(name = "id") String id) {
        try {
            labSampleService.inbound(id);
            return Result.OK("样品入库成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "样品-开始测试")
    @PostMapping(value = "/startTest")
    public Result<String> startTest(@RequestParam(name = "id") String id,
            @RequestParam(name = "testItem", required = false) String testItem,
            @RequestParam(name = "testOperator", required = false) String testOperator) {
        try {
            labSampleService.startTest(id, testItem, testOperator);
            return Result.OK("开始测试成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "样品-完成测试")
    @PostMapping(value = "/completeTest")
    public Result<String> completeTest(@RequestParam(name = "id") String id,
            @RequestParam(name = "testResult", required = false) String testResult) {
        try {
            labSampleService.completeTest(id, testResult);
            return Result.OK("测试完成");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "样品-出库")
    @PostMapping(value = "/outbound")
    public Result<String> outbound(@RequestParam(name = "id") String id,
            @RequestParam(name = "reason", required = false) String reason) {
        try {
            labSampleService.outbound(id, reason);
            return Result.OK("样品出库成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "样品-报废")
    @PostMapping(value = "/scrap")
    public Result<String> scrap(@RequestParam(name = "id") String id,
            @RequestParam(name = "reason", required = false) String reason) {
        try {
            labSampleService.scrap(id, reason);
            return Result.OK("样品报废成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "样品-状态统计")
    @GetMapping(value = "/statusStats")
    public Result<Map<String, Object>> statusStats() {
        Map<String, Object> stats = new HashMap<>();
        String[] statusNames = {"待入库", "在库", "测试中", "已出库", "已报废"};
        for (int i = 0; i < 5; i++) {
            long count = labSampleService.count(
                new QueryWrapper<LabSample>().eq("status", i).eq("del_flag", 0));
            stats.put(statusNames[i], count);
        }
        long total = labSampleService.count(new QueryWrapper<LabSample>().eq("del_flag", 0));
        stats.put("总计", total);
        return Result.OK(stats);
    }
}
