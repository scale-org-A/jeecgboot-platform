package org.jeecg.modules.lab.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.lab.entity.LabWorkOrder;

public interface ILabWorkOrderService extends IService<LabWorkOrder> {

    /** 开始执行工单 */
    void startWork(String id);

    /** 完成工单 */
    void completeWork(String id, int completedQty, int defectQty);

    /** 标记异常 */
    void markException(String id, String exceptionType, String exceptionDesc);
}
