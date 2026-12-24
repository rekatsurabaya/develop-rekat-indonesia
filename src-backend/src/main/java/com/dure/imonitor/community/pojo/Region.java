package com.dure.imonitor.community.pojo;

import lombok.Data;

@Data
public class Region {
	
	private Long regionId;
	
	private String regionName;
	
	private String countryCode;
	
	Boolean isActive = Boolean.TRUE;

}
