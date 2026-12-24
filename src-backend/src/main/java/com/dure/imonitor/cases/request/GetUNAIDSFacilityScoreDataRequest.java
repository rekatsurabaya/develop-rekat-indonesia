package com.dure.imonitor.cases.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetUNAIDSFacilityScoreDataRequest {

	@NotNull
	private String communityId;
	@NotNull
	private String state;
	
	private String district;
}
