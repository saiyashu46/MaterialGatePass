package com.mgps.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mgps.models.GatePass;

public interface GatePassRepository extends JpaRepository<GatePass, Integer> {

	List<GatePass> findAllByVisitDate(LocalDate now);

	GatePass findByOrder_OrderId(String orderId);

	List<GatePass> findByOrder_Products_Material_Name(String materialName);

	List<GatePass> findByVisitDateBetween(LocalDate startDate, LocalDate endDate);
	

}
