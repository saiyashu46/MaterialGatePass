package com.mgps.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mgps.models.GatePass;
import com.mgps.models.GatePassStatus;
import com.mgps.models.Material;
import com.mgps.models.MaterialPassRequestDto;
import com.mgps.models.Order;
import com.mgps.models.OrderStatus;
import com.mgps.models.Person;
import com.mgps.models.Product;
import com.mgps.models.Vendor;
import com.mgps.repositories.GatePassRepository;
import com.mgps.repositories.MaterialRepository;
import com.mgps.repositories.OrderRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
public class GatePassService {

	@Autowired
	private GatePassRepository gpRepo;

	@Autowired
	private MaterialRepository materialRepo;
	
	@Autowired
	private OrderRepository orderRepo;

	@PersistenceContext
	private EntityManager entityManager;

	public void createVisitorGatePass(String name, String purpose, String contact, LocalDate arrivalDate) {

		GatePass gp = new GatePass();

		gp.setPerson(Person.VISITOR);
		gp.setName(name);
		gp.setPurpose(purpose);
		gp.setContact(contact);
		gp.setVisitDate(arrivalDate);
		gp.setStatus(GatePassStatus.PENDING);

		gpRepo.save(gp);

	}

	public void createVendorGatePass(Integer vendorId, Integer orderId, LocalDate visitDate) {
		GatePass gp = new GatePass();

		Vendor vendor = entityManager.getReference(Vendor.class, vendorId);
		Order order = entityManager.getReference(Order.class, orderId);

		gp.setVendor(vendor);
		gp.setVisitDate(visitDate);
		gp.setContact(vendor.getPhoneNumber());
		gp.setOrder(order);
		gp.setPerson(Person.VENDOR);
		gp.setStatus(GatePassStatus.PENDING);
		gpRepo.save(gp);

	}

	public List<GatePass> fetchAllPassesByTodaysDate() {
		// TODO Auto-generated method stub

		return gpRepo.findAllByVisitDate(LocalDate.now());
	}

	public void approveIntoGate(Integer gpId) {

		Optional<GatePass> gp = gpRepo.findById(gpId);

		if (gp.isPresent()) {
			gp.get().setGateInTime(LocalDateTime.now());
			gp.get().setStatus(GatePassStatus.APPROVED);
			gpRepo.save(gp.get());
		}

	}

	public void rejectIntoGate(Integer gpId) {

		Optional<GatePass> gp = gpRepo.findById(gpId);

		if (gp.isPresent()) {
			gp.get().setStatus(GatePassStatus.REJECTED);
			gpRepo.save(gp.get());
		}

	}

	public void gateOutApproval(Integer gpId) {
	    Optional<GatePass> gp = gpRepo.findById(gpId);

	    if (gp.isPresent()) {
	        GatePass gatePass = gp.get();
	        gatePass.setGateOutTime(LocalDateTime.now());

	        if (gatePass.getPerson().equals(Person.VENDOR)) {
	            List<Product> products = gatePass.getOrder().getProducts();
	            
	            for (Product product : products) {
	                Integer mid = product.getMaterial().getId();
	                Material material = entityManager.getReference(Material.class, mid);
	                
	                // Initialize stockQuantity to 0.0 if null
	                Double currentStock = material.getStockQuantity() != null ? material.getStockQuantity() : 0.0;
	                
	                material.setStockQuantity(currentStock + product.getQuantity());
	                materialRepo.save(material);
	                gatePass.getOrder().setStatus(OrderStatus.DELIVERED);
	                orderRepo.save(gatePass.getOrder());
	            }
	        }
	        else if (gatePass.getPerson().equals(Person.CUSTOMER)) {
	        	 List<Product> products = gatePass.getOrder().getProducts();
	        	 
	        	 for (Product product : products) {
	                Integer mid = product.getMaterial().getId();
	                Material material = entityManager.getReference(Material.class, mid);
	                
	                // Initialize stockQuantity to 0.0 if null
	                Double currentStock = material.getStockQuantity() != null ? material.getStockQuantity() : 0.0;
	                double afterStock = currentStock - product.getQuantity();
	                if (afterStock >0)
	                	material.setStockQuantity(afterStock);
	                else {
	                	material.setStockQuantity(0.0);
	                }
	                
	                materialRepo.save(material);
	                
	        	 }
	        	 gatePass.getOrder().setStatus(OrderStatus.DELIVERED);
	             orderRepo.save(gatePass.getOrder());
	        }

	        gpRepo.save(gatePass);
	    }
	}


