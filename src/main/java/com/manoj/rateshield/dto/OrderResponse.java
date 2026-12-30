package com.manoj.rateshield.dto;

public record OrderResponse(

		String orderId, String item, int quantity, String status) {

}
