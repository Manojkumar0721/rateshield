package com.manoj.rateshield.filter;

import java.io.IOException;
import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.manoj.rateshield.service.RateLimiterService;
import com.manoj.rateshield.service.RateLimiterService.RateLimitResult;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RateLimitFilter extends OncePerRequestFilter{
	
	private final RateLimiterService rateLimiterService;
	
	public RateLimitFilter(RateLimiterService rateLimiterService) {
		this.rateLimiterService = rateLimiterService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
		String clinetKey = resolveClientKey(request);
		RateLimitResult result = rateLimiterService.tryConsume(clinetKey);
		
		response.setHeader("X-RateLimit-Limit", String.valueOf(result.limit()));
		response.setHeader("X-RateLimit_Remaining", String.valueOf(result.remaining()));
		
		if(!result.allowed()) {
			response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
			response.setHeader("Retry-After", String.valueOf(result.retryAfterSeconds()));
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			
			String json = String.format(
					"{\"timestamp\":\"%s\",\"status\":429,\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded. Try again in %d seconds.\",\"path\":\"%s\"}",
					Instant.now(),
					result.retryAfterSeconds(),
					request.getRequestURI());
			
			response.getWriter().write(json);
			return;
		}
		
		filterChain.doFilter(request, response);
	}
	
	private String resolveClientKey(HttpServletRequest request) {
		String apiKey = request.getHeader("X-API-key");
		if(apiKey != null && !apiKey.isBlank()) {
			return "key:" + apiKey.trim();
		}
		return "ip:" + request.getRemoteAddr();
	}

}
