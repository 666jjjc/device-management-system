package com.dms.device.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dms.device.common.BusinessException;
import com.dms.device.entity.DeviceCategory;
import com.dms.device.mapper.DeviceCategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 设备分类服务
 */
@Service
@RequiredArgsConstructor
public class DeviceCategoryService {

    private final DeviceCategoryMapper categoryMapper;

    public List<DeviceCategory> tree() {
        List<DeviceCategory> list = categoryMapper.selectList(Wrappers.<DeviceCategory>lambdaQuery()
                .orderByAsc(DeviceCategory::getOrderNum, DeviceCategory::getId));
        Map<Long, DeviceCategory> map = list.stream()
                .collect(Collectors.toMap(DeviceCategory::getId, c -> c, (a, b) -> a));
        List<DeviceCategory> roots = new ArrayList<>();
        for (DeviceCategory c : list) {
            DeviceCategory parent = map.get(c.getParentId());
            if (parent == null) {
                roots.add(c);
            } else {
                parent.getChildren().add(c);
            }
        }
        return roots;
    }

    public List<DeviceCategory> list() {
        return categoryMapper.selectList(Wrappers.<DeviceCategory>lambdaQuery()
                .orderByAsc(DeviceCategory::getOrderNum, DeviceCategory::getId));
    }

    public void save(DeviceCategory category) {
        long count = categoryMapper.selectCount(Wrappers.<DeviceCategory>lambdaQuery()
                .eq(DeviceCategory::getCategoryName, category.getCategoryName())
                .eq(DeviceCategory::getParentId, category.getParentId() == null ? 0L : category.getParentId()));
        if (count > 0) {
            throw new BusinessException("同级分类名称已存在");
        }
        category.setId(null);
        category.setParentId(category.getParentId() == null ? 0L : category.getParentId());
        category.setOrderNum(category.getOrderNum() == null ? 1 : category.getOrderNum());
        categoryMapper.insert(category);
    }

    public void update(DeviceCategory category) {
        categoryMapper.updateById(category);
    }

    public void delete(Long id) {
        long children = categoryMapper.selectCount(Wrappers.<DeviceCategory>lambdaQuery()
                .eq(DeviceCategory::getParentId, id));
        if (children > 0) {
            throw new BusinessException("存在下级分类，请先删除下级");
        }
        categoryMapper.deleteById(id);
    }
}
