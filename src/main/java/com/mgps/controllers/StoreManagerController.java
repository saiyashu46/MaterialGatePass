package com.mgps.controllers;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.mgps.models.GatePass;
import com.mgps.models.Order;
import com.mgps.models.OrderDTO;
import com.mgps.models.OrderDTO.OrderItemDTO;
import com.mgps.models.Person;
import com.mgps.models.Role;
import com.mgps.models.User;
import com.mgps.models.Vendor;
import com.mgps.services.GatePassService;
import com.mgps.services.MaterialService;
import com.mgps.services.OrderService;
import com.mgps.services.UserService;
import com.mgps.services.VendorService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/manager")
public class StoreManagerController {
	
	User useri;
	
	@Autowired
	private VendorService vendorService;
	
	@Autowired
	private MaterialService materialService;
	
	@Autowired
	private OrderService orderService;
	
	@Autowired
	private GatePassService gpService;

	@Autowired
	private UserService userService;
	
	@GetMapping("/login")
	public String loginPage() {
		return "manager-login";
	}
	
	@PostMapping("/validate-login")
	public String validateLogin(@RequestParam("username") String username, @RequestParam("password") String password, Model model, HttpServletRequest request) {
		User user = userService.checkLoginCredentials(username, password, Role.MANAGER);
		if (user != null) {
			
			HttpSession session = request.getSession();
			session.setAttribute("manager", user);
			
			
			return "redirect:/manager/dashboard";
		}
		model.addAttribute("error", "Username or Password are wrong, try again..");
		return "manager-login"; 
	}
	
	@GetMapping("/dashboard")
	public String dashboard(Model model, HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null || session.getAttribute("manager") == null) {
			return "redirect:/manager/logout";
		}
		model.addAttribute("manager", session.getAttribute("manager"));
		List<Vendor> vendors = vendorService.fetchAllVendors();
	
		int activeOrders = 0;
		List<GatePass> passes = gpService.fetchAllPasses();
		for (var pass : passes) {	
			if (!pass.getPerson().equals(Person.VISITOR)) {
				if (pass.getVendor() != null && pass.getGateOutTime()== null) {
					activeOrders+=1;
				}
			}
		}
		
		List<GatePass> recentGatePasses = passes.stream()
			    .filter(pass -> pass.getVisitDate() != null)
			    .sorted(Comparator.comparing(GatePass::getVisitDate).reversed())
			    .collect(Collectors.toList());
		
		List<GatePass> inventoryMovement = passes.stream()
			    .filter(pass -> pass.getGateOutTime() != null)
			    .sorted(Comparator.comparing(GatePass::getGateOutTime).reversed())
			    .collect(Collectors.toList());

		
		var materials = materialService.fetchAll();
		long lowStockCount = materials.stream().filter(m -> m.getStockQuantity()<m.getMinimumStockQuantity()).count();
		model.addAttribute("movement", inventoryMovement);
		model.addAttribute("rgPasses", recentGatePasses);
		model.addAttribute("lowStockCount", lowStockCount);
		model.addAttribute("activeOrders", activeOrders);
		model.addAttribute("materials", materials);
		model.addAttribute("vendors", vendors);
		model.addAttribute("passes", passes);
		model.addAttribute("orders", orderService.fetchAllOrders());
		
		return "manager-dashboard";
		
	}
	
	@PostMapping("/add-vendor")
	public String addNewVendor(@RequestParam("companyName")String companyName, @RequestParam("name") String name, @RequestParam("phoneNumber") String phoneNumber, @RequestParam("email") String email, @RequestParam("address") String address) {
		vendorService.addVendor(companyName,name,phoneNumber,email,address);
		return "redirect:/manager/dashboard";
	}
	
	
	@PostMapping("/place-order")
	@ResponseBody
	public ResponseEntity<?> placeOrder(@RequestBody OrderDTO orderDto) {
	    System.out.println("Backend hit with order: " + orderDto);
	    orderService.createNewOrder(orderDto);
	    return ResponseEntity.ok(Map.of("message", "order placed successfully"));
	}
	
	
