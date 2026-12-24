package com.dure.imonitor.community.request;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class GetTranslationsByCommunityIdRequest {

	private String communityId;
	
	private Long languageId;
	
	private String labelType = Constants.DEFAULT_LABEL_TYPE;
}
