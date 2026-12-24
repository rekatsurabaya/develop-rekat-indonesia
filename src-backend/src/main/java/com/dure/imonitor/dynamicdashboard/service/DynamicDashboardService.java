package com.dure.imonitor.dynamicdashboard.service;

import java.util.List;

import com.dure.imonitor.dynamicdashboard.dto.PageSetupDetailsDTO;
import com.dure.imonitor.dynamicdashboard.request.AddChartConfigRequest;
import com.dure.imonitor.dynamicdashboard.request.AddChartRequest;
import com.dure.imonitor.dynamicdashboard.request.AddComponentRequest;
import com.dure.imonitor.dynamicdashboard.request.AddOperationsRequest;
import com.dure.imonitor.dynamicdashboard.request.AddTemplateRequest;
import com.dure.imonitor.dynamicdashboard.request.AddTemplateSectionRequest;
import com.dure.imonitor.dynamicdashboard.request.AddTemplateSubSectionRequest;
import com.dure.imonitor.dynamicdashboard.request.ConfigPageRequest;
import com.dure.imonitor.dynamicdashboard.request.GetChartConfigRequest;
import com.dure.imonitor.dynamicdashboard.request.GetConfiguredPageDetailsRequest;
import com.dure.imonitor.dynamicdashboard.request.GetDashboardTemplateByCommunityIdRequest;
import com.dure.imonitor.dynamicdashboard.request.GetServiceCountAnanlysisRequest;
import com.dure.imonitor.dynamicdashboard.request.GetTemplateSectionByTemplateIdRequest;
import com.dure.imonitor.dynamicdashboard.request.GetTemplateSubSectionByTemplateSectionIdRequest;
import com.dure.imonitor.dynamicdashboard.request.LinkTemplateToCommunityRequest;
import com.dure.imonitor.dynamicdashboard.response.GetChartConfigResponse;
import com.dure.imonitor.dynamicdashboard.response.GetDashboardTemplateByCommunityIdResponse;
import com.dure.imonitor.dynamicdashboard.response.GetDashboardTemplateResponse;
import com.dure.imonitor.dynamicdashboard.response.GetMasterChartResponse;
import com.dure.imonitor.dynamicdashboard.response.GetMasterComponentResponse;
import com.dure.imonitor.dynamicdashboard.response.GetMasterOperationsResponse;
import com.dure.imonitor.dynamicdashboard.response.GetPageSetupDetailsByComponentIdResponse;
import com.dure.imonitor.dynamicdashboard.response.GetServiceCountAnanlysisResponse;
import com.dure.imonitor.dynamicdashboard.response.GetSurveyCountAnanlysisRequest;
import com.dure.imonitor.dynamicdashboard.response.GetSurveyCountAnanlysisResponse;
import com.dure.imonitor.dynamicdashboard.response.GetTemplateSectionByTemplateIdResponse;
import com.dure.imonitor.dynamicdashboard.response.GetTemplateSectionDetailsByTemplateIdResponse;
import com.dure.imonitor.dynamicdashboard.response.GetTemplateSubSectionByTemplateSectionIdResponse;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.validation.Valid;

public interface DynamicDashboardService {

	String addDashboardTemplate(AddTemplateRequest addTemplateRequest, UserDTO userDTO);

	String addChart(AddChartRequest addChartRequest, UserDTO userDTO);

	String addComponent(AddComponentRequest addComponentRequest, UserDTO userDTO);

	String addOperations(AddOperationsRequest addOperationsRequest, UserDTO userDTO);

	String linkTemplateToCommunity(LinkTemplateToCommunityRequest linkTemplateToCommunityRequest, UserDTO userDTO);

	String addTemplateSection(AddTemplateSectionRequest addTemplateSectionRequest, UserDTO userDTO);
	
	String addTemplateSubSection(AddTemplateSubSectionRequest addTemplateSubSectionRequest, UserDTO userDTO);
	
	String addChartConfig(AddChartConfigRequest addChartConfigRequest, UserDTO userDTO);
	
	List<GetMasterChartResponse> getMasterChartList(UserDTO userDTO);
	
	List<GetMasterComponentResponse> getMasterComponentList(UserDTO userDTO);
	
	List<GetMasterOperationsResponse> getMasterOperationsList(UserDTO userDTO);
	
	List<GetDashboardTemplateResponse> getDashboardTemplateList(UserDTO userDTO);
	
	List<GetDashboardTemplateByCommunityIdResponse> getDashboardTemplateByCommunityId(GetDashboardTemplateByCommunityIdRequest getTemplateByCommunityIdRequest, UserDTO userDTO);
	
	List<GetTemplateSectionByTemplateIdResponse> getTemplateSectionByTemplateId(GetTemplateSectionByTemplateIdRequest getTemplateSectionByTemplateIdRequest, UserDTO userDTO);
	
	List<GetTemplateSectionDetailsByTemplateIdResponse> getTemplateSectionDetailsByTemplateId(GetTemplateSectionByTemplateIdRequest getTemplateSectionByTemplateIdRequest, UserDTO userDTO);

	List<GetTemplateSubSectionByTemplateSectionIdResponse> getTemplateSubSectionByTemplateSectionId(GetTemplateSubSectionByTemplateSectionIdRequest getTemplateSubSectionByTemplateSectionIdRequest, UserDTO userDTO);
	
	List<GetChartConfigResponse> getChartConfigDetails(GetChartConfigRequest getChartConfigRequest, UserDTO userDTO);

	String configurePage(@Valid ConfigPageRequest configPageRequest, UserDTO userDTO);

	PageSetupDetailsDTO getConfiguredPageDetails(@Valid GetConfiguredPageDetailsRequest getConfiguredPageDetailsRequest,
			UserDTO userDTO);

	GetPageSetupDetailsByComponentIdResponse getPageSetupDetailsByComponentId(
			@Valid GetConfiguredPageDetailsRequest getConfiguredPageDetailsRequest, UserDTO userDTO);

	GetSurveyCountAnanlysisResponse getSurveyCountAnanlysis(
			@Valid GetSurveyCountAnanlysisRequest getSurveyCountAnanlysisRequest, UserDTO userDTO);

	GetServiceCountAnanlysisResponse getServiceCountAnanlysis(
			@Valid GetServiceCountAnanlysisRequest getServiceCountAnanlysisRequest, UserDTO userDTO);
}
