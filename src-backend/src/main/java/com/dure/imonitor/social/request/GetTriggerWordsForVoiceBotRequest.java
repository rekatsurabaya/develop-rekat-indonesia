package com.dure.imonitor.social.request;

import lombok.Data;

@Data
public class GetTriggerWordsForVoiceBotRequest {

	private String communityId;
	private Long languageId;
}
