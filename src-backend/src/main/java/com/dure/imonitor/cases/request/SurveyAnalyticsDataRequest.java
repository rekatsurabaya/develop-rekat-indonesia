package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.community.pojo.DateFilter;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;

@Data
public class SurveyAnalyticsDataRequest {
	private String communityId;
	
	private Long languageId;
	private Integer limitFrom;
	private Integer limitTo;
	private Boolean limitFlag = Boolean.FALSE;
	private GlobalFilters globalFilters;
	private Long roleId;
	private Boolean isDefaultFilters = Boolean.TRUE;
	private Long surveyId;
	private List<Long> questionId;
	private List<String> optionMap;
	private Boolean individualQuestionFlag = Boolean.FALSE;
	private UserRegistrationQuestionOptionData userRegistrationQuestionOptionData;
	private DateFilter dateFilter;
	private FilterCriteriaBasedOnLocations locationFilters;
	private Boolean allTypeDataFlag = Boolean.FALSE;
	private Boolean analyticsFlag = Boolean.FALSE;
	private Boolean surveyStatusFlag=Boolean.FALSE;
	private UserRegistrationQuestionOptionData userRegistrationFilterData;
	private Boolean assistedModelFlag;
	private List<String> caseStatusList;
	private String caseStatus;
}
