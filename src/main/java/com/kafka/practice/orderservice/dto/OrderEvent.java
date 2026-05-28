package com.kafka.practice.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {

    private Long customerId;
    private Long productId;
    private Integer quantity;
    private Double totalAmount;
    private String status;
}