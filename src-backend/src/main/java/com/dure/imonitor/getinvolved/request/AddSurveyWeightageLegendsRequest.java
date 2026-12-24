package com.dure.imonitor.getinvolved.request;


import java.util.HashMap;
import java.util.Map;

import com.atlassian.util.concurrent.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor

public class AddSurveyWeightageLegendsRequest {
	
		@NotNull
	    private String communityId;
	
		@NotNull
	    private Long surveyId;
	    
	    private Long sectionId;
	    
		private Long languageId;
		
		private Boolean isActive;
		
	    private Map<String,String> legends=new HashMap<String,String>();
	
	
}
