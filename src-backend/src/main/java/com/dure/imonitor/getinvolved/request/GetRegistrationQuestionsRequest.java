package com.dure.imonitor.getinvolved.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetRegistrationQuestionsRequest {

	private String communityId;
	private Long languageId;
	private String questionCategory;
	private Boolean isFilters = Boolean.FALSE;
	private Boolean isExtensionChatQuestion=Boolean.FALSE;

	public GetRegistrationQuestionsRequest(String communityId, Long languageId) {
		this.communityId = communityId;
		this.languageId = languageId;
	}


}
