package com.example.order.dto;

import com.example.order.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderSummaryDTO {
    private Long id;
    private String orderNumber;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private LocalDateTime orderDate;
    private String userFirstName;
    private String userLastName;
    private String userEmail;
    private String shippingAddress;

    public OrderSummaryDTO(Long id, String orderNumber, String status, BigDecimal totalAmount,
                           LocalDateTime orderDate, String userFirstName, String userLastName,
                           String userEmail, String shippingAddress) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.status = OrderStatus.valueOf(status);
        this.totalAmount = totalAmount;
        this.orderDate = orderDate;
        this.userFirstName = userFirstName;
        this.userLastName = userLastName;
        this.userEmail = userEmail;
        this.shippingAddress = shippingAddress;
    }
}