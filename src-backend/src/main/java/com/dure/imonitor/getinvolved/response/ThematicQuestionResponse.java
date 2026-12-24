package com.dure.imonitor.getinvolved.response;

import java.util.Map;

import lombok.Data;

@Data
public class ThematicQuestionResponse {
	
	    private Long serviceQuestionId;
	    
	    private Map<String, String> optionMap;
	    
	    
	    

	    public ThematicQuestionResponse() {}

	    public ThematicQuestionResponse(Long serviceQuestionId, Map<String, String> optionMap) {
	        this.serviceQuestionId = serviceQuestionId;
	        this.optionMap = optionMap;
	    }

	    public Long getServiceQuestionId() {
	        return serviceQuestionId;
	    }

	    public void setServiceQuestionId(Long serviceQuestionId) {
	        this.serviceQuestionId = serviceQuestionId;
	    }

	    public Map<String, String> getOptionMap() {
	        return optionMap;
	    }

	    public void setOptionMap(Map<String, String> optionMap) {
	        this.optionMap = optionMap;
	    }

}
