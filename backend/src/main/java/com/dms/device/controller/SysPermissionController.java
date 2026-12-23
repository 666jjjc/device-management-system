package com.dms.device.controller;

import com.dms.device.common.OperLog;
import com.dms.device.common.Result;
import com.dms.device.entity.SysPermission;
import com.dms.device.security.RequirePerm;
import com.dms.device.service.PermissionService;
import com.dms.device.vo.RouteVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/system/menu")
@RequiredArgsConstructor
public class SysPermissionController {

    private final PermissionService permissionService;

    /** 当前用户菜单 */
    @GetMapping("/routes")
    public Result<List<RouteVO>> routes() {
        return Result.ok(permissionService.routes());
    }

    /** 完整权限树（菜单管理） */
    @GetMapping("/tree")
    @RequirePerm("system:menu:query")
    public Result<List<SysPermission>> tree() {
        return Result.ok(permissionService.tree());
    }

    @GetMapping("/list")
    public Result<List<SysPermission>> list() {
        return Result.ok(permissionService.list());
    }

    @PostMapping
    @RequirePerm("system:menu:add")
    @OperLog("菜单权限")
    public Result<Void> save(@RequestBody SysPermission permission) {
        permissionService.save(permission);
        return Result.ok();
    }

    @PutMapping
    @RequirePerm("system:menu:edit")
    @OperLog("菜单权限")
    public Result<Void> update(@RequestBody SysPermission permission) {
        permissionService.update(permission);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequirePerm("system:menu:delete")
    @OperLog("菜单权限")
    public Result<Void> delete(@PathVariable Long id) {
        permissionService.delete(id);
        return Result.ok();
    }
}
