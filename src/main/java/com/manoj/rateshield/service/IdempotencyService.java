package com.manoj.rateshield.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.manoj.rateshield.dto.OrderResponse;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;




@Service
public class IdempotencyService {
	
//	private static final long TTL_SECONDS = 300; // 5 minutes
//	
//	private final Map<String, CachedEntry> store = new ConcurrentHashMap<>();
//	
//	public Optional<OrderResponse> getCachedResponse(String key){
//		CachedEntry entry = store.get(key);
//		if(entry == null) {
//			return Optional.empty();
//		}
//		
//		if(Instant.now().getEpochSecond() > entry.expiresAt) {
//			store.remove(key);
//			return Optional.empty();
//		}
//		
//		return Optional.of(entry.response);
//	}
//	
//	public void saveResponse(String key, OrderResponse response) {
//		long expiresAt = Instant.now().getEpochSecond() + TTL_SECONDS;
//		store.put(key, new CachedEntry(response, expiresAt));
//	}
//	
//	private record CachedEntry(OrderResponse response, long expiresAt) {}
	
	private static final Duration TTL = Duration.ofMinutes(5);
	
	private static final String KEY_PREFIX = "idempotency:";
	
	private final StringRedisTemplate redisTemplate;
	private final ObjectMapper objectMapper;
	
	public IdempotencyService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
		this.redisTemplate = redisTemplate;
		this.objectMapper = objectMapper;
	}
	
	public Optional<OrderResponse> getCachedResponse(String key){
		String json = redisTemplate.opsForValue().get(KEY_PREFIX + key);
		
		if(json == null) {
			return Optional.empty();
		}
		
		try {
			return Optional.of(objectMapper.readValue(json, OrderResponse.class));
		}catch (JacksonException e) {
			return Optional.empty();
		}
	}
	
	public void savedResponse(String key, OrderResponse response) {
		try {
			String json = objectMapper.writeValueAsString(response);
			redisTemplate.opsForValue().set(KEY_PREFIX + key, json, TTL);
		}catch (JacksonException e) {
			throw new IllegalStateException("Failed to serialize OrderResponse for Redis", e);
		}
	}

}
