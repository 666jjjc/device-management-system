package com.dms.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dms.device.entity.SysPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    /** 用户可见的菜单/目录（不含按钮） */
    @Select("""
            SELECT DISTINCT p.* FROM sys_permission p
            JOIN sys_role_permission rp ON rp.permission_id = p.id
            JOIN sys_user_role ur ON ur.role_id = rp.role_id
            WHERE ur.user_id = #{userId} AND p.status = 0 AND p.perm_type IN (1, 2)
            ORDER BY p.order_num
            """)
    List<SysPermission> selectMenusByUserId(@Param("userId") Long userId);

    /** 角色已分配的权限ID */
    @Select("SELECT permission_id FROM sys_role_permission WHERE role_id = #{roleId}")
    List<Long> selectPermissionIdsByRoleId(@Param("roleId") Long roleId);

    /** 校验权限标识是否重复 */
    @Select("SELECT COUNT(1) FROM sys_permission WHERE perms = #{perms} AND id <> #{id}")
    int countByPerms(@Param("perms") String perms, @Param("id") Long id);
}
