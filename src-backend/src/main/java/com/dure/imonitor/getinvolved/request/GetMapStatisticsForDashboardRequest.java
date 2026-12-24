package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class GetMapStatisticsForDashboardRequest {

	private String communityId;
	private String location;
	private Long serviceId;
	private Long questionId;
}
