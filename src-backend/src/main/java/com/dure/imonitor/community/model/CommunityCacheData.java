package com.dure.imonitor.community.model;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.response.GetIndicatorQuestionMappingResponse;
import com.dure.imonitor.cases.response.GetReportLineListDataResponse;
import com.dure.imonitor.community.response.GetCommunityChannelConfigurationResponse;
import com.dure.imonitor.community.response.GetDashboardConfigurationByCommunityIdResponse;
import com.dure.imonitor.community.response.GetGlobalFiltersForCommunityResponse;
import com.dure.imonitor.community.response.GetTranslationsByCommunityIdResponse;
import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getinvolved.response.GetAllServiceByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetAllSurveyByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetServiceByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyByCommunityIdResponse;
import com.dure.imonitor.master.model.MasterCountryCommunitywise;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.nearme.response.GetNearmeWiseCasesCountResponse;
import com.dure.imonitor.social.response.GetTriggerWordsForVoiceBotResponse;
import com.dure.imonitor.user.response.GetApplicantByFilterResponse;
import com.dure.imonitor.user.response.GetRoleDetailsResponse;

import jakarta.persistence.Transient;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@Document(collection = "communityCacheData")
public class CommunityCacheData extends BaseDocument {


	@Transient
	public static final String SEQUENCE_NAME = "communityCacheData_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	private String key;
	
	private String keyIdentifier;

	private Object responseData;
	
	private Map<String, List<Map<String, Long>>> districtMap;
	private List<GetApplicantByFilterResponse> getApplicantByFilterResponse;
	private List<GetReportLineListDataResponse> getReportLineListDataResponse;
	
	private GetGlobalFiltersForCommunityResponse getGlobalFiltersForCommunityResponse;

	private GetCommunityChannelConfigurationResponse communityChannelConfigurationResponse;
	
	private List<GetServiceByCommunityIdResponse> serviceByCommunityIdResponse;
	
	private List<GetSurveyByCommunityIdResponse> surveyByCommunityIdResponse;
	
	private List<GetNearmeWiseCasesCountResponse>getNearmeWiseCasesCountResponse;
	
	private GetDashboardConfigurationByCommunityIdResponse dashboardConfigurationByCommunityIdResponse;
	
	private GetTriggerWordsForVoiceBotResponse triggerWordsForVoiceBotResponse;
	
	private GetIndicatorQuestionMappingResponse indicatorQuestionMappingResponse;
	
	private GetRoleDetailsResponse getRoleDetailsResponse;
	
	private List<MasterCountryCommunitywise> masterCountryCommunitywise;
	
	private List<MasterProvinceCommunitywise> masterProvinceCommunitywise;
	
	private List<GetNearmeWiseCasesCountResponse> nearmeWiseCasesCountResponse;
	
	private GetTranslationsByCommunityIdResponse translationsByCommunityIdResponse;
	
	private List<GetAllSurveyByCommunityIdResponse> allSurveyByCommunityIdResponse;
	
	private List<GetAllServiceByCommunityIdResponse> allServiceByCommunityIdResponse;
	
	public CommunityCacheData(Long id, String key, String keyIdentifier,
			GetGlobalFiltersForCommunityResponse getGlobalFiltersForCommunityResponse) {
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.getGlobalFiltersForCommunityResponse = getGlobalFiltersForCommunityResponse;
	}
	
	public CommunityCacheData(Long id, String key, String keyIdentifier, Object responseData,Date createdDate,
			Date lastModifiedDate) {
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.responseData = responseData;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}

	public CommunityCacheData(Long id, String key, String keyIdentifier, Object responseData,
			Map<String, List<Map<String, Long>>> districtMap,
			List<GetApplicantByFilterResponse> getApplicantByFilterResponse,
			List<GetReportLineListDataResponse> getReportLineListDataResponse,
			GetGlobalFiltersForCommunityResponse getGlobalFiltersForCommunityResponse
			) 
	{
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.responseData = responseData;
		this.districtMap = districtMap;
		this.getApplicantByFilterResponse = getApplicantByFilterResponse;
		this.getReportLineListDataResponse = getReportLineListDataResponse;
		this.getGlobalFiltersForCommunityResponse = getGlobalFiltersForCommunityResponse;
	}

	public CommunityCacheData(Long id, String key, String keyIdentifier,
			GetCommunityChannelConfigurationResponse communityChannelConfigurationResponse) {
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.communityChannelConfigurationResponse = communityChannelConfigurationResponse;
	}

	public CommunityCacheData(Long id, String key, String keyIdentifier,
			List<GetServiceByCommunityIdResponse> serviceByCommunityIdResponse) {
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.serviceByCommunityIdResponse = serviceByCommunityIdResponse;
	}

	public CommunityCacheData(Long id, String key, List<GetSurveyByCommunityIdResponse> surveyByCommunityIdResponse,String keyIdentifier
			) {
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.surveyByCommunityIdResponse = surveyByCommunityIdResponse;
	}
	
	public CommunityCacheData(Long id, List<GetNearmeWiseCasesCountResponse> getNearmeWiseCasesCountResponse,String keyIdentifier,String key 
			) {
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.getNearmeWiseCasesCountResponse = getNearmeWiseCasesCountResponse;
	}

	
	public CommunityCacheData(Long id, String key, String keyIdentifier,
			GetTriggerWordsForVoiceBotResponse triggerWordsForVoiceBotResponse) {
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.triggerWordsForVoiceBotResponse = triggerWordsForVoiceBotResponse;
	}

	public CommunityCacheData(Long id, String key, String keyIdentifier,
			GetDashboardConfigurationByCommunityIdResponse dashboardConfigurationByCommunityIdResponse) {
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.dashboardConfigurationByCommunityIdResponse = dashboardConfigurationByCommunityIdResponse;
	}

	public CommunityCacheData(Long id, String key, String keyIdentifier,
			GetIndicatorQuestionMappingResponse indicatorQuestionMappingResponse) {
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.indicatorQuestionMappingResponse = indicatorQuestionMappingResponse;
	}

	public CommunityCacheData(Long id, String key, String keyIdentifier,
			GetRoleDetailsResponse getRoleDetailsResponse) {
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.getRoleDetailsResponse = getRoleDetailsResponse;
	}

	public CommunityCacheData(Long id, String key, String keyIdentifier,
			List<MasterCountryCommunitywise> masterCountryCommunitywise,String addon) {
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.masterCountryCommunitywise = masterCountryCommunitywise;
	}
	
	public CommunityCacheData(Long id, String key,List<GetNearmeWiseCasesCountResponse> nearmeWiseCasesCountResponse ,String keyIdentifier,String add)
	{
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.nearmeWiseCasesCountResponse = nearmeWiseCasesCountResponse;
	}
	
	public CommunityCacheData(Long id, String key, String keyIdentifier,
			GetTranslationsByCommunityIdResponse translationsByCommunityIdResponse) {
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.translationsByCommunityIdResponse = translationsByCommunityIdResponse;
	}

	public CommunityCacheData(List<GetAllSurveyByCommunityIdResponse> allSurveyByCommunityIdResponse, Long id, String keyIdentifier, String key) {
		super();
		this.id = id;
		this.key = key;
		this.keyIdentifier = keyIdentifier;
		this.allSurveyByCommunityIdResponse = allSurveyByCommunityIdResponse;
	}
	
}
