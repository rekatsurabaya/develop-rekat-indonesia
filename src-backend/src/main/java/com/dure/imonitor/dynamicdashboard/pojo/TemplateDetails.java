package com.dure.imonitor.dynamicdashboard.pojo;

import lombok.Data;

@Data
public class TemplateDetails {

	private Long id;
	private Long languageId;
	private String name;
	private String description;
	private String icon;
	private String contentAlignment;
}
