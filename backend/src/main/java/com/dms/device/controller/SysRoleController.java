package com.dms.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dms.device.common.OperLog;
import com.dms.device.common.Result;
import com.dms.device.dto.RoleDTO;
import com.dms.device.entity.SysRole;
import com.dms.device.security.RequirePerm;
import com.dms.device.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/system/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final RoleService roleService;

    @GetMapping("/page")
    @RequirePerm("system:role:query")
    public Result<IPage<SysRole>> page(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Integer status) {
        return Result.ok(roleService.page(pageNum, pageSize, keyword, status));
    }

    @GetMapping("/options")
    public Result<List<SysRole>> options() {
        return Result.ok(roleService.options());
    }

    @GetMapping("/{id}/permissions")
    @RequirePerm("system:role:query")
    public Result<List<Long>> permissions(@PathVariable Long id) {
        return Result.ok(roleService.permissionIds(id));
    }

    @PostMapping
    @RequirePerm("system:role:add")
    @OperLog("角色管理")
    public Result<Void> save(@Valid @RequestBody RoleDTO dto) {
        roleService.save(dto);
        return Result.ok();
    }

    @PutMapping
    @RequirePerm("system:role:edit")
    @OperLog("角色管理")
    public Result<Void> update(@Valid @RequestBody RoleDTO dto) {
        roleService.update(dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequirePerm("system:role:delete")
    @OperLog("角色管理")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.ok();
    }
}
