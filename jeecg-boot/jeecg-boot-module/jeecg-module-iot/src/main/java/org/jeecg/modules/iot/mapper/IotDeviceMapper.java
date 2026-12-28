package org.jeecg.modules.iot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jeecg.modules.iot.entity.IotDevice;

import java.util.List;

/**
 * IoT 设备 Mapper 接口
 *
 * 【原理解释】
 * 继承 MyBatis-Plus 的 BaseMapper，自动获得以下 CRUD 方法：
 * - insert(entity): 插入一条记录
 * - deleteById(id): 根据 ID 删除
 * - updateById(entity): 根据 ID 更新
 * - selectById(id): 根据 ID 查询
 * - selectList(wrapper): 条件查询列表
 * - selectPage(page, wrapper): 分页查询
 *
 * 额外的自定义方法通过 @Select 注解或 XML 映射文件实现。
 */
@Mapper
public interface IotDeviceMapper extends BaseMapper<IotDevice> {

    /**
     * 根据 ThingsBoard 设备 ID 查询本地设备记录
     *
     * 用途：当从 ThingsBoard 接收到设备数据时，通过此方法查找对应的本地设备信息。
     *
     * @param tbDeviceId ThingsBoard 设备 ID
     * @return 本地设备实体
     */
    @Select("SELECT * FROM iot_device WHERE tb_device_id = #{tbDeviceId} AND del_flag = 0")
    IotDevice selectByTbDeviceId(@Param("tbDeviceId") String tbDeviceId);

    /**
     * 根据设备名称查询（精确匹配）
     *
     * @param name 设备名称
     * @return 设备列表
     */
    @Select("SELECT * FROM iot_device WHERE name = #{name} AND del_flag = 0")
    List<IotDevice> selectByName(@Param("name") String name);

    /**
     * 查询所有已同步到 ThingsBoard 的设备
     *
     * @return 已同步的设备列表
     */
    @Select("SELECT * FROM iot_device WHERE sync_status = 1 AND del_flag = 0")
    List<IotDevice> selectAllSynced();
}
