package com.dms.device.security;

import com.dms.device.common.BusinessException;
import com.dms.device.entity.SysDept;
import com.dms.device.entity.SysUser;
import com.dms.device.mapper.SysDeptMapper;
import com.dms.device.mapper.SysRoleMapper;
import com.dms.device.mapper.SysUserMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.ArrayList;
import java.util.List;

/**
 * 登录与权限上下文拦截器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final TokenService tokenService;
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysDeptMapper deptMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = jwtUtil.resolveToken(request.getHeader(jwtUtil.getHeader()));
        if (token == null || token.isBlank()) {
            throw new BusinessException(401, "未登录或登录已过期，请重新登录");
        }

        Claims claims;
        try {
            claims = jwtUtil.parse(token);
        } catch (Exception e) {
            throw new BusinessException(401, "登录凭证无效，请重新登录");
        }

        if (tokenService.isBlacklisted(token)) {
            throw new BusinessException(401, "登录凭证已注销，请重新登录");
        }

        Long userId = Long.valueOf(claims.getSubject());
        SysUser user = userMapper.selectById(userId);
        if (user == null || (user.getStatus() != null && user.getStatus() == 1)) {
            throw new BusinessException(401, "账号不存在或已被停用");
        }

        List<String> roleKeys = new ArrayList<>(userMapper.selectRoleKeys(userId));
        List<String> perms = new ArrayList<>(userMapper.selectPermsByUserId(userId));
        if (roleKeys.contains("admin")) {
            perms.add("*:*:*");
        }
        Integer dataScope = userMapper.selectDataScope(userId);
        String deptName = "";
        if (user.getDeptId() != null) {
            SysDept dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                deptName = dept.getDeptName();
            }
        }

        LoginUser loginUser = LoginUser.builder()
                .userId(userId)
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .deptId(user.getDeptId())
                .deptName(deptName)
                .roleKeys(roleKeys)
                .perms(perms)
                .dataScope(dataScope == null ? 4 : dataScope)
                .token(token)
                .build();
        UserContext.set(loginUser);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}
