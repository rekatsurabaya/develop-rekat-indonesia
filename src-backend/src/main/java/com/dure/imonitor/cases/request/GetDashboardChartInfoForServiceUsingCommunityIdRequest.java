package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class GetDashboardChartInfoForServiceUsingCommunityIdRequest {
	private String communityId;
	private Long languageId;
}
