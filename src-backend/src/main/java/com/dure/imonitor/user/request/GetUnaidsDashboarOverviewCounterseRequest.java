package com.dure.imonitor.user.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetUnaidsDashboarOverviewCounterseRequest {


	@NotNull
	private String communityId;
	
	private String state;

	private String district;
	
	private String facilityType;
}
