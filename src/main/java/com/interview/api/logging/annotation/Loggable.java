package com.interview.api.logging.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/**
 * Annotation to enable automatic logging for controller methods.
 * Can be applied at class level (all methods) or method level.
 */
@Target({ ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
public @interface Loggable
{

	/**
	 * Whether to log request parameters
	 */
	boolean logParams() default true;

	/**
	 * Whether to log response body
	 */
	boolean logResponse() default false;

	/**
	 * Whether to log execution time
	 */
	boolean logExecutionTime() default true;

	/**
	 * Custom message prefix (optional)
	 */
	String message() default "";
}
