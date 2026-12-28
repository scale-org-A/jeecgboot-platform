package org.jeecg.modules.vform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.vform.entity.VformData;

/**
 * VForm 填报数据 Mapper 接口
 *
 * 【原理解释】
 * 继承 MyBatis-Plus 的 BaseMapper，自动获得标准 CRUD 能力。
 */
@Mapper
public interface VformDataMapper extends BaseMapper<VformData> {
}
