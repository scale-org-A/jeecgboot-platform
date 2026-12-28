package org.jeecg.modules.lab.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.lab.entity.LabProductionOrder;
import org.jeecg.modules.lab.mapper.LabProductionOrderMapper;
import org.jeecg.modules.lab.service.ILabProductionOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Slf4j
@Service
public class LabProductionOrderServiceImpl extends ServiceImpl<LabProductionOrderMapper, LabProductionOrder>
        implements ILabProductionOrderService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startProduction(String id) {
        LabProductionOrder order = this.getById(id);
        if (order == null) throw new RuntimeException("订单不存在");
        order.setStatus(1); // 生产中
        order.setActualStartDate(new Date());
        this.updateById(order);
        log.info("订单开始生产: no={}", order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeOrder(String id) {
        LabProductionOrder order = this.getById(id);
        if (order == null) throw new RuntimeException("订单不存在");
        order.setStatus(2); // 已完成
        order.setActualEndDate(new Date());
        order.setCompletedQuantity(order.getQuantity());
        this.updateById(order);
        log.info("订单完成: no={}", order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(String id) {
        LabProductionOrder order = this.getById(id);
        if (order == null) throw new RuntimeException("订单不存在");
        order.setStatus(3); // 已取消
        this.updateById(order);
        log.info("订单取消: no={}", order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markException(String id, String exceptionDesc) {
        LabProductionOrder order = this.getById(id);
        if (order == null) throw new RuntimeException("订单不存在");
        order.setStatus(4); // 异常
        order.setExceptionDesc(exceptionDesc);
        this.updateById(order);
        log.info("订单异常: no={}, desc={}", order.getOrderNo(), exceptionDesc);
    }
}
