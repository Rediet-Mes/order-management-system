package com.example.order.service;

import com.example.order.dto.OrderRequestDTO;
import com.example.order.dto.OrderSummaryDTO;
import com.example.order.entity.Order;
import com.example.order.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface OrderService {

    Order createOrder(OrderRequestDTO request);
    Order updateOrder(Long orderId, OrderRequestDTO request);
    Order getOrderById(Long id);
    Order getOrderByOrderNumber(String orderNumber);
    List<Order> getAllOrders();
    void cancelOrder(Long orderId);
    void updateOrderStatus(Long orderId, OrderStatus status);
    void deleteOrder(Long orderId);


    List<Order> getOrdersByUser(Long userId);
    List<Order> getOrdersByStatus(OrderStatus status);
    List<Order> getOrdersByUserAndStatus(Long userId, OrderStatus status);
    List<Order> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    List<Order> getOrdersByUserAndDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    Page<OrderSummaryDTO> getAllOrderSummaries(Pageable pageable);


    BigDecimal calculateTotalRevenue();
    Long countTotalOrders();
    Map<OrderStatus, Long> countOrdersByStatus();
    List<Object[]> getTopSellingProducts(int limit);


    Order placeOrder(OrderRequestDTO request);
    void processPayment(Long orderId, String paymentMethod, String transactionId);

    void testEntityLifecycle();
}