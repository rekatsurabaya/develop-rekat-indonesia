package com.dure.imonitor.cases.request;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class GetCasesInfoByUserRegistrationRequest {

	private String communityId;
	private Long languageId;
	private List<String> roleType = Constants.APPLICANT_ROLE_TYPE; 
	private List<Map<Long,String>> userRegistrationQuestions;
}
