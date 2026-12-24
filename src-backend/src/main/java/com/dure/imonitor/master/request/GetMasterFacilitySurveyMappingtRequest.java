package com.dure.imonitor.master.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetMasterFacilitySurveyMappingtRequest {

	@NotNull
	private String communityId;
	
}
