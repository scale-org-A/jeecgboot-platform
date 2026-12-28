package org.jeecg.modules.lab.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.lab.entity.LabWorkOrder;
import org.jeecg.modules.lab.mapper.LabWorkOrderMapper;
import org.jeecg.modules.lab.service.ILabWorkOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Slf4j
@Service
public class LabWorkOrderServiceImpl extends ServiceImpl<LabWorkOrderMapper, LabWorkOrder>
        implements ILabWorkOrderService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startWork(String id) {
        LabWorkOrder wo = this.getById(id);
        if (wo == null) throw new RuntimeException("工单不存在");
        wo.setStatus(1); // 执行中
        wo.setStartTime(new Date());
        this.updateById(wo);
        log.info("工单开始执行: no={}", wo.getWorkOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeWork(String id, int completedQty, int defectQty) {
        LabWorkOrder wo = this.getById(id);
        if (wo == null) throw new RuntimeException("工单不存在");
        wo.setStatus(2); // 已完成
        wo.setCompletedQuantity(completedQty);
        wo.setDefectQuantity(defectQty);
        wo.setProgress(100);
        wo.setEndTime(new Date());
        this.updateById(wo);
        log.info("工单完成: no={}, qty={}, defect={}", wo.getWorkOrderNo(), completedQty, defectQty);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markException(String id, String exceptionType, String exceptionDesc) {
        LabWorkOrder wo = this.getById(id);
        if (wo == null) throw new RuntimeException("工单不存在");
        wo.setStatus(3); // 异常暂停
        wo.setExceptionType(exceptionType);
        wo.setExceptionDesc(exceptionDesc);
        this.updateById(wo);
        log.info("工单异常: no={}, type={}", wo.getWorkOrderNo(), exceptionType);
    }
}
