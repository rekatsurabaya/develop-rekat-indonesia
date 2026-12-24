package com.dure.imonitor.master.request;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data 
public class AddMasterFacilitySurveyMappingRequest {

	@NotNull
	private String communityId;

	private String state;

	private String district;
	
	
	@NotNull
	private String cohortName;
	
	private List<Long> surveyId;
}
