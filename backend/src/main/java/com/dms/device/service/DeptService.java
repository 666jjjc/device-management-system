package com.dms.device.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dms.device.common.BusinessException;
import com.dms.device.dto.DeptDTO;
import com.dms.device.entity.SysDept;
import com.dms.device.entity.SysUser;
import com.dms.device.mapper.SysDeptMapper;
import com.dms.device.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 部门（学院 / 专业 / 班级）服务
 */
@Service
@RequiredArgsConstructor
public class DeptService {

    private final SysDeptMapper deptMapper;
    private final SysUserMapper userMapper;

    /** 完整部门树 */
    public List<SysDept> tree() {
        List<SysDept> list = deptMapper.selectList(Wrappers.<SysDept>lambdaQuery()
                .orderByAsc(SysDept::getOrderNum, SysDept::getId));
        return buildTree(list);
    }

    /** 扁平列表 */
    public List<SysDept> list() {
        return deptMapper.selectList(Wrappers.<SysDept>lambdaQuery()
                .orderByAsc(SysDept::getOrderNum, SysDept::getId));
    }

    /** 按类型查询：1-学院 2-专业 3-班级 */
    public List<SysDept> listByType(Integer deptType) {
        return deptMapper.selectByType(deptType);
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(DeptDTO dto) {
        long count = deptMapper.selectCount(Wrappers.<SysDept>lambdaQuery()
                .eq(SysDept::getParentId, dto.getParentId() == null ? 0L : dto.getParentId())
                .eq(SysDept::getDeptName, dto.getDeptName()));
        if (count > 0) {
            throw new BusinessException("同级下已存在同名部门");
        }
        SysDept dept = new SysDept();
        dept.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        dept.setDeptName(dto.getDeptName());
        dept.setDeptType(dto.getDeptType() == null ? 3 : dto.getDeptType());
        dept.setLeader(dto.getLeader());
        dept.setPhone(dto.getPhone());
        dept.setOrderNum(dto.getOrderNum() == null ? 1 : dto.getOrderNum());
        dept.setStatus(dto.getStatus() == null ? 0 : dto.getStatus());
        dept.setAncestors(buildAncestors(dept.getParentId()));
        dept.setDelFlag(0);
        deptMapper.insert(dept);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(DeptDTO dto) {
        SysDept old = deptMapper.selectById(dto.getId());
        if (old == null) {
            throw new BusinessException("部门不存在");
        }
        if (dto.getParentId() != null && dto.getParentId().equals(dto.getId())) {
            throw new BusinessException("上级部门不能是自己");
        }
        String newAncestors = buildAncestors(dto.getParentId() == null ? 0L : dto.getParentId());
        SysDept dept = new SysDept();
        dept.setId(dto.getId());
        dept.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        dept.setDeptName(dto.getDeptName());
        dept.setDeptType(dto.getDeptType());
        dept.setLeader(dto.getLeader());
        dept.setPhone(dto.getPhone());
        dept.setOrderNum(dto.getOrderNum());
        dept.setStatus(dto.getStatus());
        dept.setAncestors(newAncestors);
        deptMapper.updateById(dept);

        // 同步更新子部门祖级链
        if (!newAncestors.equals(old.getAncestors())) {
            List<Long> childIds = deptMapper.selectSelfAndChildrenIds(dto.getId());
            for (Long childId : childIds) {
                if (childId.equals(dto.getId())) {
                    continue;
                }
                SysDept child = deptMapper.selectById(childId);
                if (child != null) {
                    child.setAncestors(newAncestors + "," + dto.getId());
                    deptMapper.updateById(child);
                }
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        long childCount = deptMapper.selectCount(Wrappers.<SysDept>lambdaQuery().eq(SysDept::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException("存在下级部门，请先删除下级部门");
        }
        long userCount = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getDeptId, id));
        if (userCount > 0) {
            throw new BusinessException("该部门下还有用户，无法删除");
        }
        deptMapper.deleteById(id);
    }

    /** 当前登录用户可访问的部门ID（null 表示不限制） */
    public List<Long> allowedDeptIds() {
        com.dms.device.security.LoginUser user = com.dms.device.security.UserContext.require();
        if (user.isAdmin()) {
            return null;
        }
        Integer scope = user.getDataScope();
        if (scope == null) {
            scope = 4;
        }
        return switch (scope) {
            case 1 -> null;
            case 2 -> deptMapper.selectSelfAndChildrenIds(user.getDeptId());
            default -> List.of(user.getDeptId());
        };
    }

    private String buildAncestors(Long parentId) {
        if (parentId == null || parentId == 0L) {
            return "0";
        }
        SysDept parent = deptMapper.selectById(parentId);
        if (parent == null) {
            throw new BusinessException("上级部门不存在");
        }
        return parent.getAncestors() + "," + parent.getId();
    }

    private List<SysDept> buildTree(List<SysDept> list) {
        Map<Long, SysDept> map = list.stream().collect(Collectors.toMap(SysDept::getId, d -> d, (a, b) -> a));
        List<SysDept> roots = new ArrayList<>();
        for (SysDept dept : list) {
            Long parentId = dept.getParentId();
            SysDept parent = parentId == null ? null : map.get(parentId);
            if (parent == null) {
                roots.add(dept);
            } else {
                parent.getChildren().add(dept);
            }
        }
        return roots;
    }
}
