package com.dms.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dms.device.common.BusinessException;
import com.dms.device.dto.UserDTO;
import com.dms.device.entity.SysDept;
import com.dms.device.entity.SysUser;
import com.dms.device.entity.SysUserRole;
import com.dms.device.mapper.SysDeptMapper;
import com.dms.device.mapper.SysRoleMapper;
import com.dms.device.mapper.SysUserMapper;
import com.dms.device.mapper.SysUserRoleMapper;
import com.dms.device.security.LoginUser;
import com.dms.device.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户服务
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final SysDeptMapper deptMapper;
    private final DeptService deptService;
    private final PasswordEncoder passwordEncoder;

    public IPage<SysUser> page(int pageNum, int pageSize, String keyword, Long deptId, Integer status) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        var wrapper = Wrappers.<SysUser>lambdaQuery()
                .and(keyword != null && !keyword.isBlank(), w -> w
                        .like(SysUser::getUsername, keyword).or()
                        .like(SysUser::getNickname, keyword).or()
                        .like(SysUser::getPhone, keyword))
                .eq(status != null, SysUser::getStatus, status)
                .orderByAsc(SysUser::getId);

        if (deptId != null) {
            List<Long> ids = deptMapper.selectSelfAndChildrenIds(deptId);
            wrapper.in(SysUser::getDeptId, ids);
        } else {
            applyDataScope(wrapper);
        }

        IPage<SysUser> result = userMapper.selectPage(page, wrapper);
        for (SysUser user : result.getRecords()) {
            fillExtra(user);
        }
        return result;
    }

    public SysUser detail(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        fillExtra(user);
        user.setRoleIds(roleMapper.selectRoleIdsByUserId(id));
        user.setPassword(null);
        return user;
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(UserDTO dto) {
        long sameName = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (sameName > 0) {
            throw new BusinessException("登录账号已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(
                dto.getPassword() == null || dto.getPassword().isBlank() ? "123456" : dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setDeptId(dto.getDeptId());
        user.setAvatar(dto.getAvatar());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender() == null ? 0 : dto.getGender());
        user.setStatus(dto.getStatus() == null ? 0 : dto.getStatus());
        user.setRemark(dto.getRemark());
        user.setDelFlag(0);
        userMapper.insert(user);
        assignRoles(user.getId(), dto.getRoleIds());
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(UserDTO dto) {
        SysUser old = userMapper.selectById(dto.getId());
        if (old == null) {
            throw new BusinessException("用户不存在");
        }
        long sameName = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, dto.getUsername())
                .ne(SysUser::getId, dto.getId()));
        if (sameName > 0) {
            throw new BusinessException("登录账号已存在");
        }
        SysUser user = new SysUser();
        user.setId(dto.getId());
        user.setUsername(dto.getUsername());
        user.setNickname(dto.getNickname());
        user.setDeptId(dto.getDeptId());
        user.setAvatar(dto.getAvatar());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender());
        user.setStatus(dto.getStatus());
        user.setRemark(dto.getRemark());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        userMapper.updateById(user);

        userRoleMapper.delete(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, dto.getId()));
        assignRoles(dto.getId(), dto.getRoleIds());
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("超级管理员账号不允许删除");
        }
        userRoleMapper.delete(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, id));
        userMapper.deleteById(id);
    }

    public void resetPassword(Long id, String password) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(passwordEncoder.encode(
                password == null || password.isBlank() ? "123456" : password));
        userMapper.updateById(user);
    }

    /** 当前用户修改资料 */
    public void updateProfile(String nickname, String phone, String email, String avatar) {
        LoginUser current = UserContext.require();
        SysUser user = new SysUser();
        user.setId(current.getUserId());
        user.setNickname(nickname);
        user.setPhone(phone);
        user.setEmail(email);
        user.setAvatar(avatar);
        userMapper.updateById(user);
    }

    /** 当前用户修改密码 */
    public void changePassword(String oldPassword, String newPassword) {
        LoginUser current = UserContext.require();
        SysUser user = userMapper.selectById(current.getUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("新密码长度不能少于 6 位");
        }
        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(update);
    }

    public long countAll() {
        return userMapper.selectCount(Wrappers.<SysUser>lambdaQuery());
    }

    private void applyDataScope(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser> wrapper) {
        LoginUser user = UserContext.get();
        if (user == null || user.isAdmin()) {
            return;
        }
        Integer scope = user.getDataScope() == null ? 4 : user.getDataScope();
        switch (scope) {
            case 1 -> {
            }
            case 2 -> {
                List<Long> ids = deptService.allowedDeptIds();
                if (ids != null) {
                    wrapper.in(SysUser::getDeptId, ids);
                }
            }
            case 3 -> wrapper.eq(SysUser::getDeptId, user.getDeptId());
            default -> wrapper.eq(SysUser::getId, user.getUserId());
        }
    }

    private void assignRoles(Long userId, List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        for (Long roleId : roleIds) {
            userRoleMapper.insert(new SysUserRole(null, userId, roleId));
        }
    }

    private void fillExtra(SysUser user) {
        if (user.getDeptId() != null) {
            SysDept dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                user.setDeptName(dept.getDeptName());
            }
        }
        user.setRoleNames(roleMapper.selectRoleNamesByUserId(user.getId()));
    }
}
