package com.dure.imonitor.user.pojo;

import java.util.Date;
import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class Profile {

	@NotNull
	private String firstName;

	@NotNull
	private String lastName;

	@NotNull
	private String nickName;

	@NotNull
	private String phoneNumber;

	@NotNull
	private String age;

	@NotNull
	private String gender;

	private Date dob;

	private Location location;

	private String avtaar;
 
	private String address;
	
	private List<EmergencyContacts> emergencyContacts;
	
	private Boolean isProfileComplete = Boolean.FALSE;
	
	

	public Profile(@NotNull String firstName, @NotNull String lastName, @NotNull String nickName,

			@NotNull String phoneNumber, @NotNull String age, @NotNull String gender) {

		this.firstName = firstName;
		this.lastName = lastName;
		this.nickName = nickName;
		this.phoneNumber = phoneNumber;
		this.age = age;
		this.gender = gender;
	}
	
	public Profile() {
		
	}



}
