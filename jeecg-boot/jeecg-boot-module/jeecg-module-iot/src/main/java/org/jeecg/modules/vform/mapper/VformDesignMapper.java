package org.jeecg.modules.vform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.vform.entity.VformDesign;

/**
 * VForm 表单设计 Mapper 接口
 *
 * 【原理解释】
 * 继承 MyBatis-Plus 的 BaseMapper，自动获得标准 CRUD 能力，
 * 表单设计场景无复杂自定义 SQL 需求，故不额外编写 XML 映射。
 */
@Mapper
public interface VformDesignMapper extends BaseMapper<VformDesign> {
}
