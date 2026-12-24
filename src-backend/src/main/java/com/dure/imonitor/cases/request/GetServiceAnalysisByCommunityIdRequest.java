package com.dure.imonitor.cases.request;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetServiceAnalysisByCommunityIdRequest {


	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;
	
	@NotNull(message = "LanguageId cannot be null")
	private Long languageId;
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date startDate;
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date endDate;
	
	private List<FilterCriteriaBasedOnRegistration> filterList;
	
	private FilterCriteriaBasedOnLocations locationWiseFilterList;
	
	private String caseStatus;
	
	private Boolean dependentQuestionResponseFlag = Boolean.TRUE;
	
	private Boolean ParentQuestionResponseFlag = Boolean.TRUE;
	
	private Long serviceId;
	
	private Boolean questionResponseAnalysisFlag = Boolean.TRUE;
	
	private Boolean networkDataFlag = Boolean.TRUE;
	
	private Boolean townshipDataFlag = Boolean.TRUE;
	
	private Boolean caseHistoryFlag = Boolean.TRUE;
	
	private Boolean locationDetailsFlag = Boolean.TRUE;
	
	private List<String> roleType;
	
	private Long roleId;

}
