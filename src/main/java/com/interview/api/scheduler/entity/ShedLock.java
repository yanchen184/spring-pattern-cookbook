package com.interview.api.scheduler.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;


/**
 * Entity representing the ShedLock table for distributed locking.
 * This entity is used by ShedLock to coordinate scheduled tasks across
 * multiple application instances.
 *
 * <p>Note: This entity exists to enable Hibernate auto-DDL to create
 * the required table. ShedLock does not use JPA - it directly uses
 * JDBC through JdbcTemplateLockProvider.</p>
 */
@Entity
@Table(name = "shedlock")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShedLock
{

	/**
	 * Name of the scheduled job (primary key)
	 */
	@Id
	@Column(name = "name", length = 64, nullable = false)
	private String name;

	/**
	 * Timestamp until which the lock is held
	 */
	@Column(name = "lock_until", nullable = false)
	private Instant lockUntil;

	/**
	 * Timestamp when the lock was acquired
	 */
	@Column(name = "locked_at", nullable = false)
	private Instant lockedAt;

	/**
	 * Identifier of the instance holding the lock
	 */
	@Column(name = "locked_by", length = 255, nullable = false)
	private String lockedBy;
}
