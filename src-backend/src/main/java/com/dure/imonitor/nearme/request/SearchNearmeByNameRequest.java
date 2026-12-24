package com.dure.imonitor.nearme.request;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class SearchNearmeByNameRequest {
	private String communityId;
	private String latitude;
    private String longitude;
    private Integer distance;
    private String name;
    private Integer languageId = Constants.DEFAULT_LANGUAGE_ID.intValue();
    private JSONArray tags;
}
