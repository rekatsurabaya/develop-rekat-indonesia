package com.dure.imonitor.cases.response;

import lombok.Data;

@Data
public class GetServiceInfoForDashboardUsingCommunityIdResponse {

	private Long serviceId;
	private String serviceName;
	private Long numberOfUsers;
}
