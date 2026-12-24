package com.dure.imonitor.user.pojo;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmergencyContacts {

	@NotNull
	private String relation;

	@NotNull
	private String contactNumber;

	public EmergencyContacts() {
		// TODO Auto-generated constructor stub
	}


	

}
