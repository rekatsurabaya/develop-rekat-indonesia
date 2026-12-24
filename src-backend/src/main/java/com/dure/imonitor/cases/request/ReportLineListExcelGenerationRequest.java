package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class ReportLineListExcelGenerationRequest {
	
	private String communityId;

	private Long languageId;
	
	Boolean scheduledFlag=Boolean.FALSE;

	private Long roleId;
	
	private String type;

}
