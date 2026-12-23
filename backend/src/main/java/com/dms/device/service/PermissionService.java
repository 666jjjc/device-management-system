package com.dms.device.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dms.device.common.BusinessException;
import com.dms.device.entity.SysPermission;
import com.dms.device.mapper.SysPermissionMapper;
import com.dms.device.security.LoginUser;
import com.dms.device.security.UserContext;
import com.dms.device.vo.RouteVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 权限 / 菜单服务（三级：模块 - 目录 - 按钮）
 */
@Service
@RequiredArgsConstructor
public class PermissionService {

    private final SysPermissionMapper permissionMapper;

    /** 完整权限树（含按钮），用于菜单管理 / 角色授权 */
    public List<SysPermission> tree() {
        List<SysPermission> list = permissionMapper.selectList(Wrappers.<SysPermission>lambdaQuery()
                .orderByAsc(SysPermission::getOrderNum, SysPermission::getId));
        return buildTree(list);
    }

    public List<SysPermission> list() {
        return permissionMapper.selectList(Wrappers.<SysPermission>lambdaQuery()
                .orderByAsc(SysPermission::getOrderNum, SysPermission::getId));
    }

    /** 当前用户的菜单路由（模块 + 目录） */
    public List<RouteVO> routes() {
        LoginUser user = UserContext.require();
        List<SysPermission> menus = user.isAdmin()
                ? permissionMapper.selectList(Wrappers.<SysPermission>lambdaQuery()
                    .eq(SysPermission::getPermType, 1).or().eq(SysPermission::getPermType, 2))
                : permissionMapper.selectMenusByUserId(user.getUserId());

        List<RouteVO> routeList = new ArrayList<>();
        for (SysPermission p : menus) {
            if (p.getStatus() != null && p.getStatus() == 1) {
                continue;
            }
            if (p.getVisible() != null && p.getVisible() == 1) {
                continue;
            }
            RouteVO vo = new RouteVO();
            vo.setId(p.getId());
            vo.setParentId(p.getParentId());
            vo.setName(p.getPermName());
            vo.setPath(p.getPath());
            vo.setComponent(p.getComponent());
            vo.setIcon(p.getIcon());
            vo.setType(p.getPermType());
            routeList.add(vo);
        }
        return buildRouteTree(routeList);
    }

    public void save(SysPermission permission) {
        if (permission.getPerms() != null && !permission.getPerms().isBlank()) {
            int count = permissionMapper.countByPerms(permission.getPerms(), -1L);
            if (count > 0) {
                throw new BusinessException("权限标识已存在：" + permission.getPerms());
            }
        }
        permission.setId(null);
        permission.setParentId(permission.getParentId() == null ? 0L : permission.getParentId());
        permission.setStatus(permission.getStatus() == null ? 0 : permission.getStatus());
        permission.setVisible(permission.getVisible() == null ? 0 : permission.getVisible());
        permission.setOrderNum(permission.getOrderNum() == null ? 1 : permission.getOrderNum());
        permissionMapper.insert(permission);
    }

    public void update(SysPermission permission) {
        if (permission.getPerms() != null && !permission.getPerms().isBlank()) {
            int count = permissionMapper.countByPerms(permission.getPerms(), permission.getId());
            if (count > 0) {
                throw new BusinessException("权限标识已存在：" + permission.getPerms());
            }
        }
        permissionMapper.updateById(permission);
    }

    public void delete(Long id) {
        long children = permissionMapper.selectCount(Wrappers.<SysPermission>lambdaQuery()
                .eq(SysPermission::getParentId, id));
        if (children > 0) {
            throw new BusinessException("存在下级菜单/按钮，请先删除下级");
        }
        permissionMapper.deleteById(id);
    }

    /** 角色已授权的权限ID集合 */
    public List<Long> permissionIdsByRole(Long roleId) {
        return permissionMapper.selectPermissionIdsByRoleId(roleId);
    }

    private List<SysPermission> buildTree(List<SysPermission> list) {
        Map<Long, SysPermission> map = list.stream()
                .collect(Collectors.toMap(SysPermission::getId, p -> p, (a, b) -> a));
        List<SysPermission> roots = new ArrayList<>();
        for (SysPermission p : list) {
            SysPermission parent = map.get(p.getParentId());
            if (parent == null) {
                roots.add(p);
            } else {
                parent.getChildren().add(p);
            }
        }
        return roots;
    }

    private List<RouteVO> buildRouteTree(List<RouteVO> list) {
        Map<Long, RouteVO> map = list.stream()
                .collect(Collectors.toMap(RouteVO::getId, r -> r, (a, b) -> a));
        List<RouteVO> roots = new ArrayList<>();
        for (RouteVO r : list) {
            RouteVO parent = map.get(r.getParentId());
            if (parent == null) {
                roots.add(r);
            } else {
                parent.getChildren().add(r);
            }
        }
        return roots;
    }
}
