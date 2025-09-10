package com.Project1.Search.monitoring;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class MonitoringAspect {

    private final MeterRegistry meterRegistry;

    // pointcut for service layer
    @Around("execution(* com.Project1.Search.service..*(..))")
    public Object monitorService(ProceedingJoinPoint pjp) throws Throwable {
        String signature = pjp.getSignature().toShortString();
        Timer.Sample sample = Timer.start(meterRegistry);
        meterRegistry.counter("service.calls", "method", signature).increment();
        log.info("Entering {}", signature);
        try {
            Object result = pjp.proceed();
            sample.stop(meterRegistry.timer("service.execution.time", "method", signature));
            log.info("Exiting {} (success)", signature);
            return result;
        } catch (Throwable t) {
            sample.stop(meterRegistry.timer("service.execution.time", "method", signature));
            meterRegistry.counter("service.errors", "method", signature, "exception", t.getClass().getSimpleName()).increment();
            log.error("Exception in {}: {}", signature, t.getMessage(), t);
            throw t;
        }
    }

    // pointcut for controller layer
    @Around("execution(* com.Project1.Search.controller..*(..))")
    public Object monitorController(ProceedingJoinPoint pjp) throws Throwable {
        String signature = pjp.getSignature().toShortString();
        Timer.Sample sample = Timer.start(meterRegistry);
        meterRegistry.counter("controller.calls", "method", signature).increment();
        try {
            Object result = pjp.proceed();
            sample.stop(meterRegistry.timer("controller.execution.time", "method", signature));
            return result;
        } catch (Throwable t) {
            sample.stop(meterRegistry.timer("controller.execution.time", "method", signature));
            meterRegistry.counter("controller.errors", "method", signature, "exception", t.getClass().getSimpleName()).increment();
            log.error("Controller exception {}: {}", signature, t.getMessage(), t);
            throw t;
        }
    }
}
