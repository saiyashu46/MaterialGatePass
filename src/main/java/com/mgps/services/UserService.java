package com.mgps.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.mgps.models.Role;
import com.mgps.models.User;
import com.mgps.repositories.UserRepository;

@Service
public class UserService {

	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private PasswordEncoder passwordEncoder;

	public Object countUsers() {
		// TODO Auto-generated method stub
		return null;
	}

	public List<User> getAllUsers() {
		// TODO Auto-generated method stub
		return userRepo.findAll();
	}

	public boolean addUser(String name, String username, String phone, String role, String password) {
		User user = new User();
		if (userRepo.findByUsername(username) == null) {
			user.setName(name);
			user.setUsername(username);
			user.setPhone(phone);
			Role userRole = Role.valueOf(role.toUpperCase());
			user.setRole(userRole);
			user.setPassword(passwordEncoder.encode(password));
			userRepo.save(user);
			return true;
		}
		return false;
	}

	public User checkLoginCredentials(String username, String password, Role role) {
		
		User user = userRepo.findByUsernameAndRole(username, role);
		if (user != null && passwordEncoder.matches(password, user.getPassword())) {
			return user;
		}
		return null;
	}

	public void deleteUser(int id) {
		userRepo.deleteById(id);
	}

	public void updateUser(Integer uid, String name, String username, String phone, String role, String password) {
		Optional<User> user = userRepo.findById(uid);
		
		if (user.isPresent()) {
			if (!user.get().getName().equals(name)) user.get().setName(name);
			if (!user.get().getUsername().equals(username)) user.get().setUsername(username);
			if (user.get().getPhone() == null || !user.get().getPhone().equals(phone)) user.get().setPhone(phone);
			if (!user.get().getRole().equals(role)) user.get().setRole(Role.valueOf(role));
			if (password != null && !password.contains(" ") && !passwordEncoder.matches(password, user.get().getPassword())) user.get().setPassword(passwordEncoder.encode(password));
			userRepo.save(user.get());
		}
		
	}

	public boolean updateManagerPassword(String username, String currentPass, String newPass) {
		
		User user = userRepo.findByUsernameAndRole(username, Role.MANAGER);
		if (user != null && passwordEncoder.matches(currentPass, user.getPassword())) {
			user.setPassword(passwordEncoder.encode(newPass));
			userRepo.save(user);
			return true;
		}
		else return false;
	}

	

	

}
