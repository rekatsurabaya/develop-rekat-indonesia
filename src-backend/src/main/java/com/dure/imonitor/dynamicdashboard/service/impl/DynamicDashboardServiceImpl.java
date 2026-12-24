package com.dure.imonitor.dynamicdashboard.service.impl;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.pojo.FormQuestionForFilter;
import com.dure.imonitor.cases.repos.AnalyticCaseSetServiceRepository;
import com.dure.imonitor.cases.repos.AnalyticCaseSetSurveyRepository;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveySubmissionTypeRepository;
import com.dure.imonitor.cases.repos.LinkCommunityCaseStatusRepostiory;
import com.dure.imonitor.cms.model.ContentData;
import com.dure.imonitor.cms.pojo.FormQuestions;
import com.dure.imonitor.cms.repos.ContentDataRepository;
import com.dure.imonitor.community.model.CommunityChannelLinking;
import com.dure.imonitor.community.pojo.ChannelDetails;
import com.dure.imonitor.community.repos.CommunityChannelLinkingRepository;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.ChartComponent;
import com.dure.imonitor.core.constants.ChartOperations;
import com.dure.imonitor.core.constants.ChartType;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigAxisDetailsDTO;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigDTO;
import com.dure.imonitor.dynamicdashboard.dto.MasterChartDTO;
import com.dure.imonitor.dynamicdashboard.dto.MasterComponentDTO;
import com.dure.imonitor.dynamicdashboard.dto.MasterDashboardTemplateDTO;
import com.dure.imonitor.dynamicdashboard.dto.MasterOperationsDTO;
import com.dure.imonitor.dynamicdashboard.dto.PageSetupDetailsDTO;
import com.dure.imonitor.dynamicdashboard.dto.TemplateCommunityLinkingDTO;
import com.dure.imonitor.dynamicdashboard.dto.TemplateSectionDTO;
import com.dure.imonitor.dynamicdashboard.dto.TemplateSubSectionDTO;
import com.dure.imonitor.dynamicdashboard.model.ChartConfig;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigAxisDetails;
import com.dure.imonitor.dynamicdashboard.model.MasterChart;
import com.dure.imonitor.dynamicdashboard.model.MasterComponent;
import com.dure.imonitor.dynamicdashboard.model.MasterDashboardTemplate;
import com.dure.imonitor.dynamicdashboard.model.MasterOperations;
import com.dure.imonitor.dynamicdashboard.model.PageSetupDetails;
import com.dure.imonitor.dynamicdashboard.model.TemplateCommunityLinking;
import com.dure.imonitor.dynamicdashboard.model.TemplateSection;
import com.dure.imonitor.dynamicdashboard.model.TemplateSubSection;
import com.dure.imonitor.dynamicdashboard.pojo.AxisDetails;
import com.dure.imonitor.dynamicdashboard.pojo.FilterList;
import com.dure.imonitor.dynamicdashboard.pojo.GetTemplateSubSectionDetails;
import com.dure.imonitor.dynamicdashboard.pojo.LocationCriteria;
import com.dure.imonitor.dynamicdashboard.pojo.ServicesForFilter;
import com.dure.imonitor.dynamicdashboard.pojo.TemplateDetails;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigAxisDetailsRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigRepository;
import com.dure.imonitor.dynamicdashboard.repos.MasterChartRepository;
import com.dure.imonitor.dynamicdashboard.repos.MasterComponentRepository;
import com.dure.imonitor.dynamicdashboard.repos.MasterDashboardTemplateRepository;
import com.dure.imonitor.dynamicdashboard.repos.MasterOperationsRepository;
import com.dure.imonitor.dynamicdashboard.repos.PageSetupDetailsRepository;
import com.dure.imonitor.dynamicdashboard.repos.TemplateCommunityLinkingRepository;
import com.dure.imonitor.dynamicdashboard.repos.TemplateSectionRepository;
import com.dure.imonitor.dynamicdashboard.repos.TemplateSubSectionRepository;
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
import com.dure.imonitor.dynamicdashboard.response.CaseStatusSpecificCount;
import com.dure.imonitor.dynamicdashboard.response.ChannelSpecificCountForService;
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
import com.dure.imonitor.dynamicdashboard.response.ServiceSpecificCount;
import com.dure.imonitor.dynamicdashboard.response.SurveySpecificCount;
import com.dure.imonitor.dynamicdashboard.service.DynamicDashboardService;
import com.dure.imonitor.dynamicdashboard.utils.DynamicServiceChartUtils;
import com.dure.imonitor.dynamicdashboard.utils.DynamicSurveyChartUtils;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.MasterSurvey;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.repos.MasterSurveyRepository;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsAppResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionAppResponse;
import com.dure.imonitor.getinvolved.service.RegistrationService;
import com.dure.imonitor.master.model.MasterCaseStatus;
import com.dure.imonitor.master.model.MasterChannelType;
import com.dure.imonitor.master.repos.MasterCaseStatusRepository;
import com.dure.imonitor.master.repos.MasterChannelTypeRepository;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.response.ChannelSpecificCount;

import jakarta.validation.Valid;
import net.sf.json.JSONArray;

@Service
public class DynamicDashboardServiceImpl implements DynamicDashboardService {

	private static final Logger logger = LogManager.getLogger(DynamicDashboardServiceImpl.class);

	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	private MasterDashboardTemplateRepository masterDashboardTemplateRepository;

	@Autowired
	private MasterChartRepository masterChartRepository;

	@Autowired
	private MasterComponentRepository masterComponentRepository;

	@Autowired
	private MasterOperationsRepository masterOperationsRepository;

	@Autowired
	private TemplateCommunityLinkingRepository templateCommunityLinkingRepository;

	@Autowired
	private TemplateSectionRepository templateSectionRepository;

	@Autowired
	private TemplateSubSectionRepository templateSubSectionRepository;

	@Autowired
	private ChartConfigRepository chartConfigRepository;

	@Autowired
	private ChartConfigAxisDetailsRepository chartConfigAxisDetailsRepository;

	@Autowired
	AnalyticCaseSetServiceRepository analyticCaseSetServiceRepository;
	
	@Autowired
	LinkCommunityCaseStatusRepostiory linkCommunityCaseStatusRepostiory;
	
	@Autowired
	CaseSetSurveySubmissionTypeRepository caseSetSurveySubmissionTypeRepository;
	
	@Autowired
	AnalyticCaseSetSurveyRepository analyticCaseSetSurveyRepository;
	
	@Autowired
	DynamicServiceChartUtils dynamicServiceChartUtils;
	
	@Autowired
	DynamicSurveyChartUtils dynamicSurveyChartUtils;
	
	@Autowired
	PageSetupDetailsRepository pageSetupDetailsRepository;
	
	@Autowired
	ContentDataRepository contentDataRepository;
	
	@Autowired
	MasterServiceRepository masterServiceRepository;
	
	@Autowired
	CaseSetServiceRepository caseSetServiceRepository;
	
	@Autowired
	UserRepository userRepository;
	
	@Autowired
	RegistrationService registrationService;
	
	@Autowired
	UserRegistrationInfoRepository userRegistrationInfoRepository;
	
	@Autowired
	CaseSetSurveyRepository caseSetSurveyRepository;
	
	@Autowired
	MasterSurveyRepository masterSurveyRepository;
	
	@Autowired
	CommunityChannelLinkingRepository communityChannelLinkingRepository;
	
	@Autowired
	MasterChannelTypeRepository masterChannelTypeRepository;
	
	@Autowired
	MasterCaseStatusRepository masterCaseStatusRepository;

