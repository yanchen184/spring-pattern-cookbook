package com.interview.api.logging.aspect;

import com.interview.api.logging.annotation.Loggable;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.HashMap;
import java.util.Map;


/**
 * AOP Aspect for automatic logging of controller methods.
 * Logs HTTP method, path, parameters, execution time, and optionally response.
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect
{

	/**
	 * Around advice for methods annotated with @Loggable
	 */
	@Around("@annotation(loggable)")
	public Object logMethod(ProceedingJoinPoint joinPoint, Loggable loggable) throws Throwable
	{
		return doLog(joinPoint, loggable);
	}

	/**
	 * Around advice for all methods in classes annotated with @Loggable
	 */
	@Around("@within(loggable) && execution(public * *(..))")
	public Object logClassMethods(ProceedingJoinPoint joinPoint, Loggable loggable) throws Throwable
	{
		// Check if method has its own @Loggable annotation
		MethodSignature signature = (MethodSignature) joinPoint.getSignature();
		Method method = signature.getMethod();
		Loggable methodLoggable = method.getAnnotation(Loggable.class);

		// Use method-level annotation if present, otherwise use class-level
		return doLog(joinPoint, methodLoggable != null ? methodLoggable : loggable);
	}

	private Object doLog(ProceedingJoinPoint joinPoint, Loggable loggable) throws Throwable
	{
		MethodSignature signature = (MethodSignature) joinPoint.getSignature();
		Method method = signature.getMethod();

		// Get HTTP method and path
		String httpMethod = getHttpMethod(method);
		String path = getRequestPath(method);
		String fullPath = resolvePathVariables(path, method, joinPoint.getArgs());

		// Get parameters
		Map<String, Object> params = loggable.logParams() ? getParameters(method, joinPoint.getArgs()) : null;

		// Build log message
		String customMessage = loggable.message().isEmpty() ? "" : " - " + loggable.message();

		// Log request
		if (params != null && !params.isEmpty())
		{
			log.info("{} {}{} - params: {}", httpMethod, fullPath, customMessage, params);
		}
		else
		{
			log.info("{} {}{}", httpMethod, fullPath, customMessage);
		}

		long startTime = System.currentTimeMillis();

		try
		{
			Object result = joinPoint.proceed();
			long executionTime = System.currentTimeMillis() - startTime;

			// Log response
			if (loggable.logExecutionTime())
			{
				if (loggable.logResponse() && result != null)
				{
					log.info("{} {} - completed in {}ms - response: {}",
							httpMethod, fullPath, executionTime, truncate(result.toString(), 500));
				}
				else
				{
					log.info("{} {} - completed in {}ms", httpMethod, fullPath, executionTime);
				}
			}
			else if (loggable.logResponse() && result != null)
			{
				log.info("{} {} - response: {}", httpMethod, fullPath, truncate(result.toString(), 500));
			}

			return result;

		}
		catch (Exception e)
		{
			long executionTime = System.currentTimeMillis() - startTime;
			log.error("{} {} - failed in {}ms - error: {}",
					httpMethod, fullPath, executionTime, e.getMessage());
			throw e;
		}
	}

	private String getHttpMethod(Method method)
	{
		if (method.isAnnotationPresent(GetMapping.class))
			return "GET";
		if (method.isAnnotationPresent(PostMapping.class))
			return "POST";
		if (method.isAnnotationPresent(PutMapping.class))
			return "PUT";
		if (method.isAnnotationPresent(PatchMapping.class))
			return "PATCH";
		if (method.isAnnotationPresent(DeleteMapping.class))
			return "DELETE";
		if (method.isAnnotationPresent(RequestMapping.class))
		{
			RequestMapping rm = method.getAnnotation(RequestMapping.class);
			if (rm.method().length > 0)
			{
				return rm.method()[0].name();
			}
		}
		return "UNKNOWN";
	}

	private String getRequestPath(Method method)
	{
		// Try to get from current request first
		try
		{
			ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
			if (attrs != null)
			{
				HttpServletRequest request = attrs.getRequest();
				return request.getRequestURI();
			}
		}
		catch (Exception ignored)
		{
		}

		// Fallback: build from annotations
		StringBuilder path = new StringBuilder();

		// Get class-level path
		Class<?> clazz = method.getDeclaringClass();
		if (clazz.isAnnotationPresent(RequestMapping.class))
		{
			RequestMapping classMapping = clazz.getAnnotation(RequestMapping.class);
			if (classMapping.value().length > 0)
			{
				path.append(classMapping.value()[0]);
			}
		}

		// Get method-level path
		String methodPath = "";
		if (method.isAnnotationPresent(GetMapping.class))
		{
			String[] values = method.getAnnotation(GetMapping.class).value();
			methodPath = values.length > 0 ? values[0] : "";
		}
		else if (method.isAnnotationPresent(PostMapping.class))
		{
			String[] values = method.getAnnotation(PostMapping.class).value();
			methodPath = values.length > 0 ? values[0] : "";
		}
		else if (method.isAnnotationPresent(PutMapping.class))
		{
			String[] values = method.getAnnotation(PutMapping.class).value();
			methodPath = values.length > 0 ? values[0] : "";
		}
		else if (method.isAnnotationPresent(PatchMapping.class))
		{
			String[] values = method.getAnnotation(PatchMapping.class).value();
			methodPath = values.length > 0 ? values[0] : "";
		}
		else if (method.isAnnotationPresent(DeleteMapping.class))
		{
			String[] values = method.getAnnotation(DeleteMapping.class).value();
			methodPath = values.length > 0 ? values[0] : "";
		}
		else if (method.isAnnotationPresent(RequestMapping.class))
		{
			String[] values = method.getAnnotation(RequestMapping.class).value();
			methodPath = values.length > 0 ? values[0] : "";
		}

		path.append(methodPath);
		return path.toString();
	}

	private String resolvePathVariables(String path, Method method, Object[] args)
	{
		Parameter[] parameters = method.getParameters();
		String resolvedPath = path;

		for (int i = 0; i < parameters.length; i++)
		{
			PathVariable pathVar = parameters[i].getAnnotation(PathVariable.class);
			if (pathVar != null && args[i] != null)
			{
				String varName = pathVar.value().isEmpty() ? parameters[i].getName() : pathVar.value();
				resolvedPath = resolvedPath.replace("{" + varName + "}", args[i].toString());
			}
		}

		return resolvedPath;
	}

	private Map<String, Object> getParameters(Method method, Object[] args)
	{
		Map<String, Object> params = new HashMap<>();
		Parameter[] parameters = method.getParameters();

		for (int i = 0; i < parameters.length; i++)
		{
			if (args[i] == null)
				continue;

			Parameter param = parameters[i];
			String paramName = param.getName();

			// Skip certain types
			if (isSkippableType(args[i]))
				continue;

			// Get parameter name from annotations
			if (param.isAnnotationPresent(PathVariable.class))
			{
				PathVariable pv = param.getAnnotation(PathVariable.class);
				paramName = pv.value().isEmpty() ? param.getName() : pv.value();
				// Path variables are already in the URL, skip
				continue;
			}
			else if (param.isAnnotationPresent(RequestParam.class))
			{
				RequestParam rp = param.getAnnotation(RequestParam.class);
				paramName = rp.value().isEmpty() ? param.getName() : rp.value();
			}
			else if (param.isAnnotationPresent(RequestBody.class))
			{
				paramName = "body";
			}

			params.put(paramName, sanitize(args[i]));
		}

		return params;
	}

	private boolean isSkippableType(Object obj)
	{
		return obj instanceof HttpServletRequest ||
				obj instanceof jakarta.servlet.http.HttpServletResponse ||
				obj instanceof org.springframework.validation.BindingResult;
	}

	private Object sanitize(Object value)
	{
		if (value == null)
			return null;

		String str = value.toString();

		// Mask sensitive fields
		if (str.toLowerCase().contains("password") ||
				str.toLowerCase().contains("token") ||
				str.toLowerCase().contains("secret"))
		{
			return "[MASKED]";
		}

		return truncate(str, 200);
	}

	private String truncate(String str, int maxLength)
	{
		if (str == null)
			return null;
		if (str.length() <= maxLength)
			return str;
		return str.substring(0, maxLength) + "...[truncated]";
	}
}
