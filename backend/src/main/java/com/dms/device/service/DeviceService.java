package com.dms.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dms.device.common.BusinessException;
import com.dms.device.entity.Device;
import com.dms.device.entity.DeviceCategory;
import com.dms.device.entity.DeviceRepair;
import com.dms.device.entity.SysDept;
import com.dms.device.mapper.DeviceCategoryMapper;
import com.dms.device.mapper.DeviceMapper;
import com.dms.device.mapper.DeviceRepairMapper;
import com.dms.device.mapper.SysDeptMapper;
import com.dms.device.security.LoginUser;
import com.dms.device.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 设备台账服务
 */
@Service
@RequiredArgsConstructor
public class DeviceService {

    public static final Map<Integer, String> STATUS_NAMES = Map.of(
            1, "在用", 2, "闲置", 3, "维修中", 4, "已报废");
    public static final Map<Integer, String> LOCATION_NAMES = Map.of(
            1, "机房", 2, "教室", 3, "宿舍");

    private final DeviceMapper deviceMapper;
    private final DeviceCategoryMapper categoryMapper;
    private final SysDeptMapper deptMapper;
    private final DeviceRepairMapper repairMapper;

    public IPage<Device> page(int pageNum, int pageSize, String keyword, Long categoryId,
                              Integer status, Integer locationType, Long deptId) {
        Page<Device> page = new Page<>(pageNum, pageSize);
        var wrapper = Wrappers.<Device>lambdaQuery()
                .and(keyword != null && !keyword.isBlank(), w -> w
                        .like(Device::getDeviceName, keyword).or()
                        .like(Device::getDeviceCode, keyword).or()
                        .like(Device::getRoomName, keyword).or()
                        .like(Device::getIp, keyword))
                .eq(categoryId != null, Device::getCategoryId, categoryId)
                .eq(status != null, Device::getStatus, status)
                .eq(locationType != null, Device::getLocationType, locationType)
                .orderByDesc(Device::getId);

        if (deptId != null) {
            wrapper.in(Device::getDeptId, deptMapper.selectSelfAndChildrenIds(deptId));
        } else {
            applyDataScope(wrapper);
        }

        IPage<Device> result = deviceMapper.selectPage(page, wrapper);
        enrich(result.getRecords());
        return result;
    }

    public Device detail(Long id) {
        Device device = deviceMapper.selectById(id);
        if (device == null) {
            throw new BusinessException("设备不存在");
        }
        enrich(List.of(device));
        return device;
    }

