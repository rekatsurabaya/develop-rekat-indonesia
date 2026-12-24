package com.dure.imonitor.cases.pojo;

import com.dure.imonitor.user.pojo.Location;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserDetails {

	@NotNull
	private String userName;
	
	private Location location;
	
	private String browserType;
	
	private String clientAppName;
	
	private String serialNumber;
	
	private String serverAppName;
	
	private String serverAppVersion;
	
	private String address;
	
	
}
