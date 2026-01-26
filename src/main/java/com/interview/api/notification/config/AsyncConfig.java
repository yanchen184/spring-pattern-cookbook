package com.interview.api.notification.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.lang.reflect.Method;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Configuration for asynchronous processing in the notification module.
 * Defines thread pools for email sending and notification handling.
 * 
 * Ensures that notification sending does not block the main API response,
 * improving overall system responsiveness.
 */
@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    /**
     * Default async executor for general async operations.
     */
    @Override
    public Executor getAsyncExecutor() {
        return notificationTaskExecutor();
    }

    /**
     * Custom exception handler for async methods.
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return new CustomAsyncExceptionHandler();
    }

    /**
     * Thread pool executor specifically for notification processing.
     * Optimized for I/O-bound tasks (email sending).
     */
    @Bean(name = "notificationTaskExecutor")
    public ThreadPoolTaskExecutor notificationTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // Core pool size - minimum threads to keep alive
        executor.setCorePoolSize(2);
        
        // Max pool size - maximum threads allowed
        executor.setMaxPoolSize(5);
        
        // Queue capacity before creating new threads
        executor.setQueueCapacity(100);
        
        // Thread name prefix for easy identification in logs
        executor.setThreadNamePrefix("notification-");
        
        // Keep-alive time for idle threads
        executor.setKeepAliveSeconds(60);
        
        // Allow core threads to timeout
        executor.setAllowCoreThreadTimeOut(true);
        
        // Rejection policy - run in caller's thread if pool is exhausted
        executor.setRejectedExecutionHandler(new CallerRunsPolicyWithLogging());
        
        // Wait for tasks to complete on shutdown
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        
        executor.initialize();
        
        log.info("Notification task executor initialized with core={}, max={}, queue={}",
                executor.getCorePoolSize(), executor.getMaxPoolSize(), 100);
        
        return executor;
    }

    /**
     * Thread pool executor specifically for email sending.
     * Separate from notification executor to prevent email backlog
     * from affecting other notifications.
     */
    @Bean(name = "emailTaskExecutor")
    public ThreadPoolTaskExecutor emailTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("email-");
        executor.setKeepAliveSeconds(60);
        executor.setAllowCoreThreadTimeOut(true);
        executor.setRejectedExecutionHandler(new CallerRunsPolicyWithLogging());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        
        executor.initialize();
        
        log.info("Email task executor initialized with core={}, max={}, queue={}",
                executor.getCorePoolSize(), executor.getMaxPoolSize(), 50);
        
        return executor;
    }

    /**
     * Custom rejection handler that logs when tasks are rejected.
     */
    private static class CallerRunsPolicyWithLogging implements RejectedExecutionHandler {
        private final ThreadPoolExecutor.CallerRunsPolicy delegate = 
                new ThreadPoolExecutor.CallerRunsPolicy();

        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
            log.warn("Task {} rejected from thread pool. Running in caller's thread. " +
                    "Pool stats: active={}, poolSize={}, queueSize={}",
                    r.toString(),
                    executor.getActiveCount(),
                    executor.getPoolSize(),
                    executor.getQueue().size());
            delegate.rejectedExecution(r, executor);
        }
    }

    /**
     * Custom async exception handler for logging uncaught exceptions.
     */
    private static class CustomAsyncExceptionHandler implements AsyncUncaughtExceptionHandler {
        @Override
        public void handleUncaughtException(Throwable ex, Method method, Object... params) {
            log.error("Uncaught exception in async method: {} - Exception: {}",
                    method.getName(), ex.getMessage(), ex);
        }
    }
}
