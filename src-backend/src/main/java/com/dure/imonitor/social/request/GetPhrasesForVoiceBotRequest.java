package com.dure.imonitor.social.request;

import lombok.Data;

@Data
public class GetPhrasesForVoiceBotRequest {
	
	private String communityId;
	private Integer componentId;
	private Long languageId;

}
