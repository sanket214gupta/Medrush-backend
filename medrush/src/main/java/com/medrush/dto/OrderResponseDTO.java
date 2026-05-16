package com.medrush.dto;

import lombok.Data;

@Data
public class OrderResponseDTO {

    private Long orderId;

    private String status;

    private double totalAmount;

    private String customerName;

    private String deliveryAgent;
}