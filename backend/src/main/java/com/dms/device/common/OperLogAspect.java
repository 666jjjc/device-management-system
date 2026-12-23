package com.dms.device.common;

import com.dms.device.entity.SysOperLog;
import com.dms.device.mapper.SysOperLogMapper;
import com.dms.device.security.LoginUser;
import com.dms.device.security.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 操作日志切面
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private final SysOperLogMapper operLogMapper;

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint point, OperLog operLog) throws Throwable {
        long start = System.currentTimeMillis();
        String errorMsg = null;
        int status = 0;
        try {
            return point.proceed();
        } catch (Throwable e) {
            errorMsg = e.getMessage();
            status = 1;
            throw e;
        } finally {
            try {
                saveLog(point, operLog, status, errorMsg, System.currentTimeMillis() - start);
            } catch (Exception e) {
                log.warn("写操作日志失败: {}", e.getMessage());
            }
        }
    }

    private void saveLog(ProceedingJoinPoint point, OperLog operLog, int status,
                         String errorMsg, long cost) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        SysOperLog entity = new SysOperLog();
        entity.setTitle(operLog.value());
        entity.setMethod(signature.getDeclaringTypeName() + "." + signature.getName());
        entity.setStatus(status);
        entity.setErrorMsg(errorMsg == null ? null : errorMsg.substring(0, Math.min(errorMsg.length(), 500)));
        entity.setCostTime(cost);

        LoginUser user = UserContext.get();
        if (user != null) {
            entity.setOperName(user.getNickname());
            entity.setDeptName(user.getDeptName());
        }

        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            entity.setRequestMethod(request.getMethod());
            entity.setOperUrl(request.getRequestURI());
            entity.setOperIp(clientIp(request));
        }
        operLogMapper.insert(entity);
    }

    private String clientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip != null && ip.contains(",") ? ip.split(",")[0].trim() : ip;
    }
}
