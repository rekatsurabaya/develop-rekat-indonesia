package com.dure.imonitor.dynamicdashboard.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetDashboardTemplateByCommunityIdResponse {

	private Long id;
	private Long languageId;
	private String name;
	private String description;
	private String icon;
	private String contentAlignment;
	private Long sequenceId;

}
