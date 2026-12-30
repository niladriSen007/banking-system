package com.banking.commonlogging.aspect;

import com.banking.commonlogging.annotation.LogExecution;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;

import java.lang.reflect.Method;

@Aspect
@Slf4j
public class LoggingAspect {
    @Around("@annotation(logExecution)")
    public Object logMethodExecution(ProceedingJoinPoint joinPoint, LogExecution logExecution) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = method.getName();
        String operation = logExecution.value().isBlank() ? methodName : logExecution.value();
        long startTime = System.nanoTime();
        log.info(
                "event=METHOD_STARTED class={} method={} operation={}",
                className,
                methodName,
                operation
        );
        try {
            Object result = joinPoint.proceed();
            long executionTime =
                    (System.nanoTime() - startTime) / 1_000_000;
            log.info(
                    "event=METHOD_COMPLETED class={} method={} operation={} durationMs={}",
                    className,
                    methodName,
                    operation,
                    executionTime
            );

            return result;
        } catch (Throwable exception) {
            long executionTime =
                    (System.nanoTime() - startTime) / 1_000_000;

            log.error(
                    "event=METHOD_FAILED class={} method={} operation={} durationMs={} exceptionType={}",
                    className,
                    methodName,
                    operation,
                    executionTime,
                    exception.getClass().getSimpleName()
            );

            throw exception;
        }
    }
}
