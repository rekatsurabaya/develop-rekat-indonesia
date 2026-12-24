package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.core.constants.Constants;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssistedUserSurveyCountRequest {
	

	private String communityId;
	private List<String> roleType = Constants.USER_ROLE_TYPE;
	private Integer limitFrom;
	private Integer limitTo;
	private GlobalFilters globalFilters;
	
}
