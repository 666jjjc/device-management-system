package com.dms.device.controller;

import com.dms.device.common.Result;
import com.dms.device.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(dashboardService.overview());
    }

    @GetMapping("/status-chart")
    public Result<List<Map<String, Object>>> statusChart() {
        return Result.ok(dashboardService.statusChart());
    }

    @GetMapping("/category-chart")
    public Result<List<Map<String, Object>>> categoryChart() {
        return Result.ok(dashboardService.categoryChart());
    }

    @GetMapping("/location-chart")
    public Result<List<Map<String, Object>>> locationChart() {
        return Result.ok(dashboardService.locationChart());
    }

    @GetMapping("/college-chart")
    public Result<List<Map<String, Object>>> collegeChart() {
        return Result.ok(dashboardService.collegeChart());
    }

    @GetMapping("/class-chart")
    public Result<List<Map<String, Object>>> classChart() {
        return Result.ok(dashboardService.classChart());
    }

    @GetMapping("/repair-trend")
    public Result<List<Map<String, Object>>> repairTrend() {
        return Result.ok(dashboardService.repairTrend());
    }

    @GetMapping("/repair-status")
    public Result<List<Map<String, Object>>> repairStatus() {
        return Result.ok(dashboardService.repairStatusChart());
    }
}
