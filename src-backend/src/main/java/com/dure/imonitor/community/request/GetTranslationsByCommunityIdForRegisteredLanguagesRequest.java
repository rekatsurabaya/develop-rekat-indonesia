package com.dure.imonitor.community.request;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class GetTranslationsByCommunityIdForRegisteredLanguagesRequest {

	private String communityId;
	
	private String labelType = Constants.DEFAULT_LABEL_TYPE;
}
