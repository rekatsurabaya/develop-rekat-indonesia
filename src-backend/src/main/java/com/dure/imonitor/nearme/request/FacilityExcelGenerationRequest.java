package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class FacilityExcelGenerationRequest {
	
	private String communityId;

	private Long languageId;
	
	Boolean scheduledFlag=Boolean.FALSE;
}