	public List<GatePass> fetchAllPasses() {

		return gpRepo.findAll();
	}

	public void requestVisitorPass(String name, String companyName, String purpose, String contact) {
		
		GatePass gp = new GatePass();
		
		gp.setPurpose(purpose);
		gp.setStatus(GatePassStatus.PENDING);
		gp.setPerson(Person.VISITOR);
		gp.setName(name +"("+companyName+")");
		gp.setContact(contact);
		gpRepo.save(gp);
		
	}

	public void materialVisitorPass(MaterialPassRequestDto requestDto) {
		
		Order order = new Order();
		List<Product> products = new ArrayList<>();
		System.out.println("I am in Service 1");
		
		for (var material : requestDto.getMaterials()) {
			Product product = new Product();
			Material m = entityManager.getReference(Material.class, material.getMaterialId());
			product.setMaterial(m);
			product.setQuantity((double) material.getQuantity());
			product.setOrder(order);
			products.add(product);
		}
		System.out.println("I am in Service 2");
		order.setProducts(products);
		System.out.println("I am in Service 3");
		order = orderRepo.save(order);
		System.out.println("I am in Service 4");
		
		GatePass gp = new GatePass();
		gp.setOrder(order);
		System.out.println("I am in Service 5");
		gp.setName(requestDto.getRequestorName());
		gp.setStatus(GatePassStatus.PENDING);
		gp.setContact(requestDto.getContact());
		gp.setPerson(Person.CUSTOMER);
		System.out.println("I am in Service 5");
		gpRepo.save(gp);
		
		
	}

	public void verifyVistorOrCustomerRequest(Integer passId) {
		
		Optional<GatePass> gp = gpRepo.findById(passId);
		if (gp.isPresent()) {
			gp.get().setVisitDate(LocalDate.now());
			gp.get().setStatus(GatePassStatus.VERIFIED);
			gpRepo.save(gp.get());
		}
		
	}

	public void cancelVistorOrCustomerRequest(Integer passId) {
		
		Optional<GatePass> gp = gpRepo.findById(passId);
		if (gp.isPresent()) {
			gp.get().setVisitDate(LocalDate.now());
			gp.get().setStatus(GatePassStatus.REJECTED);
			gpRepo.save(gp.get());
		}
		
	}

	public List<GatePass> filterByVisitDate(LocalDate visitDate) {
		
		return gpRepo.findAllByVisitDate(visitDate);
		
	}

	public GatePass filterByOrderId(String orderId) {
		
		return gpRepo.findByOrder_OrderId(orderId);
		
	}

	public List<GatePass> filterByMaterial(String materialName) {
		
		return gpRepo.findByOrder_Products_Material_Name(materialName);
		
	}

	public List<GatePass> getFilteredPasses(LocalDate startDate, LocalDate endDate, String reportType) {
	    List<GatePass> all = gpRepo.findByVisitDateBetween(startDate, endDate); // or however you fetch

	    if ("all".equalsIgnoreCase(reportType)) {
	        return all;
	    }

	    try {
	        GatePassStatus status = GatePassStatus.valueOf(reportType.toUpperCase());
	        return all.stream()
	                  .filter(p -> p.getStatus() == status)
	                  .collect(Collectors.toList());
	    } catch (IllegalArgumentException e) {
	        // Handle invalid reportType gracefully
	        return Collections.emptyList(); // or throw an exception if needed
	    }
	}

	public List<GatePass> getPassesByVendorId(Integer vendorId) {
		// TODO Auto-generated method stub
		return null;
	}


}
