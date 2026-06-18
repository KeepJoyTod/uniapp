package com.amberstudio.common;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class OperationAuditService {

    private final OperationLogRepository logRepository;

    @Pointcut("@annotation(auditLog)")
    public void auditPointcut(AuditLog auditLog) {}

    @Around("auditPointcut(auditLog)")
    public Object around(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        long start = System.currentTimeMillis();
        Throwable error = null;
        Object result = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable e) {
            error = e;
            throw e;
        } finally {
            long elapsed = System.currentTimeMillis() - start;
            try {
                String requestId = getRequestId();
                String action = auditLog.action();
                String targetType = auditLog.targetType();
                String detail = auditLog.detail();

                OperationLog logEntry = OperationLog.builder()
                        .action(action)
                        .targetType(targetType)
                        .requestId(requestId)
                        .detail(error != null
                                ? detail + " [ERROR: " + error.getMessage() + "] [elapsed: " + elapsed + "ms]"
                                : detail + " [elapsed: " + elapsed + "ms]")
                        .build();
                logRepository.save(logEntry);
            } catch (Exception e) {
                log.error("审计日志记录失败", e);
            }
        }
    }

    private String getRequestId() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            String rid = request.getHeader("X-Request-Id");
            if (rid != null && !rid.isBlank()) return rid;
        }
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
}