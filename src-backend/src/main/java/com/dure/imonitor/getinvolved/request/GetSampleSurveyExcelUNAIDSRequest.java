package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetSampleSurveyExcelUNAIDSRequest {

	
	@NotNull
	private String communityId;
	
	@NotNull
	private Long surveyId;
}
