package org.jeecg.modules.lab.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.lab.entity.LabSample;
import org.jeecg.modules.lab.mapper.LabSampleMapper;
import org.jeecg.modules.lab.service.ILabSampleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Slf4j
@Service
public class LabSampleServiceImpl extends ServiceImpl<LabSampleMapper, LabSample>
        implements ILabSampleService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void inbound(String id) {
        LabSample sample = this.getById(id);
        if (sample == null) throw new RuntimeException("样品不存在");
        sample.setStatus(1); // 在库
        this.updateById(sample);
        log.info("样品入库: code={}", sample.getSampleCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startTest(String id, String testItem, String testOperator) {
        LabSample sample = this.getById(id);
        if (sample == null) throw new RuntimeException("样品不存在");
        sample.setStatus(2); // 测试中
        sample.setTestItem(testItem);
        sample.setTestOperator(testOperator);
        sample.setTestTime(new Date());
        this.updateById(sample);
        log.info("样品开始测试: code={}, item={}", sample.getSampleCode(), testItem);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeTest(String id, String testResult) {
        LabSample sample = this.getById(id);
        if (sample == null) throw new RuntimeException("样品不存在");
        sample.setTestResult(testResult);
        this.updateById(sample);
        log.info("样品测试完成: code={}, result={}", sample.getSampleCode(), testResult);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void outbound(String id, String reason) {
        LabSample sample = this.getById(id);
        if (sample == null) throw new RuntimeException("样品不存在");
        sample.setStatus(3); // 已出库
        sample.setOutboundTime(new Date());
        sample.setOutboundReason(reason);
        this.updateById(sample);
        log.info("样品出库: code={}, reason={}", sample.getSampleCode(), reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void scrap(String id, String reason) {
        LabSample sample = this.getById(id);
        if (sample == null) throw new RuntimeException("样品不存在");
        sample.setStatus(4); // 已报废
        sample.setScrapTime(new Date());
        sample.setScrapReason(reason);
        this.updateById(sample);
        log.info("样品报废: code={}, reason={}", sample.getSampleCode(), reason);
    }
}
