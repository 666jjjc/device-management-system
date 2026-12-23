package com.dms.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dms.device.entity.DeviceRepair;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DeviceRepairMapper extends BaseMapper<DeviceRepair> {

    /** 近 6 个月维修趋势 */
    @Select("""
            SELECT DATE_FORMAT(create_time, '%Y-%m') AS name, COUNT(1) AS value
            FROM device_repair
            WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)
            GROUP BY DATE_FORMAT(create_time, '%Y-%m')
            ORDER BY name
            """)
    List<Map<String, Object>> repairTrend();

    /** 维修状态分布 */
    @Select("SELECT repair_status AS name, COUNT(1) AS value FROM device_repair GROUP BY repair_status")
    List<Map<String, Object>> countByStatus();
}
