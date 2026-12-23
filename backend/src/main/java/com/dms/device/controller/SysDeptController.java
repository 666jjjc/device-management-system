package com.dms.device.controller;

import com.dms.device.common.OperLog;
import com.dms.device.common.Result;
import com.dms.device.dto.DeptDTO;
import com.dms.device.entity.SysDept;
import com.dms.device.security.RequirePerm;
import com.dms.device.service.DeptService;
import jakarta.validation.Valid;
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
@RequestMapping("/system/dept")
@RequiredArgsConstructor
public class SysDeptController {

    private final DeptService deptService;

    @GetMapping("/tree")
    public Result<List<SysDept>> tree() {
        return Result.ok(deptService.tree());
    }

    @GetMapping("/list")
    public Result<List<SysDept>> list() {
        return Result.ok(deptService.list());
    }

    @GetMapping("/type/{deptType}")
    public Result<List<SysDept>> listByType(@PathVariable Integer deptType) {
        return Result.ok(deptService.listByType(deptType));
    }

    @PostMapping
    @RequirePerm("system:dept:add")
    @OperLog("组织架构")
    public Result<Void> save(@Valid @RequestBody DeptDTO dto) {
        deptService.save(dto);
        return Result.ok();
    }

    @PutMapping
    @RequirePerm("system:dept:edit")
    @OperLog("组织架构")
    public Result<Void> update(@Valid @RequestBody DeptDTO dto) {
        deptService.update(dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequirePerm("system:dept:delete")
    @OperLog("组织架构")
    public Result<Void> delete(@PathVariable Long id) {
        deptService.delete(id);
        return Result.ok();
    }
}
