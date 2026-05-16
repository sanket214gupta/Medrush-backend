package com.medrush.dto;

import lombok.Data;

@Data
public class OrderItemRequestDTO {

    private Long medicineId;
    private int quantity;
}