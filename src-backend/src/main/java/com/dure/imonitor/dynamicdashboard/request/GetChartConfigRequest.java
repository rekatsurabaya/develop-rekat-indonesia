package com.dure.imonitor.dynamicdashboard.request;

import lombok.Data;

@Data
public class GetChartConfigRequest {

	private String communityId;
	private Long templateSectionId;
	private Long templateSubSectionId;
	private Long languageId;
}
