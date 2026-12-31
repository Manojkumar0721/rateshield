package com.manoj.rateshield.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RateLimiterService {
	
	private final StringRedisTemplate redisTemplate;
	
	public RateLimiterService(StringRedisTemplate redisTemplate) {
		this.redisTemplate = redisTemplate;
	}
	
	private static final int MAX_REQUESTS = 5;
	private static final long WINDOW_SECONDS = 60;
	
//	private final Map<String, ClientWindow> clientWindows =  new ConcurrentHashMap<>();
	
//	public RateLimitResult tryConsume(String clientKey) {
//		long now = Instant.now().getEpochSecond();
//		
//		ClientWindow window = clientWindows.computeIfAbsent(
//				clientKey,
//				k -> new ClientWindow(now,0));
//		
//		synchronized (window) {
//			long elapsed = now - window.windowStart;
//			
//			if(elapsed >= WINDOW_SECONDS) {
//				window.windowStart = now;
//				window.count = 0;
//				elapsed = 0;
//			}
//			
//			if(window.count < MAX_REQUESTS) {
//				window.count++;
//				int remaining = MAX_REQUESTS - window.count;
//				return new RateLimitResult(true, MAX_REQUESTS, remaining, 0);
//			}else {
//				long retryAfter = WINDOW_SECONDS - elapsed;
//				return new RateLimitResult(false, MAX_REQUESTS, 0, Math.max(1, retryAfter));
//			}
//		}
//	}
	
	public RateLimitResult tryConsume(String clientKey) {
		String redisKey = "rate_limit:" + clientKey;
		
		Long count = redisTemplate.opsForValue().increment(redisKey);
		
		if(count != null && count == 1) {
			redisTemplate.expire(redisKey, Duration.ofSeconds(WINDOW_SECONDS));
		}
		
		long currentCount = count != null ? count : 1;
		
		if(currentCount <= MAX_REQUESTS) {
			int remaining = (int) (MAX_REQUESTS - currentCount);
			return new RateLimitResult(true, MAX_REQUESTS, remaining, 0);
		}
		
		Long ttl = redisTemplate.getExpire(redisKey);
		long retryAfter = (ttl != null && ttl > 0) ? ttl : WINDOW_SECONDS;
		
		return new RateLimitResult(false, MAX_REQUESTS, 0, retryAfter);
	}
	
	public record RateLimitResult(boolean allowed, int limit, int remaining, long retryAfterSeconds) {}
	
//	private static class ClientWindow{
//		long windowStart;
//		int count;
//		
//		ClientWindow(long windowStart, int count){
//			this.windowStart = windowStart;
//			this.count = count;
//		}
//	}

}
