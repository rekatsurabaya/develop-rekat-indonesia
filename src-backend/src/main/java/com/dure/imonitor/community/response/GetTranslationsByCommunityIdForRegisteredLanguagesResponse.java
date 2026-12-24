package com.dure.imonitor.community.response;

import lombok.Data;
import net.sf.json.JSONObject;

@Data
public class GetTranslationsByCommunityIdForRegisteredLanguagesResponse {

	private JSONObject languageObject;
	private JSONObject labelObject;
}
