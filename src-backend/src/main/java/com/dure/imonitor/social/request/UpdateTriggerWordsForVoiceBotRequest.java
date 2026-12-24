package com.dure.imonitor.social.request;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class UpdateTriggerWordsForVoiceBotRequest {

	private long id;
	private String communityId;
	private JSONArray triggerWords;
	private Long languageId;
}
