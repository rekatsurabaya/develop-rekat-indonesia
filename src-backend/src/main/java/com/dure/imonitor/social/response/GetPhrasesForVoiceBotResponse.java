package com.dure.imonitor.social.response;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
@AllArgsConstructor
public class GetPhrasesForVoiceBotResponse {

	private Long id;
	private String communityId;
	private Integer componentId;
	private String componentName;
	private JSONArray phrases;
	private String freeText;
	private Map<String,String> talkBackBasedOnQuestions;
	private Long languageId;
}
