package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class GetCaseDetailsForServiceRequest {

	private Long caseId;
	private Long languageId;
	private Long selectedLanguage;
	private Boolean dependentQuestionResponseFlag = Boolean.TRUE;
	private Boolean ParentQuestionResponseFlag = Boolean.TRUE;
	private Long serviceId;

}


