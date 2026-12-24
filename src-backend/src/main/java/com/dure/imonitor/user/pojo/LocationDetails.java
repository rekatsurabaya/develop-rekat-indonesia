package com.dure.imonitor.user.pojo;

import java.io.Serializable;

import lombok.Data;

@Data
public class LocationDetails implements Serializable {

	private String country;
	private String province;
	private String district;
	private String city;
	private String address;
	private String postal;
	private String formattedAddress;
}
