package com.manoj.rateshield.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.manoj.rateshield.dto.OrderRequest;
import com.manoj.rateshield.dto.OrderResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class OrderController {
	
	@GetMapping("/health")
	public ResponseEntity<String> health(){
		return ResponseEntity.ok("RateShield is up");
	}
	
	@PostMapping("/orders")
	public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request){
		
		String orderId = UUID.randomUUID().toString();
		
		OrderResponse response = new OrderResponse(
				orderId,
				request.item(),
				request.quantity(),
				"CREATED");
		
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(response);
	}

}
