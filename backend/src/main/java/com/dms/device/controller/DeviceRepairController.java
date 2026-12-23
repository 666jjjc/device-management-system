package com.dms.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dms.device.common.OperLog;
import com.dms.device.common.Result;
import com.dms.device.entity.DeviceRepair;
import com.dms.device.security.RequirePerm;
import com.dms.device.service.DeviceRepairService;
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
@RequestMapping("/device/repair")
@RequiredArgsConstructor
public class DeviceRepairController {

    private final DeviceRepairService repairService;

    @GetMapping("/page")
    @RequirePerm("device:repair:query")
    public Result<IPage<DeviceRepair>> page(@RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "10") int pageSize,
                                            @RequestParam(required = false) Integer repairStatus,
                                            @RequestParam(required = false) String keyword) {
        return Result.ok(repairService.page(pageNum, pageSize, repairStatus, keyword));
    }

    @GetMapping("/recent")
    public Result<List<DeviceRepair>> recent(@RequestParam(defaultValue = "5") int limit) {
        return Result.ok(repairService.recent(limit));
    }

    @PostMapping
    @RequirePerm("device:repair:add")
    @OperLog("维修工单")
    public Result<Void> save(@RequestBody DeviceRepair repair) {
        repairService.save(repair);
        return Result.ok();
    }

    @PutMapping
    @RequirePerm("device:repair:edit")
    @OperLog("维修工单")
    public Result<Void> update(@RequestBody DeviceRepair repair) {
        repairService.update(repair);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequirePerm("device:repair:delete")
    @OperLog("维修工单")
    public Result<Void> delete(@PathVariable Long id) {
        repairService.delete(id);
        return Result.ok();
    }
}
