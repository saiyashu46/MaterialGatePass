package com.mgps.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PostPersist;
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
@Table(name="gatepasses")
public class GatePass {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer id;
	@Setter(AccessLevel.NONE)
	private String idNumber;
	
	@Enumerated(EnumType.STRING)
	private Person person;
	
	@ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vendor_id", nullable = true)
    private Vendor vendor;
	
	@ManyToOne
	@JoinColumn(name = "order_id", nullable = true)
	private Order order;
	
	private String name;
	private String purpose;
	private String contact;
	private LocalDate visitDate;
	private LocalDateTime gateInTime;
	private LocalDateTime gateOutTime;
	
	@Enumerated(EnumType.STRING)
	private GatePassStatus status;
	
	
	@PostPersist
	public void postPersist() {
		this.idNumber = "MSGPIDN0"+id;
	}
	
	
	
	
	
}
