package org.jeecg.modules.lab.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.lab.entity.LabSample;

public interface ILabSampleService extends IService<LabSample> {

    /** 样品入库 */
    void inbound(String id);

    /** 开始测试 */
    void startTest(String id, String testItem, String testOperator);

    /** 完成测试 */
    void completeTest(String id, String testResult);

    /** 样品出库 */
    void outbound(String id, String reason);

    /** 样品报废 */
    void scrap(String id, String reason);
}
