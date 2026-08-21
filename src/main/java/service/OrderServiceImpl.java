package com.example.order.service;

import com.example.order.dto.OrderRequestDTO;
import com.example.order.dto.OrderSummaryDTO;
import com.example.order.entity.*;
import com.example.order.repository.OrderRepository;
import com.example.order.repository.ProductRepository;
import com.example.order.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @PersistenceContext
    private EntityManager entityManager;

    // ============ Core CRUD Operations ============

    @Override
    @Transactional
    public Order createOrder(OrderRequestDTO request) {
        log.info("Creating new order for user: {}", request.getUserId());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + request.getUserId()));

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("Order must have at least one item");
        }

        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDateTime.now());
        order.setShippingAddress(request.getShippingAddress());
        order.setNotes(request.getNotes());
        order.setUser(user);

        for (OrderRequestDTO.OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemRequest.getProductId()));

            if (!product.hasStock(itemRequest.getQuantity())) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(product.getPrice());
            orderItem.calculateSubtotal();

            order.addOrderItem(orderItem);

            // Deduct stock
            product.reduceStock(itemRequest.getQuantity());
            productRepository.save(product);
        }

        order.calculateTotal();
        Order savedOrder = orderRepository.save(order);
        log.info("Order created with number: {}", savedOrder.getOrderNumber());
        return savedOrder;
    }

    @Override
    @Transactional
    public Order updateOrder(Long orderId, OrderRequestDTO request) {
        log.info("Updating order: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        if (!order.isEditable()) {
            throw new RuntimeException("Order cannot be edited. Current status: " + order.getStatus());
        }

        // Restore stock for existing items
        for (OrderItem existingItem : order.getOrderItems()) {
            Product product = existingItem.getProduct();
            product.increaseStock(existingItem.getQuantity());
            productRepository.save(product);
        }

        // Clear existing items
        order.getOrderItems().clear();

        // Add new items
        for (OrderRequestDTO.OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemRequest.getProductId()));

            if (!product.hasStock(itemRequest.getQuantity())) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(product.getPrice());
            orderItem.calculateSubtotal();

            order.addOrderItem(orderItem);

            product.reduceStock(itemRequest.getQuantity());
            productRepository.save(product);
        }

        order.setShippingAddress(request.getShippingAddress());
        order.setNotes(request.getNotes());
        order.calculateTotal();

        Order updatedOrder = orderRepository.save(order);
        log.info("Order updated: {}", updatedOrder.getOrderNumber());
        return updatedOrder;
    }

    @Override
    public Order getOrderById(Long id) {
        log.debug("Getting order by id: {}", id);
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }

    @Override
    public Order getOrderByOrderNumber(String orderNumber) {
        log.debug("Getting order by number: {}", orderNumber);
        return orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderNumber));
    }

    @Override
    public List<Order> getAllOrders() {
        log.debug("Getting all orders");
        return orderRepository.findAll();
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId) {
        log.info("Cancelling order: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new RuntimeException("Delivered orders cannot be cancelled");
        }

        // Restore stock
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.increaseStock(item.getQuantity());
            productRepository.save(product);
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("Order cancelled: {}", order.getOrderNumber());
    }

    @Override
    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus status) {
        log.info("Updating order status: {} -> {}", orderId, status);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        order.setStatus(status);

        if (status == OrderStatus.SHIPPED) {
            order.setShippedDate(LocalDateTime.now());
        } else if (status == OrderStatus.DELIVERED) {
            order.setDeliveredDate(LocalDateTime.now());
        }

        orderRepository.save(order);
        log.info("Order status updated: {}", order.getOrderNumber());
    }

    @Override
    @Transactional
    public void deleteOrder(Long orderId) {
        log.info("Deleting order: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        // Restore stock before deleting
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.increaseStock(item.getQuantity());
            productRepository.save(product);
        }

        orderRepository.delete(order);
        log.info("Order deleted: {}", orderId);
    }

    // ============ Query Operations ============

    @Override
    public List<Order> getOrdersByUser(Long userId) {
        log.debug("Getting orders by user: {}", userId);
        return orderRepository.findByUserId(userId);
    }

    @Override
    public List<Order> getOrdersByStatus(OrderStatus status) {
        log.debug("Getting orders by status: {}", status);
        return orderRepository.findByStatus(status);
    }

    @Override
    public List<Order> getOrdersByUserAndStatus(Long userId, OrderStatus status) {
        log.debug("Getting orders by user {} and status {}", userId, status);
        return orderRepository.findByUserIdAndStatus(userId, status);
    }

    @Override
    public List<Order> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Getting orders between dates: {} and {}", startDate, endDate);
        return orderRepository.findOrdersBetweenDates(startDate, endDate);
    }

    @Override
    public List<Order> getOrdersByUserAndDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Getting orders by user {} between dates", userId);
        return orderRepository.findOrdersByUserAndDateRange(userId, startDate, endDate);
    }

    @Override
    public Page<OrderSummaryDTO> getAllOrderSummaries(Pageable pageable) {
        log.debug("Getting all order summaries with pagination");
        return orderRepository.findAllOrderSummaries(pageable);
    }

    // ============ Analytics ============

    @Override
    public BigDecimal calculateTotalRevenue() {
        log.debug("Calculating total revenue");
        BigDecimal revenue = orderRepository.calculateTotalRevenue();
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    @Override
    public Long countTotalOrders() {
        log.debug("Counting total orders");
        return orderRepository.countTotalOrders();
    }

    @Override
    public Map<OrderStatus, Long> countOrdersByStatus() {
        log.debug("Counting orders by status");
        List<Object[]> results = orderRepository.countOrdersByStatus();
        return results.stream()
                .collect(Collectors.toMap(
                        arr -> OrderStatus.valueOf((String) arr[0]),
                        arr -> (Long) arr[1]
                ));
    }

    @Override
    public List<Object[]> getTopSellingProducts(int limit) {
        log.debug("Getting top {} selling products", limit);
        return orderRepository.findTopSellingProducts(limit);
    }

    // ============ Transactional Operations ============

    @Override
    @Transactional
    public Order placeOrder(OrderRequestDTO request) {
        log.info("Placing order for user: {}", request.getUserId());
        return createOrder(request);
    }

    @Override
    @Transactional
    public void processPayment(Long orderId, String paymentMethod, String transactionId) {
        log.info("Processing payment for order: {}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Only pending orders can be processed for payment");
        }

        // In real application, integrate with payment gateway here

        order.setStatus(OrderStatus.PROCESSING);
        orderRepository.save(order);
        log.info("Payment processed for order: {}", order.getOrderNumber());
    }

    // ============ Day 1: Entity Lifecycle Testing ============

    @Override
    @Transactional
    public void testEntityLifecycle() {
        log.info("========================================");
        log.info("=== Testing Entity Lifecycle ===");
        log.info("========================================");

        // 1. TRANSIENT state - New entity not yet persisted
        log.info("1. TRANSIENT state:");
        User user = new User();
        user.setFirstName("Test");
        user.setLastName("User");
        user.setEmail("test.lifecycle@example.com");
        user.setPhoneNumber("+1234567890");
        log.info("   User created with ID: {} (no ID yet - TRANSIENT)", user.getId());
        log.info("   State: Not managed by EntityManager");

        // 2. PERSISTENT state - After saving
        log.info("2. PERSISTENT state:");
        User savedUser = userRepository.save(user);
        log.info("   User saved with ID: {}", savedUser.getId());
        log.info("   State: Managed by EntityManager");
        log.info("   Changes will be automatically tracked");

        // 3. DIRTY CHECKING - Modify without calling save
        log.info("3. DIRTY CHECKING:");
        savedUser.setFirstName("Modified");
        log.info("   Modified entity without calling save()");
        log.info("   Hibernate will automatically detect and update on flush/commit");

        // 4. Test flush
        log.info("4. FLUSH:");
        entityManager.flush();
        log.info("   Flush executed - changes pushed to database");

        // 5. Test clear (detaches all entities)
        log.info("5. CLEAR:");
        entityManager.clear();
        log.info("   EntityManager cleared - all entities are now DETACHED");

        // 6. DETACHED state
        log.info("6. DETACHED state:");
        User detachedUser = userRepository.findById(savedUser.getId()).orElse(null);
        log.info("   User is now DETACHED - no longer managed by EntityManager");
        log.info("   Changes to this entity won't be automatically tracked");

        // 7. REMOVED state
        log.info("7. REMOVED state:");
        if (detachedUser != null) {
            userRepository.delete(detachedUser);
            log.info("   User deleted - now in REMOVED state");
            log.info("   Will be removed from database on commit");
        }

        // 8. Observe first-level cache
        log.info("8. First-level cache:");
        log.info("   Creating first user...");
        User user1 = userRepository.findById(1L).orElse(null);
        log.info("   Creating second user (same ID)...");
        User user2 = userRepository.findById(1L).orElse(null);
        log.info("   Same instance from cache? {}", user1 == user2);
        log.info("   First-level cache returns the same object instance");

        log.info("========================================");
        log.info("=== Entity Lifecycle Test Complete ===");
        log.info("========================================");
    }

    // ============ Helper Methods ============

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}