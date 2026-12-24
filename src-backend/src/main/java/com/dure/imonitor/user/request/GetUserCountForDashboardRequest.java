package com.dure.imonitor.user.request;

import java.util.List;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnRegistration;
import com.dure.imonitor.community.pojo.DateFilter;
import com.dure.imonitor.community.pojo.RegistrationInfoFilter;

import lombok.Data;

@Data
public class GetUserCountForDashboardRequest {
	private String communityId;
	private Integer languageId;
	private Long selectedLanguage;
	private Long userId;
	private String socialUID;
	private List<FilterCriteriaBasedOnRegistration> filterList;
    private FilterCriteriaBasedOnLocations locationWiseFilterList;
    private Boolean locationFlag = Boolean.FALSE;   // myrights specific development.
    private Boolean networkFlag = Boolean.FALSE; // myrights specific development.
    
	private DateFilter dateFilter;
	private List<RegistrationInfoFilter> registrationInfoFilter;
	
	private Boolean isExtensionChatQuestion=Boolean.FALSE;
}
