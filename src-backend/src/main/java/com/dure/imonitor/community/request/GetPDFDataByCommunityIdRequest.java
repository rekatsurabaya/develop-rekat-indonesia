package com.dure.imonitor.community.request;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.community.pojo.DataSourceFilter;
import com.dure.imonitor.community.pojo.DateFilter;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@JsonInclude(Include.NON_NULL)
@AllArgsConstructor
@NoArgsConstructor
public class GetPDFDataByCommunityIdRequest {

	private String communityId;
	private Long languageId;
	private FilterCriteriaBasedOnLocations locationFilters;
	private Boolean gpsFlag;
	private DateFilter dateFilter;
	private Boolean userSpecificData = Boolean.FALSE;
	private Boolean drillDownDataFlag = Boolean.FALSE;
	private Boolean countryLevelDrilldown = Boolean.FALSE;
	private Boolean provinceLevelDrilldown = Boolean.FALSE;
	private Boolean districtLevelDrilldown = Boolean.FALSE;
	private String countryISOCode;
	private String provinceISOCode;
	private String districtISOCode;
	private List<IndicatorQuestionMapping> indicatorQuestionsMapping;
	private boolean getAge = Boolean.TRUE;
	private boolean getGender = Boolean.TRUE;
	private boolean getKP = Boolean.TRUE;
	private boolean aaaqIndicator = Boolean.TRUE;
	private UserRegistrationQuestionOptionData userRegistrationFilterData;
	private Boolean isDefaultFilters = Boolean.TRUE;
    private Long roleId; 
    private List<Long> nearmeFilters;
    private DataSourceFilter dataSourceFilter; 
	private List<Long> serviceIds;
	/** Top-level Project filter for CLM widgets (omit / empty = All projects) */
	private List<Long> projectIds;
	private List<String> caseStatusFilter;
	private Map<String,List<String>> topIndicator;
	private Boolean assistedModelFlag;
	private Boolean isIndexUser;
	private Boolean globFlag = Boolean.FALSE;
	private boolean getTypeOfTB= Boolean.TRUE;

    

}
