package com.medrush.controller;

import com.medrush.dto.OrderRequestDTO;
import com.medrush.dto.OrderResponseDTO;
import com.medrush.entity.Order;
import com.medrush.service.OrderService;
import org.springframework.web.bind.annotation.*;
import com.medrush.dto.TrackingResponseDTO;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public OrderResponseDTO placeOrder(@RequestBody OrderRequestDTO request) {

        return orderService.placeOrder(request);
    }
    @PutMapping("/{id}/status")
    public Order updateStatus(@PathVariable Long id,
                              @RequestParam String status) {
        return orderService.updateOrderStatus(id, status);
    }

    @GetMapping("/{id}/tracking")
    public List<TrackingResponseDTO> getTracking(@PathVariable Long id) {

        return orderService.getTracking(id);
    }
}