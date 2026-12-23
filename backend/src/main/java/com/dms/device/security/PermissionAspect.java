package com.dms.device.security;

import com.dms.device.common.BusinessException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 按钮级权限切面
 */
@Aspect
@Component
public class PermissionAspect {

    @Around("@annotation(com.dms.device.security.RequirePerm)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        RequirePerm annotation = ((MethodSignature) point.getSignature())
                .getMethod()
                .getAnnotation(RequirePerm.class);
        if (annotation == null) {
            return point.proceed();
        }
        LoginUser user = UserContext.get();
        if (user == null) {
            throw new BusinessException(401, "登录状态已失效，请重新登录");
        }
        if (!hasPermission(user, annotation.value())) {
            throw new BusinessException(403, "没有操作权限：" + annotation.value());
        }
        return point.proceed();
    }

    /**
     * 权限匹配：支持精确、模块通配（device:list:*）、全通配（*:*:*）
     */
    public static boolean hasPermission(LoginUser user, String required) {
        if (user == null) {
            return false;
        }
        if (user.isAdmin()) {
            return true;
        }
        List<String> owned = user.getPerms();
        if (owned == null || owned.isEmpty()) {
            return false;
        }
        if (owned.contains("*:*:*") || owned.contains("*")) {
            return true;
        }
        if (owned.contains(required)) {
            return true;
        }
        for (String perm : owned) {
            if (perm.endsWith(":*")) {
                String prefix = perm.substring(0, perm.length() - 1);
                if (required.startsWith(prefix)) {
                    return true;
                }
            }
        }
        return false;
    }
}
