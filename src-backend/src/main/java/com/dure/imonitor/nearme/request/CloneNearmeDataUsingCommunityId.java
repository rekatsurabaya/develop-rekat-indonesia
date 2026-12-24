package com.dure.imonitor.nearme.request;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class CloneNearmeDataUsingCommunityId {
	private String communityId;
	private Integer defaultLanguageId = Constants.DEFAULT_LANGUAGE_ID.intValue();
	private Integer targetLanguageId = Constants.DEFAULT_LANGUAGE_ID.intValue();
	private String targetCommunityId;
}
