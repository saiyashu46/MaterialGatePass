package com.mgps.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="materials")
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private String unit;
    private Double stockQuantity;
    private Double minimumStockQuantity;
    private Double price;
    
    @PrePersist
    public void prePersist() {
        if (stockQuantity == null) stockQuantity = 0.0;
        if (minimumStockQuantity == null) minimumStockQuantity = 0.0;
    }
   
	
}
