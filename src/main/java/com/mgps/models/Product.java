package com.mgps.models;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;  // ✅ Linked to Material

    @Column(nullable = false)
    private Double quantity;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = true)
    @JsonIgnore
    private Order order; // ✅ Links the product to an order

    public Double getTotalPrice() {
        return (material != null && material.getPrice() != null) 
                ? quantity * material.getPrice() 
                : 0.0;
    }
}
