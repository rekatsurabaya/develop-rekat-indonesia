package com.dure.imonitor.nearme.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetNearmeDetailsLangWiseResponse {

	
	private String name;

	private String description;
	
	private String email;

	private String phone;
	
	private String country;
	
	private String state;

	private String district;

	private String city;

	private String type;
}
