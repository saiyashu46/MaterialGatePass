package com.mgps.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderDTO {
	private Integer id;
    private Integer vendorId;

	private LocalDate deliveryDate;
    private List<OrderItemDTO> items = new ArrayList<>();
    private Double subtotal;
    private Double tax;
    private Double total;

    // Getters and Setters
    
    public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
    
    public Integer getVendorId() { return vendorId; }
    
	public void setVendorId(Integer vendorId) { this.vendorId = vendorId; }

    public LocalDate getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(LocalDate deliveryDate) { this.deliveryDate = deliveryDate; }

    public List<OrderItemDTO> getItems() { return items; }
    public void setItems(List<OrderItemDTO> items) { this.items = items; }

    public Double getSubtotal() { return subtotal; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }

    public Double getTax() { return tax; }
    public void setTax(Double tax) { this.tax = tax; }

    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }

    // ✅ Static nested class for items
    public static class OrderItemDTO {
    	private Material material;
        private Integer materialId;
        private String materialName;
        private Double quantity;
        private Double unitPrice;
        private Double totalPrice;
        
       

        // Getters and Setters
        
        public Material getMaterial() {
			return material;
		}
		public void setMaterial(Material material) {
			this.material = material;
		}
        
		
        public Integer getMaterialId() { return materialId; }
       
		public void setMaterialId(Integer materialId) { this.materialId = materialId; }
		

        public String getMaterialName() {
			return materialName;
		}
		public void setMaterialName(String materialName) {
			this.materialName = materialName;
		}
		public Double getQuantity() { return quantity; }
        public void setQuantity(Double quantity) { this.quantity = quantity; }

        public Double getUnitPrice() { return unitPrice; }
        public void setUnitPrice(Double unitPrice) { this.unitPrice = unitPrice; }

        public Double getTotalPrice() { return totalPrice; }
        public void setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; }
    }
    
    @Override
	public String toString() {
		return "OrderDTO [id=" + id + ", vendorId=" + vendorId + ", deliveryDate=" + deliveryDate + ", items=" + items
				+ ", subtotal=" + subtotal + ", tax=" + tax + ", total=" + total + "]";
	}
}


