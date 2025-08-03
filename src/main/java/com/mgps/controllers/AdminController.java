package com.mgps.controllers;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.mgps.models.GatePass;
import com.mgps.models.GatePassStatus;
import com.mgps.models.Material;
import com.mgps.models.Role;
import com.mgps.models.User;
import com.mgps.repositories.GatePassRepository;
import com.mgps.services.GatePassService;
import com.mgps.services.MaterialService;
import com.mgps.services.OrderService;
import com.mgps.services.UserService;
import com.mgps.services.VendorService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final GatePassRepository gatePassRepository;
	
	

    @Autowired
    private UserService userService;
    
    @Autowired
    private OrderService orderService;

    @Autowired
    private GatePassService gpService;
    
    @Autowired
    private MaterialService materialService;
    
    @Autowired
    public VendorService vendorService;


    AdminController(GatePassRepository gatePassRepository) {
        this.gatePassRepository = gatePassRepository;
    }

    

    @GetMapping({"/","","signup"})
    public String signupPage() {
    	return "admin-signup";
    }
    
    
    @PostMapping("/new-user")
    public ResponseEntity<?> newUser(
        @RequestParam("fullName") String name,
        @RequestParam("phoneNumber") String phone,
        @RequestParam("username") String username,
        @RequestParam("password") String password) {
        
        try {
            boolean userSaved = userService.addUser(name, username, phone, "ADMIN", password);
            
            if (userSaved) {
                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Username already exists"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "An error occurred while creating user"));
        }
    }
    
    @GetMapping("/login")
    public String loginPage(){
    	return "admin-login";
    }
    
    @PostMapping("validate/login")
    public String validateLogin(@RequestParam("username") String username, @RequestParam("password") String password, HttpServletRequest request, Model model) {
    	User user = userService.checkLoginCredentials(username,password, Role.ADMIN);
    	if (user != null) {
    		HttpSession session = request.getSession();
    		session.setAttribute("admin", user);
    		return "redirect:/admin/dashboard";
    	}
    	model.addAttribute("error", "Username or Password are wrong, try again..");
    	return "admin-login";
    }
    
    @GetMapping("/dashboard")
    public String adminDashboard(Model model, HttpServletRequest request) {
    	HttpSession session = request.getSession(false);
    	if (session == null) {
    		return "redirect:/admin/logout";
    	}
    	model.addAttribute("passes", gpService.fetchAllPassesByTodaysDate());
        return "admin-dashboard";
    }

 
    @GetMapping("/users")
    public String viewUsers(Model model, HttpServletRequest request) {
    	HttpSession session = request.getSession(false);
    	if (session == null) {
    		return "redirect:/admin/logout";
    	}
        model.addAttribute("users", userService.getAllUsers());
        return "admin-users";
    }


    
    @PostMapping("/users/add")
    public String saveUser(@RequestParam("name") String name, @RequestParam("username") String username, @RequestParam("phone") String phone, @RequestParam("role") String role, @RequestParam("password") String password) {
        userService.addUser(name,username, phone,role,password);
        
        return "redirect:/admin/users";
    }
    
    @PostMapping("/users/update")
    public String updateUser(@RequestParam("id") Integer uid, @RequestParam("name") String name, @RequestParam("username") String username, @RequestParam("phone") String phone, @RequestParam("role") String role, @RequestParam("password") String password) {
    	userService.updateUser(uid,name,username, phone,role,password);
    	return "redirect:/admin/users";
    }
    
    

    /** 5. Delete User */
    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable int id) {
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }
    
    @GetMapping("/materials")
    public String viewMaterials(Model model, HttpServletRequest request) {
    	HttpSession session = request.getSession(false);
    	if (session == null) {
    		return "redirect:/admin/logout";
    	}
    	model.addAttribute("materials", materialService.fetchAll());
    	return "admin-materials";
    }
    
    @PostMapping("materials/add")
    public String addNewMaterials(@RequestParam("name") String name, @RequestParam("unit") String unit, @RequestParam("price") Double price) {
    	materialService.addMaterial(name,unit, price);
    	return "redirect:/admin/materials";
    }

    @GetMapping("/materials/delete/{id}")
    public String deleteMaterials(@PathVariable("id") Integer materialId) {
    	materialService.deleteMaterial(materialId);
    	return "redirect:/admin/materials";
    }
    
    
    @GetMapping("/gatepasses")
    public String gatepassesPage(Model model, HttpServletRequest request) {
    	HttpSession session = request.getSession(false);
    	if (session == null) {
    		return "redirect:/admin/logout";
    	}
    	model.addAttribute("passes", gpService.fetchAllPasses());
    	model.addAttribute("vendors", vendorService.fetchAllVendors());
    	return "admin-gatepasses";
    }
    
    
    @GetMapping("/reports")
    public String reports(Model model) {
    	var passes = gpService.fetchAllPasses();
    	for (GatePass pass : passes) {
    	    if (pass.getVendor() != null) {
    	        String name = pass.getVendor().getCompanyName(); // forces fetch
    	        System.out.println(name);
    	    }
    	}
    	Map<String, Long> reportSummary = new HashMap<>();
    	
    	long total = passes.stream().count();
    	long approved = passes.stream().filter(pass -> pass.getStatus().equals(GatePassStatus.APPROVED)).count();
    	long pending = passes.stream().filter(pass -> pass.getStatus().equals(GatePassStatus.PENDING)).count();
    	long rejected = passes.stream().filter(pass -> pass.getStatus().equals(GatePassStatus.REJECTED)).count();
    	long completed = passes.stream().filter(pass -> pass.getGateOutTime() != null).count();
    	
    	reportSummary.put("totalPasses", total);
    	reportSummary.put("approvedPasses", approved);
    	reportSummary.put("pendingPasses", pending);
    	reportSummary.put("rejectedPasses", rejected);
    	reportSummary.put("completedPasses", completed);
    	
    	model.addAttribute("reportSummary", reportSummary);
    	
    	var materials = materialService.fetchAll();
    	
    	Map<String, Long> stockSummary = new HashMap<>();
    	
    	long totalM = materials.stream().count();
    	long lowStock = materials.stream().filter(m-> m.getStockQuantity()< 10).count();
    	long inStock = materials.stream().filter(m -> m.getStockQuantity() != 0).count();
    	
    	stockSummary.put("totalMaterials", totalM);
    	stockSummary.put("lowStockItems", lowStock);
    	stockSummary.put("inStockItems", inStock);
    	
    	model.addAttribute("stockSummary", stockSummary);
    	model.addAttribute("orders", orderService.fetchAllOrders());
    	model.addAttribute("passes", passes);
    	model.addAttribute("vendors", vendorService.fetchAllVendors());
    	model.addAttribute("materials", materials);
    	
    	return "admin-reports";
    	
    }
    
    
    @PostMapping("/reports/generate")
    @ResponseBody
    public Map<String, Object> generateReport(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam("reportType") String reportType) {
System.out.println("HI");
        // 1. Fetch filtered passes (e.g., based on date range and status)
        List<GatePass> passes = gpService.getFilteredPasses(startDate, endDate, reportType);

        // 2. Build report summary using enum
        Map<String, Object> reportSummary = new HashMap<>();
        reportSummary.put("totalPasses", passes.size());
        reportSummary.put("approvedPasses", passes.stream().filter(p -> p.getStatus() == GatePassStatus.APPROVED).count());
        reportSummary.put("pendingPasses", passes.stream().filter(p -> p.getStatus() == GatePassStatus.PENDING).count());
        reportSummary.put("rejectedPasses", passes.stream().filter(p -> p.getStatus() == GatePassStatus.REJECTED).count());
        reportSummary.put("completedPasses", passes.stream().filter(p -> p.getGateOutTime() != null).count());

        // 3. Stock Summary
        List<Material> materials = materialService.fetchAll();

        Map<String, Object> stockSummary = new HashMap<>();
        stockSummary.put("totalMaterials", materials.size());
        stockSummary.put("lowStockItems", materials.stream()
                .filter(m -> m.getStockQuantity() < m.getMinimumStockQuantity()).count());
        stockSummary.put("inStockItems", materials.stream()
                .filter(m -> m.getStockQuantity() >= m.getMinimumStockQuantity()).count());

        // 4. Build response
        Map<String, Object> response = new HashMap<>();
        response.put("reportSummary", reportSummary);
        response.put("stockSummary", stockSummary);
        
        System.out.println(reportSummary);

        return response;
    }

    
    @PostMapping("/materials/update")
    public String materialUpdate(@RequestParam("id") Integer mid, @RequestParam("name") String name, @RequestParam("unit") String unit, @RequestParam("price") Double price) {
    	materialService.updateMaterial(mid, name, unit, price);
    	return "redirect:/admin/materials";
    }
    
    
    
    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
    	HttpSession session = request.getSession(false);
    	if (session != null) {
    		session.invalidate();
    	}
    	return "redirect:/admin/login";
    }
 
    
   
}
