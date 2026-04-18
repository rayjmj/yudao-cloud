package cn.iocoder.yudao.module.databi.engine.audit;

import cn.iocoder.yudao.module.databi.dal.dataobject.audit.AuditLogDO;
import cn.iocoder.yudao.module.databi.dal.mysql.audit.AuditLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DataBI 审计日志 AOP 切面
 * <p>
 * 拦截标注了 {@link DatabiAudit} 注解的方法，自动记录操作审计日志。
 * 审计日志异步写入 databi_audit_log 表，不影响业务方法执行性能。
 *
 * @author DataBI
 */
@Aspect
@Component
@Slf4j
public class AuditLogAspect {

    private final AuditLogMapper auditLogMapper;

    public AuditLogAspect(AuditLogMapper auditLogMapper) {
        this.auditLogMapper = auditLogMapper;
    }

    /**
     * 环绕通知，拦截 @DatabiAudit 注解的方法
     */
    @Around("@annotation(databiAudit)")
    public Object around(ProceedingJoinPoint joinPoint, DatabiAudit databiAudit) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Throwable error = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable t) {
            error = t;
            throw t;
        } finally {
            long elapsed = System.currentTimeMillis() - startTime;
            // 异步写入审计日志
            try {
                recordAuditLog(joinPoint, databiAudit, result, error, elapsed);
            } catch (Exception e) {
                log.error("[DataBI] 审计日志记录失败: {}", e.getMessage(), e);
            }
        }
    }

    /**
     * 记录审计日志
     */
    private void recordAuditLog(ProceedingJoinPoint joinPoint, DatabiAudit databiAudit,
                                 Object result, Throwable error, long elapsed) {
        String resourceType = databiAudit.resourceType();
        String action = databiAudit.action();

        // 提取请求信息
        String ip = null;
        String userAgent = null;
        Long userId = null;
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            ip = getClientIp(request);
            userAgent = request.getHeader("User-Agent");
        }

        // 尝试从 SecurityFrameworkUtils 获取用户 ID
        userId = getLoginUserId();

        // 提取资源信息
        Long resourceId = extractResourceId(joinPoint, result);
        String resourceName = extractResourceName(joinPoint, result);

        // 构建详情
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("method", joinPoint.getSignature().toShortString());
        detail.put("elapsed", elapsed + "ms");
        if (error != null) {
            detail.put("error", error.getMessage());
            detail.put("success", false);
        } else {
            detail.put("success", true);
        }

        // 写入审计日志
        AuditLogDO auditLog = AuditLogDO.builder()
                .userId(userId)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .resourceName(resourceName)
                .action(action)
                .detail(detail)
                .ip(ip)
                .userAgent(userAgent)
                .createTime(LocalDateTime.now())
                .build();

        asyncInsert(auditLog);
    }

    /**
     * 异步写入审计日志
     */
    @Async
    public void asyncInsert(AuditLogDO auditLog) {
        try {
            auditLogMapper.insert(auditLog);
            log.debug("[DataBI] 审计日志已记录: resourceType={}, action={}, resourceId={}",
                    auditLog.getResourceType(), auditLog.getAction(), auditLog.getResourceId());
        } catch (Exception e) {
            log.error("[DataBI] 异步写入审计日志失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 从方法参数或返回值中提取资源 ID
     */
    private Long extractResourceId(ProceedingJoinPoint joinPoint, Object result) {
        // 尝试从方法参数中获取 id
        Object[] args = joinPoint.getArgs();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] paramNames = signature.getParameterNames();

        if (paramNames != null) {
            for (int i = 0; i < paramNames.length; i++) {
                if ("id".equals(paramNames[i]) && args[i] instanceof Long) {
                    return (Long) args[i];
                }
            }
        }

        // 尝试从第一个参数获取（通常 delete/get 操作第一个参数为 id）
        if (args.length > 0 && args[0] instanceof Long) {
            return (Long) args[0];
        }

        // 尝试从返回值获取（create 操作通常返回新创建的 id）
        if (result instanceof Long) {
            return (Long) result;
        }

        return null;
    }

    /**
     * 从方法参数或返回值中提取资源名称
     */
    private String extractResourceName(ProceedingJoinPoint joinPoint, Object result) {
        // 简化实现: 仅使用方法名作为资源名称标识
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        return method.getName();
    }

    /**
     * 获取当前登录用户 ID
     */
    private Long getLoginUserId() {
        try {
            // 尝试通过 SecurityFrameworkUtils 获取
            Class<?> securityUtils = Class.forName("cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils");
            Method getLoginUserId = securityUtils.getMethod("getLoginUserId");
            Object userId = getLoginUserId.invoke(null);
            return userId instanceof Long ? (Long) userId : null;
        } catch (Exception e) {
            // 忽略：可能在非 Web 上下文中
            return null;
        }
    }

    /**
     * 获取客户端 IP 地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时，取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

}
