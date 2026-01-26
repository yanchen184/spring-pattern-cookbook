package com.interview.api.scheduler.config;

import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import javax.sql.DataSource;

/**
 * Configuration for the scheduler and ShedLock distributed locking.
 *
 * <p>This configuration:</p>
 * <ul>
 *   <li>Enables Spring scheduling</li>
 *   <li>Configures ShedLock for distributed locking</li>
 *   <li>Enables Spring Retry for retry mechanisms</li>
 *   <li>Configures a thread pool for scheduled tasks</li>
 * </ul>
 *
 * <p>ShedLock requires a database table to store lock information.
 * The table is created automatically via Hibernate if DDL auto is enabled,
 * or can be created manually with the following SQL:</p>
 *
 * <pre>
 * CREATE TABLE shedlock (
 *     name VARCHAR(64) NOT NULL PRIMARY KEY,
 *     lock_until TIMESTAMP NOT NULL,
 *     locked_at TIMESTAMP NOT NULL,
 *     locked_by VARCHAR(255) NOT NULL
 * );
 * </pre>
 */
@Configuration
@EnableScheduling
@EnableSchedulerLock(defaultLockAtMostFor = "30m")
@EnableRetry
public class SchedulerConfig {

    /**
     * Configure ShedLock to use JDBC for distributed locking.
     * This allows multiple application instances to coordinate
     * and prevent concurrent execution of scheduled jobs.
     *
     * @param dataSource the data source to use for locking
     * @return the configured lock provider
     */
    @Bean
    public LockProvider lockProvider(DataSource dataSource) {
        return new JdbcTemplateLockProvider(
                JdbcTemplateLockProvider.Configuration.builder()
                        .withJdbcTemplate(new JdbcTemplate(dataSource))
                        .usingDbTime() // Use database time for consistency across instances
                        .build()
        );
    }

    /**
     * Configure a thread pool for scheduled tasks.
     * This allows multiple scheduled tasks to run concurrently
     * if needed, while maintaining control over resource usage.
     *
     * @return the configured task scheduler
     */
    @Bean
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(5);
        scheduler.setThreadNamePrefix("scheduled-task-");
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        scheduler.setAwaitTerminationSeconds(60);
        scheduler.setErrorHandler(throwable -> {
            // Log errors from scheduled tasks
            org.slf4j.LoggerFactory.getLogger(SchedulerConfig.class)
                    .error("Error in scheduled task: {}", throwable.getMessage(), throwable);
        });
        return scheduler;
    }
}
