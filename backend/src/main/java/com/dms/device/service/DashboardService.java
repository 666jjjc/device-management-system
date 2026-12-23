package com.dms.device.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dms.device.entity.DeviceRepair;
import com.dms.device.mapper.DeviceMapper;
import com.dms.device.mapper.DeviceRepairMapper;
import com.dms.device.mapper.SysDeptMapper;
import com.dms.device.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 首页看板统计服务
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DeviceMapper deviceMapper;
    private final DeviceRepairMapper repairMapper;
    private final SysDeptMapper deptMapper;
    private final SysUserMapper userMapper;

    public Map<String, Object> overview() {
        long total = deviceMapper.selectCount(Wrappers.<com.dms.device.entity.Device>lambdaQuery());
        long inUse = deviceMapper.selectCount(Wrappers.<com.dms.device.entity.Device>lambdaQuery()
                .eq(com.dms.device.entity.Device::getStatus, 1));
        long idle = deviceMapper.selectCount(Wrappers.<com.dms.device.entity.Device>lambdaQuery()
                .eq(com.dms.device.entity.Device::getStatus, 2));
        long repairing = deviceMapper.selectCount(Wrappers.<com.dms.device.entity.Device>lambdaQuery()
                .eq(com.dms.device.entity.Device::getStatus, 3));
        long scrapped = deviceMapper.selectCount(Wrappers.<com.dms.device.entity.Device>lambdaQuery()
                .eq(com.dms.device.entity.Device::getStatus, 4));
        long colleges = deptMapper.selectCount(Wrappers.<com.dms.device.entity.SysDept>lambdaQuery()
                .eq(com.dms.device.entity.SysDept::getDeptType, 1));
        long classes = deptMapper.selectCount(Wrappers.<com.dms.device.entity.SysDept>lambdaQuery()
                .eq(com.dms.device.entity.SysDept::getDeptType, 3));
        long users = userMapper.selectCount(Wrappers.<com.dms.device.entity.SysUser>lambdaQuery());
        long pendingRepair = repairMapper.selectCount(Wrappers.<DeviceRepair>lambdaQuery()
                .eq(DeviceRepair::getRepairStatus, 0));

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("total", total);
        map.put("inUse", inUse);
        map.put("idle", idle);
        map.put("repairing", repairing);
        map.put("scrapped", scrapped);
        map.put("colleges", colleges);
        map.put("classes", classes);
        map.put("users", users);
        map.put("pendingRepair", pendingRepair);
        map.put("inUseRate", total == 0 ? 0 : Math.round(inUse * 1000.0 / total) / 10.0);
        return map;
    }

    public List<Map<String, Object>> statusChart() {
        Map<Integer, String> names = new HashMap<>();
        names.put(1, "在用");
        names.put(2, "闲置");
        names.put(3, "维修中");
        names.put(4, "已报废");
        List<Map<String, Object>> source = deviceMapper.countByStatus();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> item : source) {
            Integer status = ((Number) item.get("name")).intValue();
            result.add(Map.of("name", names.getOrDefault(status, "其他"), "value", item.get("value")));
        }
        return result;
    }

    public List<Map<String, Object>> categoryChart() {
        return deviceMapper.countByCategory();
    }

    public List<Map<String, Object>> locationChart() {
        Map<Integer, String> names = new HashMap<>();
        names.put(1, "机房");
        names.put(2, "教室");
        names.put(3, "宿舍");
        List<Map<String, Object>> source = deviceMapper.countByLocation();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> item : source) {
            Integer type = ((Number) item.get("name")).intValue();
            result.add(Map.of("name", names.getOrDefault(type, "其他"), "value", item.get("value")));
        }
        return result;
    }

    public List<Map<String, Object>> collegeChart() {
        return deviceMapper.countByCollege();
    }

    public List<Map<String, Object>> classChart() {
        return deviceMapper.countByClassTop10();
    }

    public List<Map<String, Object>> repairTrend() {
        return repairMapper.repairTrend();
    }

    public List<Map<String, Object>> repairStatusChart() {
        List<Map<String, Object>> source = repairMapper.countByStatus();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> item : source) {
            int status = ((Number) item.get("name")).intValue();
            result.add(Map.of("name", DeviceRepairService.statusText(status), "value", item.get("value")));
        }
        return result;
    }
}
