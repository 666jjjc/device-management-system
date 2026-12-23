package com.dms.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dms.device.common.BusinessException;
import com.dms.device.entity.Device;
import com.dms.device.entity.DeviceRepair;
import com.dms.device.mapper.DeviceMapper;
import com.dms.device.mapper.DeviceRepairMapper;
import com.dms.device.security.LoginUser;
import com.dms.device.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备维修工单服务
 */
@Service
@RequiredArgsConstructor
public class DeviceRepairService {

    private static final String[] STATUS_TEXT = {"待处理", "维修中", "已完成"};

    private final DeviceRepairMapper repairMapper;
    private final DeviceMapper deviceMapper;

    public IPage<DeviceRepair> page(int pageNum, int pageSize, Integer repairStatus, String keyword) {
        Page<DeviceRepair> page = new Page<>(pageNum, pageSize);
        var wrapper = Wrappers.<DeviceRepair>lambdaQuery()
                .eq(repairStatus != null, DeviceRepair::getRepairStatus, repairStatus)
                .like(keyword != null && !keyword.isBlank(), DeviceRepair::getFaultDesc, keyword)
                .orderByDesc(DeviceRepair::getCreateTime);
        applyDataScope(wrapper);

        IPage<DeviceRepair> result = repairMapper.selectPage(page, wrapper);
        for (DeviceRepair repair : result.getRecords()) {
            Device device = deviceMapper.selectById(repair.getDeviceId());
            if (device != null) {
                repair.setDeviceName(device.getDeviceName());
                repair.setDeviceCode(device.getDeviceCode());
            }
        }
        return result;
    }

    public List<DeviceRepair> recent(int limit) {
        List<DeviceRepair> list = repairMapper.selectList(Wrappers.<DeviceRepair>lambdaQuery()
                .orderByDesc(DeviceRepair::getCreateTime)
                .last("LIMIT " + Math.max(1, limit)));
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
    public void save(DeviceRepair repair) {
        Device device = deviceMapper.selectById(repair.getDeviceId());
        if (device == null) {
            throw new BusinessException("报修设备不存在");
        }
        repair.setId(null);
        repair.setDeptId(device.getDeptId());
        repair.setRepairStatus(repair.getRepairStatus() == null ? 0 : repair.getRepairStatus());
        if (repair.getReporter() == null) {
            LoginUser user = UserContext.get();
            repair.setReporter(user == null ? "系统" : user.getNickname());
        }
        repairMapper.insert(repair);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(DeviceRepair repair) {
        DeviceRepair old = repairMapper.selectById(repair.getId());
        if (old == null) {
            throw new BusinessException("维修工单不存在");
        }
        if (repair.getRepairStatus() != null && repair.getRepairStatus() == 2) {
            repair.setRepairTime(LocalDateTime.now());
            Device device = deviceMapper.selectById(old.getDeviceId());
            if (device != null) {
                Device update = new Device();
                update.setId(device.getId());
                update.setStatus(1);
                deviceMapper.updateById(update);
            }
        }
        repairMapper.updateById(repair);
    }

    public void delete(Long id) {
        repairMapper.deleteById(id);
    }

    /** 工单状态总量 */
    public long countPending() {
        return repairMapper.selectCount(Wrappers.<DeviceRepair>lambdaQuery()
                .eq(DeviceRepair::getRepairStatus, 0));
    }

    public static String statusText(Integer status) {
        if (status == null || status < 0 || status > 2) {
            return "待处理";
        }
        return STATUS_TEXT[status];
    }

    private void applyDataScope(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DeviceRepair> wrapper) {
        LoginUser user = UserContext.get();
        if (user == null || user.isAdmin()) {
            return;
        }
        Integer scope = user.getDataScope() == null ? 4 : user.getDataScope();
        if (scope == 1) {
            return;
        }
        List<Long> ids = deptMapperIds(user, scope);
        if (ids != null && !ids.isEmpty()) {
            wrapper.in(DeviceRepair::getDeptId, ids);
        }
    }

    private List<Long> deptMapperIds(LoginUser user, int scope) {
        if (scope == 2) {
            return repairDeptIds(user.getDeptId(), true);
        }
        return repairDeptIds(user.getDeptId(), false);
    }

    private List<Long> repairDeptIds(Long deptId, boolean withChildren) {
        if (deptId == null) {
            return List.of();
        }
        if (withChildren) {
            return deptMapper.selectSelfAndChildrenIds(deptId);
        }
        return List.of(deptId);
    }

    private final com.dms.device.mapper.SysDeptMapper deptMapper;
}
