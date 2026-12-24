package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class AddNearmeTypeRequest {
	private String type;
	private String label;
	private String code;
	private String iconUrl;
	private Boolean isactive;
	
}
