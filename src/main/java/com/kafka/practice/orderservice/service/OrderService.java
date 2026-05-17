package com.kafka.practice.orderservice.service;

import com.kafka.practice.orderservice.dto.OrderDto;
import com.kafka.practice.orderservice.entity.Order;
import com.kafka.practice.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;

    // ============================================================
    // TODO: Inject KafkaTemplate here when adding Kafka
    // private final KafkaTemplate<String, OrderDto.Response> kafkaTemplate;
    // @Value("${kafka.topic.order-created}") private String orderCreatedTopic;
    // @Value("${kafka.topic.order-updated}") private String orderUpdatedTopic;
    // ============================================================

    @Transactional
    public OrderDto.Response createOrder(OrderDto.CreateRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerId());

        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .totalAmount(request.getTotalAmount())
                .shippingAddress(request.getShippingAddress())
                .notes(request.getNotes())
                .status(Order.OrderStatus.PENDING)
                .build();

        Order savedOrder = orderRepository.save(order);
        log.info("Order created with ID: {}", savedOrder.getId());

        // ============================================================
        // TODO: Publish event to Kafka when order is created
        // OrderDto.Response response = toResponse(savedOrder);
        // kafkaTemplate.send(orderCreatedTopic, String.valueOf(savedOrder.getId()), response);
        // log.info("Published order-created event for order ID: {}", savedOrder.getId());
        // ============================================================

        return toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderDto.Response> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderDto.Response getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + id));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDto.Response> getOrdersByCustomer(String customerId) {
        return orderRepository.findByCustomerId(customerId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderDto.Response> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatus(status)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderDto.Response updateOrderStatus(Long id, Order.OrderStatus newStatus) {
        log.info("Updating order {} status to {}", id, newStatus);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + id));

        Order.OrderStatus previousStatus = order.getStatus();
        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);

        log.info("Order {} status changed from {} to {}", id, previousStatus, newStatus);

        // ============================================================
        // TODO: Publish event to Kafka when order status changes
        // OrderDto.Response response = toResponse(updatedOrder);
        // kafkaTemplate.send(orderUpdatedTopic, String.valueOf(id), response);
        // log.info("Published order-updated event for order ID: {}", id);
        // ============================================================

        return toResponse(updatedOrder);
    }

    @Transactional
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Order not found with ID: " + id);
        }
        orderRepository.deleteById(id);
        log.info("Order {} deleted", id);
    }

    private OrderDto.Response toResponse(Order order) {
        return OrderDto.Response.builder()
                .id(order.getId())
                .customerId(order.getCustomerId())
                .productId(order.getProductId())
                .quantity(order.getQuantity())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .shippingAddress(order.getShippingAddress())
                .notes(order.getNotes())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
