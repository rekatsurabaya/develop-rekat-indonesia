package com.dure.imonitor.async.service.impl;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Configuration
@EnableAsync
public class AsyncConfigOverride implements AsyncConfigurer {
	
	private static final Logger log = LogManager.getLogger(AsyncConfigOverride.class);
	
	@Override
    public Executor getAsyncExecutor() {
        return taskExecutor();
    }

	@Bean
	public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(12);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(200);

        executor.setThreadNamePrefix("Async-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        executor.setTaskDecorator(runnable -> () -> {
            try {
                runnable.run();
            } finally {
                try {
                    org.springframework.web.context.request.RequestContextHolder.resetRequestAttributes();
                } catch (Exception e) {
                    // safety: avoid any unexpected crash during cleanup
                }
            }
        });
        
        executor.initialize();
        return executor;
    }
	
	/**
     * Clears every known ThreadLocal that leaks across pooled-thread boundaries.
     * Each cleanup is guarded independently so one failure never skips the rest.
     */
    private static void cleanUpThreadLocals() {

        // ── 1. Spring MVC / SpringBootExceptionHandler ──────────────────────
        // RequestAttributes (including DispatcherServlet / error-handler state)
        // are bound per-thread. Without this, SpringBootExceptionHandler's
        // ThreadLocal survives thread reuse and leaks into the next request.
        try {
            RequestContextHolder.resetRequestAttributes();
        } catch (Exception e) {
            log.warn("[AsyncCleanup] Failed to reset RequestContextHolder", e);
        }

        // ── 2. Spring Security ───────────────────────────────────────────────
        // SecurityContextHolder defaults to MODE_THREADLOCAL. Any @Async method
        // that touches security mid-request will bind a context that must be
        // explicitly cleared; otherwise it leaks to the next task on the same thread.
        try {
            SecurityContextHolder.clearContext();
        } catch (Exception e) {
            log.warn("[AsyncCleanup] Failed to clear SecurityContextHolder", e);
        }

        // ── 3. MongoDB / Spring Data AOP context ────────────────────────────
        // ReflectiveMethodInvocation (used by Spring AOP and Spring Data MongoDB
        // repositories) can bind transactional / session context to a ThreadLocal
        // inside TransactionSynchronizationManager. Clearing all synchronisation
        // state ensures the AOP context does not bleed between tasks.
        try {
            if (org.springframework.transaction.support.TransactionSynchronizationManager.isSynchronizationActive()) {
                org.springframework.transaction.support.TransactionSynchronizationManager.clear();
            }
        } catch (Exception e) {
            log.warn("[AsyncCleanup] Failed to clear TransactionSynchronizationManager", e);
        }
    }
}
