package com.dms.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dms.device.entity.Device;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DeviceMapper extends BaseMapper<Device> {

    /** 按状态统计 */
    @Select("""
            SELECT status AS name, COUNT(1) AS value FROM device
            WHERE del_flag = 0 GROUP BY status
            """)
    List<Map<String, Object>> countByStatus();

    /** 按分类统计 */
    @Select("""
            SELECT IFNULL(c.category_name, '未分类') AS name, COUNT(1) AS value
            FROM device d LEFT JOIN device_category c ON c.id = d.category_id
            WHERE d.del_flag = 0
            GROUP BY d.category_id, c.category_name
            ORDER BY value DESC
            """)
    List<Map<String, Object>> countByCategory();

    /** 按使用场所统计（机房/教室/宿舍） */
    @Select("""
            SELECT location_type AS name, COUNT(1) AS value FROM device
            WHERE del_flag = 0 GROUP BY location_type
            """)
    List<Map<String, Object>> countByLocation();

    /** 按学院统计设备数量 */
    @Select("""
            SELECT c.dept_name AS name, COUNT(1) AS value
            FROM device d
            JOIN sys_dept cl ON cl.id = d.dept_id
            JOIN sys_dept c ON c.dept_type = 1 AND FIND_IN_SET(c.id, cl.ancestors)
            WHERE d.del_flag = 0
            GROUP BY c.id, c.dept_name
            ORDER BY value DESC
            """)
    List<Map<String, Object>> countByCollege();

    /** 按班级统计设备数量（Top 10） */
    @Select("""
            SELECT cl.dept_name AS name, COUNT(1) AS value
            FROM device d
            JOIN sys_dept cl ON cl.id = d.dept_id
            WHERE d.del_flag = 0 AND cl.dept_type = 3
            GROUP BY cl.id, cl.dept_name
            ORDER BY value DESC
            LIMIT 10
            """)
    List<Map<String, Object>> countByClassTop10();

    /** 设备状态名称 */
    @Select("SELECT COUNT(1) FROM device WHERE del_flag = 0 AND dept_id = #{deptId}")
    long countByDept(Long deptId);
}
