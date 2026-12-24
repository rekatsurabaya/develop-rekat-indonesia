package com.dure.imonitor.social.response;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class GetRegistrationOnboardingSingleQuestionResponse {

	private String responseString;
	private JSONArray suggestedReplies;
}
