package org.jeecg.modules.lab.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.lab.entity.LabProductionOrder;

public interface ILabProductionOrderService extends IService<LabProductionOrder> {

    /** 开始生产 */
    void startProduction(String id);

    /** 完成订单 */
    void completeOrder(String id);

    /** 取消订单 */
    void cancelOrder(String id);

    /** 标记异常 */
    void markException(String id, String exceptionDesc);
}
