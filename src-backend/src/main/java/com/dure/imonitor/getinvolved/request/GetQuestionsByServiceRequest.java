package com.dure.imonitor.getinvolved.request;

import java.util.Set;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetQuestionsByServiceRequest {

	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;

	@NotNull(message = "ServiceId cannot be blank")
	private Long serviceId;

	@NotNull(message = "LanguageId cannot be blank")
	private Long languageId;

//	private Long sectionId;
	
	private Set<Long> thematicQuestionIds;
	
	private String selectedOption;

}
