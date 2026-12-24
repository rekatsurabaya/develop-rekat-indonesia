package com.dure.imonitor.dynamicdashboard.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetDashboardTemplateResponse {

	private Long id;
	private Long languageId;
	private String name;
	private String description;
	private String icon;
	private String contentAlignment;
}
