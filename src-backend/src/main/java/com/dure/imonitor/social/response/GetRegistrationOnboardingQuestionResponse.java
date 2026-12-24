package com.dure.imonitor.social.response;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class GetRegistrationOnboardingQuestionResponse {

	private String message;
	private JSONArray suggestion_replies;
}
