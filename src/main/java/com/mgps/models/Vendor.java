package com.mgps.models;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="vendors")
public class Vendor {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer id;
	@Setter(AccessLevel.NONE)
	private String vendorId;
	private String companyName;
	private String name;
	private String phoneNumber;
	private String email;
	private String address;
	
	@OneToMany(mappedBy = "vendor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Order> orders;
	
	@PrePersist
	public void prePersist() {
	    if (this.vendorId == null) {
	        this.vendorId = "TEMP"; // Temporary placeholder
	    }
	}

	@PostPersist
	public void postPersist() {
	    this.vendorId = "VEN-" + this.id;
	}
	
	
	
}
