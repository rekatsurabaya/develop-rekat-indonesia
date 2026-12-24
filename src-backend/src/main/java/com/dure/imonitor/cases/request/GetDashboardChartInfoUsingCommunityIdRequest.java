package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class GetDashboardChartInfoUsingCommunityIdRequest {
	private String communityId;
	private Long languageId;
}
