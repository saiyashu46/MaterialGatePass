package com.mgps.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mgps.models.Vendor;

public interface VendorRepository extends JpaRepository<Vendor, Integer> {

	Vendor findByCompanyName(String companyName);

}
