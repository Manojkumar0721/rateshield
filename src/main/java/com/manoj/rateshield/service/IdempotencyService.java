package com.manoj.rateshield.service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.manoj.rateshield.dto.OrderResponse;

@Service
public class IdempotencyService {
	
	private static final long TTL_SECONDS = 300; // 5 minutes
	
	private final Map<String, CachedEntry> store = new ConcurrentHashMap<>();
	
	public Optional<OrderResponse> getCachedResponse(String key){
		CachedEntry entry = store.get(key);
		if(entry == null) {
			return Optional.empty();
		}
		
		if(Instant.now().getEpochSecond() > entry.expiresAt) {
			store.remove(key);
			return Optional.empty();
		}
		
		return Optional.of(entry.response);
	}
	
	public void saveResponse(String key, OrderResponse response) {
		long expiresAt = Instant.now().getEpochSecond() + TTL_SECONDS;
		store.put(key, new CachedEntry(response, expiresAt));
	}
	
	private record CachedEntry(OrderResponse response, long expiresAt) {}

}
