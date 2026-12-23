package com.dms.device.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dms.device.common.BusinessException;
import com.dms.device.dto.LoginDTO;
import com.dms.device.dto.LoginVO;
import com.dms.device.entity.SysDept;
import com.dms.device.entity.SysUser;
import com.dms.device.mapper.SysDeptMapper;
import com.dms.device.mapper.SysUserMapper;
import com.dms.device.security.JwtUtil;
import com.dms.device.security.LoginUser;
import com.dms.device.security.TokenService;
import com.dms.device.security.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 登录认证服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final SysDeptMapper deptMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final TokenService tokenService;

    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, dto.getUsername())
                .last("LIMIT 1"));
        if (user == null) {
            throw new BusinessException(400, "账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new BusinessException(403, "该账号已被停用，请联系管理员");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "账号或密码错误");
        }

        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getDeptId());
        tokenService.online(token, user.getId(), jwtUtil.getExpireSeconds());

        List<String> roles = new ArrayList<>(userMapper.selectRoleKeys(user.getId()));
        List<String> perms = new ArrayList<>(userMapper.selectPermsByUserId(user.getId()));
        if (roles.contains("admin")) {
            perms.add("*:*:*");
        }

        String deptName = "";
        if (user.getDeptId() != null) {
            SysDept dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                deptName = dept.getDeptName();
            }
        }

        log.info("用户登录成功: {} ({})", user.getUsername(), user.getId());
        return LoginVO.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .deptId(user.getDeptId())
                .deptName(deptName)
                .roles(roles)
                .perms(perms)
                .build();
    }

    /** 获取当前登录用户信息 */
    public LoginVO currentUser() {
        LoginUser user = UserContext.require();
        return LoginVO.builder()
                .token(user.getToken())
                .userId(user.getUserId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .deptId(user.getDeptId())
                .deptName(user.getDeptName())
                .roles(user.isAdmin() ? List.of("admin") : user.getRoleKeys())
                .perms(user.getPerms())
                .build();
    }

    public void logout() {
        LoginUser user = UserContext.get();
        if (user != null && user.getToken() != null) {
            tokenService.logout(user.getToken(), jwtUtil.getExpireSeconds());
        }
    }
}
