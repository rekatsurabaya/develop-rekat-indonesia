package com.dure.imonitor.nearme.request;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class SearchNearmeByCommunityIdRequest {
	private String latitude;
    private String longitude;
    private Integer distance;
    private String communityId;
    private Integer languageId;
    private JSONArray tags;
}
