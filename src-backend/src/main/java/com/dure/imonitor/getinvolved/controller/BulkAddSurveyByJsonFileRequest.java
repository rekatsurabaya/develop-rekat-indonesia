package com.dure.imonitor.getinvolved.controller;

import lombok.Data;
import net.sf.json.JSONObject;

@Data
public class BulkAddSurveyByJsonFileRequest {
	private String communityId;
	private JSONObject requestJSONObject;
	private Long surveyId;
	private String jsonFilePath;
}
