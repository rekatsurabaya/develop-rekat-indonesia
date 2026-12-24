package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.community.pojo.ComponentData;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;

@Data
public class AddHybridLocationComponentRequest {
	private Long id;
	private String communityId;
	private String hybridLocationComponentName;
	private FilterCriteriaBasedOnLocations locationFilters;
	private UserRegistrationQuestionOptionData userRegistrationQuestionOptionData;
	private List<ComponentData> componentData;
	private Boolean isActive = Boolean.TRUE;
}
