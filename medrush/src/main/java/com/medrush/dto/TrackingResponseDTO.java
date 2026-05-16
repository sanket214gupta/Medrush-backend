package com.medrush.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TrackingResponseDTO {

    private String status;

    private LocalDateTime updatedAt;
}