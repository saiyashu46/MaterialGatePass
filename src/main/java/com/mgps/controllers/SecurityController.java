package com.mgps.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.mgps.models.GatePass;
import com.mgps.models.Material;
import com.mgps.models.MaterialPassRequestDto;
import com.mgps.models.Role;
import com.mgps.models.User;
import com.mgps.models.Vendor;
import com.mgps.services.GatePassService;
import com.mgps.services.MaterialService;
import com.mgps.services.UserService;
import com.mgps.services.VendorService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/security")
public class SecurityController {

	private final UserService userService;

	@Autowired
	private GatePassService gpService;

	@Autowired
	public VendorService vendorService;

	@Autowired
	public MaterialService materialService;

	SecurityController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping({"","/","/login"})
	public String loginPage() {
		return "security-login";
	}

	@PostMapping("/validate-login")
	public String validateLogin(@RequestParam("username") String username, @RequestParam("password") String password,
			HttpServletRequest request, Model model) {
		User user = userService.checkLoginCredentials(username, password, Role.SECURITY);
		if (user != null) {
			HttpSession session = request.getSession();
			session.setAttribute("security",user);
			return "redirect:/security/dashboard";
		} else {
			model.addAttribute("error", "Username or Password are wrong, try again..");
			return "security-login";
		}

	}

	@GetMapping("/dashboard")
	public String securityDashboard(Model model, HttpServletRequest request) {

		HttpSession session = request.getSession(false);

		if (session == null) {
			return "redirect:/security/logout";
		}

		List<GatePass> passes = gpService.fetchAllPassesByTodaysDate();

		for (GatePass pass : passes) {
			if (pass.getOrder() != null && pass.getOrder().getProducts() != null) {
				pass.getOrder().getProducts().forEach(product -> {
					product.getMaterial().getName(); // triggers loading of nested fields
				});
			}
		}

		model.addAttribute("passes", passes);
		List<Vendor> vendors = vendorService.fetchAllVendors();
		List<Material> materials = materialService.fetchAll();
		model.addAttribute("materials", materials);
		model.addAttribute("vendors", vendors);

		return "security-dashboard";
	}

	@GetMapping("/approve-pass/{id}")
	public String approveIntoTheGate(@PathVariable("id") Integer gpId) {
		gpService.approveIntoGate(gpId);
		return "redirect:/security/dashboard";
	}

	@GetMapping("/reject-pass/{id}")
	public String rejectIntoTheGate(@PathVariable("id") Integer gpId) {
		gpService.rejectIntoGate(gpId);
		return "redirect:/security/dashboard";
	}

	@GetMapping("/gateout-pass/{id}")
	public String gateOutApproval(@PathVariable("id") Integer gpId) {
		gpService.gateOutApproval(gpId);
		return "redirect:/security/dashboard";
	}

	@PostMapping("/submit-visitor-pass-request")
	public ResponseEntity<?> vistorPassRequest(@RequestParam("visitorName") String name,
			@RequestParam("companyName") String companyName, @RequestParam("purpose") String purpose,
			@RequestParam("contactNumber") String contact) {
		gpService.requestVisitorPass(name, companyName, purpose, contact);
		return ResponseEntity.ok(Map.of("success", "Request sent successfully"));
	}

	@PostMapping("/submit-material-pass-request")
	public ResponseEntity<?> materialPassRequest(@ModelAttribute MaterialPassRequestDto requestDto, Model model) {
		System.out.println("I am in controller");
		gpService.materialVisitorPass(requestDto);
		return ResponseEntity.ok(Map.of("success", "Request sent successfully"));
	}

	@GetMapping("/logout")
	public String logoutPage(HttpServletRequest request) {
		HttpSession session = request.getSession(false);

		if (session != null) {
			session.invalidate();
		}
		return "redirect:/security/login";
	}

}
