package com.dure.imonitor.community.request;

import java.util.Date;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;

import lombok.Data;
import net.sf.json.JSONObject;
@Data
public class GetMandERequest {
	private Long id;
	private String communityId;
	private JSONObject jsonObject;
	private FilterCriteriaBasedOnLocations locationDetails;
	private Date createdDate;
	private Date lastModifiedDate;

}
