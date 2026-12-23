package com.dms.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dms.device.common.BusinessException;
import com.dms.device.dto.RoleDTO;
import com.dms.device.entity.SysRole;
import com.dms.device.entity.SysRolePermission;
import com.dms.device.entity.SysUserRole;
import com.dms.device.mapper.SysRoleMapper;
import com.dms.device.mapper.SysRolePermissionMapper;
import com.dms.device.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 角色服务
 */
@Service
@RequiredArgsConstructor
public class RoleService {

    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;

    public IPage<SysRole> page(int pageNum, int pageSize, String keyword, Integer status) {
        Page<SysRole> page = new Page<>(pageNum, pageSize);
        return roleMapper.selectPage(page, Wrappers.<SysRole>lambdaQuery()
                .like(keyword != null && !keyword.isBlank(), SysRole::getRoleName, keyword)
                .eq(status != null, SysRole::getStatus, status)
                .orderByAsc(SysRole::getOrderNum, SysRole::getId));
    }

    public List<SysRole> options() {
        return roleMapper.selectList(Wrappers.<SysRole>lambdaQuery()
                .eq(SysRole::getStatus, 0)
                .orderByAsc(SysRole::getOrderNum));
    }

    public List<Long> permissionIds(Long roleId) {
        return rolePermissionMapper.selectList(Wrappers.<SysRolePermission>lambdaQuery()
                        .eq(SysRolePermission::getRoleId, roleId))
                .stream().map(SysRolePermission::getPermissionId).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(RoleDTO dto) {
        checkRoleKey(dto.getRoleKey(), -1L);
        SysRole role = new SysRole();
        role.setRoleName(dto.getRoleName());
        role.setRoleKey(dto.getRoleKey());
        role.setDataScope(dto.getDataScope() == null ? 4 : dto.getDataScope());
        role.setOrderNum(dto.getOrderNum() == null ? 1 : dto.getOrderNum());
        role.setStatus(dto.getStatus() == null ? 0 : dto.getStatus());
        role.setRemark(dto.getRemark());
        role.setDelFlag(0);
        roleMapper.insert(role);
        assignPermissions(role.getId(), dto.getPermissionIds());
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(RoleDTO dto) {
        SysRole old = roleMapper.selectById(dto.getId());
        if (old == null) {
            throw new BusinessException("角色不存在");
        }
        checkRoleKey(dto.getRoleKey(), dto.getId());
        SysRole role = new SysRole();
        role.setId(dto.getId());
        role.setRoleName(dto.getRoleName());
        role.setRoleKey(dto.getRoleKey());
        role.setDataScope(dto.getDataScope());
        role.setOrderNum(dto.getOrderNum());
        role.setStatus(dto.getStatus());
        role.setRemark(dto.getRemark());
        roleMapper.updateById(role);
        rolePermissionMapper.delete(Wrappers.<SysRolePermission>lambdaQuery()
                .eq(SysRolePermission::getRoleId, dto.getId()));
        assignPermissions(dto.getId(), dto.getPermissionIds());
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        long used = userRoleMapper.selectCount(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getRoleId, id));
        if (used > 0) {
            throw new BusinessException("该角色已分配给用户，无法删除");
        }
        rolePermissionMapper.delete(Wrappers.<SysRolePermission>lambdaQuery()
                .eq(SysRolePermission::getRoleId, id));
        roleMapper.deleteById(id);
    }

    private void assignPermissions(Long roleId, List<Long> permissionIds) {
        if (permissionIds == null || permissionIds.isEmpty()) {
            return;
        }
        List<SysRolePermission> list = new ArrayList<>();
        for (Long permissionId : permissionIds) {
            list.add(new SysRolePermission(null, roleId, permissionId));
        }
        for (SysRolePermission rp : list) {
            rolePermissionMapper.insert(rp);
        }
    }

    private void checkRoleKey(String roleKey, Long id) {
        long count = roleMapper.selectCount(Wrappers.<SysRole>lambdaQuery()
                .eq(SysRole::getRoleKey, roleKey)
                .ne(id > 0, SysRole::getId, id));
        if (count > 0) {
            throw new BusinessException("角色标识已存在：" + roleKey);
        }
    }
}
