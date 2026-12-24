package com.dure.imonitor.community.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class GetDashboardConfigurationByCommunityIdRequest {

	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityid;
}
