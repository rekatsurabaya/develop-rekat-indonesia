package com.dure.imonitor.social.request;

import java.util.Map;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class AddPhrasesForVoiceBotRequest {

	private String communityId;
	private Integer componentId;
	private String componentName;
	private JSONArray phrases;
	private String freeText;
	private Map<String,String> talkBackBasedOnQuestions;
	private Long languageId;
}
