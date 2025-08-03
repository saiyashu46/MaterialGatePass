package com.mgps.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mgps.models.Material;
import com.mgps.repositories.MaterialRepository;

@Service
public class MaterialService {

	@Autowired
	private MaterialRepository materialRepo;

	public List<Material> fetchAll() {
		// TODO Auto-generated method stub
		return materialRepo.findAll();
	}

	public void addMaterial(String name, String unit, Double price) {
		
		if (materialRepo.findByName(name) == null) {
			Material material = new Material();
			material.setName(name);
			material.setUnit(unit);
			material.setPrice(price);
			material.setMinimumStockQuantity(10d);
			materialRepo.save(material);
		}

	}

	public void deleteMaterial(Integer materialId) {
		
		Optional<Material> m = materialRepo.findById(materialId);
		
		if (m.isPresent()) {
			materialRepo.delete(m.get());
		}
	
		
	}

	public void updateMaterial(Integer mid, String name, String unit, Double price) {
		
		Optional<Material> m = materialRepo.findById(mid);
		
		if (m.isPresent()) {
			Material mat = m.get();
			if (name != null || !mat.getName().equals(name)) mat.setName(name);
			if (unit != null || !mat.getUnit().equals(unit)) mat.setUnit(unit);
			if (price != null || !mat.getPrice().equals(price)) mat.setPrice(price);
			
			materialRepo.save(mat);
			
		}
		
	}
	
}
