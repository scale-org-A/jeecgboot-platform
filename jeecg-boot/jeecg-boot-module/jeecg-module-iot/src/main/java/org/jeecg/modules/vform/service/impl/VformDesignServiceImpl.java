package org.jeecg.modules.vform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.vform.entity.VformDesign;
import org.jeecg.modules.vform.mapper.VformDesignMapper;
import org.jeecg.modules.vform.service.IVformDesignService;
import org.springframework.stereotype.Service;

/**
 * VForm 表单设计 Service 实现类
 *
 * 【原理解释】
 * 纯 CRUD 场景，直接继承 MyBatis-Plus ServiceImpl 即可，
 * 无额外事务编排需求（设计与填报为独立操作）。
 */
@Slf4j
@Service
public class VformDesignServiceImpl extends ServiceImpl<VformDesignMapper, VformDesign> implements IVformDesignService {
}
