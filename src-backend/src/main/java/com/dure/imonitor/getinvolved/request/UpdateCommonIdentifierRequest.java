package com.dure.imonitor.getinvolved.request;

import java.util.Map;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateCommonIdentifierRequest {
	
		@NotNull(message = "Community ID cannot be null")
	    private String communityId;

	    private Long subQuestionId;

	    private Long questionId;

	    @NotNull(message = "Common Identifier cannot be null")
	    private String commonIdentifier;

//	    private Map<String, String> getCounterOptionMap;
	    
	    private Map<String ,Map<String, String>> getCounterOptionMap;
	    
	    private Map<String,String> timeFrameFilter;
}