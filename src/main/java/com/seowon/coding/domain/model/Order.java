package com.seowon.coding.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders") // "order" is a reserved keyword in SQL
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String customerName;
    
    private String customerEmail;
    
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    
    private LocalDateTime orderDate;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();
    
    private BigDecimal totalAmount;

    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("100.00");

    private static final BigDecimal SHIPPING_FEE = new BigDecimal("5.00");

    private static final BigDecimal SALE_DISCOUNT = new BigDecimal("10.00");
    // Business logic
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
        recalculateTotalAmount();
    }
    
    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
        recalculateTotalAmount();
    }
    
    public void recalculateTotalAmount() {
        this.totalAmount = items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public void markAsProcessing() {
        this.status = OrderStatus.PROCESSING;
    }
    
    public void markAsShipped() {
        this.status = OrderStatus.SHIPPED;
    }
    
    public void markAsDelivered() {
        this.status = OrderStatus.DELIVERED;
    }
    
    public void markAsCancelled() {
        this.status = OrderStatus.CANCELLED;
    }
    
    public enum OrderStatus {
        PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED
    }

    public static Order createPending(String customerName, String customerEmail) {

        if(customerName == null || customerName.isBlank() || customerEmail == null || customerEmail.isBlank()) {
            throw new IllegalArgumentException("customer info required");
        }
        return  Order.builder()
                .customerName(customerName)
                .customerEmail(customerEmail)
                .status(OrderStatus.PENDING)
                .orderDate(LocalDateTime.now())
                .items(new ArrayList<>())
                .totalAmount(BigDecimal.ZERO)
                .build();
    }

    public void addProduct(Product product, int quantity) {
        if(product == null) {
            throw new IllegalArgumentException("product info required");
        }

        if(product.getPrice() == null) {
            throw new IllegalArgumentException("product price info required");
        }

        product.decreaseStock(quantity);

        addItem(OrderItem.builder()
                .product(product)
                .quantity(quantity)
                .price(product.getPrice())
                .build());




    }

    public void checkout(String couponCode) {
        if(items == null || items.isEmpty()) {
            throw new IllegalArgumentException("order items required");
        }

        BigDecimal subtotal = items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal shipping = subtotal.compareTo((FREE_SHIPPING_THRESHOLD) ) >= 0 ? BigDecimal.ZERO : SHIPPING_FEE;

        BigDecimal discount = couponCode != null && couponCode.startsWith("SALE") ? SALE_DISCOUNT : BigDecimal.ZERO;

        this.totalAmount = subtotal.add(shipping).subtract(discount);

        markAsProcessing();

    }

}