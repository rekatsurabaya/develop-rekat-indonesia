package com.dure.imonitor.nearme.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetCohortDetailsNearmeWiseRequest {

	@NotNull
	private String communityId;
	
	private String state;
	
	private String district;
	
	private String cohortName;
	
}
