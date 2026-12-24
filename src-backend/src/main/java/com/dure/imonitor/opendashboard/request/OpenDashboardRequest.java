package com.dure.imonitor.opendashboard.request;

import java.util.List;
import java.util.Set;

import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;

@Data
public class OpenDashboardRequest {

	private String communityId;
	private Long languageId = 1L;
	private List<String> caseStatusList;
	private GlobalFilters globalFilters;
	private Long serviceId;
	private List<String> distributionOnCasesIdentifier;
	
	// for County and Type of User
	private String userIdentifier;
	
	private List<Long> questionIds;
	private List<String> selectedOption;
	private List<Long> subQuestionIds;
	private List<Long> facilityQuestionIds;
	
	private Long serviceIdFilter;
	
	private String periodType;
	private String from;
	private String to;
	private String quarter;
	
	//for setting Filtered users- Wrapper kind
	private boolean checkFilter;
	private Set<Long> filteredUser;
	
	
	UserRegistrationQuestionOptionData userRegistrationFilterData;
	
	private boolean oldFilter = Boolean.TRUE;
	private boolean monthlyDataFlag = false;
	private String tableIdentifier;
	
	private boolean byIsoCode = Boolean.FALSE;
//	private String chartType;
}