    /** 设备关联的维修记录 */
    public List<DeviceRepair> repairs(Long deviceId) {
        List<DeviceRepair> list = repairMapper.selectList(Wrappers.<DeviceRepair>lambdaQuery()
                .eq(DeviceRepair::getDeviceId, deviceId)
                .orderByDesc(DeviceRepair::getCreateTime));
        for (DeviceRepair repair : list) {
            Device device = deviceMapper.selectById(repair.getDeviceId());
            if (device != null) {
                repair.setDeviceName(device.getDeviceName());
                repair.setDeviceCode(device.getDeviceCode());
            }
        }
        return list;
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(Device device) {
        checkCode(device.getDeviceCode(), -1L);
        device.setId(null);
        device.setDelFlag(0);
        device.setCreateBy(UserContext.userId());
        if (device.getStatus() == null) {
            device.setStatus(1);
        }
        deviceMapper.insert(device);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Device device) {
        Device old = deviceMapper.selectById(device.getId());
        if (old == null) {
            throw new BusinessException("设备不存在");
        }
        checkCode(device.getDeviceCode(), device.getId());
        deviceMapper.updateById(device);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        deviceMapper.deleteById(id);
    }

    /** 导出 CSV（带 BOM，Excel 直接打开不乱码） */
    public String exportCsv(String keyword, Integer status, Long deptId) {
        Page<Device> page = new Page<>(1, 500);
        var wrapper = Wrappers.<Device>lambdaQuery()
                .and(keyword != null && !keyword.isBlank(), w -> w
                        .like(Device::getDeviceName, keyword).or()
                        .like(Device::getDeviceCode, keyword))
                .eq(status != null, Device::getStatus, status);
        if (deptId != null) {
            wrapper.in(Device::getDeptId, deptMapper.selectSelfAndChildrenIds(deptId));
        } else {
            applyDataScope(wrapper);
        }
        List<Device> devices = deviceMapper.selectPage(page, wrapper).getRecords();
        enrich(devices);

        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("设备编号,设备名称,分类,归属班级,场所类型,场所名称,品牌,型号,状态,购置日期\n");
        for (Device d : devices) {
            sb.append(csv(d.getDeviceCode())).append(',')
                    .append(csv(d.getDeviceName())).append(',')
                    .append(csv(d.getCategoryName())).append(',')
                    .append(csv(d.getDeptName())).append(',')
                    .append(csv(LOCATION_NAMES.getOrDefault(d.getLocationType(), ""))).append(',')
                    .append(csv(d.getRoomName())).append(',')
                    .append(csv(d.getBrand())).append(',')
                    .append(csv(d.getModel())).append(',')
                    .append(csv(STATUS_NAMES.getOrDefault(d.getStatus(), ""))).append(',')
                    .append(d.getPurchaseDate() == null ? "" : d.getPurchaseDate()).append('\n');
        }
        return sb.toString();
    }

    // ==================== AI 助手数据查询 ====================

    /** 设备总览摘要 */
    public String aiSummary() {
        List<Device> devices = scopedDevices();
        long total = devices.size();
        long inUse = devices.stream().filter(d -> d.getStatus() != null && d.getStatus() == 1).count();
        long idle = devices.stream().filter(d -> d.getStatus() != null && d.getStatus() == 2).count();
        long repairing = devices.stream().filter(d -> d.getStatus() != null && d.getStatus() == 3).count();
        long scrapped = devices.stream().filter(d -> d.getStatus() != null && d.getStatus() == 4).count();
        long room = devices.stream().filter(d -> d.getLocationType() != null && d.getLocationType() == 1).count();
        long classroom = devices.stream().filter(d -> d.getLocationType() != null && d.getLocationType() == 2).count();
        long dorm = devices.stream().filter(d -> d.getLocationType() != null && d.getLocationType() == 3).count();
        return "设备总数 %d 台：在用 %d、闲置 %d、维修中 %d、已报废 %d；机房 %d 台、教室 %d 台、宿舍 %d 台。"
                .formatted(total, inUse, idle, repairing, scrapped, room, classroom, dorm);
    }

    /** 按条件查询设备，供 AI 使用 */
    public List<Device> aiQuery(String keyword, String statusName, String className, int limit) {
        List<Device> scopeDevices = scopedDevices();
        Integer status = statusName == null ? null : switch (statusName) {
            case "在用" -> 1;
            case "闲置" -> 2;
            case "维修中", "维修" -> 3;
            case "已报废", "报废" -> 4;
            default -> null;
        };
        List<Device> matched = new ArrayList<>();
        for (Device d : scopeDevices) {
            boolean ok = true;
            if (status != null && !status.equals(d.getStatus())) {
                ok = false;
            }
            if (keyword != null && !keyword.isBlank()) {
                String k = keyword.toLowerCase();
                String text = (safe(d.getDeviceName()) + safe(d.getDeviceCode()) + safe(d.getRoomName())
                        + safe(d.getBrand()) + safe(d.getModel())).toLowerCase();
                if (!text.contains(k)) {
                    ok = false;
                }
            }
            if (className != null && !className.isBlank()) {
                SysDept dept = d.getDeptId() == null ? null : deptMapper.selectById(d.getDeptId());
                if (dept == null || !dept.getDeptName().contains(className)) {
                    ok = false;
                }
            }
            if (ok) {
                matched.add(d);
            }
            if (matched.size() >= limit) {
                break;
            }
        }
        return matched;
    }

    /** 按班级汇总设备 */
    public String aiClassSummary(String className) {
        List<Device> devices = scopedDevices().stream()
                .filter(d -> {
                    SysDept dept = d.getDeptId() == null ? null : deptMapper.selectById(d.getDeptId());
                    return dept != null && dept.getDeptName().contains(className);
                })
                .toList();
        if (devices.isEmpty()) {
            return "未找到班级名称包含“" + className + "”的设备记录。";
        }
        return "班级“" + className + "”共有 " + devices.size() + " 台设备，其中在用 "
                + devices.stream().filter(d -> d.getStatus() == 1).count() + " 台、维修中 "
                + devices.stream().filter(d -> d.getStatus() == 3).count() + " 台。";
    }

    /** 维修情况摘要 */
    public String aiRepairSummary() {
        List<DeviceRepair> repairs = repairMapper.selectList(Wrappers.<DeviceRepair>lambdaQuery()
                .orderByDesc(DeviceRepair::getCreateTime).last("LIMIT 30"));
        if (repairs.isEmpty()) {
            return "当前没有维修工单记录。";
        }
        long pending = repairs.stream().filter(r -> r.getRepairStatus() == 0).count();
        long doing = repairs.stream().filter(r -> r.getRepairStatus() == 1).count();
        long done = repairs.stream().filter(r -> r.getRepairStatus() == 2).count();
        StringBuilder sb = new StringBuilder("最近 30 条维修工单：待处理 " + pending + " 条、维修中 " + doing + " 条、已完成 " + done + " 条。明细：");
        for (DeviceRepair r : repairs.subList(0, Math.min(8, repairs.size()))) {
            Device d = deviceMapper.selectById(r.getDeviceId());
            sb.append("\n- ").append(d == null ? "未知设备" : d.getDeviceName())
                    .append("（").append(d == null ? "" : d.getDeviceCode()).append("）：")
                    .append(safe(r.getFaultDesc())).append("，状态：")
                    .append(switch (r.getRepairStatus() == null ? 0 : r.getRepairStatus()) {
                        case 0 -> "待处理";
                        case 1 -> "维修中";
                        default -> "已完成";
                    });
        }
        return sb.toString();
    }

    private List<Device> scopedDevices() {
        var wrapper = Wrappers.<Device>lambdaQuery().orderByDesc(Device::getId);
        applyDataScope(wrapper);
        return deviceMapper.selectList(wrapper);
    }

    /** 应用数据权限 */
    private void applyDataScope(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Device> wrapper) {
        LoginUser user = UserContext.get();
        if (user == null || user.isAdmin()) {
            return;
        }
        Integer scope = user.getDataScope() == null ? 4 : user.getDataScope();
        switch (scope) {
            case 1 -> {
            }
            case 2 -> {
                List<Long> ids = deptMapper.selectSelfAndChildrenIds(user.getDeptId());
                wrapper.in(Device::getDeptId, ids);
            }
            case 3 -> wrapper.eq(Device::getDeptId, user.getDeptId());
            default -> wrapper.eq(Device::getCreateBy, user.getUserId());
        }
    }

    /** 填充分类、班级、学院名称 */
    public void enrich(List<Device> devices) {
        if (devices == null || devices.isEmpty()) {
            return;
        }
        Map<Long, DeviceCategory> categories = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(DeviceCategory::getId, c -> c, (a, b) -> a));
        Map<Long, SysDept> depts = deptMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysDept::getId, d -> d, (a, b) -> a));
        Map<Long, String> collegeCache = new HashMap<>();
        for (Device device : devices) {
            DeviceCategory category = categories.get(device.getCategoryId());
            device.setCategoryName(category == null ? "未分类" : category.getCategoryName());
            SysDept dept = depts.get(device.getDeptId());
            device.setDeptName(dept == null ? "" : dept.getDeptName());
            if (dept != null) {
                device.setCollegeName(collegeCache.computeIfAbsent(dept.getId(), id -> {
                    String name = deptMapper.selectCollegeName(id);
                    return name == null ? "" : name;
                }));
            }
        }
    }

    private void checkCode(String code, Long id) {
        if (code == null || code.isBlank()) {
            throw new BusinessException("设备编号不能为空");
        }
        long count = deviceMapper.selectCount(Wrappers.<Device>lambdaQuery()
                .eq(Device::getDeviceCode, code)
                .ne(id > 0, Device::getId, id));
        if (count > 0) {
            throw new BusinessException("设备编号已存在：" + code);
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
