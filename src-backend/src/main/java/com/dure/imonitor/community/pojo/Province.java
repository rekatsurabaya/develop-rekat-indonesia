package com.dure.imonitor.community.pojo;

import lombok.Data;

@Data
public class Province {
	
    private Long provinceId;
	
	private String provinceName;
	
	private Long regionId;
	
	Boolean isActive = Boolean.TRUE;


}
