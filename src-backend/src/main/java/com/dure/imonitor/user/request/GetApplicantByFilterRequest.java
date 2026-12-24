package com.dure.imonitor.user.request;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.community.pojo.DataSourceFilter;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class GetApplicantByFilterRequest {

	private String communityId;
	private List<String> roleType = Constants.APPLICANT_ROLE_TYPE;
	private Boolean isactive = false;
	private String province;
	private String district;
	private Date from;
	private Date to;
	private String facility;
	private Long languageId = Constants.DEFAULT_LANGUAGE_ID;
	private Boolean registrationInfoFlag = true; 
	private Boolean limitToApply = false;
	private Integer limitFrom;
	private Integer limitTo;
	private List<RegistrationInfoFilter> registrationInfoFilter;
	private FilterCriteriaBasedOnLocations locationFilters;
	private Boolean isDefaultFilters = Boolean.TRUE;
    private Long roleId;
    private Boolean isCIHR; // logic added for CIHR	
    private DataSourceFilter dataSourceFilter;
    private List<Long> serviceIds;
    private Boolean isDashboard=Boolean.FALSE;
	private GlobalFilters globalFilters;
	private UserRegistrationQuestionOptionData userRegistrationFilterData;
	private Long userIds;
    
}
