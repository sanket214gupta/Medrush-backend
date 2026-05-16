package com.medrush.service;

import com.medrush.repository.UserRepository;
import com.medrush.dto.OrderItemRequestDTO;
import com.medrush.dto.OrderRequestDTO;
import com.medrush.dto.OrderResponseDTO;
import com.medrush.entity.*;
import com.medrush.repository.*;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import com.medrush.entity.OrderTracking;
import java.time.LocalDateTime;
import com.medrush.dto.TrackingResponseDTO;


@Service
public class OrderService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final MedicineRepository medicineRepository;
    private final DeliveryAgentRepository deliveryAgentRepository;
    private final OrderTrackingRepository orderTrackingRepository;

    // ✅ SINGLE constructor
    public OrderService(UserRepository userRepository,
                        OrderRepository orderRepository,
                        MedicineRepository medicineRepository,
                        DeliveryAgentRepository deliveryAgentRepository,
                        OrderTrackingRepository orderTrackingRepository) {

        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.medicineRepository = medicineRepository;
        this.deliveryAgentRepository = deliveryAgentRepository;
        this.orderTrackingRepository = orderTrackingRepository;
    }

    // ✅ PLACE ORDER
    public OrderResponseDTO placeOrder(OrderRequestDTO request) {

        Order order = new Order();

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        order.setUser(user);

        double total = 0;

        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequestDTO itemDTO : request.getItems()) {

            Medicine med = medicineRepository.findById(itemDTO.getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Medicine not found"));

            if (med.getStock() < itemDTO.getQuantity()) {
                throw new RuntimeException("Not enough stock for " + med.getName());
            }

            med.setStock(med.getStock() - itemDTO.getQuantity());
            medicineRepository.save(med);

            total += med.getPrice() * itemDTO.getQuantity();

            OrderItem item = new OrderItem();
            item.setMedicineId(itemDTO.getMedicineId());
            item.setQuantity(itemDTO.getQuantity());

            orderItems.add(item);
        }

        order.setItems(orderItems);

        order.setTotalAmount(total);

        order.setStatus(OrderStatus.PLACED);

        Order savedOrder = orderRepository.save(order);

        OrderTracking tracking = new OrderTracking();

        tracking.setOrder(savedOrder);
        tracking.setStatus(savedOrder.getStatus().name());
        tracking.setUpdatedAt(LocalDateTime.now());

        orderTrackingRepository.save(tracking);

        // ✅ ENTITY → RESPONSE DTO
        OrderResponseDTO response = new OrderResponseDTO();

        response.setOrderId(savedOrder.getId());
        response.setStatus(savedOrder.getStatus().name());
        response.setTotalAmount(savedOrder.getTotalAmount());
        response.setCustomerName(savedOrder.getUser().getName());

        return response;
    }



    // ✅ UPDATE STATUS + AGENT LOGIC
    public Order updateOrderStatus(Long id, String status) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        OrderStatus newStatus = OrderStatus.valueOf(status);

        order.setStatus(newStatus);

        // 🔥 AUTO ASSIGN AGENT
        if (newStatus == OrderStatus.PACKED) {

            DeliveryAgent agent = deliveryAgentRepository
                    .findFirstByAvailableTrue()
                    .orElseThrow(() -> new RuntimeException("No delivery agent available"));

            agent.setAvailable(false);
            order.setAgent(agent);
        }

        // 🔥 FREE AGENT
        if (newStatus == OrderStatus.DELIVERED && order.getAgent() != null) {

            DeliveryAgent agent = order.getAgent();
            agent.setAvailable(true);
        }
        OrderTracking tracking = new OrderTracking();

        tracking.setOrder(order);
        tracking.setStatus(order.getStatus().name());
        tracking.setUpdatedAt(LocalDateTime.now());

        orderTrackingRepository.save(tracking);

        return orderRepository.save(order);
    }

    public List<TrackingResponseDTO> getTracking(Long orderId) {

        List<OrderTracking> trackingList =
                orderTrackingRepository.findByOrderId(orderId);

        List<TrackingResponseDTO> response = new ArrayList<>();

        for (OrderTracking tracking : trackingList) {

            TrackingResponseDTO dto = new TrackingResponseDTO();

            dto.setStatus(tracking.getStatus());
            dto.setUpdatedAt(tracking.getUpdatedAt());

            response.add(dto);
        }

        return response;
    }
}