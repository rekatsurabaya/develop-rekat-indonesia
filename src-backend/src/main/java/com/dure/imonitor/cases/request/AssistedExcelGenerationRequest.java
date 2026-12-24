package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class AssistedExcelGenerationRequest {
	

	

     private String communityId;

	 Boolean scheduledFlag=Boolean.FALSE;
	 
	 private List<String> roleType = Constants.USER_ROLE_TYPE;
	 
}