	@Override
	public String addDashboardTemplate(AddTemplateRequest addTemplateRequest, UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside addDashboardTemplate method");

		try {

			// TODO: Need to Update CreatedBy & UpdatedBy Fields
			MasterDashboardTemplate masterDashboardTemplate = new MasterDashboardTemplate(
					SequenceGenerator.generateSequence(MasterDashboardTemplate.SEQUENCE_NAME),
					SequenceGenerator.generateSequence(MasterDashboardTemplate.DASHBOARD_TEMPLATE_ID_SEQUENCE_NAME),
					addTemplateRequest.getLanguageId(), addTemplateRequest.getName(),
					addTemplateRequest.getDescription(), addTemplateRequest.getIcon(),
					addTemplateRequest.getContentAlignment(), Boolean.TRUE);

			masterDashboardTemplate.setCreatedDate(CommonUtils.getCurrentDate());
			masterDashboardTemplateRepository.save(masterDashboardTemplate);

			return AppMessages.MSG_DASHBOARD_TEMPLATE_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String addChart(AddChartRequest addChartRequest, UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside addChart method");

		try {

			// TODO: Need to Update CreatedBy & UpdatedBy Fields
			MasterChart masterChart = new MasterChart(SequenceGenerator.generateSequence(MasterChart.SEQUENCE_NAME),
					addChartRequest.getName(), addChartRequest.getIsDualaxis(), addChartRequest.getAxisDetails(),
					Boolean.TRUE);

			masterChart.setCreatedDate(CommonUtils.getCurrentDate());
			masterChartRepository.save(masterChart);

			return AppMessages.MSG_CHART_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addComponent(AddComponentRequest addComponentRequest, UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside addComponent method");

		try {

			// TODO: Need to Update CreatedBy & UpdatedBy Fields
			MasterComponent masterComponent = new MasterComponent(
					SequenceGenerator.generateSequence(MasterComponent.SEQUENCE_NAME), addComponentRequest.getName(),
					Boolean.TRUE);

			masterComponent.setCreatedDate(CommonUtils.getCurrentDate());
			masterComponentRepository.save(masterComponent);

			return AppMessages.MSG_COMPONENT_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addOperations(AddOperationsRequest addOperationsRequest, UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside addOperations method");

		try {

			// TODO: Need to Update CreatedBy & UpdatedBy Fields
			MasterOperations masterOperations = new MasterOperations(
					SequenceGenerator.generateSequence(MasterOperations.SEQUENCE_NAME), addOperationsRequest.getName(),
					Boolean.TRUE);

			masterOperations.setCreatedDate(CommonUtils.getCurrentDate());
			masterOperationsRepository.save(masterOperations);

			return AppMessages.MSG_OPERATIONS_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String linkTemplateToCommunity(LinkTemplateToCommunityRequest linkTemplateToCommunityRequest,
			UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside linkTemplateToCommunity method");

		try {

			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			for (TemplateDetails templateDetails : linkTemplateToCommunityRequest.getTemplateDetailsList()) {

				if (!templateCommunityLinkingRepository.existsByCommunityIdAndTemplateIdAndLanguageId(
						linkTemplateToCommunityRequest.getCommunityId(), templateDetails.getId(),
						templateDetails.getLanguageId())) {

					Long sequenceId = templateCommunityLinkingRepository.countByCommunityIdAndLanguageId(
							linkTemplateToCommunityRequest.getCommunityId(), templateDetails.getLanguageId());

					TemplateCommunityLinking templateCommunityLinking = new TemplateCommunityLinking(
							SequenceGenerator.generateSequence(TemplateCommunityLinking.SEQUENCE_NAME),
							linkTemplateToCommunityRequest.getCommunityId(), templateDetails.getId(),
							templateDetails.getLanguageId(), templateDetails.getName(),
							templateDetails.getDescription(), templateDetails.getIcon(),
							templateDetails.getContentAlignment(), (sequenceId + 1), Boolean.TRUE);

					templateCommunityLinking.setCreatedDate(CommonUtils.getCurrentDate());
					templateCommunityLinkingRepository.save(templateCommunityLinking);

				}

			}

			return AppMessages.MSG_TEMPLATE_LINKED_TO_COMMUNITY;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addTemplateSection(AddTemplateSectionRequest addTemplateSectionRequest, UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside addTemplateSection method");

		try {

			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			Long sequenceId = templateSectionRepository.countByCommunityIdAndTemplateIdAndLanguageId(
					addTemplateSectionRequest.getCommunityId(), addTemplateSectionRequest.getTemplateId(),
					addTemplateSectionRequest.getLanguageId());

			TemplateSection templateSection = new TemplateSection(
					SequenceGenerator.generateSequence(TemplateSection.SEQUENCE_NAME), addTemplateSectionRequest.getCommunityId(),
					addTemplateSectionRequest.getTemplateId(), addTemplateSectionRequest.getLanguageId(),
					addTemplateSectionRequest.getComponentId(), addTemplateSectionRequest.getName(),
					addTemplateSectionRequest.getDescription(), addTemplateSectionRequest.getIcon(),
					addTemplateSectionRequest.getContentAlignment(), addTemplateSectionRequest.getServiceIdList(),
					addTemplateSectionRequest.getSurveyIdList(), addTemplateSectionRequest.getSurveySectionIdList(),
					(sequenceId + 1), Boolean.TRUE);

			templateSection.setCreatedDate(CommonUtils.getCurrentDate());
			templateSectionRepository.save(templateSection);

			return AppMessages.MSG_TEMPLATE_SECTION_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addTemplateSubSection(AddTemplateSubSectionRequest addTemplateSubSectionRequest, UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside addTemplateSubSection method");

		try {

			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			Long sequenceId = templateSubSectionRepository.countByTemplateSectionIdAndLanguageId(
					addTemplateSubSectionRequest.getTemplateSectionId(), addTemplateSubSectionRequest.getLanguageId());

			TemplateSubSection templateSubSection = new TemplateSubSection(
					SequenceGenerator.generateSequence(TemplateSubSection.SEQUENCE_NAME), addTemplateSubSectionRequest.getCommunityId(),
					addTemplateSubSectionRequest.getTemplateSectionId(), addTemplateSubSectionRequest.getLanguageId(),
					addTemplateSubSectionRequest.getName(), addTemplateSubSectionRequest.getDescription(),
					addTemplateSubSectionRequest.getIcon(), addTemplateSubSectionRequest.getContentAlignment(),
					addTemplateSubSectionRequest.getServiceIdList(), addTemplateSubSectionRequest.getSurveyIdList(),
					addTemplateSubSectionRequest.getSurveySectionIdList(), (sequenceId + 1), Boolean.TRUE);

			templateSubSection.setCreatedDate(CommonUtils.getCurrentDate());
			templateSubSectionRepository.save(templateSubSection);

			return AppMessages.MSG_TEMPLATE_SUB_SECTION_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addChartConfig(AddChartConfigRequest addChartConfigRequest, UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside addChartConfig method");

		try {

			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			Long sequenceId;
			Long templateSubSectionId;
			if (Objects.nonNull(addChartConfigRequest.getTemplateSubSectionId()) && addChartConfigRequest.getTemplateSubSectionId() != 0l) {
				sequenceId = chartConfigRepository.countByCommunityIdAndTemplateSectionIdAndTemplateSubSectionIdAndLanguageId(
						addChartConfigRequest.getCommunityId(), addChartConfigRequest.getTemplateSectionId(), addChartConfigRequest.getTemplateSubSectionId(),
						addChartConfigRequest.getLanguageId());
				templateSubSectionId = addChartConfigRequest.getTemplateSubSectionId();
			} else {
				sequenceId = chartConfigRepository.countByCommunityIdAndTemplateSectionIdAndTemplateSubSectionIdAndLanguageId(
						addChartConfigRequest.getCommunityId(), addChartConfigRequest.getTemplateSectionId(), 0l, addChartConfigRequest.getLanguageId());
				templateSubSectionId = 0l;
			}

			String communityId = addChartConfigRequest.getCommunityId();
			Long chartConfigId = SequenceGenerator.generateSequence(ChartConfig.SEQUENCE_NAME);
			
			ChartConfig chartConfig = new ChartConfig(chartConfigId, addChartConfigRequest.getCommunityId(),
					addChartConfigRequest.getTemplateSectionId(), templateSubSectionId,
					addChartConfigRequest.getLanguageId(), addChartConfigRequest.getChartId(),
					addChartConfigRequest.getOperationsId(),addChartConfigRequest.getComponentId(),
					addChartConfigRequest.getName(), addChartConfigRequest.getDescription(),
					(sequenceId + 1), Boolean.TRUE);

			chartConfig.setCreatedDate(CommonUtils.getCurrentDate());
			chartConfigRepository.save(chartConfig);
			
			addChartConfigByChartType(addChartConfigRequest, communityId, chartConfigId);
			
			return AppMessages.MSG_CHART_CONFIG_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void addChartConfigByChartType(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicDashboardServiceImpl - Inside addChartConfigByChartType method");
		
		String chartName = masterChartRepository.findById(addChartConfigRequest.getChartId()).get().getName();

		if(chartName.equals(ChartType.BLOCK.getType()))
			addChartConfigForBlock(addChartConfigRequest, communityId, chartConfigId);
		else if(chartName.equals(ChartType.BAR.getType()))
			addChartConfigForBar(addChartConfigRequest, communityId, chartConfigId);
		
	}

	private void addChartConfigForBlock(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicDashboardServiceImpl - Inside addChartConfigForBlock method");
		
		String component = masterComponentRepository.findById(addChartConfigRequest.getComponentId()).get().getName();
		
		if(component.equals(ChartComponent.SERVICE.getComponentName())) {
			
			String operation = masterOperationsRepository.findById(addChartConfigRequest.getOperationsId()).get().getName();
			
			if(operation.equals(ChartOperations.SERVICE_COUNT.getOperationName()))
				dynamicServiceChartUtils.saveServicesTotalCaseSetCounts(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.COMMUNITY_COUNT.getOperationName()))
				dynamicServiceChartUtils.saveCommunityServiceTotalCountData(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.QUESTION_COUNT.getOperationName()))
				dynamicServiceChartUtils.saveServiceQuestionSelectedOptionCount(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.CASESTATUS_COUNT.getOperationName())) 
				dynamicServiceChartUtils.saveCaseStatusCountForGivenServiceIdAndCaseStatusId(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.COMMUNITY_CASESTATUS_COUNT.getOperationName()))
				dynamicServiceChartUtils.saveCaseStatusCountForGivenCommunityIdAndCaseStatusId(addChartConfigRequest, communityId, chartConfigId);
		
		}
		else if(component.equals(ChartComponent.SURVEY.getComponentName())) {
			
			String operation = masterOperationsRepository.findById(addChartConfigRequest.getOperationsId()).get().getName();
			
			if(operation.equals(ChartOperations.SURVEY_COUNT.getOperationName()))
				dynamicSurveyChartUtils.saveSurveysTotalCaseSetCounts(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.COMMUNITY_COUNT.getOperationName()))
				dynamicSurveyChartUtils.saveCommunitySurveyTotalCountData(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.QUESTION_COUNT.getOperationName()))
				dynamicSurveyChartUtils.saveSurveySectionQuestionSelectedOptionCount(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.SUBMISSION_TYPE_COUNT.getOperationName()))
				dynamicSurveyChartUtils.saveSubmissionTypeCountForGivenSurveyIdAndSubmissionTypeId(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.COMMUNITY_SUBMISSION_TYPE_COUNT.getOperationName()))
				dynamicSurveyChartUtils.saveSubmissionTypeCountForGivenCommunityIdAndSubmissionTypeId(addChartConfigRequest, communityId, chartConfigId);
		
		}
	}

	private void addChartConfigForBar(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicDashboardServiceImpl - Inside addChartConfigForBar method");
		
		saveAxisDetailsForChartConfig(addChartConfigRequest, chartConfigId);
		
		String component = masterComponentRepository.findById(addChartConfigRequest.getComponentId()).get().getName();
		
		if (component.equals(ChartComponent.SERVICE.getComponentName())) {
			
			String operation = masterOperationsRepository.findById(addChartConfigRequest.getOperationsId()).get().getName();
			
			if(operation.equals(ChartOperations.SERVICE_COUNT.getOperationName()))
				dynamicServiceChartUtils.saveServicesTotalCaseSetCounts(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.QUESTION_COUNT.getOperationName()))	
				dynamicServiceChartUtils.saveServiceQuestionSelectedOptionCount(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.CASESTATUS_COUNT.getOperationName())) 
				dynamicServiceChartUtils.saveCaseStatusCountForGivenServiceIdAndCaseStatusId(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.COMMUNITY_CASESTATUS_COUNT.getOperationName()))
				dynamicServiceChartUtils.saveCaseStatusCountForGivenCommunityIdAndCaseStatusId(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.DEPENDENT_QUESTION_COUNT.getOperationName()))	
				dynamicServiceChartUtils.saveServiceDependentQuestionSelectedOptionCount(addChartConfigRequest, communityId, chartConfigId);
			
		}
		else if(component.equals(ChartComponent.SURVEY.getComponentName())) {
			
			String operation = masterOperationsRepository.findById(addChartConfigRequest.getOperationsId()).get().getName();
			
			if(operation.equals(ChartOperations.SURVEY_COUNT.getOperationName()))
				dynamicSurveyChartUtils.saveSurveysTotalCaseSetCounts(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.QUESTION_COUNT.getOperationName()))
				dynamicSurveyChartUtils.saveSurveySectionQuestionSelectedOptionCount(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.SUBMISSION_TYPE_COUNT.getOperationName()))
				dynamicSurveyChartUtils.saveSubmissionTypeCountForGivenSurveyIdAndSubmissionTypeId(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.DEPENDENT_QUESTION_COUNT.getOperationName()))
				dynamicSurveyChartUtils.saveSurveySectionDependentQuestionSelectedOptionCount(addChartConfigRequest, communityId, chartConfigId);
			else if(operation.equals(ChartOperations.COMMUNITY_SUBMISSION_TYPE_COUNT.getOperationName()))
				dynamicSurveyChartUtils.saveSubmissionTypeCountForGivenCommunityIdAndSubmissionTypeId(addChartConfigRequest, communityId, chartConfigId);
			
		}
	}
	
	private void saveAxisDetailsForChartConfig(AddChartConfigRequest addChartConfigRequest, Long chartConfigId) throws ParseException {
		for (AxisDetails axisDetails : addChartConfigRequest.getAxisDetailsList()) {

			ChartConfigAxisDetails chartConfigAxisDetails = new ChartConfigAxisDetails(
					SequenceGenerator.generateSequence(ChartConfigAxisDetails.SEQUENCE_NAME), chartConfigId,
					axisDetails.getName(), axisDetails.getLabel(), axisDetails.getColour(), Boolean.TRUE);

			chartConfigAxisDetails.setCreatedDate(CommonUtils.getCurrentDate());
			chartConfigAxisDetailsRepository.save(chartConfigAxisDetails);
		}
	}

	@Override
	public List<GetMasterChartResponse> getMasterChartList(UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside getMasterChartList method");

		try {

			List<MasterChart> masterChartList = masterChartRepository.findAllByAndIsActiveIsTrue();

			if (Objects.nonNull(masterChartList) && masterChartList.size() > 0)
				return getMasterChartListResponse(
						masterChartList.stream().map(MasterChart::getMasterChartDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.MASTER_CHART_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetMasterChartResponse> getMasterChartListResponse(List<MasterChartDTO> masterChartDTOList) {

		List<GetMasterChartResponse> getMasterChartResponseList = new LinkedList();

		for (MasterChartDTO masterChartDTO : masterChartDTOList) {

			GetMasterChartResponse getMasterChartResponse = new GetMasterChartResponse(masterChartDTO.getId(),
					masterChartDTO.getName(), masterChartDTO.getIsdualaxis(), masterChartDTO.getAxisDetails());
			getMasterChartResponseList.add(getMasterChartResponse);

		}

		return getMasterChartResponseList;
	}

	@Override
	public List<GetMasterComponentResponse> getMasterComponentList(UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside getMasterComponentList method");

		try {

			List<MasterComponent> masterComponentList = masterComponentRepository.findAllByAndIsActiveIsTrue();

			if (Objects.nonNull(masterComponentList) && masterComponentList.size() > 0)
				return getMasterComponentListResponse(masterComponentList.stream()
						.map(MasterComponent::getMasterComponentDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.MASTER_COMPONENT_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetMasterComponentResponse> getMasterComponentListResponse(
			List<MasterComponentDTO> masterComponentDTOList) {

		List<GetMasterComponentResponse> getMasterComponentResponseList = new LinkedList();

		for (MasterComponentDTO masterComponentDTO : masterComponentDTOList) {

			GetMasterComponentResponse getMasterComponentResponse = new GetMasterComponentResponse(
					masterComponentDTO.getId(), masterComponentDTO.getName());
			getMasterComponentResponseList.add(getMasterComponentResponse);

		}

		return getMasterComponentResponseList;
	}

	@Override
	public List<GetMasterOperationsResponse> getMasterOperationsList(UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside getMasterOperationsList method");

		try {

			List<MasterOperations> masterOperationsList = masterOperationsRepository.findAllByAndIsActiveIsTrue();

			if (Objects.nonNull(masterOperationsList) && masterOperationsList.size() > 0)
				return getMasterOperationsListResponse(masterOperationsList.stream()
						.map(MasterOperations::getMasterOperationsDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.MASTER_OPERATIONS_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetMasterOperationsResponse> getMasterOperationsListResponse(
			List<MasterOperationsDTO> masterOperationsDTOList) {

		List<GetMasterOperationsResponse> getMasterOperationsResponseList = new LinkedList();

		for (MasterOperationsDTO masterOperationsDTO : masterOperationsDTOList) {

			GetMasterOperationsResponse getMasterOperationsResponse = new GetMasterOperationsResponse(
					masterOperationsDTO.getId(), masterOperationsDTO.getName());
			getMasterOperationsResponseList.add(getMasterOperationsResponse);

		}

		return getMasterOperationsResponseList;
	}

	@Override
	public List<GetDashboardTemplateResponse> getDashboardTemplateList(UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside getDashboardTemplateList method");

		try {

			List<MasterDashboardTemplate> masterDashboardTemplateList = masterDashboardTemplateRepository.findAllByAndIsActiveIsTrue();

			if (Objects.nonNull(masterDashboardTemplateList) && masterDashboardTemplateList.size() > 0)
				return getMasterDashboardTemplateListResponse(masterDashboardTemplateList.stream()
						.map(MasterDashboardTemplate::getMasterDashboardTemplateDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.TEMPLATE_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetDashboardTemplateResponse> getMasterDashboardTemplateListResponse(List<MasterDashboardTemplateDTO> masterTemplateDTOList) {

		List<GetDashboardTemplateResponse> getDashboardTemplateResponseList = new LinkedList();

		for (MasterDashboardTemplateDTO masterDashboardTemplateDTO : masterTemplateDTOList) {

			GetDashboardTemplateResponse getTemplateResponse = new GetDashboardTemplateResponse(masterDashboardTemplateDTO.getDashboardTemplateId(),
					masterDashboardTemplateDTO.getLanguageId(), masterDashboardTemplateDTO.getName(), masterDashboardTemplateDTO.getDescription(),
					masterDashboardTemplateDTO.getIcon(), masterDashboardTemplateDTO.getContentAlignment());
			getDashboardTemplateResponseList.add(getTemplateResponse);

		}

		return getDashboardTemplateResponseList;
	}

	@Override
	public List<GetDashboardTemplateByCommunityIdResponse> getDashboardTemplateByCommunityId(
			GetDashboardTemplateByCommunityIdRequest getDashboardTemplateByCommunityIdRequest, UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside getDashboardTemplateByCommunityId method");

		try {

			List<TemplateCommunityLinking> templateCommunityLinkingList = templateCommunityLinkingRepository
					.findByCommunityIdAndLanguageId(getDashboardTemplateByCommunityIdRequest.getCommunityId(),
							getDashboardTemplateByCommunityIdRequest.getLanguageId());

			if (Objects.nonNull(templateCommunityLinkingList) && templateCommunityLinkingList.size() > 0)
				return getDashboardTemplateByCommunityIdResponse(templateCommunityLinkingList.stream()
						.map(TemplateCommunityLinking::getTemplateCommunityLinkingDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.TEMPLATE_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetDashboardTemplateByCommunityIdResponse> getDashboardTemplateByCommunityIdResponse(
			List<TemplateCommunityLinkingDTO> templateCommunityLinkingDTOList) {

		List<GetDashboardTemplateByCommunityIdResponse> getDashboardTemplateByCommunityIdResponseList = new LinkedList();

		for (TemplateCommunityLinkingDTO templateCommunityLinkingDTO : templateCommunityLinkingDTOList) {

			GetDashboardTemplateByCommunityIdResponse getTemplateByCommunityIdResponse = new GetDashboardTemplateByCommunityIdResponse(
					templateCommunityLinkingDTO.getTemplateId(), templateCommunityLinkingDTO.getLanguageId(),
					templateCommunityLinkingDTO.getName(), templateCommunityLinkingDTO.getDescription(),
					templateCommunityLinkingDTO.getIcon(), templateCommunityLinkingDTO.getContentAlignment(),
					templateCommunityLinkingDTO.getSequenceId());
			getDashboardTemplateByCommunityIdResponseList.add(getTemplateByCommunityIdResponse);

		}

		return getDashboardTemplateByCommunityIdResponseList;
	}

	@Override
	public List<GetTemplateSectionByTemplateIdResponse> getTemplateSectionByTemplateId(
			GetTemplateSectionByTemplateIdRequest getTemplateSectionByTemplateIdRequest, UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside getTemplateSectionByTemplateId method");

		try {

			List<TemplateSection> templateSectionList = templateSectionRepository.findByCommunityIdAndTemplateIdAndLanguageId(
					getTemplateSectionByTemplateIdRequest.getCommunityId(),
					getTemplateSectionByTemplateIdRequest.getTemplateId(),
					getTemplateSectionByTemplateIdRequest.getLanguageId());

			if (Objects.nonNull(templateSectionList) && templateSectionList.size() > 0)
				return getTemplateSectionByTemplateIdResponse(templateSectionList.stream()
						.map(TemplateSection::getTemplateSectionDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.TEMPLATE_SECTION_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetTemplateSectionByTemplateIdResponse> getTemplateSectionByTemplateIdResponse(
			List<TemplateSectionDTO> templateSectionDTOList) {

		List<GetTemplateSectionByTemplateIdResponse> getTemplateSectionByTemplateIdResponseList = new LinkedList();

		for (TemplateSectionDTO templateSectionDTO : templateSectionDTOList) {

			GetTemplateSectionByTemplateIdResponse getTemplateSectionByTemplateIdResponse = new GetTemplateSectionByTemplateIdResponse(
					templateSectionDTO.getId(), templateSectionDTO.getTemplateId(), templateSectionDTO.getLanguageId(),
					templateSectionDTO.getComponentId(), templateSectionDTO.getName(),
					templateSectionDTO.getDescription(), templateSectionDTO.getIcon(),
					templateSectionDTO.getContentAlignment(), templateSectionDTO.getServiceIdList(),
					templateSectionDTO.getSurveyIdList(), templateSectionDTO.getSurveySectionIdList(),
					templateSectionDTO.getSequenceId());
			getTemplateSectionByTemplateIdResponseList.add(getTemplateSectionByTemplateIdResponse);

		}

		return getTemplateSectionByTemplateIdResponseList;
	}
	
	@Override
	public List<GetTemplateSectionDetailsByTemplateIdResponse> getTemplateSectionDetailsByTemplateId(
			GetTemplateSectionByTemplateIdRequest getTemplateSectionByTemplateIdRequest, UserDTO userDTO) {
		
		logger.info("DynamicDashboardServiceImpl - Inside getTemplateSectionDetailsByTemplateId method");

		try {

			List<TemplateSection> templateSectionList = templateSectionRepository.findByCommunityIdAndTemplateIdAndLanguageId(
					getTemplateSectionByTemplateIdRequest.getCommunityId(),
					getTemplateSectionByTemplateIdRequest.getTemplateId(),
					getTemplateSectionByTemplateIdRequest.getLanguageId());

			if (Objects.nonNull(templateSectionList) && templateSectionList.size() > 0)
				return getTemplateSectionDetailsByTemplateIdResponse(templateSectionList.stream()
						.map(TemplateSection::getTemplateSectionDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.TEMPLATE_SECTION_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	private List<GetTemplateSectionDetailsByTemplateIdResponse> getTemplateSectionDetailsByTemplateIdResponse(
			List<TemplateSectionDTO> templateSectionDTOList) {

		List<GetTemplateSectionDetailsByTemplateIdResponse> getTemplateSectionDetailsByTemplateIdResponseList = new LinkedList();

		for (TemplateSectionDTO templateSectionDTO : templateSectionDTOList) {

			List<TemplateSubSection> templateSubSectionList = templateSubSectionRepository
					.findByTemplateSectionIdAndLanguageId(
							templateSectionDTO.getId(),
							templateSectionDTO.getLanguageId());
			
			List<GetTemplateSubSectionDetails> getTemplateSubSectionDetailsList = new LinkedList();
			
			if (Objects.nonNull(templateSubSectionList) && templateSubSectionList.size() > 0)
				getTemplateSubSectionDetailsList = getTemplateSubSectionDetailsByTemplateSectionIdResponse(templateSubSectionList.stream()
						.map(TemplateSubSection::getTemplateSubSectionDTO).collect(Collectors.toList()));
			
			List<ChartConfig> chartConfigList = chartConfigRepository.findByCommunityIdAndTemplateSectionIdAndTemplateSubSectionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
					templateSectionDTO.getCommunityId(), templateSectionDTO.getId(), 0l, templateSectionDTO.getLanguageId());
			
			
			List<GetChartConfigResponse> chartConfigDetailsResponseList = new LinkedList();
			
			if (Objects.nonNull(chartConfigList) && chartConfigList.size() > 0)
				chartConfigDetailsResponseList = getChartConfigDetailsResponse(chartConfigList.stream()
						.map(ChartConfig::getChartConfigDTO).collect(Collectors.toList()));
			
			GetTemplateSectionDetailsByTemplateIdResponse getTemplateSectionDetailsByTemplateIdResponse = new GetTemplateSectionDetailsByTemplateIdResponse(
					templateSectionDTO.getId(), templateSectionDTO.getTemplateId(), templateSectionDTO.getLanguageId(),
					templateSectionDTO.getComponentId(), templateSectionDTO.getName(),
					templateSectionDTO.getDescription(), templateSectionDTO.getIcon(),
					templateSectionDTO.getContentAlignment(), templateSectionDTO.getServiceIdList(),
					templateSectionDTO.getSurveyIdList(), templateSectionDTO.getSurveySectionIdList(),
					templateSectionDTO.getSequenceId(), getTemplateSubSectionDetailsList, chartConfigDetailsResponseList);
			getTemplateSectionDetailsByTemplateIdResponseList.add(getTemplateSectionDetailsByTemplateIdResponse);

		}

		return getTemplateSectionDetailsByTemplateIdResponseList;
	}
	
	private List<GetTemplateSubSectionDetails> getTemplateSubSectionDetailsByTemplateSectionIdResponse(
			List<TemplateSubSectionDTO> templateSubSectionDTOList) {

		List<GetTemplateSubSectionDetails> getTemplateSubSectionDetailsList = new LinkedList();

		for (TemplateSubSectionDTO templateSubSectionDTO : templateSubSectionDTOList) {

			List<ChartConfig> chartConfigList = chartConfigRepository.
					findByCommunityIdAndTemplateSectionIdAndTemplateSubSectionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							templateSubSectionDTO.getCommunityId(), templateSubSectionDTO.getTemplateSectionId(),
							templateSubSectionDTO.getId(),
							templateSubSectionDTO.getLanguageId());
			
			List<GetChartConfigResponse> chartConfigDetailsResponseList = new LinkedList();
			
			if (Objects.nonNull(chartConfigList) && chartConfigList.size() > 0)
				chartConfigDetailsResponseList = getChartConfigDetailsResponse(chartConfigList.stream()
						.map(ChartConfig::getChartConfigDTO).collect(Collectors.toList()));
			
			GetTemplateSubSectionDetails getTemplateSubSectionDetails = new GetTemplateSubSectionDetails(
					templateSubSectionDTO.getId(), templateSubSectionDTO.getTemplateSectionId(),
					templateSubSectionDTO.getLanguageId(), templateSubSectionDTO.getName(),
					templateSubSectionDTO.getDescription(), templateSubSectionDTO.getIcon(),
					templateSubSectionDTO.getContentAlignment(), templateSubSectionDTO.getServiceIdList(),
					templateSubSectionDTO.getSurveyIdList(), templateSubSectionDTO.getSurveySectionIdList(),
					templateSubSectionDTO.getSequenceId(), chartConfigDetailsResponseList);
			getTemplateSubSectionDetailsList.add(getTemplateSubSectionDetails);

		}

		return getTemplateSubSectionDetailsList;
	}

	@Override
	public List<GetTemplateSubSectionByTemplateSectionIdResponse> getTemplateSubSectionByTemplateSectionId(
			GetTemplateSubSectionByTemplateSectionIdRequest getTemplateSubSectionByTemplateSectionIdRequest,
			UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside getTemplateSubSectionByTemplateSectionId method");

		try {

			List<TemplateSubSection> templateSubSectionList = templateSubSectionRepository
					.findByTemplateSectionIdAndLanguageId(
							getTemplateSubSectionByTemplateSectionIdRequest.getTemplateSectionId(),
							getTemplateSubSectionByTemplateSectionIdRequest.getLanguageId());

			if (Objects.nonNull(templateSubSectionList) && templateSubSectionList.size() > 0)
				return getTemplateSubSectionByTemplateSectionIdResponse(templateSubSectionList.stream()
						.map(TemplateSubSection::getTemplateSubSectionDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.TEMPLATE_SUB_SECTION_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetTemplateSubSectionByTemplateSectionIdResponse> getTemplateSubSectionByTemplateSectionIdResponse(
			List<TemplateSubSectionDTO> templateSubSectionDTOList) {

		List<GetTemplateSubSectionByTemplateSectionIdResponse> getTemplateSubSectionByTemplateSectionIdResponseList = new LinkedList();

		for (TemplateSubSectionDTO templateSubSectionDTO : templateSubSectionDTOList) {

			GetTemplateSubSectionByTemplateSectionIdResponse getTemplateSubSectionByTemplateSectionIdResponse = new GetTemplateSubSectionByTemplateSectionIdResponse(
					templateSubSectionDTO.getId(), templateSubSectionDTO.getTemplateSectionId(),
					templateSubSectionDTO.getLanguageId(), templateSubSectionDTO.getName(),
					templateSubSectionDTO.getDescription(), templateSubSectionDTO.getIcon(),
					templateSubSectionDTO.getContentAlignment(), templateSubSectionDTO.getServiceIdList(),
					templateSubSectionDTO.getSurveyIdList(), templateSubSectionDTO.getSurveySectionIdList(),
					templateSubSectionDTO.getSequenceId());
			getTemplateSubSectionByTemplateSectionIdResponseList.add(getTemplateSubSectionByTemplateSectionIdResponse);

		}

		return getTemplateSubSectionByTemplateSectionIdResponseList;
	}

	@Override
	public List<GetChartConfigResponse> getChartConfigDetails(GetChartConfigRequest getChartConfigRequest,
			UserDTO userDTO) {
		
		logger.info("DynamicDashboardServiceImpl - Inside getChartConfigDetails method");

		try {
			List<ChartConfig> chartConfigList;
			if(Objects.nonNull(getChartConfigRequest.getTemplateSubSectionId()) && getChartConfigRequest.getTemplateSubSectionId() > 0l) {
				chartConfigList = chartConfigRepository.
						findByCommunityIdAndTemplateSectionIdAndTemplateSubSectionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
						getChartConfigRequest.getCommunityId(), getChartConfigRequest.getTemplateSectionId(), getChartConfigRequest.getTemplateSubSectionId(),
						getChartConfigRequest.getLanguageId());
				
			}else {
				chartConfigList = chartConfigRepository.findByCommunityIdAndTemplateSectionIdAndTemplateSubSectionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
						getChartConfigRequest.getCommunityId(), getChartConfigRequest.getTemplateSectionId(), 0l, getChartConfigRequest.getLanguageId());
			}
			
			if (Objects.nonNull(chartConfigList) && chartConfigList.size() > 0)
				return getChartConfigDetailsResponse(chartConfigList.stream()
						.map(ChartConfig::getChartConfigDTO).collect(Collectors.toList()));
			
			throw new NotFoundException(ErrorMessages.CHART_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String configurePage(@Valid ConfigPageRequest configPageRequest, UserDTO userDTO) {
		
		logger.info("DynamicDashboardServiceImpl - Inside configurePage method");

		try {
			
			if(configPageRequest.getCommunityId() != null && configPageRequest.getComponentId() != null &&
					(configPageRequest.getFilterCriteria() != null || configPageRequest.getHeaderParameters() != null)) {
			
			PageSetupDetails pageSetupDetails = new PageSetupDetails();
			if(pageSetupDetailsRepository.existsByCommunityIdAndComponentIdAndIsActive(configPageRequest.getCommunityId(),
					configPageRequest.getComponentId(),Boolean.TRUE)) {
			
				 pageSetupDetails = pageSetupDetailsRepository.findByCommunityIdAndComponentIdAndIsActive(configPageRequest.getCommunityId(),
						configPageRequest.getComponentId(),Boolean.TRUE);
			
				 if(configPageRequest.getFilterCriteria() != null)
					 pageSetupDetails.setFilterCriteria(configPageRequest.getFilterCriteria()); 
				 else
					 pageSetupDetails.setFilterCriteria(null);
				 if(configPageRequest.getHeaderParameters() != null)
					 pageSetupDetails.setHeaderParameters(configPageRequest.getHeaderParameters());
				 else
					 pageSetupDetails.setHeaderParameters(null);
			}else {
			 pageSetupDetails = new PageSetupDetails(
					SequenceGenerator.generateSequence(PageSetupDetails.SEQUENCE_NAME),
					configPageRequest.getCommunityId(),configPageRequest.getComponentId(),
					configPageRequest.getComponentName(),configPageRequest.getFilterCriteria() != null ? configPageRequest.getFilterCriteria() : null,
							configPageRequest.getHeaderParameters() != null ? configPageRequest.getHeaderParameters() : null,Boolean.TRUE );
			}
			pageSetupDetailsRepository.save(pageSetupDetails);
			
			return DashboardMessages.MSG_DASHBOARD_PAGE_CONFIGURED;
			}
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@Override
	public PageSetupDetailsDTO getConfiguredPageDetails(
			@Valid GetConfiguredPageDetailsRequest getConfiguredPageDetailsRequest, UserDTO userDTO) {
		
		logger.info("DynamicDashboardServiceImpl - Inside getConfiguredPageDetails method");

		try {
			
			if(pageSetupDetailsRepository.existsByCommunityIdAndComponentIdAndIsActive(getConfiguredPageDetailsRequest.getCommunityId(),
					getConfiguredPageDetailsRequest.getComponentId(),Boolean.TRUE)) {
			
				PageSetupDetails pageSetupDetails = pageSetupDetailsRepository.findByCommunityIdAndComponentIdAndIsActive(getConfiguredPageDetailsRequest.getCommunityId(),
						getConfiguredPageDetailsRequest.getComponentId(),Boolean.TRUE);
			
				return modelMapper.map(pageSetupDetails, PageSetupDetailsDTO.class);
			}
			throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@Override
	public GetPageSetupDetailsByComponentIdResponse getPageSetupDetailsByComponentId(
			@Valid GetConfiguredPageDetailsRequest getConfiguredPageDetailsRequest, UserDTO userDTO) {
		
		logger.info("DynamicDashboardServiceImpl - Inside getPageSetupDetailsByComponentId method");

		try {
			
			if(pageSetupDetailsRepository.existsByCommunityIdAndComponentIdAndIsActive(getConfiguredPageDetailsRequest.getCommunityId(),
					getConfiguredPageDetailsRequest.getComponentId(),Boolean.TRUE)) {
			
				PageSetupDetails pageSetupDetails = pageSetupDetailsRepository.findByCommunityIdAndComponentIdAndIsActive(getConfiguredPageDetailsRequest.getCommunityId(),
						getConfiguredPageDetailsRequest.getComponentId(),Boolean.TRUE);
			
				GetPageSetupDetailsByComponentIdResponse getPageSetupDetailsByComponentIdResponse = new GetPageSetupDetailsByComponentIdResponse();
				getPageSetupDetailsByComponentIdResponse.setCommunityId(getConfiguredPageDetailsRequest.getCommunityId());
				getPageSetupDetailsByComponentIdResponse.setComponentId(pageSetupDetails.getComponentId());
				
				if(pageSetupDetails.getFilterCriteria() != null) {
					
					FilterList filterList = new FilterList();
					
					
					if(pageSetupDetails.getFilterCriteria().getLocationCriteria() != null) {
						
						filterList = locationCriteriaFilter(getConfiguredPageDetailsRequest, pageSetupDetails, filterList);
					}
					
					// TODO : will do along with registration changes
					if(pageSetupDetails.getFilterCriteria().getQuestionList() != null) {
						filterList = questionCriteria(getConfiguredPageDetailsRequest, pageSetupDetails, filterList);
					}
					
					if(pageSetupDetails.getFilterCriteria().getServiceIdList() != null) {
						
						List<Long> serviceIdList = new ArrayList<Long>();
						pageSetupDetails.getFilterCriteria().getServiceIdList().stream().forEach(serviceIdList::add);

						List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
								getConfiguredPageDetailsRequest.getCommunityId(), getConfiguredPageDetailsRequest.getLanguageId());
						List<ServicesForFilter> serviceList = new ArrayList<ServicesForFilter>();
						for(MasterService masterService : masterServiceList) {
							if(serviceIdList.contains(masterService.getServiceId())) {
							
							ServicesForFilter servicesForFilter = new ServicesForFilter(masterService.getServiceId(),masterService.getName());
							serviceList.add(servicesForFilter);
							}
						}
						filterList.setServiceList(serviceList);
					}
					
					getPageSetupDetailsByComponentIdResponse.setFilterList(filterList);
					
				}

				if(pageSetupDetails.getHeaderParameters() != null) {
					getPageSetupDetailsByComponentIdResponse.setHeaderParameters(pageSetupDetails.getHeaderParameters());
				}
				
				return getPageSetupDetailsByComponentIdResponse;
			}
			throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private FilterList questionCriteria(GetConfiguredPageDetailsRequest getConfiguredPageDetailsRequest,
			
			PageSetupDetails pageSetupDetails, FilterList filterList) {

			List<FormQuestionForFilter> questionList = new ArrayList<FormQuestionForFilter>();

			List<Long> questionIdList = new ArrayList<Long>();
			pageSetupDetails.getFilterCriteria().getQuestionList().stream().forEach(questionIdList::add);
			
			GetRegistrationQuestionsRequest getRegistrationQuestionsRequest = new GetRegistrationQuestionsRequest(getConfiguredPageDetailsRequest.getCommunityId(),getConfiguredPageDetailsRequest.getLanguageId());
			List<GetRegistrationQuestionsAppResponse> getregistrationQuestionResponseList = registrationService.getRegistrationQuestions(getRegistrationQuestionsRequest, null);
			
			if(getregistrationQuestionResponseList != null && getregistrationQuestionResponseList.size() > 0) {
			
			for(GetRegistrationQuestionsAppResponse registrationAppResponse :  getregistrationQuestionResponseList) {	
			for(RegistrationQuestionAppResponse registrationQuestion : registrationAppResponse.getQuestionList()) {
			
				if(questionIdList.contains(registrationQuestion.getId())) {
			
				Set<Object> responseObjList = new HashSet<Object>();

				if(registrationQuestion.getType() != null && "text".equalsIgnoreCase(registrationQuestion.getType())) {
				
					List<UserRegistrationInfo> userRegistrationInfoList = userRegistrationInfoRepository
						.findByCommunityIdAndRegistrationInfoList_RegistrationInfo_QuestionId(getConfiguredPageDetailsRequest.getCommunityId(),registrationQuestion.getId().intValue());
				
				for (UserRegistrationInfo userRegistrationInfo : userRegistrationInfoList) {

					for (RegistrationInfo registrationInfo : userRegistrationInfo.getRegistrationInfoList()
							.getRegistrationInfo()) {

						if (registrationQuestion.getId().intValue() == registrationInfo.getQuestionId()) {
							for (int i = 0; i < registrationInfo.getResponse().size(); i++) {
								responseObjList.add(registrationInfo.getResponse().get(i));
							}
							
						}
					}
				}
				}
				
				FormQuestionForFilter formQuestionForFilter = new FormQuestionForFilter(
						registrationQuestion.getId().intValue(),registrationQuestion.getQuestion(),registrationQuestion.getName(),
						registrationQuestion.getType(),registrationQuestion.getOptionMap(),responseObjList);
				
				questionList.add(formQuestionForFilter);
			}
			}
			}
			}else {
				
				questionList = questionListByContentData(getConfiguredPageDetailsRequest, questionList, questionIdList);
			}						
			 filterList.setQuestionList(questionList);
		
		return filterList;
	}

	private List<FormQuestionForFilter> questionListByContentData(GetConfiguredPageDetailsRequest getConfiguredPageDetailsRequest,
			List<FormQuestionForFilter> questionList, List<Long> questionIdList) {
		
		ContentData contentData = contentDataRepository.findByCommunityIdAndLanguageIdAndContentId(
				getConfiguredPageDetailsRequest.getCommunityId(), getConfiguredPageDetailsRequest.getLanguageId().intValue(),
				73l);
		
		if (contentData.getContentList() != null && contentData.getContentList().get(0) != null
				&& contentData.getContentList().get(0).getQuestionList() != null) {

			for (FormQuestions fm : contentData.getContentList().get(0).getQuestionList()) {
				FormQuestionForFilter formQuestionForFilter = new FormQuestionForFilter();

				if (questionIdList.contains(Long.valueOf(fm.getQuestionId()))) {

					if (!"text".equalsIgnoreCase(fm.getQuestionType())) {
						formQuestionForFilter = new FormQuestionForFilter(fm.getQuestionId(), fm.getQuestionName(),
								fm.getName(), fm.getQuestionType(), fm.getOptionMap(), null);
					} else {
						List<UserRegistrationInfo> userRegistrationInfoList = userRegistrationInfoRepository
								.findByCommunityIdAndRegistrationInfoList_RegistrationInfo_QuestionId(
										getConfiguredPageDetailsRequest.getCommunityId(), fm.getQuestionId());
						Set<Object> responseObjList = new HashSet<Object>();
						for (UserRegistrationInfo userRegistrationInfo : userRegistrationInfoList) {
							for (RegistrationInfo registrationInfo : userRegistrationInfo.getRegistrationInfoList()
									.getRegistrationInfo()) {

								if (fm.getQuestionId() == registrationInfo.getQuestionId()) {
									for (int i = 0; i < registrationInfo.getResponse().size(); i++) {
										responseObjList.add(registrationInfo.getResponse().get(i));
									}

								}
							}
						}
						formQuestionForFilter = new FormQuestionForFilter(fm.getQuestionId(), fm.getQuestionName(),
								fm.getName(), fm.getQuestionType(), fm.getOptionMap(), responseObjList);
					}
					questionList.add(formQuestionForFilter);

				}
			}
		}
		return questionList;
	}

	private FilterList locationCriteriaFilter(GetConfiguredPageDetailsRequest getConfiguredPageDetailsRequest,
			PageSetupDetails pageSetupDetails, FilterList filterList) {
		for(LocationCriteria locationCriteria : pageSetupDetails.getFilterCriteria().getLocationCriteria()) {
			List<LocationDetails> locationList = new ArrayList<LocationDetails>();
			
			if(locationCriteria.getType() != null && locationCriteria.getType().equalsIgnoreCase(Constants.CASEBASED_LOCATION_FILTER)){
				
				List<CaseSetForService> caseSetList = caseSetServiceRepository.findByCommunityId(getConfiguredPageDetailsRequest.getCommunityId());
				
				for(CaseSetForService caseSetForService : caseSetList) {
					if(caseSetForService.getLocationDetails() != null)
						locationList.add(caseSetForService.getLocationDetails());
				}
				
				filterList.setCaseRaiseBasedLocations(locationHirearchy(locationList, locationCriteria.getLevelId()));

				
			}else if(locationCriteria.getType() != null && locationCriteria.getType().equalsIgnoreCase(Constants.REGISTRATIONBASED_LOCATION_FILTER)) {
			
				List<User> userList = userRepository.findByCommunityIdAndIsActiveOrderByLocationDetails_ProvinceAsc(getConfiguredPageDetailsRequest.getCommunityId(),
						Boolean.TRUE);
				
				for(User user : userList) {
					if(user.getLocationDetails() != null)
						locationList.add(user.getLocationDetails());
				}
				
				filterList.setRegistrationBasedLocations(locationHirearchy(locationList, locationCriteria.getLevelId()));

			}
			
		}
		return filterList;
	}

	private JSONArray locationHirearchy(List<LocationDetails> locationList, Integer levelId) {
		
		Map<String, Map<String, Set<String>>> countryMap = new HashMap<String, Map<String, Set<String>>>();
		Map<String, Set<String>> provinceMap = new HashMap<String, Set<String>>();
		Set<String> districtList = new HashSet<String>();

		for (LocationDetails locationDetails : locationList) {

			if (locationDetails != null && locationDetails.getCountry() != null) {

					if (countryMap.containsKey(locationDetails.getCountry()))
						provinceMap = countryMap.get(locationDetails.getCountry());
					else
						provinceMap = new HashMap<String, Set<String>>();

					if (provinceMap.containsKey(locationDetails.getProvince()))
						districtList = provinceMap.get(locationDetails.getProvince());
					else
						districtList = new HashSet<String>();

					if (locationDetails.getDistrict() != null)
						districtList.add(locationDetails.getDistrict());

					if (locationDetails.getProvince() != null)
						provinceMap.put(locationDetails.getProvince(), districtList);

					countryMap.put(locationDetails.getCountry(), provinceMap);
			}
		}

		JSONArray locationArray = new JSONArray();

		if (levelId != null) {

			if (levelId == 2)
				locationArray.add(countryMap);
			else if (levelId == 4) {
				for (Map.Entry<String, Map<String, Set<String>>> entry : countryMap.entrySet())
					locationArray.add(entry.getValue());
			}
		}else
			locationArray.add(countryMap);
		
		return locationArray;
	}

	
	private List<GetChartConfigResponse> getChartConfigDetailsResponse(List<ChartConfigDTO> chartConfigDTOList) {
		
		List<GetChartConfigResponse> getChartConfigResponseList = new LinkedList();
		
		for (ChartConfigDTO chartConfigDTO : chartConfigDTOList) {
			
			String chartName = masterChartRepository.findById(chartConfigDTO.getChartId()).get().getName();
			
			if(chartName.equals(ChartType.BLOCK.getType()))
				getChartConfigForBlock(getChartConfigResponseList, chartConfigDTO);
			else if(chartName.equals(ChartType.BAR.getType()))
				getChartConfigForBar(getChartConfigResponseList, chartConfigDTO);
		}
	
		
		return getChartConfigResponseList;
	}
	
	private void getChartConfigForBlock(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicDashboardServiceImpl - Inside getChartConfigForBlock method");
		
		String component = masterComponentRepository.findById(chartConfigDTO.getComponentId()).get().getName();
		
		if(component.equals(ChartComponent.SERVICE.getComponentName())) {
			
			String operation = masterOperationsRepository.findById(chartConfigDTO.getOperationsId()).get().getName();
			
			if(operation.equals(ChartOperations.SERVICE_COUNT.getOperationName()))
				dynamicServiceChartUtils.getSumOfTotalCaseSetCountForGivenServicesBlockChart(getChartConfigResponseList, chartConfigDTO);
			else if(operation.equals(ChartOperations.COMMUNITY_COUNT.getOperationName()))
				dynamicServiceChartUtils.getTotalCountOfAllCaseSetServicesSubmittedForCommunityBlockChart(getChartConfigResponseList, chartConfigDTO);
			else if(operation.equals(ChartOperations.QUESTION_COUNT.getOperationName())) 
				dynamicServiceChartUtils.getSumOfSelectedOptionForGivenServiceQuestionBlockChart(getChartConfigResponseList, chartConfigDTO);
			else if(operation.equals(ChartOperations.CASESTATUS_COUNT.getOperationName()))
				dynamicServiceChartUtils.getCaseStatusCountForGivenServiceIdAndCaseStatusIdBlockChart(getChartConfigResponseList, chartConfigDTO);
			else if(operation.equals(ChartOperations.TODAY_COUNT.getOperationName()))
				dynamicServiceChartUtils.getTotalCountOfServicesSubmittedTodayForCommunityBlockChart(getChartConfigResponseList, chartConfigDTO);
			else if(operation.equals(ChartOperations.COMMUNITY_CASESTATUS_COUNT.getOperationName()))
				dynamicServiceChartUtils.getCaseStatusCountForGivenCommunityIdAndCaseStatusIdBlockChart(getChartConfigResponseList, chartConfigDTO);
			
		}
		
		else if(component.equals(ChartComponent.SURVEY.getComponentName())) {
			
			String operation = masterOperationsRepository.findById(chartConfigDTO.getOperationsId()).get().getName();
			
			if(operation.equals(ChartOperations.SURVEY_COUNT.getOperationName()))
				dynamicSurveyChartUtils.getSumOfTotalCaseSetCountForGivenSurveysBlockChart(getChartConfigResponseList, chartConfigDTO);
			else if(operation.equals(ChartOperations.COMMUNITY_COUNT.getOperationName()))
				dynamicSurveyChartUtils.getTotalCountOfAllCaseSetSurveysSubmittedForCommunityBlockChart(getChartConfigResponseList, chartConfigDTO);
			else if(operation.equals(ChartOperations.QUESTION_COUNT.getOperationName()))
				dynamicSurveyChartUtils.getSumOfSelectedOptionForGivenSurveySectionQuestionBlockChart(getChartConfigResponseList, chartConfigDTO);
			else if(operation.equals(ChartOperations.SUBMISSION_TYPE_COUNT.getOperationName()))
				dynamicSurveyChartUtils.getSubmissionTypeCountForGivenSurveyIdAndSubmissionTypeIdBlockChart(getChartConfigResponseList, chartConfigDTO);
			else if(operation.equals(ChartOperations.TODAY_COUNT.getOperationName()))
				dynamicSurveyChartUtils.getTotalCountOfSurveysSubmittedTodayForCommunityBlockChart(getChartConfigResponseList, chartConfigDTO);
			else if(operation.equals(ChartOperations.COMMUNITY_SUBMISSION_TYPE_COUNT.getOperationName()))
				dynamicSurveyChartUtils.getSubmissionTypeCountForGivenCommunityIdAndSubmissionTypeIdBlockChart(getChartConfigResponseList, chartConfigDTO);
			
		}
	}
	
	private void getChartConfigForBar(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicDashboardServiceImpl - Inside getChartConfigForBar method");
		
		List<ChartConfigAxisDetails> chartConfigAxisDetailsList = chartConfigAxisDetailsRepository.
				findByChartConfigId(chartConfigDTO.getId());
		
		List<AxisDetails> axisDetailsList = getAxisDetailsForChartConfig(chartConfigAxisDetailsList.stream()
				.map(ChartConfigAxisDetails::getChartConfigAxisDetailsDTO).collect(Collectors.toList()));
		
		String component = masterComponentRepository.findById(chartConfigDTO.getComponentId()).get().getName();
		
		if (component.equals(ChartComponent.SERVICE.getComponentName())) {
			
			String operation = masterOperationsRepository.findById(chartConfigDTO.getOperationsId()).get().getName();
			
			if(operation.equals(ChartOperations.SERVICE_COUNT.getOperationName()))
				dynamicServiceChartUtils.getSumOfTotalCaseSetCountForGivenServicesBarChart(getChartConfigResponseList, chartConfigDTO, axisDetailsList);
			else if(operation.equals(ChartOperations.QUESTION_COUNT.getOperationName()))	
				dynamicServiceChartUtils.getSumOfSelectedOptionForGivenServiceQuestionBarChart(getChartConfigResponseList, chartConfigDTO, axisDetailsList);
			else if(operation.equals(ChartOperations.CASESTATUS_COUNT.getOperationName()))
				dynamicServiceChartUtils.getCaseStatusCountForGivenServiceIdAndCaseStatusIdBarChart(getChartConfigResponseList, chartConfigDTO, axisDetailsList);
			else if(operation.equals(ChartOperations.DEPENDENT_QUESTION_COUNT.getOperationName()))
				dynamicServiceChartUtils.getSumOfSelectedOptionForGivenServiceDependentQuestionBarChart(getChartConfigResponseList, chartConfigDTO, axisDetailsList);
			else if(operation.equals(ChartOperations.COMMUNITY_CASESTATUS_COUNT.getOperationName()))
				dynamicServiceChartUtils.getCaseStatusCountForGivenCommunityIdAndCaseStatusIdBarChart(getChartConfigResponseList, chartConfigDTO, axisDetailsList);
			
		}
		else if(component.equals(ChartComponent.SURVEY.getComponentName())) {
			
			String operation = masterOperationsRepository.findById(chartConfigDTO.getOperationsId()).get().getName();
			
			if(operation.equals(ChartOperations.SURVEY_COUNT.getOperationName()))
				dynamicSurveyChartUtils.getSumOfTotalCaseSetCountForGivenSurveysBarChart(getChartConfigResponseList, chartConfigDTO, axisDetailsList);
			else if(operation.equals(ChartOperations.QUESTION_COUNT.getOperationName()))
				dynamicSurveyChartUtils.getSumOfSelectedOptionForGivenSurveySectionQuestionBarChart(getChartConfigResponseList, chartConfigDTO, axisDetailsList);
			else if(operation.equals(ChartOperations.SUBMISSION_TYPE_COUNT.getOperationName()))
				dynamicSurveyChartUtils.getSubmissionTypeCountForGivenSurveyIdAndSubmissionTypeIdBarChart(getChartConfigResponseList, chartConfigDTO, axisDetailsList);
			else if(operation.equals(ChartOperations.DEPENDENT_QUESTION_COUNT.getOperationName()))
				dynamicSurveyChartUtils.getSumOfSelectedOptionForGivenSurveySectionDependentQuestionBarChart(getChartConfigResponseList, chartConfigDTO, axisDetailsList);
			else if(operation.equals(ChartOperations.COMMUNITY_SUBMISSION_TYPE_COUNT.getOperationName()))
				dynamicSurveyChartUtils.getSubmissionTypeCountForGivenCommunityIdAndSubmissionTypeIdBarChart(getChartConfigResponseList, chartConfigDTO, axisDetailsList);
				
		}
	}
	
	private List<AxisDetails> getAxisDetailsForChartConfig(List<ChartConfigAxisDetailsDTO> chartConfigAxisDetailsDTOList){
		
		List<AxisDetails> axisDetailsList = new LinkedList();
		
		for (ChartConfigAxisDetailsDTO chartConfigAxisDetailsDTO : chartConfigAxisDetailsDTOList) {
			
			AxisDetails axisDetails = new AxisDetails(chartConfigAxisDetailsDTO.getName(),
					chartConfigAxisDetailsDTO.getLabel(), chartConfigAxisDetailsDTO.getColour());
			axisDetailsList.add(axisDetails);
		}
		
		return axisDetailsList;
	}

	@Override
	public GetSurveyCountAnanlysisResponse getSurveyCountAnanlysis(
			@Valid GetSurveyCountAnanlysisRequest getSurveyCountAnanlysisRequest, UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside getSurveyCountAnanlysis method");

		try {

			if(caseSetSurveyRepository.existsByCommunityId(getSurveyCountAnanlysisRequest.getCommunityId())) {
				
				Long totalCount = caseSetSurveyRepository.countByCommunityId(getSurveyCountAnanlysisRequest.getCommunityId());
				
				Long countByLanguageId = caseSetSurveyRepository.countByCommunityIdAndLanguageId(getSurveyCountAnanlysisRequest.getCommunityId(),getSurveyCountAnanlysisRequest.getLanguageId());

				List<MasterSurvey> masterSurveyList = masterSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(getSurveyCountAnanlysisRequest.getCommunityId(),
						getSurveyCountAnanlysisRequest.getLanguageId());
				
				List<SurveySpecificCount> surveySpecificCountList = new ArrayList<SurveySpecificCount>();
				
				for(MasterSurvey masterSurvey : masterSurveyList) {
					
				SurveySpecificCount surveySpecificCount = new SurveySpecificCount();	
				Long surveyResponseCount = 	caseSetSurveyRepository.countByCommunityIdAndSurveyId(getSurveyCountAnanlysisRequest.getCommunityId(),
						masterSurvey.getSurveyId());
					
				Long languageSpecficResponseCount = caseSetSurveyRepository.countByCommunityIdAndSurveyIdAndLanguageId(getSurveyCountAnanlysisRequest.getCommunityId(),
						masterSurvey.getSurveyId(), getSurveyCountAnanlysisRequest.getLanguageId());
				
				
				CommunityChannelLinking linkedChannels = communityChannelLinkingRepository.findByCommunityId(getSurveyCountAnanlysisRequest.getCommunityId());
				
				List<ChannelSpecificCount> channelSpecificCountList = new ArrayList<ChannelSpecificCount>();

				if(linkedChannels != null && linkedChannels.getChannelDetails() != null && linkedChannels.getChannelDetails().size() > 0) {
				for(ChannelDetails channelDetails : linkedChannels.getChannelDetails()) {
					
					ChannelSpecificCount channelSpecificCounts = new ChannelSpecificCount();
					
					Long channelResponseCount = 0l;
					
					MasterChannelType masterChannelType = masterChannelTypeRepository.findByChannelName(channelDetails.getChannelName());
					
					if(masterChannelType != null) {
					channelResponseCount = caseSetSurveyRepository.countByCommunityIdAndSurveyIdAndCommunicationDetails_Channel(getSurveyCountAnanlysisRequest.getCommunityId(), 
							masterSurvey.getSurveyId(),"IVR".equalsIgnoreCase(masterChannelType.getChannelShortName())?"Ivr":masterChannelType.getChannelName());
					
					
						
						channelSpecificCounts.setChannelType(masterChannelType.getChannelType());
						channelSpecificCounts.setChannelName(masterChannelType.getChannelName());
						channelSpecificCounts.setChannelShortName(masterChannelType.getChannelShortName());
						channelSpecificCounts.setChannelCount(channelResponseCount);
						channelSpecificCountList.add(channelSpecificCounts);
					}
				}
				}
				surveySpecificCount.setSurveyId(masterSurvey.getSurveyId());
				surveySpecificCount.setSurveyName(masterSurvey.getName());
				surveySpecificCount.setLanguageId(getSurveyCountAnanlysisRequest.getLanguageId());
				surveySpecificCount.setTotalResponseCount(surveyResponseCount);
				surveySpecificCount.setLanguageSpecificResponseCount(languageSpecficResponseCount);
				surveySpecificCount.setChannelSpecficCount(channelSpecificCountList);
				surveySpecificCountList.add(surveySpecificCount);		
				}				
			
				return new GetSurveyCountAnanlysisResponse(getSurveyCountAnanlysisRequest.getCommunityId(),
						totalCount, countByLanguageId, surveySpecificCountList);
			}
			throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetServiceCountAnanlysisResponse getServiceCountAnanlysis(
			@Valid GetServiceCountAnanlysisRequest getServiceCountAnanlysisRequest, UserDTO userDTO) {

		logger.info("DynamicDashboardServiceImpl - Inside getServiceCountAnanlysis method");

		try {

			if(caseSetServiceRepository.existsByCommunityId(getServiceCountAnanlysisRequest.getCommunityId())) {

				Long totalCount = caseSetServiceRepository.countByCommunityId(getServiceCountAnanlysisRequest.getCommunityId());
				
				Long countByLanguageId = caseSetServiceRepository.countByCommunityIdAndLanguageId(getServiceCountAnanlysisRequest.getCommunityId(),getServiceCountAnanlysisRequest.getLanguageId());

				List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(getServiceCountAnanlysisRequest.getCommunityId(),
						getServiceCountAnanlysisRequest.getLanguageId());
				
				List<ServiceSpecificCount> serviceSpecificCountList = new ArrayList<ServiceSpecificCount>();
				
				for(MasterService masterService : masterServiceList) {
					
				ServiceSpecificCount serviceSpecificCount = new ServiceSpecificCount();	
					
				Long serviceResponseCount = caseSetServiceRepository.countByCommunityIdAndServiceId(getServiceCountAnanlysisRequest.getCommunityId(),
						masterService.getServiceId());
					
				Long languageSpecficResponseCount = caseSetServiceRepository.countByCommunityIdAndServiceIdAndLanguageId(getServiceCountAnanlysisRequest.getCommunityId(),
						masterService.getServiceId(), getServiceCountAnanlysisRequest.getLanguageId());
				
				List<CaseStatusSpecificCount> caseStatusSpecificCountList = caseStatusSpecificCount(getServiceCountAnanlysisRequest, masterService);
				
				List<ChannelSpecificCountForService> channelSpecificCountList = caseStatusSpecificCountByChannel(getServiceCountAnanlysisRequest, masterService);
				
				serviceSpecificCount.setServiceId(masterService.getServiceId());
				serviceSpecificCount.setServiceName(masterService.getName());
				serviceSpecificCount.setLanguageId(getServiceCountAnanlysisRequest.getLanguageId());
				serviceSpecificCount.setTotalResponseCount(serviceResponseCount);
				serviceSpecificCount.setLanguageSpecificResponseCount(languageSpecficResponseCount);
				serviceSpecificCount.setCaseStatusSpecificCount(caseStatusSpecificCountList);
				serviceSpecificCount.setChannelSpecficCount(channelSpecificCountList);
				serviceSpecificCountList.add(serviceSpecificCount);		
				
				}				
			
				return new GetServiceCountAnanlysisResponse(getServiceCountAnanlysisRequest.getCommunityId(),
						totalCount, countByLanguageId, serviceSpecificCountList);
			}
			throw new NotFoundException(ErrorMessages.DATA_NOT_FOUND);

			} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<ChannelSpecificCountForService> caseStatusSpecificCountByChannel(
			GetServiceCountAnanlysisRequest getServiceCountAnanlysisRequest, MasterService masterService) {
		
		CommunityChannelLinking linkedChannels = communityChannelLinkingRepository.findByCommunityId(getServiceCountAnanlysisRequest.getCommunityId());
		
		List<ChannelSpecificCountForService> channelSpecificCountList = new ArrayList<ChannelSpecificCountForService>();

		if(linkedChannels != null && linkedChannels.getChannelDetails() != null && linkedChannels.getChannelDetails().size() > 0) {
		
			for(ChannelDetails channelDetails : linkedChannels.getChannelDetails()) {
			
			ChannelSpecificCountForService channelSpecificCounts = new ChannelSpecificCountForService();
			
			Long channelResponseCount = 0l;
			
			MasterChannelType masterChannelType = masterChannelTypeRepository.findByChannelName(channelDetails.getChannelName());
			
			if(masterChannelType != null ) {
			channelResponseCount = caseSetServiceRepository.countByCommunityIdAndServiceIdAndCommunicationDetails_Channel(getServiceCountAnanlysisRequest.getCommunityId(), 
					masterService.getServiceId(),masterChannelType.getChannelShortName());
			
			channelResponseCount = caseSetServiceRepository.countByCommunityIdAndServiceIdAndCommunicationDetails_Channel(getServiceCountAnanlysisRequest.getCommunityId(), 
					masterService.getServiceId(),"bot_"+masterChannelType.getChannelShortName()) + channelResponseCount;
			
			
				
				channelSpecificCounts.setChannelType(masterChannelType.getChannelType());
				channelSpecificCounts.setChannelName(masterChannelType.getChannelName());
				channelSpecificCounts.setChannelShortName(masterChannelType.getChannelShortName());
				channelSpecificCounts.setChannelCount(channelResponseCount);
				channelSpecificCounts.setCaseStatusSpecificCount(caseStatusSpecificCountForChannel(getServiceCountAnanlysisRequest,masterService,masterChannelType));
				
				channelSpecificCountList.add(channelSpecificCounts);
			}
			}
		}
		return channelSpecificCountList;
	}

	private List<CaseStatusSpecificCount> caseStatusSpecificCountForChannel(
			GetServiceCountAnanlysisRequest getServiceCountAnanlysisRequest, MasterService masterService, MasterChannelType masterChannelType) {
		
		List<CaseStatusSpecificCount> caseStatusSpecificCountList = new ArrayList<CaseStatusSpecificCount>();
		
		List<MasterCaseStatus> masterCaseStatusList = masterCaseStatusRepository.findAll();
		
		for(MasterCaseStatus masterCaseStatus : masterCaseStatusList) {

				Long caseSpecificCount = caseSetServiceRepository.countByCommunityIdAndServiceIdAndCaseStatus_StatusAndCommunicationDetails_Channel(getServiceCountAnanlysisRequest.getCommunityId(),
						masterService.getServiceId(), masterCaseStatus.getStatus(), masterChannelType.getChannelShortName());
				
				caseSpecificCount = caseSetServiceRepository.countByCommunityIdAndServiceIdAndCaseStatus_StatusAndCommunicationDetails_Channel(getServiceCountAnanlysisRequest.getCommunityId(),
						masterService.getServiceId(), masterCaseStatus.getStatus(), "bot_"+masterChannelType.getChannelShortName()) + caseSpecificCount;

				CaseStatusSpecificCount caseStatusSpecificCount = new CaseStatusSpecificCount(masterCaseStatus.getId(),
						masterCaseStatus.getStatus(),caseSpecificCount);

				caseStatusSpecificCountList.add(caseStatusSpecificCount);
			
		}
		
		return caseStatusSpecificCountList;
	}

	private List<CaseStatusSpecificCount> caseStatusSpecificCount(GetServiceCountAnanlysisRequest getServiceCountAnanlysisRequest,
			MasterService masterService) {
		
		List<CaseStatusSpecificCount> caseStatusSpecificCountList = new ArrayList<CaseStatusSpecificCount>();
		
		List<MasterCaseStatus> masterCaseStatusList = masterCaseStatusRepository.findAll();
		
		for(MasterCaseStatus masterCaseStatus : masterCaseStatusList) {

			Long caseSpecificCount = caseSetServiceRepository.countByCommunityIdAndServiceIdAndCaseStatus_Status(getServiceCountAnanlysisRequest.getCommunityId(),
						masterService.getServiceId(), masterCaseStatus.getStatus());
				
			CaseStatusSpecificCount caseStatusSpecificCount = new CaseStatusSpecificCount(masterCaseStatus.getId(),
					masterCaseStatus.getStatus(),caseSpecificCount);
			
			caseStatusSpecificCountList.add(caseStatusSpecificCount);
		}
		return caseStatusSpecificCountList;
	}

	
	
}