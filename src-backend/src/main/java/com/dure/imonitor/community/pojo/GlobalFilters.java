package com.dure.imonitor.community.pojo;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.opendashboard.request.CountyOptionRequest;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class GlobalFilters {
	
	private DateFilter dateFilter;
	
	private List<RegistrationInfoFilter> registrationInfoFilter;
	
	private List<ServiceInfoFilter> serviceFilters;
	
	private List<SurveyInfoFilters> surveyFilters;
	
	private List<String> caseStatusFilter;
	
	private List<Long> nearmeFilters;
	
	private FilterCriteriaBasedOnLocations locationFilters; 
	
	private JSONArray geoLocationFilter;
	
	//new Design Registration Filter
	private UserRegistrationQuestionOptionData userRegistrationFilterData;
	
	private DataSourceFilter dataSourceFilter;
	
	private Boolean assistedModelFlag;
	
	private Boolean isIndexUser;
	
	private List<Long> serviceIds;
	
	private List<Long> surveyIds;

	/** When null/empty, All Projects (no project criterion). When set, match responses whose projectIds intersect. */
	private List<Long> projectIds;
	
	private ServiceInfoFilter commonQuestionFliter;
	
//	private Boolean adminRegRole= Boolean.FALSE;

	private Boolean levelBased = Boolean.FALSE;
	
	private List<String> caseStatusFiltersforadmins;
	//for AMR 
	private Long questionId;
	private String districtFilter;
	private String districtValue;
	private Long depQuestionId;
	private String healthFacilityFilter;
	private String healthFacilityValue;
	
	private Map<String,CountyOptionRequest> serviceFilterforFacility;
	
	private Map<String,CountyOptionRequest> surveyFilterforFacility;
	
	private ThematicQuestionsFilter thematicQuestionFilter;



}
