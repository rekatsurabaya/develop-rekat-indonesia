package com.dure.imonitor.getinvolved.request;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetAllQuestionsByServiceIdForDashboardRequest {
	
	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;

	@NotNull(message = "ServiceId cannot be blank")
	private List<Long> serviceIds;

	@NotNull(message = "LanguageId cannot be blank")
	private Long languageId;
	    
	 
}
