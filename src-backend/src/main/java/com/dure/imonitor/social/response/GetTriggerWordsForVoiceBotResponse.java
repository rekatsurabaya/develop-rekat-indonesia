package com.dure.imonitor.social.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetTriggerWordsForVoiceBotResponse {

	private Long id;
	private String communityId;
	private JSONArray triggerWords;
	private Long languageId;
}
