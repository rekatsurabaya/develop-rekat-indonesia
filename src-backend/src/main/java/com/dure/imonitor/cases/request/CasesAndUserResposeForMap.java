package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.user.response.UserRegistrationHeatmapResponse;
import com.mongodb.BasicDBObject;

import lombok.Data;

@Data
public class CasesAndUserResposeForMap {
	
	  private List<BasicDBObject> caseListForMap;
	    private List<UserRegistrationHeatmapResponse> userListForMap;

}
