package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class LinkServiceQuestionRequest {

	  	private String communityId;
	  	
		private Long serviceId;
	    
	    private Long questionId;
	    
	    private Long targetServiceId;
	    
	    private Long targetQuestionId;
	    
	    private List<String> targetOptionId;
	    
	    private Long targetSubQuestionId;
	    
	    private List<String> targetSubQuestionOptionId;
	    
}
