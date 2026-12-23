package com.dms.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dms.device.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /** 用户拥有的角色标识 */
    @Select("""
            SELECT r.role_key FROM sys_role r
            JOIN sys_user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId} AND r.del_flag = 0 AND r.status = 0
            """)
    List<String> selectRoleKeys(@Param("userId") Long userId);

    /** 用户拥有的角色ID */
    @Select("SELECT role_id FROM sys_user_role WHERE user_id = #{userId}")
    List<Long> selectRoleIds(@Param("userId") Long userId);

    /** 用户数据范围（取最宽松的一个） */
    @Select("""
            SELECT MIN(r.data_scope) FROM sys_role r
            JOIN sys_user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId} AND r.del_flag = 0 AND r.status = 0
            """)
    Integer selectDataScope(@Param("userId") Long userId);

    /** 用户拥有的权限标识 */
    @Select("""
            SELECT DISTINCT p.perms FROM sys_permission p
            JOIN sys_role_permission rp ON rp.permission_id = p.id
            JOIN sys_user_role ur ON ur.role_id = rp.role_id
            WHERE ur.user_id = #{userId} AND p.status = 0 AND p.perms IS NOT NULL AND p.perms <> ''
            """)
    List<String> selectPermsByUserId(@Param("userId") Long userId);
}
