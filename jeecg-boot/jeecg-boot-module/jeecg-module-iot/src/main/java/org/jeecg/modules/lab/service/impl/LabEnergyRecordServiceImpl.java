package org.jeecg.modules.lab.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.lab.entity.LabEnergyRecord;
import org.jeecg.modules.lab.mapper.LabEnergyRecordMapper;
import org.jeecg.modules.lab.service.ILabEnergyRecordService;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LabEnergyRecordServiceImpl extends ServiceImpl<LabEnergyRecordMapper, LabEnergyRecord>
        implements ILabEnergyRecordService {
}
