package com.example.order.controller;

import com.example.order.dto.ApiResponse;
import com.example.order.dto.OrderRequestDTO;
import com.example.order.dto.OrderSummaryDTO;
import com.example.order.entity.Order;
import com.example.order.entity.OrderStatus;
import com.example.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // ============ Day 1: Entity Lifecycle Test ============

    @GetMapping("/test-lifecycle")
    public ResponseEntity<ApiResponse<String>> testEntityLifecycle(HttpServletRequest request) {
        log.info("Testing entity lifecycle...");
        orderService.testEntityLifecycle();
        return ResponseEntity.ok(ApiResponse.success(
                "Entity lifecycle test completed. Check logs for details.",
                "Lifecycle test executed",
                request.getRequestURI()
        ));
    }

    // ============ Core CRUD Operations ============

    @PostMapping
    public ResponseEntity<ApiResponse<Order>> createOrder(
            @Valid @RequestBody OrderRequestDTO request,
            HttpServletRequest httpRequest) {
        log.info("REST request to create order for user: {}", request.getUserId());
        Order order = orderService.createOrder(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(order, "Order created successfully", httpRequest.getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Order>> getOrderById(
            @PathVariable Long id,
            HttpServletRequest request) {
        log.info("REST request to get order by id: {}", id);
        Order order = orderService.getOrderById(id);
        return ResponseEntity.ok(ApiResponse.success(order, "Order retrieved successfully", request.getRequestURI()));
    }

    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<ApiResponse<Order>> getOrderByNumber(
            @PathVariable String orderNumber,
            HttpServletRequest request) {
        log.info("REST request to get order by number: {}", orderNumber);
        Order order = orderService.getOrderByOrderNumber(orderNumber);
        return ResponseEntity.ok(ApiResponse.success(order, "Order retrieved successfully", request.getRequestURI()));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Order>>> getAllOrders(HttpServletRequest request) {
        log.info("REST request to get all orders");
        List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(ApiResponse.success(orders, "All orders retrieved successfully", request.getRequestURI()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Order>> updateOrder(
            @PathVariable Long id,
            @Valid @RequestBody OrderRequestDTO request,
            HttpServletRequest httpRequest) {
        log.info("REST request to update order: {}", id);
        Order updated = orderService.updateOrder(id, request);
        return ResponseEntity.ok(ApiResponse.success(updated, "Order updated successfully", httpRequest.getRequestURI()));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Order>> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status,
            HttpServletRequest request) {
        log.info("REST request to update order status: {} -> {}", id, status);
        orderService.updateOrderStatus(id, status);
        Order updated = orderService.getOrderById(id);
        return ResponseEntity.ok(ApiResponse.success(updated, "Order status updated successfully", request.getRequestURI()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteOrder(
            @PathVariable Long id,
            HttpServletRequest request) {
        log.info("REST request to delete order: {}", id);
        orderService.deleteOrder(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Order deleted successfully", request.getRequestURI()));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Order>> cancelOrder(
            @PathVariable Long id,
            HttpServletRequest request) {
        log.info("REST request to cancel order: {}", id);
        orderService.cancelOrder(id);
        Order cancelled = orderService.getOrderById(id);
        return ResponseEntity.ok(ApiResponse.success(cancelled, "Order cancelled successfully", request.getRequestURI()));
    }

    // ============ Query Operations ============

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Order>>> getOrdersByUser(
            @PathVariable Long userId,
            HttpServletRequest request) {
        log.info("REST request to get orders by user: {}", userId);
        List<Order> orders = orderService.getOrdersByUser(userId);
        return ResponseEntity.ok(ApiResponse.success(orders, "Orders retrieved by user", request.getRequestURI()));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<Order>>> getOrdersByStatus(
            @PathVariable OrderStatus status,
            HttpServletRequest request) {
        log.info("REST request to get orders by status: {}", status);
        List<Order> orders = orderService.getOrdersByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(orders, "Orders retrieved by status", request.getRequestURI()));
    }

    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<ApiResponse<List<Order>>> getOrdersByUserAndStatus(
            @PathVariable Long userId,
            @PathVariable OrderStatus status,
            HttpServletRequest request) {
        log.info("REST request to get orders by user {} and status {}", userId, status);
        List<Order> orders = orderService.getOrdersByUserAndStatus(userId, status);
        return ResponseEntity.ok(ApiResponse.success(orders, "Orders retrieved by user and status", request.getRequestURI()));
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<Order>>> getOrdersByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest request) {
        log.info("REST request to get orders between dates: {} and {}", startDate, endDate);
        List<Order> orders = orderService.getOrdersByDateRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(orders, "Orders retrieved by date range", request.getRequestURI()));
    }

    @GetMapping("/user/{userId}/date-range")
    public ResponseEntity<ApiResponse<List<Order>>> getOrdersByUserAndDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest request) {
        log.info("REST request to get orders by user {} between dates", userId);
        List<Order> orders = orderService.getOrdersByUserAndDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(orders, "Orders retrieved by user and date range", request.getRequestURI()));
    }

    // ============ DTO Projections ============

    @GetMapping("/summaries")
    public ResponseEntity<ApiResponse<OrderSummaryDTO>> getOrderSummaries(
            @PageableDefault(size = 10, sort = "orderDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        log.info("REST request to get order summaries with pagination: {}", pageable);
        Page<OrderSummaryDTO> summaries = orderService.getAllOrderSummaries(pageable);
        return ResponseEntity.ok(ApiResponse.success(summaries, "Order summaries retrieved successfully", request.getRequestURI()));
    }

    // ============ Analytics Endpoints ============

    @GetMapping("/analytics/revenue")
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalRevenue(HttpServletRequest request) {
        log.info("REST request to get total revenue");
        BigDecimal revenue = orderService.calculateTotalRevenue();
        return ResponseEntity.ok(ApiResponse.success(revenue, "Total revenue calculated", request.getRequestURI()));
    }

    @GetMapping("/analytics/count")
    public ResponseEntity<ApiResponse<Long>> getTotalOrders(HttpServletRequest request) {
        log.info("REST request to get total orders count");
        Long count = orderService.countTotalOrders();
        return ResponseEntity.ok(ApiResponse.success(count, "Total orders count", request.getRequestURI()));
    }

    @GetMapping("/analytics/status-count")
    public ResponseEntity<ApiResponse<Map<OrderStatus, Long>>> getOrdersCountByStatus(HttpServletRequest request) {
        log.info("REST request to get orders count by status");
        Map<OrderStatus, Long> counts = orderService.countOrdersByStatus();
        return ResponseEntity.ok(ApiResponse.success(counts, "Orders count by status", request.getRequestURI()));
    }

    @GetMapping("/analytics/top-products")
    public ResponseEntity<ApiResponse<List<Object[]>>> getTopSellingProducts(
            @RequestParam(defaultValue = "5") int limit,
            HttpServletRequest request) {
        log.info("REST request to get top {} selling products", limit);
        List<Object[]> topProducts = orderService.getTopSellingProducts(limit);
        return ResponseEntity.ok(ApiResponse.success(topProducts, "Top selling products", request.getRequestURI()));
    }

    // ============ Transactional Operations ============

    @PostMapping("/place-order")
    public ResponseEntity<ApiResponse<Order>> placeOrder(
            @Valid @RequestBody OrderRequestDTO request,
            HttpServletRequest httpRequest) {
        log.info("REST request to place order for user: {}", request.getUserId());
        Order order = orderService.placeOrder(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(order, "Order placed successfully", httpRequest.getRequestURI()));
    }

    @PostMapping("/{id}/process-payment")
    public ResponseEntity<ApiResponse<Void>> processPayment(
            @PathVariable Long id,
            @RequestParam String paymentMethod,
            @RequestParam String transactionId,
            HttpServletRequest request) {
        log.info("REST request to process payment for order: {}", id);
        orderService.processPayment(id, paymentMethod, transactionId);
        return ResponseEntity.ok(ApiResponse.success(null, "Payment processed successfully", request.getRequestURI()));
    }
}