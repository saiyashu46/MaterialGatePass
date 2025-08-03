package com.mgps.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mgps.models.Vendor;
import com.mgps.repositories.VendorRepository;

@Service
public class VendorService {
	
	@Autowired
	private VendorRepository vendorRepo;

	public List<Vendor> fetchAllVendors() {
	    List<Vendor> vendors = vendorRepo.findAll();
	    return vendors.isEmpty() ? null : vendors;
	}

	public void addVendor(String companyName, String name, String phoneNumber, String email, String address) {
		
		if (vendorRepo.findByCompanyName(companyName) == null) {
			Vendor vendor= new Vendor();
			vendor.setCompanyName(companyName);
			vendor.setName(name);
			vendor.setPhoneNumber(phoneNumber);
			vendor.setEmail(email);
			vendor.setAddress(address);
			vendorRepo.save(vendor);
		}
		
	}
	
	
	
}