//	@GetMapping("/orders/by-vendor")
//	public ResponseEntity<List<OrderDTO>> getOrdersByVendor(
//	    @RequestParam("vendorId") Integer vendorId) {
//	    
//	    List<Order> orders = orderService.findByVendorId(vendorId);
//	    List<OrderDTO> dtos = new ArrayList<>();
//	    for (var ord : orders) {
//	    	OrderDTO dto = new OrderDTO();
//	    	dto.setId(ord.getId());
//	    	dto.setDeliveryDate(ord.getDeliveryDate());
//	    	dto.setVendorId(vendorId);
//	    	dto.setTotal(ord.getAmount());
//	    	
//	    	for(var product : ord.getProducts()) {
//	    		OrderItemDTO pro = new OrderItemDTO();
//	    		pro.setMaterial(product.getMaterial());
//	    		pro.setQuantity(product.getQuantity());
//	    		pro.setTotalPrice(product.getTotalPrice());
//	    		
//	    		dto.getItems().add(pro);
//	    	}
//	    }
//	    for (var dto : dtos) {
//	    	System.out.println(dto.toString());
//	    }
	    
//	    List<OrderDTO> dtos = orders.stream()
//	        .map(this::convertToDTO)
//	        .collect(Collectors.toList());
	
//	    return ResponseEntity.ok(dtos);
//	}
//	
//	private OrderDTO convertToDTO(Order order) {
//	    OrderDTO dto = new OrderDTO();
//	    dto.setId(order.getId());
//	    dto.setVendorId(order.getVendor().getId());
//	   
//	    
//	    for (var Order)
//	    
//	    dto.setItems(productDTOs);
//	    return dto;
//	}
	
	
	@PostMapping("/gatepass/visitor")
	public ResponseEntity<?> generateGatePass(@RequestParam("name") String name, @RequestParam("purpose") String purpose, @RequestParam("contact") String contact, @RequestParam("arrivalDate") LocalDate arrivalDate) {
		gpService.createVisitorGatePass(name,purpose,contact,arrivalDate);
		return ResponseEntity.ok(Map.of("message","Vistor GatePassCreated Successfully"));
		
	}
	
	@PostMapping("/gatepass/vendor")
	public ResponseEntity<?> generateGatePass(@RequestParam("vendorId") Integer vendorId, @RequestParam("orderId") Integer orderId , @RequestParam("visitDate") LocalDate visitDate) {
		gpService.createVendorGatePass(vendorId,orderId, visitDate);
		return ResponseEntity.ok(Map.of("message","Vistor GatePassCreated Successfully"));
	}
	
	
	@GetMapping("/get-orders-by-vendor/{vendorId}")
	@ResponseBody
	public List<OrderDTO> getOrdersByVendor(@PathVariable("vendorId") Integer vendorId) {
	    List<Order> orders = orderService.getOrdersByVendorId(vendorId);
	 
	   
	    // Convert to DTO (only needed data)
	    return orders.stream().map(order -> {
	    	OrderDTO dto = new OrderDTO();
	        dto.setId(order.getId());

	        List<OrderItemDTO> products = order.getProducts().stream().map(product -> {
	        	OrderItemDTO pDto = new OrderItemDTO();
	            pDto.setQuantity(product.getQuantity());
	            pDto.setMaterialName(product.getMaterial().getName());
	            return pDto;
	        }).collect(Collectors.toList());

	        dto.setItems(products);
	        return dto;
	    }).toList();
	}
	
	
	@PostMapping("/verify-request")
	@ResponseBody
	public ResponseEntity<?> verifyVistorOrCustomerRequest(@RequestParam("passId") Integer passId) {
		gpService.verifyVistorOrCustomerRequest(passId);
		return ResponseEntity.ok(Map.of("message","Verified Succesfully..."));
	}

	
	@PostMapping("cancel-request")
	@ResponseBody
	public ResponseEntity<?> cancleVistorOrCustomerRequest(@RequestParam("passId") Integer passId) {
		gpService.cancelVistorOrCustomerRequest(passId);
		return ResponseEntity.ok(Map.of("message","Cancelled Succesfully..."));
	}
	
	
	@PostMapping("/change-password")
	public ResponseEntity<?> updateProfile(@RequestParam("currentPassword") String currentPass, @RequestParam("newPassword") String newPass, HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null) {
			logout(request);
		}
		User manager = (User) session.getAttribute("manager");
		boolean validOldPassAndNewPassSaved =  userService.updateManagerPassword(manager.getUsername(), currentPass, newPass);
		
		if (validOldPassAndNewPassSaved) {
			return ResponseEntity.ok().build();
		}
		else {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "Incorrect Old Password"));
		}
			
	}
	
	@GetMapping("/logout")
	public String logout(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		return "redirect:/manager/login";
	}
	
	
	
	
}

