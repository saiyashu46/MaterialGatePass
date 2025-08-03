package com.mgps.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mgps.models.Material;

public interface MaterialRepository extends JpaRepository<Material, Integer> {

	Material findByName(String name);

}
