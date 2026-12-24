package com.dure.imonitor.community.response;

import java.util.Map;

import lombok.Data;

@Data
public class GetSurveyMetaDataResponse {
	
	    private long activeUsersCount;
	 
	    private Map<String, Map<String, Long>> surveyCounts;

}
