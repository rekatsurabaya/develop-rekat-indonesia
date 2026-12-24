package com.dure.imonitor.social.response;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class GetQuestionListUsingSurveySectionNameResponse {

	private String responseString;
	private JSONArray questionNames;
}
