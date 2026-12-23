package com.dms.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dms.device.common.OperLog;
import com.dms.device.common.Result;
import com.dms.device.entity.Device;
import com.dms.device.entity.DeviceRepair;
import com.dms.device.security.RequirePerm;
import com.dms.device.service.DeviceService;
import jakarta.servlet.http.HttpServletResponse;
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

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/device")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @GetMapping("/page")
    @RequirePerm("device:list:query")
    public Result<IPage<Device>> page(@RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "10") int pageSize,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Long categoryId,
                                      @RequestParam(required = false) Integer status,
                                      @RequestParam(required = false) Integer locationType,
                                      @RequestParam(required = false) Long deptId) {
        return Result.ok(deviceService.page(pageNum, pageSize, keyword, categoryId, status, locationType, deptId));
    }

    @GetMapping("/{id}")
    @RequirePerm("device:list:detail")
    public Result<Device> detail(@PathVariable Long id) {
        return Result.ok(deviceService.detail(id));
    }

    @GetMapping("/{id}/repairs")
    @RequirePerm("device:list:detail")
    public Result<List<DeviceRepair>> repairs(@PathVariable Long id) {
        return Result.ok(deviceService.repairs(id));
    }

    @PostMapping
    @RequirePerm("device:list:add")
    @OperLog("设备台账")
    public Result<Void> save(@RequestBody Device device) {
        deviceService.save(device);
        return Result.ok();
    }

    @PutMapping
    @RequirePerm("device:list:edit")
    @OperLog("设备台账")
    public Result<Void> update(@RequestBody Device device) {
        deviceService.update(device);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequirePerm("device:list:delete")
    @OperLog("设备台账")
    public Result<Void> delete(@PathVariable Long id) {
        deviceService.delete(id);
        return Result.ok();
    }

    @GetMapping("/export")
    @RequirePerm("device:list:export")
    @OperLog("设备台账导出")
    public void export(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(required = false) Long deptId,
                       HttpServletResponse response) throws IOException {
        String csv = deviceService.exportCsv(keyword, status, deptId);
        String fileName = URLEncoder.encode("设备台账.csv", StandardCharsets.UTF_8);
        response.setContentType("text/csv;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + fileName);
        response.getOutputStream().write(csv.getBytes(StandardCharsets.UTF_8));
        response.flushBuffer();
    }
}
