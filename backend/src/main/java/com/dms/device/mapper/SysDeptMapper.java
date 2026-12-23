package com.dms.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dms.device.entity.SysDept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysDeptMapper extends BaseMapper<SysDept> {

    /** 查询某部门及其所有下级部门ID */
    @Select("""
            SELECT id FROM sys_dept
            WHERE del_flag = 0 AND (id = #{deptId} OR FIND_IN_SET(#{deptId}, ancestors))
            """)
    List<Long> selectSelfAndChildrenIds(@Param("deptId") Long deptId);

    /** 查询某类型的所有部门 */
    @Select("SELECT * FROM sys_dept WHERE del_flag = 0 AND dept_type = #{deptType} ORDER BY order_num")
    List<SysDept> selectByType(@Param("deptType") Integer deptType);

    /** 查询部门的学院名称 */
    @Select("""
            SELECT c.dept_name FROM sys_dept c
            JOIN sys_dept d ON FIND_IN_SET(c.id, d.ancestors)
            WHERE d.id = #{deptId} AND c.dept_type = 1 LIMIT 1
            """)
    String selectCollegeName(@Param("deptId") Long deptId);
}
