package com.dure.imonitor.cases.request;

import java.util.Date;
import java.util.List;
import java.util.Set;

import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetServiceAnalysisByCommunityIdWithGlobalFiltersRequest {
	
	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;
	
	@NotNull(message = "LanguageId cannot be blank")
	private Long languageId;
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date startDate;
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date endDate;
	
	private List<FilterCriteriaBasedOnRegistration> filterList;
	
	private FilterCriteriaBasedOnLocations locationWiseFilterList;
	
	private String caseStatus;
	
	private GlobalFilters globalFilters;
	
	private Boolean limitToApply = false;
	
	private Integer limitFrom;
	
	private Integer limitTo;

	private Long roleId;
	
	private Boolean isDefaultFilters = Boolean.TRUE;
	
	private Long serviceId;

	private List<String> roleType = Constants.APPLICANT_ROLE_TYPE;
	
	private Set<Long> thematicQuestionIds;

}
