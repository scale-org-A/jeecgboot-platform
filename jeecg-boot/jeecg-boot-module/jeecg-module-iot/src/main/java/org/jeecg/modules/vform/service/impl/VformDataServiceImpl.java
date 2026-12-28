package org.jeecg.modules.vform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.vform.entity.VformData;
import org.jeecg.modules.vform.mapper.VformDataMapper;
import org.jeecg.modules.vform.service.IVformDataService;
import org.springframework.stereotype.Service;

/**
 * VForm 填报数据 Service 实现类
 */
@Slf4j
@Service
public class VformDataServiceImpl extends ServiceImpl<VformDataMapper, VformData> implements IVformDataService {
}
