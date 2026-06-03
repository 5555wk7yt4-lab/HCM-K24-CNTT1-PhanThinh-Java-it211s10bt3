package com.example.it211ss10bt3.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    @Around("execution(* com.example.it211ss10bt3.service.InventoryService.*(..))")
    public Object measurePerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();

        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - start;

            log.info("Hàm {} chạy mất {} ms.", methodName, executionTime);

            if (executionTime > 500) {
                log.warn("[Performance Alert] Hàm {} quá chậm ({} ms).", methodName, executionTime);
            }

            return result;
        } catch (IllegalArgumentException e) {
            log.warn("[Business Error] {} trong hàm {}", e.getMessage(), methodName);
            throw e;
        } catch (Exception e) {
            log.error("[System Error] Lỗi nghiêm trọng trong hàm {}: {}", methodName, e.getMessage());
            throw e;
        }
    }
}