package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class GetServiceEvidenceCaptureFlagsRequest {
	
	private String communityId;
	
	private Long serviceId;
	
	private Long languageId;

}
