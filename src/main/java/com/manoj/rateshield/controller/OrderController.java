package com.manoj.rateshield.controller;

import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.manoj.rateshield.dto.OrderRequest;
import com.manoj.rateshield.dto.OrderResponse;
import com.manoj.rateshield.service.IdempotencyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class OrderController {
	
	private final IdempotencyService idempotencyService;
	
	public OrderController(IdempotencyService idempotencyService) {
		this.idempotencyService = idempotencyService;
	}
	
	@GetMapping("/health")
	public ResponseEntity<String> health(){
		return ResponseEntity.ok("RateShield is up");
	}
	
	
	@PostMapping("/orders")
	public ResponseEntity<OrderResponse> createOrder(
	        @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
	        @Valid @RequestBody OrderRequest request) {

	    if (idempotencyKey != null && !idempotencyKey.isBlank()) {
	        String key = idempotencyKey.trim();
	        Optional<OrderResponse> cached = idempotencyService.getCachedResponse(key);

	        if (cached.isPresent()) {
	            return ResponseEntity.ok()
	                    .header("X-Idempotent-Replay", "true")
	                    .body(cached.get());
	        }

	        OrderResponse response = new OrderResponse(
	                UUID.randomUUID().toString(),
	                request.item(),
	                request.quantity(),
	                "CREATED");

	        idempotencyService.savedResponse(key, response);
	        return ResponseEntity.status(HttpStatus.CREATED).body(response);
	    }

	    OrderResponse response = new OrderResponse(
	            UUID.randomUUID().toString(),
	            request.item(),
	            request.quantity(),
	            "CREATED");

	    return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

}
