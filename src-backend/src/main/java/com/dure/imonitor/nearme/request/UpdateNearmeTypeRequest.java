package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class UpdateNearmeTypeRequest {

	private Long id;
	private String type;
	private String label;
	private String code;
	private String iconUrl;
	private Boolean isactive;
}
