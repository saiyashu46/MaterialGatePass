package com.mgps.models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String orderId;

    @ManyToOne(optional = true) // allow null
    @JoinColumn(name = "vendor_id", nullable = true)
    private Vendor vendor;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Product> products = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdTime;  // Timestamp when order is created

    private LocalDate deliveryDate;  // Scheduled delivery date
    
    private LocalDateTime deliveredTime; // Actual time when order was delivered

    @Enumerated(EnumType.STRING)
    private OrderStatus status;  // Order status (PENDING, SHIPPED, DELIVERED, CANCELLED, RETURNED)

    private String cancellationReason; // Reason for cancellation

    
    private Double amount;

    @PrePersist
    protected void onCreate() {
        this.createdTime = LocalDateTime.now();
        this.status = OrderStatus.PENDING; // Default status when order is created
    }

    public void setStatus(OrderStatus status, String reason) {
        if (this.status == OrderStatus.CANCELLED || this.status == OrderStatus.RETURNED) {
            return; // Prevent further updates if already cancelled or returned
        }

        this.status = status;

        if (status == OrderStatus.DELIVERED) {
            this.deliveredTime = LocalDateTime.now();
        }

        if (status == OrderStatus.CANCELLED) {
            this.cancellationReason = reason != null ? reason : "No reason provided";
        }
    }

    public Double getAmount() {
        return products != null ? products.stream().mapToDouble(Product::getTotalPrice).sum() : 0.0;
    }
    
    @PostPersist
	public void postPersist() {
	    this.orderId = "oid-" + this.id;
	}
}
