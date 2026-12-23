package com.dms.device.controller;

import com.dms.device.common.OperLog;
import com.dms.device.common.Result;
import com.dms.device.entity.DeviceCategory;
import com.dms.device.security.RequirePerm;
import com.dms.device.service.DeviceCategoryService;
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
@RequestMapping("/device/category")
@RequiredArgsConstructor
public class DeviceCategoryController {

    private final DeviceCategoryService categoryService;

    @GetMapping("/tree")
    @RequirePerm("device:category:query")
    public Result<List<DeviceCategory>> tree() {
        return Result.ok(categoryService.tree());
    }

    @GetMapping("/list")
    public Result<List<DeviceCategory>> list() {
        return Result.ok(categoryService.list());
    }

    @PostMapping
    @RequirePerm("device:category:add")
    @OperLog("设备分类")
    public Result<Void> save(@RequestBody DeviceCategory category) {
        categoryService.save(category);
        return Result.ok();
    }

    @PutMapping
    @RequirePerm("device:category:edit")
    @OperLog("设备分类")
    public Result<Void> update(@RequestBody DeviceCategory category) {
        categoryService.update(category);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequirePerm("device:category:delete")
    @OperLog("设备分类")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.ok();
    }
}
