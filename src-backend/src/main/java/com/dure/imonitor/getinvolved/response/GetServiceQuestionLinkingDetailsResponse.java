package com.dure.imonitor.getinvolved.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetServiceQuestionLinkingDetailsResponse {

  	   private Long serviceId;
	    
	    private Long questionId;
	    
	    private Long targetServiceId;
	    
	    private Long targetQuestionId;
	    
	    private List<String> targetOptionId;
	    
	    private Long targetSubQuestionId;
	    
	    private List<String> targetSubQuestionOptionId;

}