package com.mgps.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mgps.models.Role;
import com.mgps.models.User;

public interface UserRepository extends JpaRepository<User, Integer>{

	Object findByUsername(String username);

	User findByUsernameAndRole(String username, Role role);

}
