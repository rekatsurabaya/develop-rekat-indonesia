package com.dure.imonitor.dynamicdashboard.request;

import lombok.Data;

@Data
public class AddTemplateRequest {

	private Long languageId;
	private String name;
	private String description;
	private String icon;
	private String contentAlignment;
}
