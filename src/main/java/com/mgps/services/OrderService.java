package com.mgps.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mgps.models.Material;
import com.mgps.models.Order;
import com.mgps.models.OrderDTO;
import com.mgps.models.Product;
import com.mgps.models.Vendor;
import com.mgps.repositories.OrderRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
public class OrderService {
	
	@Autowired
	private OrderRepository orderRepo;
	
	@PersistenceContext
	private EntityManager entityManager;

	public void createNewOrder(OrderDTO orderDto) {
		
		Order order = new Order();
		order.setVendor(entityManager.getReference(Vendor.class, orderDto.getVendorId()));
		order.setDeliveryDate(orderDto.getDeliveryDate());
		order.setAmount(orderDto.getTotal());
		order.setCreatedTime(LocalDateTime.now());
		
		
		List<OrderDTO.OrderItemDTO> items = orderDto.getItems();
		
		for(var item : items) {
			Product product = new Product();
			product.setMaterial(entityManager.getReference(Material.class, item.getMaterialId()));
			product.setQuantity(item.getQuantity());
			product.setOrder(order);
			order.getProducts().add(product);
		}
		
		
		orderRepo.save(order);
	
	}

	public List<Order> fetchAllOrders() {
		// TODO Auto-generated method stub
		return orderRepo.findAll();
	}

	public List<Order> findByVendorId(Integer vendorId) {
		List<Order> list = orderRepo.findByVendorId(vendorId);
		System.out.println("Hi i am here");
		list.stream().forEach(o -> System.out.println(o));
		return list;
	}

	public List<Order> getOrdersByVendorId(Integer vendorId) {
		
		return orderRepo.findByVendorId(vendorId);
	}
}
