package com.dure.imonitor.getinvolved.service.impl;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.velocity.exception.ResourceNotFoundException;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.CountOperation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.cases.dto.CaseSetForServiceDTO;
import com.dure.imonitor.cases.model.AnalyticCaseSetService;
import com.dure.imonitor.cases.model.AnalyticCaseSetServiceQuestionAnswers;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.ServiceIndicatorData;
import com.dure.imonitor.cases.model.ServiceIndicatorQuestionData;
import com.dure.imonitor.cases.repos.AnalyticCaseSetServiceQuestionAnswersRepostiory;
import com.dure.imonitor.cases.repos.AnalyticCaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.ServiceIndicatorDataRepository;
import com.dure.imonitor.cases.service.CaseSetService;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.pojo.ServiceFilters;
import com.dure.imonitor.community.pojo.ServiceInfoFilter;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.dto.MasterServiceDTO;
import com.dure.imonitor.getinvolved.dto.ServiceQuestionsDTO;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.OptionsLabel;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestionsLinking;
import com.dure.imonitor.getinvolved.model.ServiceSection;
import com.dure.imonitor.getinvolved.pojo.DependentQuestions;
import com.dure.imonitor.getinvolved.pojo.Label;
import com.dure.imonitor.getinvolved.pojo.ServiceDetails;
import com.dure.imonitor.getinvolved.pojo.ServiceList;
import com.dure.imonitor.getinvolved.pojo.ServiceQuestionSequence;
import com.dure.imonitor.getinvolved.pojo.ServiceQuestionsList;
import com.dure.imonitor.getinvolved.pojo.ServiceSequence;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.repos.OptionLabelMapRepository;
import com.dure.imonitor.getinvolved.repos.ServiceDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.ServiceQuestionsLinkingRepository;
import com.dure.imonitor.getinvolved.repos.ServiceQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.ServiceSectionRepository;
import com.dure.imonitor.getinvolved.request.AddOptionLabelMapRequest;
import com.dure.imonitor.getinvolved.request.AddServiceDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.AddServiceQuestionRequest;
import com.dure.imonitor.getinvolved.request.AddServiceRequest;
import com.dure.imonitor.getinvolved.request.AddServiceSectionRequest;
import com.dure.imonitor.getinvolved.request.BulkAddServiceRequest;
import com.dure.imonitor.getinvolved.request.CloneMultipleServicesRequest;
import com.dure.imonitor.getinvolved.request.CloneServiceList;
import com.dure.imonitor.getinvolved.request.CloneServiceQuestionsRequest;
import com.dure.imonitor.getinvolved.request.CloneServiceToOtherCommunityRequest;
import com.dure.imonitor.getinvolved.request.CloneServiceToOtherLanguageRequest;
import com.dure.imonitor.getinvolved.request.DeleteServiceDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.DeleteServiceQuestionRequest;
import com.dure.imonitor.getinvolved.request.DeleteServiceRequest;
import com.dure.imonitor.getinvolved.request.EditServiceDependentQuestion;
import com.dure.imonitor.getinvolved.request.EditServiceDependentQuestionRequest;
import com.dure.imonitor.getinvolved.request.EditServiceQuestionRequest;
import com.dure.imonitor.getinvolved.request.EditServiceQuestionnaireRequest;
import com.dure.imonitor.getinvolved.request.EditServiceRequest;
import com.dure.imonitor.getinvolved.request.GetAllQuestionsByServiceIdForDashboardRequest;
import com.dure.imonitor.getinvolved.request.GetDashboardOverviewStatsRequest;
import com.dure.imonitor.getinvolved.request.GetOptionLabelListRequest;
import com.dure.imonitor.getinvolved.request.GetQuestionsByIdForDashboardRequest;
import com.dure.imonitor.getinvolved.request.GetQuestionsByServiceIdForAllLanguageRequest;
import com.dure.imonitor.getinvolved.request.GetQuestionsByServiceRequest;
import com.dure.imonitor.getinvolved.request.GetQuestionsForAllServiceRequest;
import com.dure.imonitor.getinvolved.request.GetServiceByCommunityIdRequest;
import com.dure.imonitor.getinvolved.request.GetServiceByIdRequest;
import com.dure.imonitor.getinvolved.request.GetServiceEvidenceCaptureFlagsRequest;
import com.dure.imonitor.getinvolved.request.GetServiceFilterQuestion;
import com.dure.imonitor.getinvolved.request.GetServiceQuestionLinkingDetailsRequest;
import com.dure.imonitor.getinvolved.request.GetServiceQuestionsByIdRequest;
import com.dure.imonitor.getinvolved.request.GetServiceSectionListRequest;
import com.dure.imonitor.getinvolved.request.LinkServiceQuestionRequest;
import com.dure.imonitor.getinvolved.request.QuestionListServiceForCloning;
import com.dure.imonitor.getinvolved.request.RearrangeServiceQuestionsRequest;
import com.dure.imonitor.getinvolved.request.RearrangeServicesRequest;
import com.dure.imonitor.getinvolved.request.ServiceQuestionnaireRequest;
import com.dure.imonitor.getinvolved.request.SetConfiguarationForServiceRequest;
import com.dure.imonitor.getinvolved.request.UpdateCommonIdentifierRequest;
import com.dure.imonitor.getinvolved.response.DependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.GetAllServiceByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetDashboardOverviewStatsResponse;
import com.dure.imonitor.getinvolved.response.GetQuestionsByIdForDashboardResponse;
import com.dure.imonitor.getinvolved.response.GetQuestionsByServiceIdForAllLanguageResponse;
import com.dure.imonitor.getinvolved.response.GetQuestionsByServiceResponse;
import com.dure.imonitor.getinvolved.response.GetServiceByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetServiceByIdResponse;
import com.dure.imonitor.getinvolved.response.GetServiceEvidenceCaptureFlagsResponse;
import com.dure.imonitor.getinvolved.response.GetServiceQuestionLinkingDetailsResponse;
import com.dure.imonitor.getinvolved.response.GetServiceQuestionsByIdResponse;
import com.dure.imonitor.getinvolved.response.GetServiceSectionListResponse;
import com.dure.imonitor.getinvolved.response.ServiceQuestionnaireResponse;
import com.dure.imonitor.getinvolved.response.ThematicQuestionResponse;
import com.dure.imonitor.getinvolved.service.GetInvolvedService;
import com.dure.imonitor.master.service.MasterDataService;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.repos.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.result.UpdateResult;

import jakarta.validation.Valid;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
public class GetInvolvedServiceImpl implements GetInvolvedService {

	private static final Logger logger = LogManager.getLogger(GetInvolvedServiceImpl.class);

	@Autowired
	private MasterServiceRepository masterServiceRepository;

	@Autowired
	private ServiceQuestionsRepository serviceQuestionsRepository;

	@Autowired
	private AnalyticCaseSetServiceRepository analyticCaseSetServiceRepository;

	@Autowired
	private AnalyticCaseSetServiceQuestionAnswersRepostiory analyticCaseSetServiceQuestionAnswersRepostiory;

	@Autowired
	private ServiceDependentQuestionsRepository serviceDependentQuestionsRepository;

	@Autowired
	private CaseSetServiceRepository caseSetServiceRepository;

	@Autowired
	private ServiceQuestionsLinkingRepository serviceQuestionsLinkingRepository;
	
	@Autowired
	private CommunityServiceImpl communityServiceImpl;
	
	@Autowired 
	private CommunityRepository communityRepository;
	
	@Autowired 
	private ServiceSectionRepository serviceSectionRepository;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private OptionLabelMapRepository optionLabelMapRepository;
	
	@Autowired
	private ServiceIndicatorDataRepository serviceIndicatorDataRepository;
	
	@Autowired
	MongoTemplate mongoTemplate;

	@Autowired
	private RedisKeyUtils redisKeyUtils;

	@Autowired
	private MasterDataService masterDataService;

	@Autowired
	private CaseSetService caseSetService;
	
	@Lazy
	@Autowired
	private PDFAsyncServiceImpl asyncServiceImpl;
	
	@Autowired
	CommunityCacheDataRepository communityCacheDataRepository;
	
	@Value("${server.name}")
	String serverName;
	


	@Override
	public String addServicesInBulk(BulkAddServiceRequest bulkAddServiceRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside addServicesInBulk method");

		try {
			MasterService masterService = new MasterService();
			// TODO: Need to Update CreatedBy & UpdatedBy Fields
			for (ServiceList serviceList : bulkAddServiceRequest.getServiceList()) {

				Long serviceId = SequenceGenerator.generateSequence(MasterService.SERVICE_ID_SEQUENCE_NAME);

				for (ServiceDetails serviceDetail : serviceList.getServiceDetailsList()) {
					Long sequenceId = masterServiceRepository.countByCommunityIdAndLanguageId(
							bulkAddServiceRequest.getCommunityId(), serviceDetail.getLanguageId());

					masterService = new MasterService(SequenceGenerator.generateSequence(MasterService.SEQUENCE_NAME),
							bulkAddServiceRequest.getCommunityId(), serviceId, serviceDetail.getLanguageId(),
							serviceDetail.getName(), serviceDetail.getDescription(), serviceDetail.getStatus(),
							serviceDetail.getChannelType(), serviceDetail.getLocation(), serviceDetail.getIconUrl(),
							Boolean.TRUE, (sequenceId + 1l),null,Boolean.FALSE,serviceDetail.getAudioURL(),
							serviceDetail.getVisibleOnApp(),masterService.getIsPopUpEnable());
					masterService.setCreatedDate(CommonUtils.getCurrentDate());
					masterDataService.save(masterService);

				}

				for (ServiceQuestionsList serviceQuestionsList : serviceList.getServiceQuestionsList()) {

					Long serviceQuestionId = SequenceGenerator
							.generateSequence(ServiceQuestions.SERVICE_QUESTIONS_ID_SEQUENCE_NAME);

					for (ServiceQuestionnaireRequest questionnaireRequest : serviceQuestionsList
							.getServiceQuestionDetailsList()) {

						Long sequenceId = serviceQuestionsRepository.countByCommunityIdAndServiceIdAndLanguageId(
								bulkAddServiceRequest.getCommunityId(), serviceId,
								questionnaireRequest.getLanguageId());

						ServiceQuestions serviceQuestions = new ServiceQuestions(
								SequenceGenerator.generateSequence(ServiceQuestions.SEQUENCE_NAME),
								bulkAddServiceRequest.getCommunityId(), serviceQuestionId,
								questionnaireRequest.getLanguageId(), serviceId, questionnaireRequest.getTitle(),
								questionnaireRequest.getDescription(), questionnaireRequest.getQuestion(), 
								questionnaireRequest.getType(), questionnaireRequest.getOptionMap(),questionnaireRequest.getHiddenOptions(),
								questionnaireRequest.getIsMandatory(), Boolean.TRUE, (sequenceId + 1l),
								questionnaireRequest.getImageTags() != null ? questionnaireRequest.getImageTags()
										: null,
								questionnaireRequest.getIconUrlMobile() != null ? questionnaireRequest.getIconUrlMobile() : null,
								questionnaireRequest.getColourCode() != null ? questionnaireRequest.getColourCode()
										: null);

						serviceQuestions.setCreatedDate(CommonUtils.getCurrentDate());
						serviceQuestionsRepository.save(serviceQuestions);

						if (Objects.nonNull(questionnaireRequest.getDependentQuestionsList())) {

							for (DependentQuestions dependentQuestions : questionnaireRequest
									.getDependentQuestionsList()) {

								ServiceDependentQuestions serviceDependentQuestions = new ServiceDependentQuestions(
										SequenceGenerator.generateSequence(ServiceDependentQuestions.SEQUENCE_NAME),
										questionnaireRequest.getLanguageId(), serviceQuestionId,
										SequenceGenerator.generateSequence(
												ServiceDependentQuestions.SERVICE_SUBQUESTIONS_ID_SEQUENCE_NAME),
										null, dependentQuestions.getTitle(), dependentQuestions.getSelectedOption(),
										dependentQuestions.getQuestion(), dependentQuestions.getType(),
										dependentQuestions.getOptionMap(), 
										dependentQuestions.getHiddenOptions(),
										dependentQuestions.getOptionLabelMap() != null
												? dependentQuestions.getOptionLabelMap()
												: null,
										dependentQuestions.getIsMandatory(), Boolean.TRUE, 0l, null,
										bulkAddServiceRequest.getCommunityId(), null,
										dependentQuestions.getImageTags() != null ? dependentQuestions.getImageTags()
												: null,
										dependentQuestions.getAudioURL(), dependentQuestions.getChartTitle(),
										questionnaireRequest.getIconUrlMobile() != null ? questionnaireRequest.getIconUrlMobile()
												: null,
										questionnaireRequest.getColourCode() != null
												? questionnaireRequest.getColourCode()
												: null,questionnaireRequest.getIsVisibleforApp());

								serviceDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());
								serviceDependentQuestionsRepository.save(serviceDependentQuestions);

							}
						}
					}
				}
			}
			redisKeyUtils.deleteDataFromCache(bulkAddServiceRequest.getCommunityId(), RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
			redisKeyUtils.deleteDataFromCache(bulkAddServiceRequest.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
			return AppMessages.MSG_SERVICES_AND_QUESTIONS_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addService(AddServiceRequest addServiceRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside addService method");

		try {

			MasterService masterService = new MasterService();

			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update CreatedBy & UpdatedBy Fields
			Long serviceId = SequenceGenerator.generateSequence(MasterService.SERVICE_ID_SEQUENCE_NAME);

			for (ServiceDetails serviceDetail : addServiceRequest.getServiceDetailsList()) {
				Long sequenceId = masterServiceRepository.countByCommunityIdAndLanguageId(
						addServiceRequest.getCommunityId(), serviceDetail.getLanguageId());

				masterService = new MasterService(SequenceGenerator.generateSequence(MasterService.SEQUENCE_NAME),
						addServiceRequest.getCommunityId(), serviceId, serviceDetail.getLanguageId(),
						serviceDetail.getName(), serviceDetail.getDescription(), serviceDetail.getStatus(),
						serviceDetail.getChannelType(), serviceDetail.getLocation(), serviceDetail.getIconUrl(),
						Boolean.TRUE, (sequenceId + 1l),serviceDetail.getServiceInfo(),serviceDetail.getCommunityService(),serviceDetail.getAudioURL(),
						serviceDetail.getVisibleOnApp(),masterService.getIsPopUpEnable());
				masterService.setCreatedDate(CommonUtils.getCurrentDate());
				
				if(serviceDetail.getIsTransferEnabled() != null)
					masterService.setIsTransferEnabled(serviceDetail.getIsTransferEnabled());
				
				if(serviceDetail.getSectionEnabled() != null)
					masterService.setIsSectionEnabled(serviceDetail.getSectionEnabled());
				
				if(serviceDetail.getOrientationLevel() != null)
					masterService.setOrientationLevel(serviceDetail.getOrientationLevel());
				
				if(serviceDetail.getIsAIspecific() != null)
					masterService.setIsAIspecific(serviceDetail.getIsAIspecific());
				
				if(serviceDetail.getIsMapLegendsDynamic()!=null)
					masterService.setIsMapLegendsDynamic(serviceDetail.getIsMapLegendsDynamic());
			
				
				if(serviceDetail.getMapLegendInfo()!=null)
					masterService.setMapLegendInfo(serviceDetail.getMapLegendInfo());
				
				if(serviceDetail.getAudioURL()!= null )
					masterService.setAudioURL(serviceDetail.getAudioURL());

				if( serviceDetail.getVisibleOnApp()!=null) {
					masterService.setVisibleOnApp(serviceDetail.getVisibleOnApp());
				}
				if (serviceDetail.getIsPopUpEnableForQues() != null) {
					masterService.setIsPopUpEnableForQues(serviceDetail.getIsPopUpEnableForQues());
				}
				if (serviceDetail.getIconUrlMobile() != null) {
					masterService.setIconUrlMobile(serviceDetail.getIconUrlMobile());
				}
				if (serviceDetail.getSpecialService() != null) {
					masterService.setSpecialService(serviceDetail.getSpecialService());
				}

				if (serviceDetail.getColourCode() != null) {
					masterService.setColourCode(serviceDetail.getColourCode());
				}
				if (addServiceRequest.getRegistrationInfoFilter() != null) {
					masterService.setRegistrationInfoFilter(addServiceRequest.getRegistrationInfoFilter());
				}
				if (addServiceRequest.getUserRegistrationFilterData() != null) {
					masterService.setUserRegistrationFilterData(addServiceRequest.getUserRegistrationFilterData());
				}

				masterDataService.save(masterService);
				
				if (!uniqueLanguageIds.contains(serviceDetail.getLanguageId()))
					uniqueLanguageIds.add(serviceDetail.getLanguageId());
			}

			cacheServicesByCommunityId(addServiceRequest.getCommunityId(), uniqueLanguageIds);
			cacheServicesById(addServiceRequest.getCommunityId(), serviceId);

			Long countOfServices = masterServiceRepository.countByCommunityId(addServiceRequest.getCommunityId());

			if (countOfServices.intValue() == 1)
				communityServiceImpl.enableComponentsOnSetup(addServiceRequest.getCommunityId());
			
			
			updateServiceData(masterService);
			redisKeyUtils.deleteDataFromCache(addServiceRequest.getCommunityId(), RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
			redisKeyUtils.deleteDataFromCache(addServiceRequest.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return AppMessages.MSG_SERVICE_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	private void cacheServicesByCommunityId(String communityId, List<Long> uniqueLanguageIds) {
		/*
		 * 
		 * logger.
		 * info("GetInvolvedServiceImpl - Inside cacheServicesByCommunityId method - caching Services"
		 * );
		 * 
		 * for (Long languageId : uniqueLanguageIds) {
		 * 
		 * List<MasterService> masterServiceList = masterServiceRepository
		 * .findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
		 * communityId, languageId);
		 * 
		 * if (Objects.nonNull(masterServiceList) && masterServiceList.size() > 0) {
		 * 
		 * 
		 * final String key = String.format("key_%s_%d", communityId, languageId);
		 * 
		 * if (cacheUtils.containsKey(key,
		 * CacheMap.MAP_GET_SERVICE_BY_COMMUNITY_ID.getMapName())) { logger.info(
		 * "GetInvolvedServiceImpl - Inside cacheServicesByCommunityId method - Old Key deleted from Cache : "
		 * + key); cacheUtils.delete(key,
		 * CacheMap.MAP_GET_SERVICE_BY_COMMUNITY_ID.getMapName()); }
		 * 
		 * logger.
		 * info("GetInvolvedServiceImpl - Inside cacheServicesByCommunityId method - Key added in Cache : "
		 * + key);
		 * 
		 * cacheUtils.put(key, masterServiceList,
		 * CacheMap.MAP_GET_SERVICE_BY_COMMUNITY_ID.getMapName()); } else {
		 * 
		 * final String key = String.format("key_%s_%d", communityId, languageId);
		 * 
		 * if (cacheUtils.containsKey(key,
		 * CacheMap.MAP_GET_SERVICE_BY_COMMUNITY_ID.getMapName())) { logger.info(
		 * "GetInvolvedServiceImpl - Inside cacheServicesByCommunityId method - Old Key deleted from Cache : "
		 * + key); cacheUtils.delete(key,
		 * CacheMap.MAP_GET_SERVICE_BY_COMMUNITY_ID.getMapName()); } } }
		 */}

	private void cacheServicesById(String communityId, Long serviceId) {
		/*
		 * 
		 * logger.
		 * info("GetInvolvedServiceImpl - Inside cacheServicesById method - caching Services"
		 * );
		 * 
		 * List<MasterService> masterServiceList = masterServiceRepository
		 * .findByCommunityIdAndServiceIdAndIsActiveIsTrueOrderBySequenceIdAsc(
		 * communityId, serviceId);
		 * 
		 * if (Objects.nonNull(masterServiceList) && masterServiceList.size() > 0) {
		 * 
		 * final String key = String.format("key_%s_%d", communityId, serviceId);
		 * 
		 * if (cacheUtils.containsKey(key, CacheMap.MAP_GET_SERVICE_BY_ID.getMapName()))
		 * { logger.
		 * info("GetInvolvedServiceImpl - Inside cacheServicesById method - Old Key deleted from Cache : "
		 * + key); cacheUtils.delete(key, CacheMap.MAP_GET_SERVICE_BY_ID.getMapName());
		 * }
		 * 
		 * logger.
		 * info("GetInvolvedServiceImpl - Inside cacheServicesById method - Key added in Cache : "
		 * + key);
		 * 
		 * cacheUtils.put(key, masterServiceList,
		 * CacheMap.MAP_GET_SERVICE_BY_ID.getMapName()); } else { final String key =
		 * String.format("key_%s_%d", communityId, serviceId);
		 * 
		 * if (cacheUtils.containsKey(key, CacheMap.MAP_GET_SERVICE_BY_ID.getMapName()))
		 * { logger.
		 * info("GetInvolvedServiceImpl - Inside cacheServicesById method - Old Key deleted from Cache : "
		 * + key); cacheUtils.delete(key, CacheMap.MAP_GET_SERVICE_BY_ID.getMapName());
		 * } }
		 */}

	@Override
	public String addServiceQuestion(AddServiceQuestionRequest addServiceQuestionRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside addServiceQuestion method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update CreatedBy & UpdatedBy Fields
			List<ServiceQuestionnaireRequest> questionnaireList = addServiceQuestionRequest
					.getServiceQuestionnaireList();

			Long serviceQuestionId = SequenceGenerator
					.generateSequence(ServiceQuestions.SERVICE_QUESTIONS_ID_SEQUENCE_NAME);
			
			for (ServiceQuestionnaireRequest questionnaireRequest : questionnaireList) {

				Long sequenceId = serviceQuestionsRepository.countByCommunityIdAndServiceIdAndLanguageId(
						addServiceQuestionRequest.getCommunityId(), addServiceQuestionRequest.getServiceId(),
						questionnaireRequest.getLanguageId());

				ServiceQuestions serviceQuestions = new ServiceQuestions(
						SequenceGenerator.generateSequence(ServiceQuestions.SEQUENCE_NAME),
						addServiceQuestionRequest.getCommunityId(), serviceQuestionId,
						questionnaireRequest.getLanguageId(), addServiceQuestionRequest.getServiceId(),
						questionnaireRequest.getTitle(), questionnaireRequest.getDescription(),
						questionnaireRequest.getQuestion(), questionnaireRequest.getType(),
						questionnaireRequest.getOptionMap(),
						questionnaireRequest.getHiddenOptions(),
						questionnaireRequest.getOptionLabelMap() != null ? questionnaireRequest.getOptionLabelMap()
								: null,
						questionnaireRequest.getIsMandatory(), Boolean.TRUE, (sequenceId + 1l),
						questionnaireRequest.getDependantQuestions() != null
								? questionnaireRequest.getDependantQuestions()
								: null,
						questionnaireRequest.getDependentOptions() != null ? questionnaireRequest.getDependentOptions()
								: null,
						questionnaireRequest.getImageTags() != null ? questionnaireRequest.getImageTags() : null,
						questionnaireRequest.getAudioURL(), questionnaireRequest.getChartTitle(),
						questionnaireRequest.getIconUrlMobile() != null ? questionnaireRequest.getIconUrlMobile() : null,
								questionnaireRequest.getColourCode() != null ? questionnaireRequest.getColourCode() : null ,
										questionnaireRequest.getIsVisibleforApp());

				serviceQuestions.setCreatedDate(CommonUtils.getCurrentDate());
				serviceQuestions.setCommonIdentifier(questionnaireRequest.getCommonIdentifier() != null ? questionnaireRequest.getCommonIdentifier() : null);
//				if (questionnaireRequest.getIconUrL() != null) {
//					serviceQuestions.setIconUrL(questionnaireRequest.getIconUrL());
//				}
//
//				if (questionnaireRequest.getColourCode() != null) {
//					serviceQuestions.setColourCode(questionnaireRequest.getColourCode());
//				}

				
				MasterService masterService = masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(addServiceQuestionRequest.getCommunityId(),addServiceQuestionRequest.getServiceId(),questionnaireRequest.getLanguageId());
				boolean condition = masterService != null && masterService.getIsSectionEnabled();
				if(condition)
					serviceQuestions.setSectionId(addServiceQuestionRequest.getSectionId());
				serviceQuestionsRepository.save(serviceQuestions);

				if (!uniqueLanguageIds.contains(questionnaireRequest.getLanguageId()))
					uniqueLanguageIds.add(questionnaireRequest.getLanguageId());
				
				
				boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
						addServiceQuestionRequest.getCommunityId(),addServiceQuestionRequest.getServiceId(),serviceQuestions.getLanguageId());
				
				if(checkServiceIndicatorData)
					addServiceIndicatorQuestionData(serviceQuestions);
				else
					addServiceAndIndicatorData(addServiceQuestionRequest,serviceQuestions);
				

			}
			redisKeyUtils.deleteDataFromCache(addServiceQuestionRequest.getCommunityId(), RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
			redisKeyUtils.deleteDataFromCache(addServiceQuestionRequest.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return AppMessages.MSG_SERVICE_QUESTION_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String addServiceDependentQuestion(AddServiceDependentQuestionRequest addServiceDependentQuestionRequest,
			UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside addServiceDependentQuestion method");

		try {
			List<Long> dependentQuestionUniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			if (Objects.nonNull(addServiceDependentQuestionRequest.getDependentQuestionsList())) {

				Long subQuestionId = SequenceGenerator
						.generateSequence(ServiceDependentQuestions.SERVICE_SUBQUESTIONS_ID_SEQUENCE_NAME);

				Long sequenceId = 0l;

				for (DependentQuestions dependentQuestions : addServiceDependentQuestionRequest
						.getDependentQuestionsList()) {

					sequenceId = 1l;

					ServiceDependentQuestions serviceDependentQuestions = new ServiceDependentQuestions(
							SequenceGenerator.generateSequence(ServiceDependentQuestions.SEQUENCE_NAME),
							dependentQuestions.getLanguageId(),
							addServiceDependentQuestionRequest.getServiceQuestionId(), subQuestionId,
							addServiceDependentQuestionRequest.getSubQuestionId() != null
									? addServiceDependentQuestionRequest.getSubQuestionId()
									: 0l,
							dependentQuestions.getTitle(), dependentQuestions.getSelectedOption(),
							dependentQuestions.getQuestion(), dependentQuestions.getType(),
							dependentQuestions.getOptionMap(), dependentQuestions.getHiddenOptions(),
							dependentQuestions.getOptionLabelMap() != null ? dependentQuestions.getOptionLabelMap()
									: null,
							dependentQuestions.getIsMandatory(), Boolean.TRUE, sequenceId + 1l, null,
							addServiceDependentQuestionRequest.getCommunityId() != null
									? addServiceDependentQuestionRequest.getCommunityId()
									: null,
							dependentQuestions.getCommonIdentifier() != null ? dependentQuestions.getCommonIdentifier()
									: null,
							dependentQuestions.getImageTags() != null ? dependentQuestions.getImageTags() : null,
							dependentQuestions.getAudioURL(), dependentQuestions.getChartTitle(),
							dependentQuestions.getIconUrL() != null ? dependentQuestions.getIconUrL() : null,
							dependentQuestions.getColourCode() != null ? dependentQuestions.getColourCode() : null,
									dependentQuestions.getIsVisibleforApp());

					serviceDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());

					
							
					serviceDependentQuestionsRepository.save(serviceDependentQuestions);

					if (!dependentQuestionUniqueLanguageIds.contains(dependentQuestions.getLanguageId()))
						dependentQuestionUniqueLanguageIds.add(dependentQuestions.getLanguageId());
					
					boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
							addServiceDependentQuestionRequest.getCommunityId(),addServiceDependentQuestionRequest.getServiceId(),serviceDependentQuestions.getLanguageId());
					
					if(checkServiceIndicatorData)
						addServiceIndicatorDependentQuestionData(addServiceDependentQuestionRequest,serviceDependentQuestions);
				
				}
				
			}
//			redisKeyUtils.deleteDataFromCache(addServiceDependentQuestionRequest.getCommunityId(), RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
//			redisKeyUtils.deleteDataFromCache(addServiceDependentQuestionRequest.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return AppMessages.MSG_SERVICE_DEPENDENT_QUESTION_ADDED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String cloneServiceToOtherCommunity(CloneServiceToOtherCommunityRequest cloneServiceToOtherCommunityRequest,
			UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside cloneServiceToOtherCommunity method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			for (Long serviceId : cloneServiceToOtherCommunityRequest.getServiceIdList()) {

				MasterService masterService = masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(
						cloneServiceToOtherCommunityRequest.getCommunityId(), serviceId,
						cloneServiceToOtherCommunityRequest.getLanguageId());

				if (Objects.nonNull(masterService)) {

					Long sequenceId = masterServiceRepository.countByCommunityIdAndLanguageId(
							cloneServiceToOtherCommunityRequest.getTargetCommunityId(),
							cloneServiceToOtherCommunityRequest.getTargetLanguageId());

					Long clonedServiceId = SequenceGenerator.generateSequence(MasterService.SERVICE_ID_SEQUENCE_NAME);

					MasterService clonedMasterService = new MasterService(
							SequenceGenerator.generateSequence(MasterService.SEQUENCE_NAME),
							cloneServiceToOtherCommunityRequest.getTargetCommunityId(), clonedServiceId,
							cloneServiceToOtherCommunityRequest.getTargetLanguageId(), masterService.getName(),
							masterService.getDescription(), masterService.getStatus(), masterService.getChannelType(),
							masterService.getLocation(), masterService.getIconUrl(), masterService.getIsActive(),
							(sequenceId + 1l),masterService.getServiceInfo() != null ? masterService.getServiceInfo() : null,
							masterService.getCommunityService() != null ? masterService.getCommunityService() : Boolean.FALSE,masterService.getAudioURL()
									, masterService.getVisibleOnApp(),masterService.getIsPopUpEnable());

					clonedMasterService.setCreatedDate(CommonUtils.getCurrentDate());
					masterDataService.save(clonedMasterService);

					cloneServiceQuestionsOfServiceToOtherCommunityService(cloneServiceToOtherCommunityRequest,
							serviceId, masterService, clonedServiceId);

					cacheServicesById(cloneServiceToOtherCommunityRequest.getTargetCommunityId(), serviceId);
				}
			}
			uniqueLanguageIds.add(cloneServiceToOtherCommunityRequest.getTargetLanguageId());
			cacheServicesByCommunityId(cloneServiceToOtherCommunityRequest.getTargetCommunityId(), uniqueLanguageIds);
			redisKeyUtils.deleteDataFromCache(cloneServiceToOtherCommunityRequest.getTargetCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return AppMessages.MSG_SERVICES_CLONED_TO_COMMUNITY;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void cloneServiceQuestionsOfServiceToOtherCommunityService(
			CloneServiceToOtherCommunityRequest cloneServiceToOtherCommunityRequest, Long serviceId,
			MasterService masterService, Long clonedServiceId) throws ParseException {

		List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
				.findByCommunityIdAndServiceIdAndLanguageIdOrderBySequenceIdAsc(masterService.getCommunityId(),
						serviceId, masterService.getLanguageId());
		List<Long> uniqueLanguageIds = new ArrayList<>();

		for (ServiceQuestions serviceQuestions : serviceQuestionsList) {

			Long serviceQuestionSequenceId = serviceQuestionsRepository.countByCommunityIdAndServiceIdAndLanguageId(
					cloneServiceToOtherCommunityRequest.getTargetCommunityId(), clonedServiceId,
					cloneServiceToOtherCommunityRequest.getTargetLanguageId());

			Long clonedServiceQuestionId = SequenceGenerator
					.generateSequence(ServiceQuestions.SERVICE_QUESTIONS_ID_SEQUENCE_NAME);

			ServiceQuestions clonedServiceQuestions = new ServiceQuestions(
					SequenceGenerator.generateSequence(ServiceQuestions.SEQUENCE_NAME),
					cloneServiceToOtherCommunityRequest.getTargetCommunityId(), clonedServiceQuestionId,
					cloneServiceToOtherCommunityRequest.getTargetLanguageId(), clonedServiceId,
					serviceQuestions.getTitle(), serviceQuestions.getDescription(), serviceQuestions.getQuestion(),
					serviceQuestions.getType(), serviceQuestions.getOptionMap(),serviceQuestions.getHiddenOptions(), serviceQuestions.getIsMandatory(),
					serviceQuestions.getIsActive(), (serviceQuestionSequenceId + 1l),
					serviceQuestions.getImageTags() != null ? serviceQuestions.getImageTags() : null,
					serviceQuestions.getIconUrlMobile() != null ? serviceQuestions.getIconUrlMobile() : null,
					serviceQuestions.getColourCode() != null ? serviceQuestions.getColourCode() : null);

			clonedServiceQuestions.setCreatedDate(CommonUtils.getCurrentDate());
			serviceQuestionsRepository.save(clonedServiceQuestions);

			List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository
					.findByQuestionIdAndLanguageId(serviceQuestions.getServiceQuestionId(),
							serviceQuestions.getLanguageId());

			List<Long> dependentQuestionUniqueLanguageIds = new ArrayList<>();

			for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionsList) {
				if (serviceDependentQuestions.getDependentSubQuestionId() == null
						|| (serviceDependentQuestions.getDependentSubQuestionId() != null
								&& serviceDependentQuestions.getDependentSubQuestionId().intValue() == 0)) {

					Long subQuestionId = SequenceGenerator
							.generateSequence(ServiceDependentQuestions.SERVICE_SUBQUESTIONS_ID_SEQUENCE_NAME);

					ServiceDependentQuestions clonedServiceDependentQuestions = new ServiceDependentQuestions(
							SequenceGenerator.generateSequence(ServiceDependentQuestions.SEQUENCE_NAME),
							cloneServiceToOtherCommunityRequest.getTargetLanguageId(), clonedServiceQuestionId,
							subQuestionId, 0l, serviceDependentQuestions.getTitle(),
							serviceDependentQuestions.getSelectedOption(), serviceDependentQuestions.getQuestion(),
							serviceDependentQuestions.getType(), serviceDependentQuestions.getOptionMap(),
							serviceDependentQuestions.getHiddenOptions(),
							serviceDependentQuestions.getOptionLabelMap() != null
									? serviceDependentQuestions.getOptionLabelMap()
									: null,
							serviceDependentQuestions.getIsMandatory(), serviceDependentQuestions.getIsActive(),
							serviceDependentQuestions.getSequenceId(), null,
							cloneServiceToOtherCommunityRequest.getTargetCommunityId(), null,
							serviceDependentQuestions.getImageTags() != null ? serviceDependentQuestions.getImageTags()
									: null,
							serviceDependentQuestions.getAudioURL(), serviceDependentQuestions.getChartTitle(),
							serviceDependentQuestions.getIconUrlMobile() != null ? serviceDependentQuestions.getIconUrlMobile()
									: null,
							serviceDependentQuestions.getColourCode() != null
									? serviceDependentQuestions.getColourCode()
									: null , serviceDependentQuestions.getIsVisibleforApp());

					clonedServiceDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());

					serviceDependentQuestionsRepository.save(clonedServiceDependentQuestions);

					childQuestionsCloning(serviceDependentQuestions, subQuestionId, clonedServiceQuestionId,cloneServiceToOtherCommunityRequest.getTargetCommunityId());

					dependentQuestionUniqueLanguageIds.add(cloneServiceToOtherCommunityRequest.getTargetLanguageId());
				}
			}
		}
		uniqueLanguageIds.add(cloneServiceToOtherCommunityRequest.getTargetLanguageId());
	}

	private void childQuestionsCloning(ServiceDependentQuestions serviceDependentQuestions, Long dependendSubQuestionId,
			Long questionId,String targetCommunityId) throws ParseException {

		if (serviceDependentQuestionsRepository.existsByQuestionIdAndDependentSubQuestionIdAndLanguageId(
				serviceDependentQuestions.getQuestionId(), serviceDependentQuestions.getSubQuestionId(),
				serviceDependentQuestions.getLanguageId())) {

			List<ServiceDependentQuestions> childQuestionList = serviceDependentQuestionsRepository
					.findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrue(
							serviceDependentQuestions.getQuestionId(),
							serviceDependentQuestions.getLanguageId(), serviceDependentQuestions.getSubQuestionId());

			for (ServiceDependentQuestions childQuestion : childQuestionList) {

				Long childQuestionId = SequenceGenerator
						.generateSequence(ServiceDependentQuestions.SERVICE_SUBQUESTIONS_ID_SEQUENCE_NAME);

				ServiceDependentQuestions clonedServiceChildDependentQuestions = new ServiceDependentQuestions(
						SequenceGenerator.generateSequence(ServiceDependentQuestions.SEQUENCE_NAME),
						serviceDependentQuestions.getLanguageId(), questionId, childQuestionId, dependendSubQuestionId,
						childQuestion.getTitle(), childQuestion.getSelectedOption(), childQuestion.getQuestion(),
						childQuestion.getType(), childQuestion.getOptionMap(),
						childQuestion.getHiddenOptions(),
						childQuestion.getOptionLabelMap() != null ? childQuestion.getOptionLabelMap() : null,
						childQuestion.getIsMandatory(), childQuestion.getIsActive(), childQuestion.getSequenceId(),
						null, targetCommunityId, null,
						childQuestion.getImageTags() != null ? childQuestion.getImageTags() : null,
						childQuestion.getAudioURL(), childQuestion.getChartTitle(),
						childQuestion.getIconUrlMobile() != null ? childQuestion.getIconUrlMobile() : null,
						childQuestion.getColourCode() != null ? childQuestion.getColourCode() : null,childQuestion.getIsVisibleforApp());
				clonedServiceChildDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());
				clonedServiceChildDependentQuestions = serviceDependentQuestionsRepository
						.save(clonedServiceChildDependentQuestions);

				if (serviceDependentQuestionsRepository.existsByQuestionIdAndDependentSubQuestionIdAndLanguageId(
						childQuestion.getQuestionId(), childQuestion.getSubQuestionId(), childQuestion.getLanguageId()))
					childQuestionsCloning(childQuestion, childQuestionId, questionId,targetCommunityId);
			}
		}
	}

	@Override
	public String cloneServiceToOtherLanguage(CloneServiceToOtherLanguageRequest cloneServiceToOtherLanguageRequest,
			UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside cloneServiceToOtherLanguage method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			for (Long serviceId : cloneServiceToOtherLanguageRequest.getServiceIdList()) {

				MasterService masterService = masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(
						cloneServiceToOtherLanguageRequest.getCommunityId(), serviceId,
						cloneServiceToOtherLanguageRequest.getLanguageId());

				if (Objects.nonNull(masterService)) {

					Long serviceSequenceId = masterServiceRepository.countByCommunityIdAndLanguageId(
							cloneServiceToOtherLanguageRequest.getCommunityId(),
							cloneServiceToOtherLanguageRequest.getTargetLanguageId());

					MasterService clonedMasterService = new MasterService(
							SequenceGenerator.generateSequence(MasterService.SEQUENCE_NAME),
							masterService.getCommunityId(), serviceId,
							cloneServiceToOtherLanguageRequest.getTargetLanguageId(), masterService.getName(),
							masterService.getDescription(), masterService.getStatus(), masterService.getChannelType(),
							masterService.getLocation(), masterService.getIconUrl(), masterService.getIsActive(),
							(serviceSequenceId + 1l),
							masterService.getServiceInfo() != null ? masterService.getServiceInfo() : null,
							masterService.getCommunityService() != null ? masterService.getCommunityService() : Boolean.FALSE ,masterService.getAudioURL(),
									masterService.getVisibleOnApp(),
									masterService.getIsPopUpEnable());

					clonedMasterService.setCreatedDate(CommonUtils.getCurrentDate());
					masterDataService.save(clonedMasterService);

					cloneServiceQuestionsOfServiceToOtherLanguage(cloneServiceToOtherLanguageRequest, serviceId,
							masterService);

					cacheServicesById(cloneServiceToOtherLanguageRequest.getCommunityId(), serviceId);

				}

			}
			uniqueLanguageIds.add(cloneServiceToOtherLanguageRequest.getTargetLanguageId());
			cacheServicesByCommunityId(cloneServiceToOtherLanguageRequest.getCommunityId(), uniqueLanguageIds);

			return AppMessages.MSG_SERVICES_CLONED_TO_LANGUAGE;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void cloneServiceQuestionsOfServiceToOtherLanguage(
			CloneServiceToOtherLanguageRequest cloneServiceToOtherLanguageRequest, Long serviceId,
			MasterService masterService) throws ParseException {

		List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
				.findByCommunityIdAndServiceIdAndLanguageIdOrderBySequenceIdAsc(masterService.getCommunityId(),
						serviceId, masterService.getLanguageId());
		List<Long> uniqueLanguageIds = new ArrayList<>();

		for (ServiceQuestions serviceQuestions : serviceQuestionsList) {

			Long serviceQuestionSequenceId = serviceQuestionsRepository.countByCommunityIdAndServiceIdAndLanguageId(
					cloneServiceToOtherLanguageRequest.getCommunityId(), serviceId,
					cloneServiceToOtherLanguageRequest.getTargetLanguageId());

			ServiceQuestions clonedServiceQuestions = new ServiceQuestions(
					SequenceGenerator.generateSequence(ServiceQuestions.SEQUENCE_NAME),
					cloneServiceToOtherLanguageRequest.getCommunityId(), serviceQuestions.getServiceQuestionId(),
					cloneServiceToOtherLanguageRequest.getTargetLanguageId(), serviceId, serviceQuestions.getTitle(),
					serviceQuestions.getDescription(), serviceQuestions.getQuestion(), serviceQuestions.getType(),
					serviceQuestions.getOptionMap(), serviceQuestions.getIsMandatory(), serviceQuestions.getIsActive(),
					(serviceQuestionSequenceId + 1l),
					serviceQuestions.getImageTags() != null ? serviceQuestions.getImageTags() : null,
					serviceQuestions.getIconUrlMobile() != null ? serviceQuestions.getIconUrlMobile() : null,
					serviceQuestions.getColourCode() != null ? serviceQuestions.getColourCode() : null);


			clonedServiceQuestions.setCreatedDate(CommonUtils.getCurrentDate());
			serviceQuestionsRepository.save(clonedServiceQuestions);

			List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository
					.findByQuestionIdAndLanguageId(serviceQuestions.getServiceQuestionId(),
							serviceQuestions.getLanguageId());

			List<Long> dependentQuestionUniqueLanguageIds = new ArrayList<>();

			for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionsList) {

				ServiceDependentQuestions clonedServiceDependentQuestions = new ServiceDependentQuestions(
						SequenceGenerator.generateSequence(ServiceDependentQuestions.SEQUENCE_NAME),
						cloneServiceToOtherLanguageRequest.getTargetLanguageId(),
						serviceQuestions.getServiceQuestionId(), serviceDependentQuestions.getSubQuestionId(),
						serviceDependentQuestions.getDependentSubQuestionId(), serviceDependentQuestions.getTitle(),
						serviceDependentQuestions.getSelectedOption(), serviceDependentQuestions.getQuestion(),
						serviceDependentQuestions.getType(), serviceDependentQuestions.getOptionMap(),
						serviceDependentQuestions.getHiddenOptions(),
						serviceDependentQuestions.getOptionLabelMap() != null
								? serviceDependentQuestions.getOptionLabelMap()
								: null,
						serviceDependentQuestions.getIsMandatory(), serviceDependentQuestions.getIsActive(),
						serviceDependentQuestions.getSequenceId(), null,
						cloneServiceToOtherLanguageRequest.getCommunityId(), null,
						serviceDependentQuestions.getImageTags() != null ? serviceDependentQuestions.getImageTags()
								: null,
						serviceDependentQuestions.getAudioURL(), serviceDependentQuestions.getChartTitle(),
						serviceDependentQuestions.getIconUrlMobile() != null ? serviceDependentQuestions.getIconUrlMobile()
								: null,serviceDependentQuestions.getColourCode() != null ? serviceDependentQuestions.getColourCode()
								: null ,serviceDependentQuestions.getIsVisibleforApp() );

				clonedServiceDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());
				serviceDependentQuestionsRepository.save(clonedServiceDependentQuestions);

			}
			dependentQuestionUniqueLanguageIds.add(cloneServiceToOtherLanguageRequest.getTargetLanguageId());
		}
		uniqueLanguageIds.add(cloneServiceToOtherLanguageRequest.getTargetLanguageId());
	}

	@Override
	public String editService(EditServiceRequest editServiceRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside editService method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields
			for (ServiceDetails serviceDetail : editServiceRequest.getServiceDetailsList()) {

				if (masterServiceRepository.existsByCommunityIdAndServiceIdAndLanguageId(
						editServiceRequest.getCommunityId(), editServiceRequest.getServiceId(),
						serviceDetail.getLanguageId())) {

					MasterService masterService = masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(
							editServiceRequest.getCommunityId(), editServiceRequest.getServiceId(),
							serviceDetail.getLanguageId());

					masterService.setName(serviceDetail.getName());
					masterService.setDescription(serviceDetail.getDescription());
					masterService.setStatus(serviceDetail.getStatus());
					masterService.setChannelType(serviceDetail.getChannelType());
					masterService.setLocation(serviceDetail.getLocation());
					masterService.setIconUrl(serviceDetail.getIconUrl());
					if(serviceDetail.getIsTransferEnabled() != null)
						masterService.setIsTransferEnabled(serviceDetail.getIsTransferEnabled());
					
					if(serviceDetail.getIsAIspecific() != null)
						masterService.setIsAIspecific(serviceDetail.getIsAIspecific());
					
					if(serviceDetail.getServiceInfo() != null)
						masterService.setServiceInfo(serviceDetail.getServiceInfo());
					
					if(serviceDetail.getCommunityService() != null)
						masterService.setCommunityService(serviceDetail.getCommunityService());
					
					if(serviceDetail.getIsMapLegendsDynamic()!=null)
						masterService.setIsMapLegendsDynamic(serviceDetail.getIsMapLegendsDynamic());
				
					
					if(serviceDetail.getMapLegendInfo()!=null)
						masterService.setMapLegendInfo(serviceDetail.getMapLegendInfo());
					
					if( serviceDetail.getAudioURL()!=null) {
						masterService.setAudioURL(serviceDetail.getAudioURL());
					}

					if( serviceDetail.getVisibleOnApp()!=null) {
						masterService.setVisibleOnApp(serviceDetail.getVisibleOnApp());
					}
				
					masterService.setIsPopUpEnable(serviceDetail.getIsPopUpEnable());
					
					if (serviceDetail.getIsPopUpEnableForQues() != null) {
						masterService.setIsPopUpEnableForQues(serviceDetail.getIsPopUpEnableForQues());
					}

					if (serviceDetail.getSpecialService() != null) {
						masterService.setSpecialService(serviceDetail.getSpecialService());
					}
					if (serviceDetail.getIconUrlMobile() != null) {
						masterService.setIconUrlMobile(serviceDetail.getIconUrlMobile());
					}

					if (serviceDetail.getColourCode() != null) {
						masterService.setColourCode(serviceDetail.getColourCode());
					}
					
					if (editServiceRequest.getRegistrationInfoFilter() != null) {
						masterService.setRegistrationInfoFilter(editServiceRequest.getRegistrationInfoFilter());
					}
					
					if (editServiceRequest.getUserRegistrationFilterData() != null) {
						masterService.setUserRegistrationFilterData(editServiceRequest.getUserRegistrationFilterData());
					}

					masterDataService.save(masterService);
					
					updateServiceData(masterService);

				} else {
					MasterService masterService = new MasterService();
					Long sequenceId = masterServiceRepository.countByCommunityIdAndLanguageId(
							editServiceRequest.getCommunityId(), serviceDetail.getLanguageId());

					masterService = new MasterService(SequenceGenerator.generateSequence(MasterService.SEQUENCE_NAME),
							editServiceRequest.getCommunityId(), editServiceRequest.getServiceId(),
							serviceDetail.getLanguageId(), serviceDetail.getName(), serviceDetail.getDescription(),
							serviceDetail.getStatus(), serviceDetail.getChannelType(), serviceDetail.getLocation(),
							serviceDetail.getIconUrl(), Boolean.TRUE, (sequenceId + 1l),
							serviceDetail.getServiceInfo() != null ? serviceDetail.getServiceInfo() : null,
							serviceDetail.getCommunityService() != null ? serviceDetail.getCommunityService() : Boolean.FALSE,serviceDetail.getAudioURL(),
									serviceDetail.getVisibleOnApp(),
									serviceDetail.getIsPopUpEnable());
				
					masterService.setCreatedDate(CommonUtils.getCurrentDate());
					
					if(serviceDetail.getIsTransferEnabled() != null)
						masterService.setIsTransferEnabled(serviceDetail.getIsTransferEnabled());
					
					if(serviceDetail.getIsAIspecific() != null)
						masterService.setIsAIspecific(serviceDetail.getIsAIspecific());
					
					if(serviceDetail.getIsMapLegendsDynamic()!=null)
						masterService.setIsMapLegendsDynamic(serviceDetail.getIsMapLegendsDynamic());
				
					
					if(serviceDetail.getMapLegendInfo()!=null)
						masterService.setMapLegendInfo(serviceDetail.getMapLegendInfo());
					
					if( serviceDetail.getAudioURL()!=null) {
						masterService.setAudioURL(serviceDetail.getAudioURL());
					}
					
					if( serviceDetail.getVisibleOnApp()!=null) {
						masterService.setVisibleOnApp(serviceDetail.getVisibleOnApp());
					}

					if (serviceDetail.getIsPopUpEnableForQues() != null) {
						masterService.setIsPopUpEnableForQues(serviceDetail.getIsPopUpEnableForQues());
					}

					if (serviceDetail.getSpecialService() != null) {
						masterService.setSpecialService(serviceDetail.getSpecialService());
					}
					if (serviceDetail.getIconUrlMobile() != null) {
						masterService.setIconUrlMobile(serviceDetail.getIconUrlMobile());
					}

					if (serviceDetail.getColourCode() != null) {
						masterService.setColourCode(serviceDetail.getColourCode());
					}
					
					if (editServiceRequest.getUserRegistrationFilterData() != null) {
						masterService.setUserRegistrationFilterData(editServiceRequest.getUserRegistrationFilterData());
					}


					masterDataService.save(masterService);
					
					updateServiceData(masterService);

				}

				if (!uniqueLanguageIds.contains(serviceDetail.getLanguageId()))
					uniqueLanguageIds.add(serviceDetail.getLanguageId());

			}
			cacheServicesByCommunityId(editServiceRequest.getCommunityId(), uniqueLanguageIds);
			cacheServicesById(editServiceRequest.getCommunityId(), editServiceRequest.getServiceId());

			redisKeyUtils.deleteDataFromCache(editServiceRequest.getCommunityId(), RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
			redisKeyUtils.deleteDataFromCache(editServiceRequest.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return AppMessages.MSG_SERVICE_UPDATED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String editServiceQuestion(EditServiceQuestionRequest editServiceQuestionRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside editServiceQuestion method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields
			List<EditServiceQuestionnaireRequest> editQuestionnaireList = editServiceQuestionRequest
					.getServiceQuestionnaireList();

			for (EditServiceQuestionnaireRequest questionnaireRequest : editQuestionnaireList) {

				if (serviceQuestionsRepository.existsByServiceIdAndServiceQuestionIdAndLanguageId(
						editServiceQuestionRequest.getServiceId(), questionnaireRequest.getId(),
						questionnaireRequest.getLanguageId())) {

					ServiceQuestions serviceQuestions = serviceQuestionsRepository
							.findByServiceIdAndServiceQuestionIdAndLanguageId(editServiceQuestionRequest.getServiceId(),
									questionnaireRequest.getId(), questionnaireRequest.getLanguageId());

					serviceQuestions.setTitle(questionnaireRequest.getTitle());
					serviceQuestions.setDescription(questionnaireRequest.getDescription());
					serviceQuestions.setQuestion(questionnaireRequest.getQuestion());
					serviceQuestions.setType(questionnaireRequest.getType());
					serviceQuestions.setOptionMap(questionnaireRequest.getOptionMap());
					serviceQuestions.setHiddenOptions(questionnaireRequest.getHiddenOptions());
					serviceQuestions.setOptionLabelMap(questionnaireRequest.getOptionLabelMap() != null?questionnaireRequest.getOptionLabelMap() : null);
					serviceQuestions.setIsMandatory(questionnaireRequest.getIsMandatory());
					serviceQuestions.setDependentQuestions(questionnaireRequest.getDependantQuestions());
					serviceQuestions.setDependentOptions(questionnaireRequest.getDependentOptions());
					serviceQuestions.setCommonIdentifier(questionnaireRequest.getCommonIdentifier() != null ? questionnaireRequest.getCommonIdentifier() : null);
					serviceQuestions.setAudioURL(questionnaireRequest.getAudioURL()!=null ? questionnaireRequest.getAudioURL():null);
					serviceQuestions.setChartTitle(questionnaireRequest.getChartTitle());
					if(serviceQuestions!=null)
					{
						serviceQuestions.setImageTags(questionnaireRequest.getImageTags());
					}
					
					if(serviceQuestions!=null)
					{
						serviceQuestions.setAudioURL( questionnaireRequest.getAudioURL());
					}
					if (questionnaireRequest.getIconUrlMobile() != null) {
						serviceQuestions.setIconUrlMobile(questionnaireRequest.getIconUrlMobile());
					}

					if (questionnaireRequest.getColourCode() != null) {
						serviceQuestions.setColourCode(questionnaireRequest.getColourCode());
					}
 
					serviceQuestions.setIsVisibleforApp(questionnaireRequest.getIsVisibleforApp());
					
					serviceQuestionsRepository.save(serviceQuestions);
					
					boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
							editServiceQuestionRequest.getCommunityId(),editServiceQuestionRequest.getServiceId(),questionnaireRequest.getLanguageId());
					
					if(checkServiceIndicatorData)
						updateServiceIndicatorQuestionData(serviceQuestions);
					
				} else
					addExtraServiceQuestionsWithDifferentLanguageId(editServiceQuestionRequest, questionnaireRequest);

				if (!uniqueLanguageIds.contains(questionnaireRequest.getLanguageId()))
					uniqueLanguageIds.add(questionnaireRequest.getLanguageId());

			}
			redisKeyUtils.deleteDataFromCache(editServiceQuestionRequest.getCommunityId(), RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
			redisKeyUtils.deleteDataFromCache(editServiceQuestionRequest.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return AppMessages.MSG_SERVICE_QUESTION_UPDATED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	private void addExtraServiceQuestionsWithDifferentLanguageId(EditServiceQuestionRequest editServiceQuestionRequest,
			EditServiceQuestionnaireRequest questionnaireRequest) throws ParseException {

		Long sequenceId = serviceQuestionsRepository.countByCommunityIdAndServiceIdAndLanguageId(
				editServiceQuestionRequest.getCommunityId(), editServiceQuestionRequest.getServiceId(),
				questionnaireRequest.getLanguageId());

		ServiceQuestions serviceQuestions = new ServiceQuestions(
				SequenceGenerator.generateSequence(ServiceQuestions.SEQUENCE_NAME),
				editServiceQuestionRequest.getCommunityId(), questionnaireRequest.getId(),
				questionnaireRequest.getLanguageId(), editServiceQuestionRequest.getServiceId(),
				questionnaireRequest.getTitle(), questionnaireRequest.getDescription(),
				questionnaireRequest.getQuestion(), questionnaireRequest.getType(), questionnaireRequest.getOptionMap(), questionnaireRequest.getHiddenOptions(),
				questionnaireRequest.getOptionLabelMap() != null ? questionnaireRequest.getOptionLabelMap() : null,
				questionnaireRequest.getIsMandatory(), Boolean.TRUE, (sequenceId + 1l),
				questionnaireRequest.getDependantQuestions(), questionnaireRequest.getDependentOptions(),
				questionnaireRequest.getImageTags() != null ? questionnaireRequest.getImageTags() : null,
				questionnaireRequest.getAudioURL(), questionnaireRequest.getChartTitle(),
				questionnaireRequest.getIconUrlMobile() != null ? questionnaireRequest.getIconUrlMobile() : null,
				questionnaireRequest.getColourCode() != null ? questionnaireRequest.getColourCode() : null,questionnaireRequest.getIsVisibleforApp() );

		serviceQuestions.setCreatedDate(CommonUtils.getCurrentDate());
		serviceQuestionsRepository.save(serviceQuestions);

	}

	@Override
	public String rearrangeServices(RearrangeServicesRequest rearrangeServicesRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside rearrangeServices method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields
			for (ServiceSequence serviceSequence : rearrangeServicesRequest.getServiceSequenceList()) {

				List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndServiceId(
						rearrangeServicesRequest.getCommunityId(), serviceSequence.getServiceId());

				for (MasterService masterService : masterServiceList) {
					masterService.setSequenceId(serviceSequence.getSequenceId());
					masterDataService.save(masterService);

					if (!uniqueLanguageIds.contains(masterService.getLanguageId()))
						uniqueLanguageIds.add(masterService.getLanguageId());
				}
			}

			cacheServicesByCommunityId(rearrangeServicesRequest.getCommunityId(), uniqueLanguageIds);

			redisKeyUtils.deleteDataFromCache(rearrangeServicesRequest.getCommunityId(), RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
			redisKeyUtils.deleteDataFromCache(rearrangeServicesRequest.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			
			return AppMessages.MSG_SERVICES_REARRANGED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String rearrangeServiceQuestions(RearrangeServiceQuestionsRequest rearrangeServiceQuestionsRequest,
			UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside rearrangeServiceQuestions method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields
			for (ServiceQuestionSequence serviceQuestionSequence : rearrangeServiceQuestionsRequest
					.getServiceQuestionSequenceList()) {

				if (rearrangeServiceQuestionsRequest.getQuestionId().intValue() == 0) {
					List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
							.findByCommunityIdAndServiceIdAndServiceQuestionId(
									rearrangeServiceQuestionsRequest.getCommunityId(),
									rearrangeServiceQuestionsRequest.getServiceId(),
									serviceQuestionSequence.getQuestionId());

					for (ServiceQuestions serviceQuestions : serviceQuestionsList) {

						if (serviceQuestions.getServiceQuestionId().intValue() == serviceQuestionSequence
								.getQuestionId().intValue()) {
							serviceQuestions.setSequenceId(serviceQuestionSequence.getSequenceId());
							serviceQuestionsRepository.save(serviceQuestions);

						}
						if (!uniqueLanguageIds.contains(serviceQuestions.getLanguageId()))
							uniqueLanguageIds.add(serviceQuestions.getLanguageId());
					}

				} else {
					childQuestionSequenceChange(rearrangeServiceQuestionsRequest, serviceQuestionSequence);
				}
			}

			return AppMessages.MSG_SERVICE_QUESTIONS_REARRANGED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	private void childQuestionSequenceChange(RearrangeServiceQuestionsRequest rearrangeServiceQuestionsRequest,
			ServiceQuestionSequence serviceQuestionSequence) {

		List<ServiceDependentQuestions> serviceDependentQuestionList = new ArrayList<ServiceDependentQuestions>();
		List<ServiceDependentQuestions> saveServiceDependentQuestionList = new ArrayList<ServiceDependentQuestions>();

		if (rearrangeServiceQuestionsRequest.getSubQuestionId() != null
				&& rearrangeServiceQuestionsRequest.getSubQuestionId().intValue() != 0) {
			serviceDependentQuestionList = serviceDependentQuestionsRepository
					.findByQuestionIdAndDependentSubQuestionId(rearrangeServiceQuestionsRequest.getQuestionId(),
							rearrangeServiceQuestionsRequest.getSubQuestionId());

			for (ServiceDependentQuestions childQuestion : serviceDependentQuestionList) {

				if (childQuestion.getSubQuestionId().intValue() == serviceQuestionSequence.getQuestionId().intValue()) {
					childQuestion.setSequenceId(serviceQuestionSequence.getSequenceId());
					saveServiceDependentQuestionList.add(childQuestion);
				}
			}

		} else {

			serviceDependentQuestionList = serviceDependentQuestionsRepository
					.findByQuestionId(rearrangeServiceQuestionsRequest.getQuestionId());

			for (ServiceDependentQuestions childQuestion : serviceDependentQuestionList) {

				boolean condition = (childQuestion.getDependentSubQuestionId() == null
						|| (childQuestion.getDependentSubQuestionId() != null
								&& childQuestion.getDependentSubQuestionId().intValue() == 0)) && childQuestion.getSubQuestionId().intValue() == serviceQuestionSequence.getQuestionId()
						.intValue();
				if (condition) {
childQuestion.setSequenceId(serviceQuestionSequence.getSequenceId());
saveServiceDependentQuestionList.add(childQuestion);
}
			}
		}
		serviceDependentQuestionsRepository.saveAll(saveServiceDependentQuestionList);
	}

	@Override
	public List<GetServiceByCommunityIdResponse> getServiceByCommunityId(
			GetServiceByCommunityIdRequest getServiceByCommunityIdRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside getServiceByCommunityId method");

		
		String redisKey = "";
		try {
			List<MasterService> masterServiceList = new ArrayList<MasterService>();
		
	        if (!StringUtils.isEmpty(getServiceByCommunityIdRequest.getCommunityId())) {
	            Community community = communityRepository.findByIsactiveTrueAndId(getServiceByCommunityIdRequest.getCommunityId());
	            if (Objects.nonNull(community)) {

	            	  ObjectMapper objectMapper = new ObjectMapper();
		                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		                String jsonString = objectMapper.writeValueAsString(getServiceByCommunityIdRequest).concat(serverName);
		                redisKey = RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY + jsonString;

		                if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()){
		                    // Get Data from Redis
		                	GetServiceByCommunityIdResponse cacheData = redisKeyUtils.getDataFromRedis(redisKey, GetServiceByCommunityIdResponse.class);
		                    if (Objects.nonNull(cacheData)) {
		                        List<GetServiceByCommunityIdResponse> cacheresponseList = new ArrayList<>();
		                        cacheresponseList.add(cacheData);
		                        return cacheresponseList;
		                    }
		                }

			
		                if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY) && !Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
		                    logger.error("Fetching Cache data from database getSurviceByCommunityId");
		                    //List<GetServiceByCommunityIdResponse> responseList = new ArrayList<>();
		                    CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(jsonString, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
		                    	
		                    return communityCacheData.getServiceByCommunityIdResponse();	                
             } else
             {

			
			if(!getServiceByCommunityIdRequest.getCommunityService()) {
				logger.info("GetInvolvedServiceImpl - Get data from DB for getServiceByCommunityId()");
				if (getServiceByCommunityIdRequest.getType() != null
						&& "dashboard".equalsIgnoreCase(getServiceByCommunityIdRequest.getType())) {
					masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdOrderBySequenceIdAsc(
							getServiceByCommunityIdRequest.getCommunityId(),
							getServiceByCommunityIdRequest.getLanguageId());
					masterServiceList=masterServiceList.stream()  
                            .filter(p -> !p.getCommunityService() || Objects.isNull(p.getCommunityService()))
                            .collect(Collectors.toList()); 
				}
				else {
//					masterServiceList = masterServiceRepository
//							.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
//									getServiceByCommunityIdRequest.getCommunityId(),
//									getServiceByCommunityIdRequest.getLanguageId());
					
					Query query = new Query(
					        Criteria.where("communityId").is(getServiceByCommunityIdRequest.getCommunityId())
					                .and("languageId").is(getServiceByCommunityIdRequest.getLanguageId())
					                .and("isActive").is(true).orOperator(
					                        Criteria.where("visibleOnApp").is(true),
					                        Criteria.where("visibleOnApp").isNull()
					                )
					);

					// Apply ordering by sequenceId ascending
					query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));

					masterServiceList = mongoTemplate.find(query, MasterService.class);
					
					
					masterServiceList=masterServiceList.stream()  
							.filter(p -> !p.getCommunityService() || Objects.isNull(p.getCommunityService())) 
                            .collect(Collectors.toList());
				}
			}
			else {
				if (getServiceByCommunityIdRequest.getType() != null
						&& "dashboard".equalsIgnoreCase(getServiceByCommunityIdRequest.getType()))
					masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndCommunityServiceOrderBySequenceIdAsc(
							getServiceByCommunityIdRequest.getCommunityId(),
							getServiceByCommunityIdRequest.getLanguageId(),
							getServiceByCommunityIdRequest.getCommunityService());
				else {
//					masterServiceList = masterServiceRepository
//							.findByCommunityIdAndLanguageIdAndIsActiveIsTrueAndCommunityServiceOrderBySequenceIdAsc(
//									getServiceByCommunityIdRequest.getCommunityId(),
//									getServiceByCommunityIdRequest.getLanguageId(),
//									getServiceByCommunityIdRequest.getCommunityService());
				Query query = new Query(
				        Criteria.where("communityId").is(getServiceByCommunityIdRequest.getCommunityId())
				                .and("languageId").is(getServiceByCommunityIdRequest.getLanguageId())
				                .and("isActive").is(true)
				                .and("communityService").is(getServiceByCommunityIdRequest.getCommunityService())
				                .orOperator(
				                        Criteria.where("visibleOnApp").is(true),
				                        Criteria.where("visibleOnApp").isNull()
				                )
				);

				// Apply ordering by sequenceId ascending
				query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));

				masterServiceList = mongoTemplate.find(query, MasterService.class);
			}
			}
			

			List<MasterService> masterServices = new ArrayList<>();

			masterServiceList.forEach(masterService -> {
				if (!"archived".equalsIgnoreCase(masterService.getManagingStatus()))
					masterServices.add(masterService);

			});

			List<GetServiceByCommunityIdResponse> responseList = getServiceByCommunityIdResponse(getServiceByCommunityIdRequest, masterServices);
			if (community.getFromCache()) {
				String response = redisKeyUtils.objectToString(responseList);
				if (Objects.nonNull(responseList) && Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())) {
					logger.info("SurveyServiceImpl - Save data to redis for getSurviceByCommunityId()");
					redisKeyUtils.save(redisKey, response);
				}
				 else {
						asyncServiceImpl.saveDataInMobileGetInvolvedServiceByCommunityId(jsonString, responseList, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
					}
				
			}
			return responseList;

             }
	            }else {
					throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
				}
			 
             }else {
 				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
 			}
			
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	/////////////////
	@Override
	public List<GetAllServiceByCommunityIdResponse> getAllServiceByCommunityId(
			GetServiceByCommunityIdRequest getServiceByCommunityIdRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside getAllServiceByCommunityId method");

		String redisKey = "";
		try {
			List<MasterService> masterServiceList = new ArrayList<MasterService>();

			if (!StringUtils.isEmpty(getServiceByCommunityIdRequest.getCommunityId())) {
				Community community = communityRepository
						.findByIsactiveTrueAndId(getServiceByCommunityIdRequest.getCommunityId());
				if (Objects.nonNull(community)) {

					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
					String jsonString = objectMapper.writeValueAsString(getServiceByCommunityIdRequest).concat(serverName);
					redisKey = RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY + jsonString;

					if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
						// Get Data from Redis
						GetAllServiceByCommunityIdResponse cacheData = redisKeyUtils.getDataFromRedis(redisKey,
								GetAllServiceByCommunityIdResponse.class);
						if (Objects.nonNull(cacheData)) {
							List<GetAllServiceByCommunityIdResponse> cacheresponseList = new ArrayList<>();
							cacheresponseList.add(cacheData);
							return cacheresponseList;
						}
					}

					if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString,
							RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY)
							&& !Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())
							&& community.getFromCache()) {
						logger.error("Fetching Cache data from database getSurviceByCommunityId");
						// List<GetServiceByCommunityIdResponse> responseList = new ArrayList<>();
						CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(
								jsonString, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

						return communityCacheData.getAllServiceByCommunityIdResponse();
					} else {

//						if (!getServiceByCommunityIdRequest.getCommunityService()) {
//							logger.info("GetInvolvedServiceImpl - Get data from DB for getServiceByCommunityId()");
//							if (getServiceByCommunityIdRequest.getType() != null
//									&& getServiceByCommunityIdRequest.getType().equalsIgnoreCase("dashboard")) {
//								masterServiceList = masterServiceRepository
//										.findByCommunityIdAndLanguageIdOrderBySequenceIdAsc(
//												getServiceByCommunityIdRequest.getCommunityId(),
//												getServiceByCommunityIdRequest.getLanguageId());
//								masterServiceList = masterServiceList.stream().filter(
//										p -> !p.getCommunityService() || Objects.isNull(p.getCommunityService()))
//										.collect(Collectors.toList());
//							} else {
//								masterServiceList = masterServiceRepository
//										.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
//												getServiceByCommunityIdRequest.getCommunityId(),
//												getServiceByCommunityIdRequest.getLanguageId());
//								masterServiceList = masterServiceList.stream().filter(
//										p -> !p.getCommunityService() || Objects.isNull(p.getCommunityService()))
//										.collect(Collectors.toList());
//							}
//						} else {

						Query query = new Query();

						query.addCriteria(
								Criteria.where("communityId").is(getServiceByCommunityIdRequest.getCommunityId()));

						if (getServiceByCommunityIdRequest.getLanguageId() != null) {
							query.addCriteria(
									Criteria.where("languageId").is(getServiceByCommunityIdRequest.getLanguageId()));
						}
						if (getServiceByCommunityIdRequest.getCommunityService() != null) {

							query.addCriteria(new Criteria().orOperator(Criteria.where("communityService").is(null),
									Criteria.where("communityService")
											.is(getServiceByCommunityIdRequest.getCommunityService())));

						}

//						query.with(Sort.by(Sort.Direction.DESC, "createdDate"));
						if (getServiceByCommunityIdRequest.getLimitFrom() != null
								&& getServiceByCommunityIdRequest.getLimitTo() != null) {

							query.skip(getServiceByCommunityIdRequest.getLimitFrom());
							query.limit(getServiceByCommunityIdRequest.getLimitTo()
									- getServiceByCommunityIdRequest.getLimitFrom());

						} else {
							query.limit(10);
						}
						query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));

						if (getServiceByCommunityIdRequest.getType() != null
								&& "dashboard".equalsIgnoreCase(getServiceByCommunityIdRequest.getType()))
							masterServiceList = mongoTemplate.find(query, MasterService.class);
						else {
							query.addCriteria(Criteria.where("isActive").is(true));
							masterServiceList = mongoTemplate.find(query, MasterService.class);
						}
					}

					List<MasterService> masterServices = new ArrayList<>();

					masterServiceList.forEach(masterService -> {
						if (!"archived".equalsIgnoreCase(masterService.getManagingStatus()))
							masterServices.add(masterService);

					});

					Optional<Community> community1 = communityRepository
							.findById(getServiceByCommunityIdRequest.getCommunityId());
					community = community1.get();

					List<GetAllServiceByCommunityIdResponse> getServiceByCommunityIdResponseList = new LinkedList();

					for (MasterService masterService : masterServices) {

						GetQuestionsByServiceRequest getAllQuestionsByServiceRequest = new GetQuestionsByServiceRequest();
						getAllQuestionsByServiceRequest.setCommunityId(masterService.getCommunityId());
						getAllQuestionsByServiceRequest.setLanguageId(masterService.getLanguageId());
						getAllQuestionsByServiceRequest.setServiceId(masterService.getServiceId());
//								masterService.getCommunityId(), masterService.getLanguageId(), masterService.getServiceId());
						List<GetQuestionsByServiceResponse> questionsByServiceResponseList = new LinkedList<>();
						
						if (getServiceByCommunityIdRequest.getType() != null
								&& "dashboard".equalsIgnoreCase(getServiceByCommunityIdRequest.getType()))
						{
						questionsByServiceResponseList = getQuestionsByServiceIdForDashboard(
								getAllQuestionsByServiceRequest, userDTO);
						}
						else
						{
							questionsByServiceResponseList = getQuestionsByServiceId(
									getAllQuestionsByServiceRequest, userDTO);
						}
						// Add list for questions(and loop)

						GetAllServiceByCommunityIdResponse getAllServiceByCommunityIdResponse = new GetAllServiceByCommunityIdResponse();
						getAllServiceByCommunityIdResponse.setId(masterService.getServiceId());
						getAllServiceByCommunityIdResponse.setCommunityId(masterService.getCommunityId());
						getAllServiceByCommunityIdResponse.setName(masterService.getName());
						getAllServiceByCommunityIdResponse.setStatus(masterService.getStatus());
						getAllServiceByCommunityIdResponse.setChannelType(masterService.getChannelType());
						getAllServiceByCommunityIdResponse.setLocation(masterService.getLocation());
						getAllServiceByCommunityIdResponse.setDescription(masterService.getDescription());
						getAllServiceByCommunityIdResponse.setIconUrl(masterService.getIconUrl());
						getAllServiceByCommunityIdResponse.setSequenceId(masterService.getSequenceId());
						getAllServiceByCommunityIdResponse.setIsActive(masterService.getIsActive());
						getAllServiceByCommunityIdResponse.setTimeValue(masterService.getTimeValue());
						getAllServiceByCommunityIdResponse.setTimeUnit(masterService.getTimeUnit());
						getAllServiceByCommunityIdResponse.setIsTransferEnabled(masterService.getIsTransferEnabled());
						getAllServiceByCommunityIdResponse
								.setIsEnableResponderNotificaions(community.getIsEnableResponderNotification());
						getAllServiceByCommunityIdResponse.setIsSectionEnable(masterService.getIsSectionEnabled());
						getAllServiceByCommunityIdResponse.setIsAIspecific(masterService.getIsAIspecific());
						getAllServiceByCommunityIdResponse.setServiceInfo(
								masterService.getServiceInfo() != null ? masterService.getServiceInfo() : null);
						getAllServiceByCommunityIdResponse.setCommunityService(
								masterService.getCommunityService() != null ? masterService.getCommunityService()
										: Boolean.FALSE);
						getAllServiceByCommunityIdResponse
								.setGetQuestionsByServiceResponseList(questionsByServiceResponseList);

						getServiceByCommunityIdResponseList.add(getAllServiceByCommunityIdResponse);

					}

//						}

					return getServiceByCommunityIdResponseList;

//						if (community.getFromCache()) {
//							String response = redisKeyUtils.objectToString(getServiceByCommunityIdResponseList);
//							if (Objects.nonNull(getServiceByCommunityIdResponseList)
//									&& Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())) {
//								logger.info("SurveyServiceImpl - Save data to redis for getSurviceByCommunityId()");
//								redisKeyUtils.save(redisKey, response);
//							} else {
//								asyncServiceImpl.saveDataInMobileGetInvolvedServiceByCommunityId(jsonString,
//										getServiceByCommunityIdResponseList, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
//							}
//
//						}
					// return getServiceByCommunityIdResponseList;

//					} 
				} else {
					throw new NotFoundException(ErrorMessages.Incorrect_Community_Id);
				}

			} else {
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			}

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	///////////////////


	
	private List<GetServiceByCommunityIdResponse> getServiceByCommunityIdResponse(
			GetServiceByCommunityIdRequest getServiceByCommunityIdRequest, List<MasterService> masterServiceList) {

		Optional<Community> community1 = communityRepository.findById(getServiceByCommunityIdRequest.getCommunityId());
		Community community = community1.get();

		List<GetServiceByCommunityIdResponse> getServiceByCommunityIdResponseList = new LinkedList();

		if (Objects.nonNull(getServiceByCommunityIdRequest.getUserId())
				&& getServiceByCommunityIdRequest.getUserId() != 0l) {
			for (MasterService masterService : masterServiceList) {

				// TODO need to change "Open" and "Resolved" in below method arguments to enum
				Long openCount = caseSetServiceRepository
						.countByCommunityIdAndLanguageIdAndServiceIdAndUserIdAndCaseStatusStatus(
								getServiceByCommunityIdRequest.getCommunityId(),
								getServiceByCommunityIdRequest.getLanguageId(), masterService.getServiceId(),
								getServiceByCommunityIdRequest.getUserId(), "Open");

				Long resolvedCount = caseSetServiceRepository
						.countByCommunityIdAndLanguageIdAndServiceIdAndUserIdAndCaseStatusStatus(
								getServiceByCommunityIdRequest.getCommunityId(),
								getServiceByCommunityIdRequest.getLanguageId(), masterService.getServiceId(),
								getServiceByCommunityIdRequest.getUserId(), "Resolved");

				GetServiceByCommunityIdResponse response = new GetServiceByCommunityIdResponse();

				response.setId(masterService.getServiceId());
				response.setCommunityId(masterService.getCommunityId());
				response.setName(masterService.getName());
				response.setStatus(masterService.getStatus());
				response.setChannelType(masterService.getChannelType());
				response.setLocation(masterService.getLocation());
				response.setDescription(masterService.getDescription());
				response.setIconUrl(masterService.getIconUrl());
				response.setSequenceId(masterService.getSequenceId());
				response.setIsActive(masterService.getIsActive());

				// time / lock
				response.setTimeActive(masterService.getIsResponseLock());
				response.setTimeValue(masterService.getTimeValue());
				response.setTimeUnit(masterService.getTimeUnit());

				response.setIsTransferEnabled(masterService.getIsTransferEnabled());
				response.setOpenCount(openCount);
				response.setResolvedCount(resolvedCount);
				response.setIsEnableResponderNotificaions(community.getIsEnableResponderNotification());

				response.setIsSectionEnable(masterService.getIsSectionEnabled());
				response.setIsAIspecific(masterService.getIsAIspecific());
				response.setServiceInfo(masterService.getServiceInfo());
				response.setCommunityService(
						masterService.getCommunityService() != null ? masterService.getCommunityService()
								: Boolean.FALSE);

				response.setAudioURL(masterService.getAudioURL());
				response.setVisibleOnApp(masterService.getVisibleOnApp());
				response.setIsPopUpEnable(masterService.getIsPopUpEnable());

				// ✅ new fields (VERY IMPORTANT)
				response.setIsPopUpEnableForQues(masterService.getIsPopUpEnableForQues());
				response.setSpecialService(masterService.getSpecialService());
				response.setColourCode(masterService.getColourCode());

				getServiceByCommunityIdResponseList.add(response);
			}
		} else {
			for (MasterService masterService : masterServiceList) {

				GetServiceByCommunityIdResponse response = new GetServiceByCommunityIdResponse();

				response.setId(masterService.getServiceId());
				response.setCommunityId(masterService.getCommunityId());
				response.setName(masterService.getName());
				response.setStatus(masterService.getStatus());
				response.setChannelType(masterService.getChannelType());
				response.setLocation(masterService.getLocation());
				response.setDescription(masterService.getDescription());
				response.setIconUrl(masterService.getIconUrl());
				response.setSequenceId(masterService.getSequenceId());
				response.setIsActive(masterService.getIsActive());

				// time related
				response.setTimeActive(masterService.getIsResponseLock());
				response.setTimeValue(masterService.getTimeValue());
				response.setTimeUnit(masterService.getTimeUnit());

				response.setIsTransferEnabled(masterService.getIsTransferEnabled());
				response.setOpenCount(0L);
				response.setResolvedCount(0L);
				response.setIsEnableResponderNotificaions(community.getIsEnableResponderNotification());

				response.setIsSectionEnable(masterService.getIsSectionEnabled());
				response.setIsAIspecific(masterService.getIsAIspecific());
				response.setServiceInfo(masterService.getServiceInfo());
				response.setCommunityService(
						masterService.getCommunityService() != null ? masterService.getCommunityService()
								: Boolean.FALSE);

				response.setAudioURL(masterService.getAudioURL());
				response.setVisibleOnApp(masterService.getVisibleOnApp());
				response.setIsPopUpEnable(masterService.getIsPopUpEnable());

				// ✅ new fields
				response.setIsPopUpEnableForQues(masterService.getIsPopUpEnableForQues());
				response.setSpecialService(masterService.getSpecialService());
				response.setColourCode(masterService.getColourCode());

				getServiceByCommunityIdResponseList.add(response);
			}

		}

		return getServiceByCommunityIdResponseList;
	}

	@Override
	public List<GetServiceByIdResponse> getServiceById(GetServiceByIdRequest getServiceByIdRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside getServiceById method");

		try {

			List<MasterService> masterServiceList = masterServiceRepository
					.findByCommunityIdAndServiceIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							getServiceByIdRequest.getCommunityId(), getServiceByIdRequest.getServiceId());

			return getServiceByIdResponse(
					masterServiceList.stream().map(MasterService::getMasterServiceDTO).collect(Collectors.toList()));

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	
	private List<GetServiceByIdResponse> getServiceByIdResponse(List<MasterServiceDTO> masterServiceDTOList) {

		List<GetServiceByIdResponse> getServiceByIdResponseList = new LinkedList();

		for (MasterServiceDTO masterServiceDTO : masterServiceDTOList) {

			GetServiceByIdResponse getServiceByCommunityIdResponse =
			        new GetServiceByIdResponse(
			                masterServiceDTO.getServiceId(),
			                masterServiceDTO.getCommunityId(),
			                masterServiceDTO.getLanguageId(),
			                masterServiceDTO.getName(),
			                masterServiceDTO.getStatus(),
			                masterServiceDTO.getChannelType(),
			                masterServiceDTO.getLocation(),
			                masterServiceDTO.getDescription(),
			                masterServiceDTO.getIconUrl(),
			                masterServiceDTO.getSequenceId(),

			                masterServiceDTO.getIsTransferEnabled(),
			                masterServiceDTO.getIsSectionEnabled(),
			                masterServiceDTO.getIsAIspecific(),

			                masterServiceDTO.getServiceInfo() != null
			                        ? masterServiceDTO.getServiceInfo()
			                        : null,

			                masterServiceDTO.getCommunityService() != null
			                        ? masterServiceDTO.getCommunityService()
			                        : Boolean.FALSE,

			                masterServiceDTO.getIsMapLegendsDynamic() != null
			                        ? masterServiceDTO.getIsMapLegendsDynamic()
			                        : Boolean.FALSE,

			                masterServiceDTO.getMapLegendInfo(),

			                masterServiceDTO.getAudioURL(),

			                masterServiceDTO.getVisibleOnApp(),

			                masterServiceDTO.getIsPopUpEnable(),

			                masterServiceDTO.getIsPopUpEnableForQues(),
			                masterServiceDTO.getSpecialService(),
			                masterServiceDTO.getIconUrlMobile(),
			                masterServiceDTO.getColourCode(),
			                masterServiceDTO.getRegistrationInfoFilter(),
			                masterServiceDTO.getUserRegistrationFilterData()
			        );


			getServiceByIdResponseList.add(getServiceByCommunityIdResponse);

		}
		return getServiceByIdResponseList;
	}

	@Override
	public List<GetQuestionsByServiceResponse> getQuestionsByServiceId(
			GetQuestionsByServiceRequest getQuestionsByServiceRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside getQuestionsByServiceId method");

		try {
			List<ServiceQuestions> serviceQuestionsList = new ArrayList<ServiceQuestions>();

				serviceQuestionsList = serviceQuestionsRepository.findByCommunityIdAndServiceIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(getQuestionsByServiceRequest.getCommunityId(), getQuestionsByServiceRequest.getServiceId(),getQuestionsByServiceRequest.getLanguageId());
			
//			return getServiceQuestionnaire(serviceQuestionsList.stream().map(ServiceQuestions::getServiceQuestionsDTO)
//					.collect(Collectors.toList()));
				
				return getServiceQuestionnaire(serviceQuestionsList.stream()
				        .map(ServiceQuestions::getServiceQuestionsDTO)
				        .collect(Collectors.toList()),
				        getQuestionsByServiceRequest.getSelectedOption());

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetQuestionsByServiceResponse> getServiceQuestionnaire(
			List<ServiceQuestionsDTO> serviceQuestionsDTOList ,    String selectedOption) {

		List<GetQuestionsByServiceResponse> getQuestionsByServiceResponseList = new LinkedList<GetQuestionsByServiceResponse>();

		for (ServiceQuestionsDTO serviceQuestionsDTO : serviceQuestionsDTOList) {

			List<ServiceQuestionnaireResponse> serviceQuestionnaireResponseList = new LinkedList<ServiceQuestionnaireResponse>();

			List<ServiceDependentQuestions> serviceDependentQuestions = getDependentQuestionsByServiceQuestionId(serviceQuestionsDTO);

			List<DependentQuestionsResponse> serviceDependentQuestionsResponse = new LinkedList<DependentQuestionsResponse>();

			for (ServiceDependentQuestions dependentQuestion : serviceDependentQuestions) {

//				if (dependentQuestion.getDependentSubQuestionId() == null
//						|| (dependentQuestion.getDependentSubQuestionId() != null
//								&& dependentQuestion.getDependentSubQuestionId().intValue() == 0)) {

				Boolean isTopLevelQuestion = dependentQuestion.getDependentSubQuestionId() == null
				        || dependentQuestion.getDependentSubQuestionId().intValue() == 0;
 
				if (!isTopLevelQuestion) {
				    continue;
				}
 
				JSONArray dependentTriggerOptions = dependentQuestion.getSelectedOption();
				if (selectedOption != null && !selectedOption.isEmpty()
				        && dependentTriggerOptions != null && !dependentTriggerOptions.isEmpty()) {
				    if (!dependentTriggerOptions.contains(selectedOption)) {
				        continue; // skip wrong branch
				    }
				}
				
					/*
					 * DependentQuestionsResponse dependentQuestionsResponse = new
					 * DependentQuestionsResponse( dependentQuestion.getId(),
					 * dependentQuestion.getQuestionId(), dependentQuestion.getLanguageId(),
					 * dependentQuestion.getSubQuestionId(),
					 * dependentQuestion.getDependentSubQuestionId(), dependentQuestion.getTitle(),
					 * dependentQuestion.getSelectedOption(), dependentQuestion.getQuestion(),
					 * dependentQuestion.getType(),
					 * dependentQuestion.getOptionMap(),dependentQuestion.getOptionLabelMap() !=
					 * null ? dependentQuestion.getOptionLabelMap() : null,
					 * dependentQuestion.getIsMandatory(), null, dependentQuestion.getSequenceId(),
					 * dependentQuestion.getIsActive());
					 */
					
					// Filter dependent optionMap based on hiddenOptions
					Map<String, String> depOptionMap = dependentQuestion.getOptionMap();
					Map<String, Boolean> depHiddenOptions = dependentQuestion.getHiddenOptions();

					if (depHiddenOptions != null && !depHiddenOptions.isEmpty()) {
						depOptionMap = depOptionMap.entrySet().stream()
//					        .filter(entry -> !Boolean.TRUE.equals(depHiddenOptions.get(entry.getKey())))
						        .filter(entry -> {
						            String key = entry.getKey();
						            Boolean hidden = depHiddenOptions.containsKey(key)
						                    ? depHiddenOptions.get(key)                                   // "option_1" style
						                    : depHiddenOptions.get(key.replace("option_", ""));          // "1" style
						            return !Boolean.TRUE.equals(hidden);
						        })
				
					        .collect(Collectors.toMap(
					            Map.Entry::getKey,
					            Map.Entry::getValue,
					            (e1, e2) -> e1,
					            LinkedHashMap::new
					        ));
					}
					
					DependentQuestionsResponse dependentQuestionsResponse = new DependentQuestionsResponse();
					dependentQuestionsResponse.setId(dependentQuestion.getId());
					dependentQuestionsResponse.setQuestionId(dependentQuestion.getQuestionId());
					dependentQuestionsResponse.setLanguageId(dependentQuestion.getLanguageId());
					dependentQuestionsResponse.setSubQuestionId(dependentQuestion.getSubQuestionId());
					dependentQuestionsResponse.setDependentQuestionId(dependentQuestion.getDependentSubQuestionId());
					dependentQuestionsResponse.setTitle( dependentQuestion.getTitle());
					dependentQuestionsResponse.setSelectedOption(dependentQuestion.getSelectedOption());
					dependentQuestionsResponse.setQuestion(dependentQuestion.getQuestion());
					dependentQuestionsResponse.setType(dependentQuestion.getType());
					//dependentQuestionsResponse.setOptionMap(dependentQuestion.getOptionMap());
					dependentQuestionsResponse.setOptionMap(depOptionMap);
					//dependentQuestionsResponse.setHiddenOptions(dependentQuestion.getHiddenOptions());
					dependentQuestionsResponse.setHiddenOptions(depHiddenOptions);
					dependentQuestionsResponse.setOptionLabelMap(dependentQuestion.getOptionLabelMap() != null ? dependentQuestion.getOptionLabelMap() : null);
					dependentQuestionsResponse.setIsMandatory(dependentQuestion.getIsMandatory());
					dependentQuestionsResponse.setDependentQuestionsList(null);
					dependentQuestionsResponse.setSequenceId(dependentQuestion.getSequenceId());
					dependentQuestionsResponse.setIsActive(dependentQuestion.getIsActive());
					dependentQuestionsResponse.setServiceId(serviceQuestionsDTO.getServiceId()!=null?serviceQuestionsDTO.getServiceId():null);
					dependentQuestionsResponse.setImageTags(dependentQuestion.getImageTags()!=null?dependentQuestion.getImageTags():null);
					dependentQuestionsResponse.setAudioURL(dependentQuestion.getAudioURL()!=null ? dependentQuestion.getAudioURL():null);
					dependentQuestionsResponse.setCommonIdentifier(dependentQuestion.getCommonIdentifier()!=null?dependentQuestion.getCommonIdentifier():null);
					dependentQuestionsResponse.setIconUrlMobile(dependentQuestion.getIconUrlMobile());
					dependentQuestionsResponse.setColourCode(dependentQuestion.getColourCode());

					if (serviceDependentQuestionsRepository.existsByQuestionIdAndDependentSubQuestionIdAndLanguageIdAndIsActiveIsTrue(
							serviceQuestionsDTO.getServiceQuestionId(), dependentQuestionsResponse.getSubQuestionId(),
							serviceQuestionsDTO.getLanguageId())) {
						dependentQuestionsResponse = getChildSubQuestions(serviceQuestionsDTO,
								dependentQuestionsResponse,true);
					}
					serviceDependentQuestionsResponse.add(dependentQuestionsResponse);

			//	}

			}
			
			
			// Filter service  question optionMap based on hiddenOptions
			Map<String, String> optionMap = serviceQuestionsDTO.getOptionMap();
			Map<String, Boolean> hiddenOptions = serviceQuestionsDTO.getHiddenOptions();

			if (hiddenOptions != null && !hiddenOptions.isEmpty()) {
				optionMap = optionMap.entrySet().stream()
//			        .filter(entry -> !Boolean.TRUE.equals(hiddenOptions.get(entry.getKey())))
				        .filter(entry -> {
				            String key = entry.getKey();
				            Boolean hidden = hiddenOptions.containsKey(key)
				                    ? hiddenOptions.get(key)                                   // "option_1" style
				                    : hiddenOptions.get(key.replace("option_", ""));          // "1" style
				            return !Boolean.TRUE.equals(hidden);
				        })

			        .collect(Collectors.toMap(
			            Map.Entry::getKey,
			            Map.Entry::getValue,
			            (e1, e2) -> e1,
			            LinkedHashMap::new
			        ));
			}

			ServiceQuestionnaireResponse questionnaireResponse = new ServiceQuestionnaireResponse(
					serviceQuestionsDTO.getServiceQuestionId(), serviceQuestionsDTO.getTitle(),
					serviceQuestionsDTO.getDescription(), serviceQuestionsDTO.getQuestion(),
					serviceQuestionsDTO.getType(),
					optionMap,
					//serviceQuestionsDTO.getOptionMap(),
					hiddenOptions,
					//serviceQuestionsDTO.getHiddenOptions(), 
					
					serviceQuestionsDTO.getOptionLabelMap() != null ? serviceQuestionsDTO.getOptionLabelMap() : null,
					serviceQuestionsDTO.getIsMandatory(), serviceQuestionsDTO.getIsActive(),
					serviceQuestionsDTO.getSequenceId(), serviceQuestionsDTO.getDependentQuestions(),
					serviceQuestionsDTO.getDependentOptions(), serviceDependentQuestionsResponse,
					serviceQuestionsDTO.getCommonIdentifier() != null ? serviceQuestionsDTO.getCommonIdentifier() : null,serviceQuestionsDTO.getImageTags(),serviceQuestionsDTO.getAudioURL(),serviceQuestionsDTO.getIconUrlMobile(),serviceQuestionsDTO.getColourCode()  , serviceQuestionsDTO.getIsVisibleforApp());			
			questionnaireResponse.setServiceId(serviceQuestionsDTO.getServiceId()!=null?serviceQuestionsDTO.getServiceId():null);
			
			serviceQuestionnaireResponseList.add(questionnaireResponse);

			GetQuestionsByServiceResponse getQuestionsByServiceResponse = new GetQuestionsByServiceResponse(
					serviceQuestionsDTO.getCommunityId(), serviceQuestionsDTO.getServiceId(),
					serviceQuestionsDTO.getLanguageId(),serviceQuestionsDTO.getSectionId() != null ? serviceQuestionsDTO.getSectionId() : null , serviceQuestionnaireResponseList);
			
			if(masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(serviceQuestionsDTO.getCommunityId(),serviceQuestionsDTO.getServiceId(),serviceQuestionsDTO.getLanguageId())!=null) {
				getQuestionsByServiceResponse.setServiceName(masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(serviceQuestionsDTO.getCommunityId(),serviceQuestionsDTO.getServiceId(),serviceQuestionsDTO.getLanguageId()).getName());
			}
			getQuestionsByServiceResponseList.add(getQuestionsByServiceResponse);

		}
		return getQuestionsByServiceResponseList;
	}

	private DependentQuestionsResponse getChildSubQuestions(ServiceQuestionsDTO serviceQuestionsDTO,
			DependentQuestionsResponse dependentQuestionsResponse,boolean mobileFlag) {

		List<DependentQuestionsResponse> childResponseList = new ArrayList<DependentQuestionsResponse>();

		if (serviceDependentQuestionsRepository.existsByQuestionIdAndDependentSubQuestionIdAndLanguageId(
				serviceQuestionsDTO.getServiceQuestionId(), dependentQuestionsResponse.getSubQuestionId(),
				serviceQuestionsDTO.getLanguageId())) {
			List<ServiceDependentQuestions> childQuestionList = new LinkedList<>();
			if(mobileFlag)
			{
				childQuestionList = serviceDependentQuestionsRepository
						.findByQuestionIdAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
								serviceQuestionsDTO.getServiceQuestionId(), serviceQuestionsDTO.getLanguageId(),
								dependentQuestionsResponse.getSubQuestionId());
			}
			else {
			childQuestionList = serviceDependentQuestionsRepository
					.findByQuestionIdAndLanguageIdAndDependentSubQuestionIdOrderBySequenceIdAsc(
							serviceQuestionsDTO.getServiceQuestionId(), serviceQuestionsDTO.getLanguageId(),
							dependentQuestionsResponse.getSubQuestionId());
			}
			for (ServiceDependentQuestions childQuestion : childQuestionList) {

				/*
				 * DependentQuestionsResponse questionsResponse = new
				 * DependentQuestionsResponse( childQuestion.getId(),
				 * childQuestion.getQuestionId(), serviceQuestionsDTO.getLanguageId(),
				 * childQuestion.getSubQuestionId() != null ? childQuestion.getSubQuestionId() :
				 * 0l, childQuestion.getDependentSubQuestionId() != null ?
				 * childQuestion.getDependentSubQuestionId() : 0l, childQuestion.getTitle(),
				 * childQuestion.getSelectedOption(), childQuestion.getQuestion(),
				 * childQuestion.getType(),
				 * childQuestion.getOptionMap(),childQuestion.getOptionLabelMap() != null ?
				 * childQuestion.getOptionLabelMap() : null, childQuestion.getIsMandatory(),
				 * null, childQuestion.getSequenceId(), childQuestion.getIsActive());
				 */
				
				Map<String, String> optionMap = childQuestion.getOptionMap();
				Map<String, Boolean> hiddenOptions = childQuestion.getHiddenOptions();

				if (hiddenOptions != null && !hiddenOptions.isEmpty()) {
					optionMap = optionMap.entrySet().stream()
//				        .filter(entry -> !Boolean.TRUE.equals(hiddenOptions.get(entry.getKey())))
					        .filter(entry -> {
					            String key = entry.getKey();
					            Boolean hidden = hiddenOptions.containsKey(key)
					                    ? hiddenOptions.get(key)                                   // "option_1" style
					                    : hiddenOptions.get(key.replace("option_", ""));          // "1" style
					            return !Boolean.TRUE.equals(hidden);
					        })
				        .collect(Collectors.toMap(
				            Map.Entry::getKey,
				            Map.Entry::getValue,
				            (e1, e2) -> e1,
				            LinkedHashMap::new
				        ));
				}

				
				DependentQuestionsResponse questionsResponse = new DependentQuestionsResponse();
				questionsResponse.setId(childQuestion.getId());
				questionsResponse.setQuestionId(childQuestion.getQuestionId());
				questionsResponse.setLanguageId(childQuestion.getLanguageId());
				questionsResponse.setSubQuestionId(childQuestion.getSubQuestionId()!=null?childQuestion.getSubQuestionId():0l);
				questionsResponse.setDependentQuestionId(childQuestion.getDependentSubQuestionId()!=null?childQuestion.getDependentSubQuestionId():0l);
				questionsResponse.setTitle( childQuestion.getTitle());
				questionsResponse.setSelectedOption(childQuestion.getSelectedOption());
				questionsResponse.setQuestion(childQuestion.getQuestion());
				questionsResponse.setType(childQuestion.getType());
				//questionsResponse.setOptionMap(childQuestion.getOptionMap());
				questionsResponse.setOptionMap(optionMap);
				//questionsResponse.setHiddenOptions(childQuestion.getHiddenOptions());
				questionsResponse.setHiddenOptions(hiddenOptions);
				questionsResponse.setOptionLabelMap(childQuestion.getOptionLabelMap() != null ? childQuestion.getOptionLabelMap() : null);
				questionsResponse.setIsMandatory(childQuestion.getIsMandatory());
				questionsResponse.setDependentQuestionsList(null);
				questionsResponse.setSequenceId(childQuestion.getSequenceId());
				questionsResponse.setIsActive(childQuestion.getIsActive());		
				dependentQuestionsResponse.setServiceId(serviceQuestionsDTO.getServiceId()!=null?serviceQuestionsDTO.getServiceId():null);
				questionsResponse.setCommonIdentifier(childQuestion.getCommonIdentifier() != null ? childQuestion.getCommonIdentifier() : null);
				questionsResponse.setIconUrlMobile(childQuestion.getIconUrlMobile());
				questionsResponse.setColourCode(childQuestion.getColourCode());
				questionsResponse.setIsVisibleforApp(childQuestion.getIsVisibleforApp());
				
				boolean condition = childQuestion.getSubQuestionId() !=null && !(childQuestion.getSubQuestionId()==0L) && serviceDependentQuestionsRepository.existsByQuestionIdAndDependentSubQuestionIdAndLanguageId(
						serviceQuestionsDTO.getServiceQuestionId(), childQuestion.getSubQuestionId(),
						serviceQuestionsDTO.getLanguageId());
				if(condition) {
questionsResponse = getChildSubQuestions(serviceQuestionsDTO, questionsResponse,false);
}

				childResponseList.add(questionsResponse);
			}
		}
		dependentQuestionsResponse.setDependentQuestionsList(childResponseList);

		return dependentQuestionsResponse;
	}

	private List<ServiceDependentQuestions> getDependentQuestionsByServiceQuestionId(
			ServiceQuestionsDTO serviceQuestionsDTO) {

		List<ServiceDependentQuestions> serviceDependentQuestions = new LinkedList<ServiceDependentQuestions>();

		Query query = new Query(Criteria.where("questionId").is(serviceQuestionsDTO.getServiceQuestionId()))
				.addCriteria(Criteria.where("languageId").is(serviceQuestionsDTO.getLanguageId()))
				.addCriteria(Criteria.where("isActive").is(true));
		query.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
		
		
		serviceDependentQuestions = mongoTemplate.find(query,ServiceDependentQuestions.class);
//		serviceDependentQuestions = serviceDependentQuestionsRepository
//				.findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(serviceQuestionsDTO.getServiceQuestionId(),
//						serviceQuestionsDTO.getLanguageId());

		return serviceDependentQuestions;
	}

	@Override
	public List<GetServiceQuestionsByIdResponse> getServiceQuestionsById(
			GetServiceQuestionsByIdRequest getServiceQuestionsByIdRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside getServiceQuestionsById method");

		try {
			List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
					.findByServiceIdAndServiceQuestionIdAndIsActiveIsTrueOrderBySequenceIdAsc(
							getServiceQuestionsByIdRequest.getServiceId(),
							getServiceQuestionsByIdRequest.getQuestionId());

			return getServiceQuestionsByIdResponse(serviceQuestionsList.stream()
					.map(ServiceQuestions::getServiceQuestionsDTO).collect(Collectors.toList()));

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetServiceQuestionsByIdResponse> getServiceQuestionsByIdResponse(
			List<ServiceQuestionsDTO> serviceQuestionsDTOList) {

		List<GetServiceQuestionsByIdResponse> getServiceQuestionsByIdResponseList = new LinkedList();

		for (ServiceQuestionsDTO serviceQuestionsDTO : serviceQuestionsDTOList) {

			List<ServiceDependentQuestions> serviceDependentQuestions = getDependentQuestionsByServiceQuestionId(
					serviceQuestionsDTO);

			List<DependentQuestionsResponse> serviceDependentQuestionsResponse = new LinkedList();

			for (ServiceDependentQuestions dependentQuestion : serviceDependentQuestions) {

				if (dependentQuestion.getDependentSubQuestionId() == null
						|| (dependentQuestion.getDependentSubQuestionId() != null
								&& dependentQuestion.getDependentSubQuestionId().intValue() == 0)) {

					/*
					 * DependentQuestionsResponse dependentQuestionsResponse = new
					 * DependentQuestionsResponse( dependentQuestion.getId(),
					 * dependentQuestion.getQuestionId(), dependentQuestion.getLanguageId(),
					 * dependentQuestion.getSubQuestionId(),
					 * dependentQuestion.getDependentSubQuestionId(), dependentQuestion.getTitle(),
					 * dependentQuestion.getSelectedOption(), dependentQuestion.getQuestion(),
					 * dependentQuestion.getType(), dependentQuestion.getOptionMap(),
					 * dependentQuestion.getIsMandatory(), null, dependentQuestion.getSequenceId(),
					 * dependentQuestion.getIsActive());
					 */
					
					DependentQuestionsResponse dependentQuestionsResponse = new DependentQuestionsResponse();
					dependentQuestionsResponse.setId(dependentQuestion.getId());
					dependentQuestionsResponse.setQuestionId(dependentQuestion.getQuestionId());
					dependentQuestionsResponse.setLanguageId(dependentQuestion.getLanguageId());
					dependentQuestionsResponse.setSubQuestionId(dependentQuestion.getSubQuestionId());
					dependentQuestionsResponse.setDependentQuestionId(dependentQuestion.getDependentSubQuestionId());
					dependentQuestionsResponse.setTitle( dependentQuestion.getTitle());
					dependentQuestionsResponse.setSelectedOption(dependentQuestion.getSelectedOption());
					dependentQuestionsResponse.setQuestion(dependentQuestion.getQuestion());
					dependentQuestionsResponse.setType(dependentQuestion.getType());
					dependentQuestionsResponse.setOptionMap(dependentQuestion.getOptionMap());
					dependentQuestionsResponse.setHiddenOptions(dependentQuestion.getHiddenOptions());
					dependentQuestionsResponse.setIsMandatory(dependentQuestion.getIsMandatory());
					dependentQuestionsResponse.setDependentQuestionsList(null);
					dependentQuestionsResponse.setSequenceId(dependentQuestion.getSequenceId());
					dependentQuestionsResponse.setIsActive(dependentQuestion.getIsActive());
					dependentQuestionsResponse.setIconUrlMobile(dependentQuestion.getIconUrlMobile());
					dependentQuestionsResponse.setColourCode(dependentQuestion.getColourCode());
					dependentQuestionsResponse.setIsVisibleforApp(dependentQuestion.getIsVisibleforApp());
					if (serviceDependentQuestionsRepository.existsByQuestionIdAndDependentSubQuestionIdAndLanguageId(
							serviceQuestionsDTO.getServiceQuestionId(), dependentQuestionsResponse.getSubQuestionId(),
							serviceQuestionsDTO.getLanguageId())) {
					dependentQuestionsResponse = getChildSubQuestions(serviceQuestionsDTO, dependentQuestionsResponse,false);
				}
					serviceDependentQuestionsResponse.add(dependentQuestionsResponse);

				}
			}

			GetServiceQuestionsByIdResponse getServiceQuestionsByIdResponse = new GetServiceQuestionsByIdResponse(
					serviceQuestionsDTO.getServiceQuestionId(), serviceQuestionsDTO.getLanguageId(),
					serviceQuestionsDTO.getTitle(), serviceQuestionsDTO.getDescription(),
					serviceQuestionsDTO.getQuestion(), serviceQuestionsDTO.getType(),
					serviceQuestionsDTO.getOptionMap(),serviceQuestionsDTO.getHiddenOptions(), serviceQuestionsDTO.getIsMandatory(),
					serviceQuestionsDTO.getSequenceId(), serviceDependentQuestionsResponse,
					serviceQuestionsDTO.getIconUrlMobile(), serviceQuestionsDTO.getColourCode(), serviceQuestionsDTO.getIsVisibleforApp() );

			getServiceQuestionsByIdResponseList.add(getServiceQuestionsByIdResponse);
		}

		return getServiceQuestionsByIdResponseList;
	}

	@Override
	public String deleteService(DeleteServiceRequest deleteServiceRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside deleteService method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields
			if (Objects.nonNull(deleteServiceRequest.getLanguageId())) {

				if (masterServiceRepository.existsByCommunityIdAndServiceIdAndLanguageId(
						deleteServiceRequest.getCommunityId(), deleteServiceRequest.getServiceId(),
						deleteServiceRequest.getLanguageId())) {

					MasterService masterService = masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(
							deleteServiceRequest.getCommunityId(), deleteServiceRequest.getServiceId(),
							deleteServiceRequest.getLanguageId());
					masterService.setIsActive(deleteServiceRequest.getIsActive());
					masterDataService.save(masterService);

					deleteServiceQuestionsByServiceIdAndLanguageId(masterService.getServiceId(),
							masterService.getLanguageId(), deleteServiceRequest.getIsActive());
					uniqueLanguageIds.add(deleteServiceRequest.getLanguageId());
					
					boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
							deleteServiceRequest.getCommunityId(),deleteServiceRequest.getServiceId(),deleteServiceRequest.getLanguageId());
					
					if(checkServiceIndicatorData)
						deleteServiceData(deleteServiceRequest.getCommunityId(),deleteServiceRequest.getServiceId(),
								deleteServiceRequest.getLanguageId(),deleteServiceRequest.getIsActive());

				} else
					throw new NotFoundException(ErrorMessages.SERVICE_NOT_FOUND);

			} else {

				if (masterServiceRepository.existsByCommunityIdAndServiceId(deleteServiceRequest.getCommunityId(),
						deleteServiceRequest.getServiceId())) {

					List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndServiceId(
							deleteServiceRequest.getCommunityId(), deleteServiceRequest.getServiceId());

					for (MasterService masterService : masterServiceList) {
						masterService.setIsActive(deleteServiceRequest.getIsActive());
						masterDataService.save(masterService);
						deleteServiceQuestionsByServiceId(masterService.getServiceId(),
								deleteServiceRequest.getIsActive());

						if (!uniqueLanguageIds.contains(masterService.getLanguageId()))
							uniqueLanguageIds.add(masterService.getLanguageId());
						
						boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceId(
								deleteServiceRequest.getCommunityId(),deleteServiceRequest.getServiceId());
						
						if(checkServiceIndicatorData)
							deleteServiceData(deleteServiceRequest.getCommunityId(),deleteServiceRequest.getServiceId(),
									deleteServiceRequest.getLanguageId(),deleteServiceRequest.getIsActive());
						
						
					}

				} else
					throw new NotFoundException(ErrorMessages.SERVICE_NOT_FOUND);

			}

			deleteCasesForServiceByCommunityIdAndServiceId(deleteServiceRequest.getCommunityId(),
					deleteServiceRequest.getServiceId(), deleteServiceRequest.getIsActive());

			// cacheServicesByCommunityId(deleteServiceRequest.getCommunityId(),
			// uniqueLanguageIds);
			// cacheServicesById(deleteServiceRequest.getCommunityId(),
			// deleteServiceRequest.getServiceId());
			redisKeyUtils.deleteDataFromCache(deleteServiceRequest.getCommunityId(), RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
			redisKeyUtils.deleteDataFromCache(deleteServiceRequest.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return AppMessages.MSG_SERVICE_DELETED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void deleteCasesForServiceByCommunityIdAndServiceId(String communityId, Long serviceId, Boolean isActive) {

		if (analyticCaseSetServiceRepository.existsByCommunityIdAndServiceId(communityId, serviceId)) {
			List<AnalyticCaseSetService> analyticCaseSetServiceList = analyticCaseSetServiceRepository
					.findByCommunityIdAndServiceId(communityId, serviceId);

			for (AnalyticCaseSetService analyticCaseSetService : analyticCaseSetServiceList) {
				analyticCaseSetService.setIsActive(isActive);
			}
			analyticCaseSetServiceRepository.saveAll(analyticCaseSetServiceList);
		}

		if (analyticCaseSetServiceQuestionAnswersRepostiory.existsByCommunityIdAndServiceId(communityId, serviceId)) {
			List<AnalyticCaseSetServiceQuestionAnswers> analyticCaseSetServiceQuestionAnswersList = analyticCaseSetServiceQuestionAnswersRepostiory
					.findByCommunityIdAndServiceId(communityId, serviceId);

			for (AnalyticCaseSetServiceQuestionAnswers analyticCaseSetServiceQuestionAnswers : analyticCaseSetServiceQuestionAnswersList) {
				analyticCaseSetServiceQuestionAnswers.setIsActive(isActive);
			}
			analyticCaseSetServiceQuestionAnswersRepostiory.saveAll(analyticCaseSetServiceQuestionAnswersList);
		}

		if (caseSetServiceRepository.existsByCommunityIdAndServiceId(communityId, serviceId)) {
			List<CaseSetForService> caseSetForServiceList = caseSetServiceRepository
					.findByCommunityIdAndServiceId(communityId, serviceId);

			for (CaseSetForService caseSetForService : caseSetForServiceList) {
				caseSetForService.setIsActive(isActive);
			}
			caseSetService.saveAll(caseSetForServiceList);
		}

	}

	private void deleteServiceQuestionsByServiceId(Long serviceId, Boolean isActive) {

		if (serviceQuestionsRepository.existsByServiceId(serviceId)) {
			List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository.findByServiceId(serviceId);

			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields
			for (ServiceQuestions serviceQuestions : serviceQuestionsList) {
				serviceQuestions.setIsActive(isActive);
				serviceQuestionsRepository.save(serviceQuestions);
				
				boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
						serviceQuestions.getCommunityId(),serviceQuestions.getServiceId(),serviceQuestions.getLanguageId());
				
				if(checkServiceIndicatorData)
					deleteServiceIndicatorQuestionData(serviceQuestions);
				
				deleteDependentQuestionByQuestionId(serviceQuestions.getServiceQuestionId(),serviceQuestions.getServiceId(), isActive);

				if (!uniqueLanguageIds.contains(serviceQuestions.getLanguageId()))
					uniqueLanguageIds.add(serviceQuestions.getLanguageId());
			}
		}
	}

	private void deleteDependentQuestionByQuestionId(Long serviceQuestionId,Long serviceId, Boolean isActive) {

		if (serviceDependentQuestionsRepository.existsByQuestionId(serviceQuestionId)) {
			List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository
					.findByQuestionId(serviceQuestionId);
			// TODO: Need to Update UpdatedBy Fields
			for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionsList) {
				serviceDependentQuestions.setIsActive(isActive);
				serviceDependentQuestionsRepository.save(serviceDependentQuestions);
				
				boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
						serviceDependentQuestions.getCommunityId(),serviceId,serviceDependentQuestions.getLanguageId());
				
				if(checkServiceIndicatorData)
					deleteServiceIndicatorDependentQuestionData(serviceDependentQuestions.getCommunityId(),serviceId,
							serviceDependentQuestions.getLanguageId(),serviceDependentQuestions.getId(),serviceDependentQuestions.getIsActive());
				
			}
		}
	}

	private void deleteServiceQuestionsByServiceIdAndLanguageId(Long serviceId, Long languageId, Boolean isActive) {

		if (serviceQuestionsRepository.existsByServiceIdAndLanguageId(serviceId, languageId)) {
			List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
					.findByServiceIdAndLanguageId(serviceId, languageId);

			List<Long> uniqueLanguageIds = new ArrayList<>();
			uniqueLanguageIds.add(languageId);

			// TODO: Need to Update UpdatedBy Fields
			for (ServiceQuestions serviceQuestions : serviceQuestionsList) {
				serviceQuestions.setIsActive(isActive);
				serviceQuestionsRepository.save(serviceQuestions);
				
				boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
						serviceQuestions.getCommunityId(),serviceQuestions.getServiceId(),languageId);
				
				if(checkServiceIndicatorData)
					deleteServiceIndicatorQuestionData(serviceQuestions);
				
				deleteDependentQuestionByQuestionIdAndLanguageId(serviceQuestions.getServiceQuestionId(),
						serviceQuestions.getLanguageId(), isActive,serviceQuestions.getServiceId());
			}
		}
	}

	private void deleteDependentQuestionByQuestionIdAndLanguageId(Long questionId, Long languageId, Boolean isActive,Long serviceId) {

		if (serviceDependentQuestionsRepository.existsByQuestionIdAndLanguageId(questionId, languageId)) {
			List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository
					.findByQuestionIdAndLanguageId(questionId, languageId);
			// TODO: Need to Update UpdatedBy Fields
			for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionsList) {
				serviceDependentQuestions.setIsActive(isActive);
				serviceDependentQuestionsRepository.save(serviceDependentQuestions);
				boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
						serviceDependentQuestions.getCommunityId(),serviceId,serviceDependentQuestions.getLanguageId());
				
				if(checkServiceIndicatorData)
					deleteServiceIndicatorDependentQuestionData(serviceDependentQuestions.getCommunityId(),serviceId,
							serviceDependentQuestions.getLanguageId(),serviceDependentQuestions.getId(),serviceDependentQuestions.getIsActive());
			}
		}
	}

	@Override
	public String deleteServiceQuestion(DeleteServiceQuestionRequest deleteServiceQuestionRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside deleteServiceQuestion method");

		try {
			List<Long> uniqueLanguageIds = new ArrayList<>();

			// TODO: Need to Update UpdatedBy Fields

			if (Objects.nonNull(deleteServiceQuestionRequest.getLanguageId())) {

				if (serviceQuestionsRepository.existsByServiceIdAndServiceQuestionIdAndLanguageId(
						deleteServiceQuestionRequest.getServiceId(), deleteServiceQuestionRequest.getQuestionId(),
						deleteServiceQuestionRequest.getLanguageId())) {
					ServiceQuestions serviceQuestions = serviceQuestionsRepository
							.findByServiceIdAndServiceQuestionIdAndLanguageId(
									deleteServiceQuestionRequest.getServiceId(),
									deleteServiceQuestionRequest.getQuestionId(),
									deleteServiceQuestionRequest.getLanguageId());
					serviceQuestions.setIsActive(deleteServiceQuestionRequest.getIsActive());
					serviceQuestionsRepository.save(serviceQuestions);
					deleteDependentQuestionByQuestionIdAndLanguageId(serviceQuestions.getServiceQuestionId(),
							serviceQuestions.getLanguageId(), deleteServiceQuestionRequest.getIsActive(),deleteServiceQuestionRequest.getServiceId());

					
					boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
							serviceQuestions.getCommunityId(),deleteServiceQuestionRequest.getServiceId(),serviceQuestions.getLanguageId());
					
					if(checkServiceIndicatorData)
						deleteServiceIndicatorQuestionData(serviceQuestions);
					
					uniqueLanguageIds.add(deleteServiceQuestionRequest.getLanguageId());
				} else
					throw new NotFoundException(ErrorMessages.SERVICE_QUESTION_NOT_FOUND);

			} else {

				if (serviceQuestionsRepository.existsByServiceIdAndServiceQuestionId(
						deleteServiceQuestionRequest.getServiceId(), deleteServiceQuestionRequest.getQuestionId())) {

					List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
							.findByServiceIdAndServiceQuestionId(deleteServiceQuestionRequest.getServiceId(),
									deleteServiceQuestionRequest.getQuestionId());

					for (ServiceQuestions serviceQuestions : serviceQuestionsList) {
						serviceQuestions.setIsActive(deleteServiceQuestionRequest.getIsActive());
						serviceQuestionsRepository.save(serviceQuestions);
						deleteDependentQuestionByQuestionId(serviceQuestions.getServiceQuestionId(),deleteServiceQuestionRequest.getServiceId(),
								deleteServiceQuestionRequest.getIsActive());
						
						boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
								serviceQuestions.getCommunityId(),deleteServiceQuestionRequest.getServiceId(),serviceQuestions.getLanguageId());
						
						if(checkServiceIndicatorData)
							deleteServiceIndicatorQuestionData(serviceQuestions);

						if (!uniqueLanguageIds.contains(serviceQuestions.getLanguageId()))
							uniqueLanguageIds.add(serviceQuestions.getLanguageId());
					}
				} else
					throw new NotFoundException(ErrorMessages.SERVICE_QUESTION_NOT_FOUND);
			}

			return AppMessages.MSG_SERVICE_QUESTION_DELETED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String deleteServiceDependentQuestion(DeleteServiceDependentQuestionRequest deleteServiceDependentQuestionRequest, UserDTO userDTO) {
		logger.info("GetInvolvedServiceImpl - Inside deleteServiceDependentQuestion method");
		try {
			// TODO: Need to Update UpdatedBy Fields
			if (deleteServiceDependentQuestionRequest.getLanguageId() != null) {
				ServiceDependentQuestions serviceDependentQuestions = serviceDependentQuestionsRepository
						.findByQuestionIdAndLanguageIdAndSubQuestionId(
								deleteServiceDependentQuestionRequest.getQuestionId(),
								deleteServiceDependentQuestionRequest.getLanguageId(),
								deleteServiceDependentQuestionRequest.getSubQuestionId());
				serviceDependentQuestions.setIsActive(deleteServiceDependentQuestionRequest.getIsActive());
				serviceDependentQuestionsRepository.save(serviceDependentQuestions);
				
				boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
						serviceDependentQuestions.getCommunityId(),deleteServiceDependentQuestionRequest.getServiceId(),serviceDependentQuestions.getLanguageId());
				
				if(checkServiceIndicatorData)
					deleteServiceIndicatorDependentQuestionData(serviceDependentQuestions.getCommunityId(),deleteServiceDependentQuestionRequest.getServiceId(),
							serviceDependentQuestions.getLanguageId(),serviceDependentQuestions.getId(),deleteServiceDependentQuestionRequest.getIsActive());
			} else {
				List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository
						.findByQuestionIdAndSubQuestionId(deleteServiceDependentQuestionRequest.getQuestionId(),
								deleteServiceDependentQuestionRequest.getSubQuestionId());

				List<ServiceDependentQuestions> tempList = new ArrayList<ServiceDependentQuestions>();
				for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionsList) {
					serviceDependentQuestions.setIsActive(deleteServiceDependentQuestionRequest.getIsActive());
					tempList.add(serviceDependentQuestions);
					
					boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
							serviceDependentQuestions.getCommunityId(),deleteServiceDependentQuestionRequest.getServiceId(),serviceDependentQuestions.getLanguageId());
					
					if(checkServiceIndicatorData)
						deleteServiceIndicatorDependentQuestionData(serviceDependentQuestions.getCommunityId(),deleteServiceDependentQuestionRequest.getServiceId(),
								serviceDependentQuestions.getLanguageId(),serviceDependentQuestions.getId(),deleteServiceDependentQuestionRequest.getIsActive());
				}
				serviceDependentQuestionsRepository.saveAll(tempList);
			}
			return AppMessages.MSG_SERVICE_DEPENDENT_QUESTION_DELETED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String setConfiguarationForService(
			@Valid SetConfiguarationForServiceRequest setConfiguarationForServiceRequest, UserDTO userDTO) {
		logger.info("GetInvolvedServiceImpl - Inside setConfiguarationForService method");

		try {

			MasterService masterService = new MasterService();

			// TODO: Need to Update CreatedBy & UpdatedBy Fields

			for (int i = 0; i < setConfiguarationForServiceRequest.getServiceIds().size(); i++) {

				if (setConfiguarationForServiceRequest.getLanguageId() != null) {
					masterService = masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(
							setConfiguarationForServiceRequest.getCommunityId(),
							setConfiguarationForServiceRequest.getServiceIds().get(i),
							setConfiguarationForServiceRequest.getLanguageId());
					masterService.setIsResponseLock(setConfiguarationForServiceRequest.getIsResponseLock());
					masterService.setTimeValue(setConfiguarationForServiceRequest.getTimeValue());
					masterService.setTimeUnit(setConfiguarationForServiceRequest.getTimeUnit());
					masterService.setIsAudioCapture(setConfiguarationForServiceRequest.getIsAudioCapture());		
					masterService.setIsImageCapture(setConfiguarationForServiceRequest.getIsImageCapture());
					masterService.setIsCameraCapture(setConfiguarationForServiceRequest.getIsCameraCapture());
					masterService.setIsVideoCapture(setConfiguarationForServiceRequest.getIsVideoCapture());

					masterDataService.save(masterService);
				} else {
					List<MasterService> masterServiceList = new ArrayList<MasterService>();
					masterServiceList = masterServiceRepository.findByCommunityIdAndServiceId(
							setConfiguarationForServiceRequest.getCommunityId(),
							setConfiguarationForServiceRequest.getServiceIds().get(i));
					for (MasterService service : masterServiceList) {
						service.setIsResponseLock(setConfiguarationForServiceRequest.getIsResponseLock());
						service.setTimeValue(setConfiguarationForServiceRequest.getTimeValue());
						service.setTimeUnit(setConfiguarationForServiceRequest.getTimeUnit());
						service.setIsAudioCapture(setConfiguarationForServiceRequest.getIsAudioCapture());		
						service.setIsImageCapture(setConfiguarationForServiceRequest.getIsImageCapture());
						service.setIsCameraCapture(setConfiguarationForServiceRequest.getIsCameraCapture());
						service.setIsVideoCapture(setConfiguarationForServiceRequest.getIsVideoCapture());
						masterDataService.save(service);
					}
				}
				

			}
			
			if(setConfiguarationForServiceRequest.getEnableAssistedModelFlag() != null) {
				Community community = communityRepository.findById(setConfiguarationForServiceRequest.getCommunityId()).get();
				
				if(community != null) {
				community.setEnableAssistedModelFlag(setConfiguarationForServiceRequest.getEnableAssistedModelFlag());
				communityServiceImpl.save(community);

				// Delete data from redis
				redisKeyUtils.delete(RedisKeyUtils.COMMUNITY_CHANNEL_CONFIGURATION_KEY,community.getId());
				redisKeyUtils.delete(RedisKeyUtils.COMMUNITY_KEY,community.getId());
				}
				
			}

			return AppMessages.MSG_SERVICE_CONFIG_TIME;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	//new
	


//	@Override
//	public Map<String, Object> getCaseRisedDatabyTimeLine(
//			@Valid SetConfiguarationForServiceRequest setConfiguarationForServiceRequest, UserDTO userDTO) {
//		logger.info("getDataTimeLineImpl - Inside getDataTimeLine method");
//
//		// Final response map with flag + data
//		Map<String, Object> finalResponse = new HashMap<>();
//
//		try {
//
//			// Step 1: Fetch MasterService list
//			Query masterQuery = new Query();
//			masterQuery
//					.addCriteria(Criteria.where("communityId").is(setConfiguarationForServiceRequest.getCommunityId())
//							.and("serviceId").in(setConfiguarationForServiceRequest.getServiceIds()).and("languageId")
//							.is(setConfiguarationForServiceRequest.getLanguageId()).and("isActive").is(true));
//
//			List<MasterService> masterServices = mongoTemplate.find(masterQuery, MasterService.class);
//
//			if (masterServices.isEmpty()) {
//				logger.warn("No MasterService found for communityId: {}",
//						setConfiguarationForServiceRequest.getCommunityId());
//				finalResponse.put("hasRaised", false);
//				finalResponse.put("cases", new ArrayList<>());
//				return finalResponse;
//			}
//
////	        String timeUnit  = setConfiguarationForServiceRequest.getTimeUnit();
////	        Long   timeValue = setConfiguarationForServiceRequest.getTimeValue();
//
//			List<CaseSetForServiceDTO> allCases = new ArrayList<>();
//
//			// Step 2: Check isResponseLock for each MasterService
//			for (MasterService masterService : masterServices) {
//
//				String timeUnit = masterService.getTimeUnit();
//				Long timeValue = masterService.getTimeValue();
//
//				// ✅ FLAG CHECK — isResponseLock = false → hasRaised = false
//				if (Boolean.FALSE.equals(masterService.getIsResponseLock())) {
//					logger.info("isResponseLock is false for serviceId: {} — returning hasRaised = false",
//							masterService.getServiceId());
//					finalResponse.put("hasRaised", false);
//					finalResponse.put("cases", new ArrayList<>());
//					return finalResponse; // return immediately
//				}
//
//				// ✅ FLAG CHECK — isResponseLock = true → calculate time window
//				if (masterService.getCreatedDate() == null) {
//					logger.warn("createdDate is null for serviceId: {}", masterService.getServiceId());
//					continue;
//				}
//
//				// Step 3: Calculate time window from NOW
//				LocalDateTime now = LocalDateTime.now();
//
//				LocalDateTime fromDateTime;
//				switch (timeUnit.toLowerCase()) {
//				case "hour":
//					fromDateTime = now.minusHours(timeValue);
//					break;
//				case "day":
//					fromDateTime = now.minusDays(timeValue);
//					break;
//				case "week":
//					fromDateTime = now.minusWeeks(timeValue);
//					break;
//				case "month":
//					fromDateTime = now.minusMonths(timeValue);
//					break;
//				case "minute":
//					fromDateTime = now.minusYears(timeValue);
//					break;
//				case "year":
//					fromDateTime = now.minusYears(timeValue);
//					break;
//				default:
//					logger.warn("Unknown timeUnit: {}, defaulting to 1 hour", timeUnit);
//					fromDateTime = now.minusHours(1);
//					break;
//				}
//
//				Date fromDate = Date.from(fromDateTime.atZone(ZoneId.systemDefault()).toInstant());
//				Date toDate = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
//
//				logger.info("ServiceId: {} | TimeUnit: {} | TimeValue: {} | From: {} | To: {}",
//						masterService.getServiceId(), timeUnit, timeValue, fromDate, toDate);
//
//				// Step 4: Fetch CaseSetForService within time window
//				Query caseQuery = new Query();
//				caseQuery.addCriteria(Criteria.where("communityId").is(masterService.getCommunityId()).and("serviceId")
//						.is(masterService.getServiceId()).and("isActive").is(true).and("createdDate").gte(fromDate)
//						.lte(toDate));
//
//				List<CaseSetForService> cases = mongoTemplate.find(caseQuery, CaseSetForService.class);
//
//				logger.info("Cases found for serviceId {}: {}", masterService.getServiceId(), cases.size());
//
//				// Step 5: Map Model → DTO
//				for (CaseSetForService caseSet : cases) {
//					CaseSetForServiceDTO response = new CaseSetForServiceDTO();
//					response.setId(caseSet.getId());
//					response.setCommunityId(caseSet.getCommunityId());
//					response.setUserId(caseSet.getUserId());
//					response.setCommunicationDetails(caseSet.getCommunicationDetails());
//					response.setServiceId(caseSet.getServiceId());
//					response.setServiceName(caseSet.getServiceName());
//					response.setLanguageId(caseSet.getLanguageId());
//					response.setUserDetails(caseSet.getUserDetails());
//					response.setCaseStatus(caseSet.getCaseStatus());
//					response.setCaseHistory(caseSet.getCaseHistory());
//					response.setQuestionResponse(caseSet.getQuestionResponse());
//					response.setLocationDetails(caseSet.getLocationDetails());
//					response.setCaseReadByAdmin(caseSet.getCaseReadByAdmin());
//					response.setOfflineDate(
//							caseSet.getOfflineDate() != null ? caseSet.getOfflineDate().toString() : null);
//					response.setChannelType(null);
//					response.setCaseCategory(caseSet.getCaseCategory());
//					response.setCaseReport(caseSet.getCaseReport());
//					response.setNearmeCaseIdDetails(caseSet.getNearmeCaseIdDetails());
//					response.setNearmeDetails(caseSet.getNearmeDetails());
//					response.setHealthWorkerId(caseSet.getHealthWorkerId());
//					response.setHealthWorkerUserName(null);
//					response.setServiceInfo(caseSet.getServiceInfo());
//					response.setCommunityService(caseSet.getCommunityService());
//					response.setCreatedDate(caseSet.getCreatedDate());
//					response.setLastModifiedDate(caseSet.getLastModifiedDate());
//					response.setCreatedBy(caseSet.getCreatedBy());
//					response.setLastModifiedBy(caseSet.getLastModifiedBy());
//					allCases.add(response);
//				}
//			}
//
//			// ✅ FLAG — isResponseLock = true + return cases
//			finalResponse.put("hasRaised", true);
//			finalResponse.put("cases", allCases);
//			return finalResponse;
//
//		} catch (Exception e) {
//			logger.error("Error in getDataTimeLine: {}", e.getMessage());
//			finalResponse.put("hasRaised", false);
//			finalResponse.put("cases", new ArrayList<>());
//			return finalResponse;
//		}
//	}
//	
	@Override
	public boolean getCaseRisedDatabyTimeLine(
	        @Valid SetConfiguarationForServiceRequest setConfiguarationForServiceRequest, UserDTO userDTO) {
	    logger.info("getDataTimeLineImpl - Inside getCaseRisedDatabyTimeLine method");

	    try {

	        // Step 1: Fetch MasterService list
	        Query masterQuery = new Query();
	        masterQuery.addCriteria(
	            Criteria.where("communityId").is(setConfiguarationForServiceRequest.getCommunityId())
	                    .and("serviceId").in(setConfiguarationForServiceRequest.getServiceIds())
	                    .and("languageId").is(setConfiguarationForServiceRequest.getLanguageId())
	                    .and("isActive").is(true)
	        );

	        List<MasterService> masterServices = mongoTemplate.find(masterQuery, MasterService.class);

	        if (masterServices.isEmpty()) {
	            logger.warn("No MasterService found for communityId: {}",
	                    setConfiguarationForServiceRequest.getCommunityId());
	            return false; // ✅ no service found
	        }

	        // Step 2: Check isResponseLock for each MasterService
	        for (MasterService masterService : masterServices) {

	            String timeUnit  = masterService.getTimeUnit();
	            Long   timeValue = masterService.getTimeValue();

	            // isResponseLock = false → return false
	            if (Boolean.FALSE.equals(masterService.getIsResponseLock())) {
	                logger.info("isResponseLock is false for serviceId: {}", masterService.getServiceId());
	                return false; // ✅
	            }

	            if (masterService.getCreatedDate() == null) {
	                logger.warn("createdDate is null for serviceId: {}", masterService.getServiceId());
	                continue;
	            }

	            // Step 3: Calculate time window from NOW
	            LocalDateTime now = LocalDateTime.now();

	            LocalDateTime fromDateTime;
	            switch (timeUnit.toLowerCase()) {
	                case "hour": 
	                	fromDateTime = now.minusHours(timeValue); 
	                	break;
	                case "day":    
	                	fromDateTime = now.minusDays(timeValue);  
	                	break;
	                case "week":   
	                	fromDateTime = now.minusWeeks(timeValue); 
	                	break;
	                case "month": 
	                	fromDateTime = now.minusMonths(timeValue); 
	                	break;
	                case "year":  
	                	fromDateTime = now.minusYears(timeValue); 
	                	break;
	                case "minute":
	                	fromDateTime = now.minusMinutes(timeValue);                default:
	                    logger.warn("Unknown timeUnit: {}, defaulting to 1 hour", timeUnit);
	                    fromDateTime = now.minusHours(1);
	                    break;
	            }

	            Date fromDate = Date.from(fromDateTime.atZone(ZoneId.systemDefault()).toInstant());
	            Date toDate   = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());

	            logger.info("ServiceId: {} | TimeUnit: {} | TimeValue: {} | From: {} | To: {}",
	                    masterService.getServiceId(), timeUnit, timeValue, fromDate, toDate);

	            // Step 4: Fetch CaseSetForService within time window
	            Query caseQuery = new Query();
	            caseQuery.addCriteria(
	                Criteria.where("communityId").is(masterService.getCommunityId())
	                        .and("serviceId").is(masterService.getServiceId())
	                        .and("isActive").is(true)
	                        .and("createdDate").gte(fromDate).lte(toDate)
	            );

	            List<CaseSetForService> cases = mongoTemplate.find(caseQuery, CaseSetForService.class);

	            logger.info("Cases found for serviceId {}: {}", masterService.getServiceId(), cases.size());

	            // Step 5: if cases found → return true
	            if (!cases.isEmpty()) {
	                return true; // ✅ case has been raised
	            }
	        }

	        return false; // ✅ no cases found

	    } catch (Exception e) {
	        logger.error("Error in getCaseRisedDatabyTimeLine: {}", e.getMessage());
	        return false;
	    }
	}
	
	@Override
	public List<GetQuestionsByServiceResponse> getQuestionsByServiceIdForDashboard(
			@Valid GetQuestionsByServiceRequest getQuestionsByServiceRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside getQuestionsByServiceIdForDashboard method");

		try {

			List<ServiceQuestions> serviceQuestionsList = new ArrayList<ServiceQuestions>();
			
//			if(getQuestionsByServiceRequest.getSectionId() != null && getQuestionsByServiceRequest.getSectionId() != 0L) 
//				serviceQuestionsList = serviceQuestionsRepository.findByCommunityIdAndServiceIdAndSectionIdAndLanguageIdOrderBySequenceIdAsc(getQuestionsByServiceRequest.getCommunityId(), getQuestionsByServiceRequest.getServiceId(),getQuestionsByServiceRequest.getSectionId(),getQuestionsByServiceRequest.getLanguageId());
//			else
			if(getQuestionsByServiceRequest.getServiceId()==null) {
				serviceQuestionsList = serviceQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(getQuestionsByServiceRequest.getCommunityId(), getQuestionsByServiceRequest.getLanguageId());
			}else {
				serviceQuestionsList = serviceQuestionsRepository.findByCommunityIdAndServiceIdAndLanguageIdOrderBySequenceIdAsc(getQuestionsByServiceRequest.getCommunityId(), getQuestionsByServiceRequest.getServiceId(),getQuestionsByServiceRequest.getLanguageId());
				
			}			
			return getServiceQuestionnaireForDashboard(serviceQuestionsList.stream()
					.map(ServiceQuestions::getServiceQuestionsDTO).collect(Collectors.toList()),getQuestionsByServiceRequest.getSelectedOption());

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}


	private List<GetQuestionsByServiceResponse> getServiceQuestionnaireForDashboard(
	        List<ServiceQuestionsDTO> serviceQuestionsDTOList, String selectedOptionFromUI) {

	    List<GetQuestionsByServiceResponse> getQuestionsByServiceResponseList = new LinkedList<>();

	    for (ServiceQuestionsDTO dto : serviceQuestionsDTOList) {
	        List<ServiceDependentQuestions> dependentQuestions =
	                getDependentQuestionsByServiceQuestionIdForDashboard(dto);
	        List<DependentQuestionsResponse> filteredDependentResponses = new LinkedList<>();

	        boolean isThematic = dto.getCommonIdentifier() != null &&
	                             dto.getCommonIdentifier().toLowerCase().contains("thematic area");

	        String selectedOptionKey = null;

	        if (isThematic && selectedOptionFromUI != null && dto.getOptionMap() != null) {
	            for (Map.Entry<String, String> entry : dto.getOptionMap().entrySet()) {
	                if (entry.getValue().equalsIgnoreCase(selectedOptionFromUI.trim())) {
	                    selectedOptionKey = entry.getKey(); // e.g., "option_2"
	                    break;
	                }
	            }
	        }

	        // Step 2: Filter dependents
	        for (ServiceDependentQuestions dep : dependentQuestions) {
	            boolean matches = true;

	            if (isThematic && selectedOptionKey != null) {
	                matches = false;
	                if (dep.getSelectedOption() instanceof List<?> selectedOptions) {
	                    for (Object opt : selectedOptions) {
	                        if (opt != null && opt.toString().equalsIgnoreCase(selectedOptionKey)) {
	                            matches = true;
	                            break;
	                        }
	                    }
	                }
	            }

	            if (matches) {
	                DependentQuestionsResponse response = new DependentQuestionsResponse();
	                response.setId(dep.getId());
	                response.setQuestionId(dep.getQuestionId());
	                response.setLanguageId(dep.getLanguageId());
	                response.setSubQuestionId(dep.getSubQuestionId());
	                response.setDependentQuestionId(dep.getDependentSubQuestionId());
	                response.setTitle(dep.getTitle());
	                response.setSelectedOption(dep.getSelectedOption());
	                response.setQuestion(dep.getQuestion());
	                response.setType(dep.getType());
	                response.setOptionMap(dep.getOptionMap());
	                response.setHiddenOptions(dep.getHiddenOptions());
	                response.setIsMandatory(dep.getIsMandatory());
	                response.setDependentQuestionsList(null);
	                response.setSequenceId(dep.getSequenceId());
	                response.setIsActive(dep.getIsActive());
	                response.setCommonIdentifier(dep.getCommonIdentifier());
	                response.setAudioURL(dep.getAudioURL());
	                response.setIsVisibleforApp(dep.getIsVisibleforApp());
	                // Handle nested children
	                if (dep.getDependentSubQuestionId() == null || dep.getDependentSubQuestionId() == 0) {
	                    if (serviceDependentQuestionsRepository.existsByQuestionIdAndDependentSubQuestionIdAndLanguageId(
	                            dto.getServiceQuestionId(), response.getSubQuestionId(), dto.getLanguageId())) {
	                        response = getChildSubQuestions(dto, response, false);
	                    }
	                    filteredDependentResponses.add(response);
	                }
	            }
	        }

	        ServiceQuestionnaireResponse questionnaireResponse = new ServiceQuestionnaireResponse(
	                dto.getServiceQuestionId(), dto.getTitle(), dto.getDescription(), dto.getQuestion(), dto.getType(),
	                dto.getOptionMap(), dto.getHiddenOptions(), dto.getOptionLabelMap(), dto.getIsMandatory(), dto.getIsActive(),
	                dto.getSequenceId(), dto.getDependentQuestions(), dto.getDependentOptions(),
	                filteredDependentResponses, dto.getCommonIdentifier(), dto.getImageTags(), dto.getAudioURL(),dto.getIconUrlMobile(),dto.getColourCode() , dto.getIsVisibleforApp()
	        );

	        getQuestionsByServiceResponseList.add(new GetQuestionsByServiceResponse(
	                dto.getCommunityId(), dto.getServiceId(), dto.getLanguageId(), dto.getSectionId(),
	                List.of(questionnaireResponse)
	        ));
	    }

	    return getQuestionsByServiceResponseList;
	}



	
	
	

	
	private List<ServiceDependentQuestions> getDependentQuestionsByServiceQuestionIdForDashboard(
			ServiceQuestionsDTO serviceQuestionsDTO) {

		List<ServiceDependentQuestions> serviceDependentQuestions = new LinkedList();

		serviceDependentQuestions = serviceDependentQuestionsRepository
				.findByQuestionIdAndLanguageIdOrderBySequenceIdAsc(serviceQuestionsDTO.getServiceQuestionId(),
						serviceQuestionsDTO.getLanguageId());

		return serviceDependentQuestions;

	}

	@Override
	public List<GetQuestionsByIdForDashboardResponse> getQuestionByIdForDashboard(
			@Valid GetQuestionsByIdForDashboardRequest getQuestionsByIdForDashboardRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside getQuestionByIdForDashboard method");

		try {
			List<GetQuestionsByIdForDashboardResponse> responseList = new ArrayList<GetQuestionsByIdForDashboardResponse>();

			if (getQuestionsByIdForDashboardRequest.getSubQuestionId() != null
					&& getQuestionsByIdForDashboardRequest.getSubQuestionId().intValue() != 0) {
				responseList = dependentQuestionById(getQuestionsByIdForDashboardRequest);
			} else {
				responseList = questionById(getQuestionsByIdForDashboardRequest);
			}

			return responseList;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GetQuestionsByIdForDashboardResponse> questionById(
			@Valid GetQuestionsByIdForDashboardRequest getQuestionsByIdForDashboardRequest) {

		List<GetQuestionsByIdForDashboardResponse> responseList = new ArrayList<GetQuestionsByIdForDashboardResponse>();

		List<ServiceQuestions> questionList = new ArrayList<ServiceQuestions>();

		GetQuestionsByIdForDashboardResponse getQuestionsByIdForDashboardResponse = new GetQuestionsByIdForDashboardResponse();

		questionList = serviceQuestionsRepository.findByCommunityIdAndServiceQuestionId(
				getQuestionsByIdForDashboardRequest.getCommunityId(),
				getQuestionsByIdForDashboardRequest.getQuestionId());

		for (ServiceQuestions serviceQuestions : questionList) {

			getQuestionsByIdForDashboardResponse = new GetQuestionsByIdForDashboardResponse(serviceQuestions.getId(),
					serviceQuestions.getServiceQuestionId(), null, null, serviceQuestions.getLanguageId(),
					serviceQuestions.getTitle(), serviceQuestions.getDescription(), serviceQuestions.getQuestion(),
					serviceQuestions.getType(), serviceQuestions.getOptionMap(),serviceQuestions.getHiddenOptions(),serviceQuestions.getOptionLabelMap() !=null ? serviceQuestions.getOptionLabelMap() : null,
					null,
					serviceQuestions.getIsMandatory(), serviceQuestions.getSequenceId(),
					serviceQuestions.getDependentQuestions(), serviceQuestions.getDependentOptions(),
					serviceQuestions.getCommonIdentifier() != null ? serviceQuestions.getCommonIdentifier() : null,serviceQuestions.getImageTags()!=null?serviceQuestions.getImageTags():null,serviceQuestions.getAudioURL(),
							serviceQuestions.getChartTitle(),serviceQuestions.getIconUrlMobile(),serviceQuestions.getColourCode(),serviceQuestions.getIsVisibleforApp());
			responseList.add(getQuestionsByIdForDashboardResponse);
		}
		return responseList;
	}

	private List<GetQuestionsByIdForDashboardResponse> dependentQuestionById(
			@Valid GetQuestionsByIdForDashboardRequest getQuestionsByIdForDashboardRequest) {

		List<ServiceDependentQuestions> dependentQuestionList = new ArrayList<ServiceDependentQuestions>();

		GetQuestionsByIdForDashboardResponse getQuestionResponse = new GetQuestionsByIdForDashboardResponse();

		List<GetQuestionsByIdForDashboardResponse> responseList = new ArrayList<GetQuestionsByIdForDashboardResponse>();

		dependentQuestionList = serviceDependentQuestionsRepository.findByQuestionIdAndSubQuestionId(
				getQuestionsByIdForDashboardRequest.getQuestionId(),
				getQuestionsByIdForDashboardRequest.getSubQuestionId());

		for (ServiceDependentQuestions serviceDependentQuestions : dependentQuestionList) {

			getQuestionResponse = new GetQuestionsByIdForDashboardResponse(serviceDependentQuestions.getId(),
					serviceDependentQuestions.getQuestionId(), serviceDependentQuestions.getSubQuestionId(),
					serviceDependentQuestions.getDependentSubQuestionId(), serviceDependentQuestions.getLanguageId(),
					serviceDependentQuestions.getTitle(), null, serviceDependentQuestions.getQuestion(),
					serviceDependentQuestions.getType(), serviceDependentQuestions.getOptionMap(),serviceDependentQuestions.getHiddenOptions(), serviceDependentQuestions.getOptionLabelMap() !=null ? serviceDependentQuestions.getOptionLabelMap() : null,
					serviceDependentQuestions.getSelectedOption(), serviceDependentQuestions.getIsMandatory(),
					serviceDependentQuestions.getSequenceId(), null, null,
					serviceDependentQuestions.getCommonIdentifier() != null ? serviceDependentQuestions.getCommonIdentifier() : null,serviceDependentQuestions.getImageTags()!=null?serviceDependentQuestions.getImageTags():null,serviceDependentQuestions.getAudioURL(),
							serviceDependentQuestions.getChartTitle(),serviceDependentQuestions.getIconUrlMobile(),serviceDependentQuestions.getColourCode(), serviceDependentQuestions.getIsVisibleforApp() );

			responseList.add(getQuestionResponse);
		}

		return responseList;
	}

	@Override
	public String editServiceDependentQuestions(
			@Valid EditServiceDependentQuestionRequest editServiceDependentQuestionRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside editServiceDependentQuestions method");

		try {

			for (EditServiceDependentQuestion editServiceDependentQuestion : editServiceDependentQuestionRequest
					.getDependentQuestionList()) {

				if (serviceDependentQuestionsRepository.existsByQuestionIdAndSubQuestionIdAndLanguageId(
						editServiceDependentQuestionRequest.getQuestionId(),
						editServiceDependentQuestionRequest.getSubQuestionId(),
						editServiceDependentQuestion.getLanguageId())) {

					ServiceDependentQuestions serviceDependentQuestion = serviceDependentQuestionsRepository
							.findByQuestionIdAndSubQuestionIdAndLanguageId(
									editServiceDependentQuestionRequest.getQuestionId(),
									editServiceDependentQuestionRequest.getSubQuestionId(),
									editServiceDependentQuestion.getLanguageId());

					serviceDependentQuestion.setTitle(editServiceDependentQuestion.getTitle());
					serviceDependentQuestion.setQuestion(editServiceDependentQuestion.getQuestion());
					serviceDependentQuestion.setType(editServiceDependentQuestion.getType());
					serviceDependentQuestion.setOptionMap(editServiceDependentQuestion.getOptionMap());
					serviceDependentQuestion.setHiddenOptions(editServiceDependentQuestion.getHiddenOptions());
					serviceDependentQuestion.setOptionLabelMap(editServiceDependentQuestion.getOptionLabelMap()!=null?editServiceDependentQuestion.getOptionLabelMap():null);
					serviceDependentQuestion.setIsMandatory(editServiceDependentQuestion.getIsMandatory());
					serviceDependentQuestion.setSelectedOption(editServiceDependentQuestion.getSelectedOption());
					serviceDependentQuestion.setCommunityId(editServiceDependentQuestionRequest.getCommunityId());
					serviceDependentQuestion.setCommonIdentifier(editServiceDependentQuestion.getCommonIdentifier() != null ? editServiceDependentQuestion.getCommonIdentifier() : null);
					serviceDependentQuestion.setImageTags(editServiceDependentQuestion.getImageTags() != null ? editServiceDependentQuestion.getImageTags() : null);
					serviceDependentQuestion.setAudioURL( editServiceDependentQuestion.getAudioURL() != null ? editServiceDependentQuestion.getAudioURL() : null );
					serviceDependentQuestion.setChartTitle(editServiceDependentQuestion.getChartTitle());
					serviceDependentQuestion.setIconUrlMobile(editServiceDependentQuestion.getIconUrlMobile());
					serviceDependentQuestion.setColourCode(editServiceDependentQuestion.getColourCode());
					serviceDependentQuestion.setIsVisibleforApp(editServiceDependentQuestion.getIsVisibleforApp());
					serviceDependentQuestionsRepository.save(serviceDependentQuestion);
					
					boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
							editServiceDependentQuestionRequest.getCommunityId(),editServiceDependentQuestionRequest.getServiceId(),editServiceDependentQuestion.getLanguageId());
					
					if(checkServiceIndicatorData)
						updateServiceIndicatorDependentQuestionData(editServiceDependentQuestionRequest,serviceDependentQuestion);
					
				} else {

					ServiceDependentQuestions serviceDependentQuestions = new ServiceDependentQuestions(
							SequenceGenerator.generateSequence(ServiceDependentQuestions.SEQUENCE_NAME),
							editServiceDependentQuestion.getLanguageId(),
							editServiceDependentQuestionRequest.getQuestionId(),
							editServiceDependentQuestionRequest.getSubQuestionId(),
							editServiceDependentQuestionRequest.getDependentSubQuestionId() != null
									? editServiceDependentQuestionRequest.getDependentSubQuestionId()
									: null,
							editServiceDependentQuestion.getTitle(), editServiceDependentQuestion.getSelectedOption(),
							editServiceDependentQuestion.getQuestion(), editServiceDependentQuestion.getType(),
							editServiceDependentQuestion.getOptionMap(),
							editServiceDependentQuestion.getHiddenOptions(),
							editServiceDependentQuestion.getOptionLabelMap() != null
									? editServiceDependentQuestion.getOptionLabelMap()
									: null,
							editServiceDependentQuestion.getIsMandatory(), Boolean.TRUE, 0l, null,
							editServiceDependentQuestionRequest.getCommunityId() != null
									? editServiceDependentQuestionRequest.getCommunityId()
									: null,
							editServiceDependentQuestion.getCommonIdentifier() != null
									? editServiceDependentQuestion.getCommonIdentifier()
									: null,
							editServiceDependentQuestion.getImageTags() != null
									? editServiceDependentQuestion.getImageTags()
									: null,
							editServiceDependentQuestion.getAudioURL(), editServiceDependentQuestion.getChartTitle(),
							editServiceDependentQuestion.getIconUrlMobile() != null
									? editServiceDependentQuestion.getIconUrlMobile()
									: null,
							editServiceDependentQuestion.getColourCode() != null
									? editServiceDependentQuestion.getColourCode()
									: null ,editServiceDependentQuestion.getIsVisibleforApp() );
					serviceDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());

					serviceDependentQuestionsRepository.save(serviceDependentQuestions);
					
					
					boolean checkSurveyIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
							editServiceDependentQuestionRequest.getCommunityId(),editServiceDependentQuestionRequest.getServiceId(),editServiceDependentQuestion.getLanguageId());
					
					if(checkSurveyIndicatorData)
						updateServiceIndicatorDependentQuestionData(editServiceDependentQuestionRequest,serviceDependentQuestions);
				}
			}
			redisKeyUtils.deleteDataFromCache(editServiceDependentQuestionRequest.getCommunityId(), RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
			redisKeyUtils.deleteDataFromCache(editServiceDependentQuestionRequest.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return AppMessages.MSG_SURVEY_DEPENDENT_QUESTIONS_UPDATED;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public String cloneServiceQuestions(@Valid CloneServiceQuestionsRequest cloneServiceQuestionsRequest,
			UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside cloneServiceQuestions method");

		try {

			if (masterServiceRepository.existsByServiceId(cloneServiceQuestionsRequest.getServiceId())) {

				for (QuestionListServiceForCloning questionListServiceForCloning : cloneServiceQuestionsRequest
						.getQuestionList()) {

					cloneServiceQuestions(questionListServiceForCloning, cloneServiceQuestionsRequest);

				}
				redisKeyUtils.deleteDataFromCache(cloneServiceQuestionsRequest.getTargetCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

				return AppMessages.MSG_SERVICES_CLONED_TO_COMMUNITY;

			}
			throw new NotFoundException(ErrorMessages.SERVICE_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void cloneServiceQuestions(QuestionListServiceForCloning questionListServiceForCloning,
			@Valid CloneServiceQuestionsRequest cloneServiceQuestionsRequest) throws ParseException {

		List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
				.findByCommunityIdAndServiceIdAndServiceQuestionIdInAndLanguageIdOrderBySequenceIdAsc(
						questionListServiceForCloning.getCommunityId(), questionListServiceForCloning.getServiceId(),
						questionListServiceForCloning.getQuestions(), questionListServiceForCloning.getLanguageId());

		for (ServiceQuestions serviceQuestions : serviceQuestionsList) {

			Long serviceQuestionSequenceId = serviceQuestionsRepository.countByCommunityIdAndServiceIdAndLanguageId(
					cloneServiceQuestionsRequest.getTargetCommunityId(), cloneServiceQuestionsRequest.getServiceId(),
					cloneServiceQuestionsRequest.getLanguageId());

			Long clonedServiceQuestionId = SequenceGenerator
					.generateSequence(ServiceQuestions.SERVICE_QUESTIONS_ID_SEQUENCE_NAME);

			ServiceQuestions clonedServiceQuestions = new ServiceQuestions(
					SequenceGenerator.generateSequence(ServiceQuestions.SEQUENCE_NAME),
					cloneServiceQuestionsRequest.getTargetCommunityId(), clonedServiceQuestionId,
					cloneServiceQuestionsRequest.getLanguageId(), cloneServiceQuestionsRequest.getServiceId(),
					serviceQuestions.getTitle(), serviceQuestions.getDescription(), serviceQuestions.getQuestion(),
					serviceQuestions.getType(), serviceQuestions.getOptionMap(),serviceQuestions.getHiddenOptions(), serviceQuestions.getIsMandatory(),
					serviceQuestions.getIsActive(), (serviceQuestionSequenceId + 1l), serviceQuestions.getImageTags(),
					serviceQuestions.getIconUrlMobile() != null ? serviceQuestions.getIconUrlMobile() : null,
					serviceQuestions.getColourCode() != null ? serviceQuestions.getColourCode() : null ,  serviceQuestions.getIsVisibleforApp() );

			clonedServiceQuestions.setCreatedDate(CommonUtils.getCurrentDate());
			serviceQuestionsRepository.save(clonedServiceQuestions);

			subQuestionCloning(cloneServiceQuestionsRequest.getLanguageId(), serviceQuestions, clonedServiceQuestionId,cloneServiceQuestionsRequest.getTargetCommunityId());
		}
	}

	private void subQuestionCloning(Long languageId, ServiceQuestions serviceQuestions, Long clonedServiceQuestionId,String targetCommunityId)
			throws ParseException {

		List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository
				.findByQuestionIdAndLanguageId(serviceQuestions.getServiceQuestionId(),
						serviceQuestions.getLanguageId());

		for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionsList) {
			if (serviceDependentQuestions.getDependentSubQuestionId() == null
					|| (serviceDependentQuestions.getDependentSubQuestionId() != null
							&& serviceDependentQuestions.getDependentSubQuestionId().intValue() == 0)) {

				Long subQuestionId = SequenceGenerator
						.generateSequence(ServiceDependentQuestions.SERVICE_SUBQUESTIONS_ID_SEQUENCE_NAME);

				ServiceDependentQuestions clonedServiceDependentQuestions = new ServiceDependentQuestions(
						SequenceGenerator.generateSequence(ServiceDependentQuestions.SEQUENCE_NAME), languageId,
						clonedServiceQuestionId, subQuestionId, 0l, serviceDependentQuestions.getTitle(),
						serviceDependentQuestions.getSelectedOption(), serviceDependentQuestions.getQuestion(),
						serviceDependentQuestions.getType(), serviceDependentQuestions.getOptionMap(),
						serviceDependentQuestions.getHiddenOptions(),
						serviceDependentQuestions.getOptionLabelMap() != null
								? serviceDependentQuestions.getOptionLabelMap()
								: null,
						serviceDependentQuestions.getIsMandatory(), serviceDependentQuestions.getIsActive(),
						serviceDependentQuestions.getSequenceId(), null, targetCommunityId, null,
						serviceDependentQuestions.getImageTags() != null ? serviceDependentQuestions.getImageTags()
								: null,
						serviceDependentQuestions.getAudioURL(), serviceDependentQuestions.getChartTitle(),
						serviceQuestions.getIconUrlMobile() != null ? serviceQuestions.getIconUrlMobile() : null,
						serviceQuestions.getColourCode() != null ? serviceQuestions.getColourCode() : null ,serviceQuestions.getIsVisibleforApp() );

				clonedServiceDependentQuestions.setCreatedDate(CommonUtils.getCurrentDate());

				serviceDependentQuestionsRepository.save(clonedServiceDependentQuestions);

				childQuestionsCloning(serviceDependentQuestions, subQuestionId, clonedServiceQuestionId,targetCommunityId);

			}
		}
	}

	@Override
	public String cloneMultipleServices(CloneMultipleServicesRequest cloneMultipleServicesRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside cloneMultipleServices method");

		try {

			for (CloneServiceList cloneServiceList : cloneMultipleServicesRequest.getServiceList()) {

				MasterService masterService = masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(
						cloneServiceList.getCommunityId(), cloneServiceList.getServiceId(),
						cloneServiceList.getLanguageId());

				Long sequenceId = masterServiceRepository.countByCommunityIdAndLanguageId(
						cloneMultipleServicesRequest.getTargetCommunityId(),
						cloneMultipleServicesRequest.getLanguageId());

				Long clonedServiceId = SequenceGenerator.generateSequence(MasterService.SERVICE_ID_SEQUENCE_NAME);

				MasterService clonedMasterService = new MasterService(
						SequenceGenerator.generateSequence(MasterService.SEQUENCE_NAME),
						cloneMultipleServicesRequest.getTargetCommunityId(), clonedServiceId,
						cloneMultipleServicesRequest.getLanguageId(), masterService.getName(),
						masterService.getDescription(), masterService.getStatus(), masterService.getChannelType(),
						masterService.getLocation(), masterService.getIconUrl(), masterService.getIsActive(),
						(sequenceId + 1l),masterService.getServiceInfo() != null ? masterService.getServiceInfo() : null,
						masterService.getCommunityService() != null ? masterService.getCommunityService() : Boolean.FALSE,masterService.getAudioURL() , masterService.getVisibleOnApp() ,masterService.getIsPopUpEnable() );

				clonedMasterService.setCreatedDate(CommonUtils.getCurrentDate());
				redisKeyUtils.deleteDataFromCache(cloneMultipleServicesRequest.getTargetCommunityId(), RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
				redisKeyUtils.deleteDataFromCache(cloneMultipleServicesRequest.getTargetCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

				masterDataService.save(clonedMasterService);

				cloneMultipleServiceQuestions(cloneServiceList, cloneMultipleServicesRequest, clonedServiceId);

			}
			return AppMessages.MSG_SERVICES_CLONED_TO_COMMUNITY;

			// throw new NotFoundException(ErrorMessages.SERVICE_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private void cloneMultipleServiceQuestions(CloneServiceList cloneServiceList,
			CloneMultipleServicesRequest cloneMultipleServicesRequest, Long clonedServiceId) throws ParseException {

		List<ServiceQuestions> serviceQuestionsList = new ArrayList<ServiceQuestions>();
		if (cloneServiceList.getQuestions() != null && cloneServiceList.getQuestions().size() > 0)
			serviceQuestionsList = serviceQuestionsRepository
					.findByCommunityIdAndServiceIdAndServiceQuestionIdInAndLanguageIdOrderBySequenceIdAsc(
							cloneServiceList.getCommunityId(), cloneServiceList.getServiceId(),
							cloneServiceList.getQuestions(), cloneServiceList.getLanguageId());
		else
			serviceQuestionsList = serviceQuestionsRepository
					.findByCommunityIdAndServiceIdAndLanguageIdOrderBySequenceIdAsc(cloneServiceList.getCommunityId(),
							cloneServiceList.getServiceId(), cloneServiceList.getLanguageId());

		for (ServiceQuestions serviceQuestions : serviceQuestionsList) {

			Long serviceQuestionSequenceId = serviceQuestionsRepository.countByCommunityIdAndServiceIdAndLanguageId(
					cloneMultipleServicesRequest.getTargetCommunityId(), cloneServiceList.getServiceId(),
					cloneMultipleServicesRequest.getLanguageId());

			Long clonedServiceQuestionId = SequenceGenerator
					.generateSequence(ServiceQuestions.SERVICE_QUESTIONS_ID_SEQUENCE_NAME);

			ServiceQuestions clonedServiceQuestions = new ServiceQuestions(
					SequenceGenerator.generateSequence(ServiceQuestions.SEQUENCE_NAME),
					cloneMultipleServicesRequest.getTargetCommunityId(), clonedServiceQuestionId,
					cloneMultipleServicesRequest.getLanguageId(), clonedServiceId, serviceQuestions.getTitle(),
					serviceQuestions.getDescription(), serviceQuestions.getQuestion(), serviceQuestions.getType(),
					serviceQuestions.getOptionMap(), serviceQuestions.getHiddenOptions(), serviceQuestions.getIsMandatory(), serviceQuestions.getIsActive(),
					(serviceQuestionSequenceId + 1l),
					serviceQuestions.getImageTags() != null ? serviceQuestions.getImageTags() : null,
					serviceQuestions.getIconUrlMobile() != null ? serviceQuestions.getIconUrlMobile() : null,
					serviceQuestions.getColourCode() != null ? serviceQuestions.getColourCode() : null , serviceQuestions.getIsVisibleforApp() );
			clonedServiceQuestions.setCreatedDate(CommonUtils.getCurrentDate());
			serviceQuestionsRepository.save(clonedServiceQuestions);

			subQuestionCloning(cloneMultipleServicesRequest.getLanguageId(), serviceQuestions, clonedServiceQuestionId,cloneMultipleServicesRequest.getTargetCommunityId());
		}
	}

	@Override
	public GetQuestionsByServiceIdForAllLanguageResponse getQuestionsByServiceIdForAllLanguage(
			@Valid GetQuestionsByServiceIdForAllLanguageRequest getQuestionsByServiceIdForAllLanguageRequest,
			UserDTO userDTO) {
		logger.info("GetInvolvedServiceImpl - Inside getQuestionsByServiceIdForDashboard method");
		GetQuestionsByServiceIdForAllLanguageResponse responseObject = new GetQuestionsByServiceIdForAllLanguageResponse();
		JSONObject serviceQuestionObject = new JSONObject();
		JSONObject questionObject = new JSONObject();
		JSONArray serviceQuestionArray = new JSONArray();
		try {
			List<ServiceQuestions> serviceQuestionsList = serviceQuestionsRepository
					.findByCommunityIdAndServiceIdAndIsActiveTrueOrderByServiceQuestionId(
							getQuestionsByServiceIdForAllLanguageRequest.getCommunityId(),
							getQuestionsByServiceIdForAllLanguageRequest.getServiceId());
			for (ServiceQuestions aServiceQuestionsList : serviceQuestionsList) {

				if (serviceQuestionObject
						.containsKey(String.valueOf(aServiceQuestionsList.getServiceQuestionId()))) {
					serviceQuestionArray = serviceQuestionObject
							.getJSONArray(String.valueOf(aServiceQuestionsList.getServiceQuestionId()));
					questionObject = new JSONObject();
					questionObject.put("id", aServiceQuestionsList.getId());
					questionObject.put("questionId", aServiceQuestionsList.getServiceQuestionId());
					questionObject.put("serviceId", aServiceQuestionsList.getServiceId());
					questionObject.put("languageId", aServiceQuestionsList.getLanguageId());
					questionObject.put("title", aServiceQuestionsList.getTitle());
					questionObject.put("description", aServiceQuestionsList.getDescription());
					questionObject.put("question", aServiceQuestionsList.getQuestion());
					questionObject.put("type", aServiceQuestionsList.getType());
					questionObject.put("optionMap",
							aServiceQuestionsList.getOptionMap() != null
									? aServiceQuestionsList.getOptionMap()
									: null);
					questionObject.put("hiddenOptions",
							aServiceQuestionsList.getHiddenOptions() != null
									? aServiceQuestionsList.getHiddenOptions()
									: null);
					questionObject.put("optionLabelMap",
							aServiceQuestionsList.getOptionLabelMap() != null
									? aServiceQuestionsList.getOptionLabelMap()
									: null);
					questionObject.put("isMandatory", aServiceQuestionsList.getIsMandatory());
					questionObject.put("sequenceId", aServiceQuestionsList.getSequenceId());
					questionObject.put("dependentQuestions",
							aServiceQuestionsList.getDependentQuestions() != null
									? aServiceQuestionsList.getDependentQuestions()
									: null);
					questionObject.put("dependentOptions",
							aServiceQuestionsList.getDependentOptions() != null
									? aServiceQuestionsList.getDependentOptions()
									: null);
					questionObject.put("commonIdentifier", aServiceQuestionsList.getCommonIdentifier() != null ? aServiceQuestionsList.getCommonIdentifier() : null);
					questionObject.put("imageTags", aServiceQuestionsList.getImageTags()!= null ? aServiceQuestionsList.getImageTags() : null);
					questionObject.put("isVisibleforApp", aServiceQuestionsList.getIsVisibleforApp());


				} else {
					serviceQuestionArray = new JSONArray();
					questionObject = new JSONObject();
					questionObject.put("id", aServiceQuestionsList.getId());
					questionObject.put("questionId", aServiceQuestionsList.getServiceQuestionId());
					questionObject.put("serviceId", aServiceQuestionsList.getServiceId());
					questionObject.put("languageId", aServiceQuestionsList.getLanguageId());
					questionObject.put("title", aServiceQuestionsList.getTitle());
					questionObject.put("description", aServiceQuestionsList.getDescription());
					questionObject.put("question", aServiceQuestionsList.getQuestion());
					questionObject.put("type", aServiceQuestionsList.getType());
					questionObject.put("optionMap",
							aServiceQuestionsList.getOptionMap() != null
									? aServiceQuestionsList.getOptionMap()
									: null);
					questionObject.put("hiddenOptions",
							aServiceQuestionsList.getHiddenOptions() != null
									? aServiceQuestionsList.getHiddenOptions()
									: null);
					questionObject.put("optionLabelMap",
							aServiceQuestionsList.getOptionLabelMap() != null
									? aServiceQuestionsList.getOptionLabelMap()
									: null);
					questionObject.put("isMandatory", aServiceQuestionsList.getIsMandatory());
					questionObject.put("sequenceId", aServiceQuestionsList.getSequenceId());
					questionObject.put("dependentQuestions",
							aServiceQuestionsList.getDependentQuestions() != null
									? aServiceQuestionsList.getDependentQuestions()
									: null);
					questionObject.put("dependentOptions",
							aServiceQuestionsList.getDependentOptions() != null
									? aServiceQuestionsList.getDependentOptions()
									: null);
					questionObject.put("commonIdentifier", aServiceQuestionsList.getCommonIdentifier() != null ? aServiceQuestionsList.getCommonIdentifier() : null);
					questionObject.put("imageTags", aServiceQuestionsList.getImageTags()!= null ? aServiceQuestionsList.getImageTags() : null);
					questionObject.put("isVisibleforApp", aServiceQuestionsList.getIsVisibleforApp());


				}
				serviceQuestionArray.add(questionObject);
				serviceQuestionObject.put(String.valueOf(aServiceQuestionsList.getServiceQuestionId()),
						serviceQuestionArray);
			}
			responseObject.setResponseObject(serviceQuestionObject);

			return responseObject;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	/*
	 * Archive master services
	 */
	@Override
	public void archiveServices(List<Long> serviceIds) {
		logger.info("GetInvolvedServiceImpl - Inside archiveServices method");
		// archive master service
		List<MasterService> masterServices = masterServiceRepository.findByServiceIdIn(serviceIds);
		masterServices.forEach(service -> {
			service.setManagingStatus("archived");
			service.setIsActive(Boolean.FALSE);
			masterDataService.save(service);
		});

		// get service question ids
		List<Long> questionIds = new ArrayList<Long>();
		// change the status of transaction data
		List<CaseSetForService> services = new ArrayList<CaseSetForService>();
		for (Long serviceId : serviceIds) {
			List<ServiceQuestions> serviceQuestions = serviceQuestionsRepository.findByServiceId(serviceId);
			serviceQuestions.forEach(serviceSectionQt -> {
				questionIds.add(serviceSectionQt.getServiceQuestionId());
			});
			// collect all surveys
			List<CaseSetForService> tempServices = caseSetServiceRepository.findByServiceId(serviceId);
			if (tempServices != null && tempServices.size() > 0)
				services.addAll(tempServices);
		}
		// archive service sections
		List<ServiceQuestions> serviceQuestions = serviceQuestionsRepository.findByServiceIdIn(serviceIds);
		serviceQuestions.forEach(service -> {
			service.setManagingStatus("archived");
			service.setIsActive(Boolean.FALSE);
		});
		serviceQuestionsRepository.saveAll(serviceQuestions);
		// archive service dependent questions
		List<ServiceDependentQuestions> serviceDependentQuestions = serviceDependentQuestionsRepository
				.findByQuestionIdIn(questionIds);

		serviceDependentQuestionsRepository.saveAll(serviceDependentQuestions);

		services.forEach(service -> {
			service.setManagingStatus("archived");
			service.setIsActive(Boolean.FALSE);
		});

		// Update service archive status
		caseSetService.saveAll(services);

	}

	@Override
	public String linkQuestionToAnotherQuestion(List<LinkServiceQuestionRequest> linkServiceQuestionRequest) {

		logger.info("GetInvolvedServiceImpl - Inside linkQuestionToAnotherQuestion method");

		try {
			List<ServiceQuestionsLinking> serviceQuestionLinkingList = new ArrayList<ServiceQuestionsLinking>();
			for (LinkServiceQuestionRequest linkServiceQuestion : linkServiceQuestionRequest) {
				
				if(serviceQuestionsLinkingRepository.existsByServiceIdAndQuestionId(linkServiceQuestion.getServiceId(),
						linkServiceQuestion.getQuestionId())) {
					List<ServiceQuestionsLinking> previousQuestionList = serviceQuestionsLinkingRepository.findByServiceIdAndQuestionId(linkServiceQuestion.getServiceId(),
							linkServiceQuestion.getQuestionId());
					
					previousQuestionList.stream().forEach(question -> question.setIsactive(Boolean.FALSE));
					
					serviceQuestionsLinkingRepository.saveAll(previousQuestionList);
				}
				
				ServiceQuestionsLinking serviceQuestionLinking = new ServiceQuestionsLinking(SequenceGenerator.generateSequence(ServiceQuestionsLinking.SEQUENCE_NAME),
						linkServiceQuestion.getCommunityId(),
						linkServiceQuestion.getServiceId(),linkServiceQuestion.getQuestionId(),linkServiceQuestion.getTargetServiceId(),
						linkServiceQuestion.getTargetQuestionId(),linkServiceQuestion.getTargetOptionId(),linkServiceQuestion.getTargetSubQuestionId(),
						linkServiceQuestion.getTargetSubQuestionOptionId(),Boolean.TRUE);	
				
				serviceQuestionLinkingList.add(serviceQuestionLinking);
			}
			serviceQuestionsLinkingRepository.saveAll(serviceQuestionLinkingList);
			
			return DashboardMessages.LINK_SERVICE_QUESTIONS;

			// throw new NotFoundException(ErrorMessages.SERVICE_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetServiceQuestionLinkingDetailsResponse getServiceQuestionLinkingDetails(
			GetServiceQuestionLinkingDetailsRequest getServiceQuestionLinkingDetailsrequest) {

		logger.info("GetInvolvedServiceImpl - Inside getServiceQuestionLinkingDetails method");

		try {
			
			ServiceQuestionsLinking serviceQuestionLinking = serviceQuestionsLinkingRepository.findByServiceIdAndQuestionIdAndIsactiveIsTrue(getServiceQuestionLinkingDetailsrequest.getServiceId(),
					getServiceQuestionLinkingDetailsrequest.getQuestionId());
			
			return new GetServiceQuestionLinkingDetailsResponse(serviceQuestionLinking.getServiceId(),
					serviceQuestionLinking.getQuestionId(),
					serviceQuestionLinking.getTargetServiceId(),
					serviceQuestionLinking.getTargetQuestionId(),
					serviceQuestionLinking.getTargetOptionId(),
					serviceQuestionLinking.getTargetSubQuestionId(),
					serviceQuestionLinking.getTargetSubQuestionOptionId());
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addServiceSection(@Valid AddServiceSectionRequest addServiceSectionRequest, UserDTO userDTO) {
		logger.info("GetInvolvedServiceImpl - Inside AddServiceSectionRequest method");
		try {
			ServiceSection serviceSection = serviceSectionRepository.findByServiceIdAndCommunityIdAndIsActiveIsTrue(addServiceSectionRequest.getServiceId(),
					addServiceSectionRequest.getCommunityId());
			if(serviceSection != null && (addServiceSectionRequest.getSectionId() != null && addServiceSectionRequest.getSectionId() != 0L)) {
				serviceSection = new ServiceSection(serviceSection.getId(), serviceSection.getCommunityId(), addServiceSectionRequest.getSectionDetails().getLanguageId() != null ? addServiceSectionRequest.getSectionDetails().getLanguageId(): 1, 
						serviceSection.getServiceId(),serviceSection.getSectionId(), addServiceSectionRequest.getSectionDetails().getName(), 
						addServiceSectionRequest.getSectionDetails().getDescription(), addServiceSectionRequest.getIsActive(),
						addServiceSectionRequest.getSectionDetails().getAttachmentFlag(), 
						addServiceSectionRequest.getSectionDetails().getSectionNameVisible(),serviceSection.getCreatedDate(),new Date());
				serviceSectionRepository.save(serviceSection);
			}
			else {
				serviceSection = new ServiceSection(SequenceGenerator.generateSequence(ServiceSection.SEQUENCE_NAME), addServiceSectionRequest.getCommunityId(), addServiceSectionRequest.getSectionDetails().getLanguageId()!= null ? addServiceSectionRequest.getSectionDetails().getLanguageId(): 1, 
						addServiceSectionRequest.getServiceId(),SequenceGenerator.generateSequence(ServiceSection.SERVICE_SECTION_ID_SEQUENCE_NAME), addServiceSectionRequest.getSectionDetails().getName(), 
						addServiceSectionRequest.getSectionDetails().getDescription(), addServiceSectionRequest.getIsActive(),
						addServiceSectionRequest.getSectionDetails().getAttachmentFlag(), 
						addServiceSectionRequest.getSectionDetails().getSectionNameVisible(),new Date(),new Date());
				
				serviceSectionRepository.save(serviceSection);
			}
			redisKeyUtils.deleteDataFromCache(addServiceSectionRequest.getCommunityId(), RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
			redisKeyUtils.deleteDataFromCache(addServiceSectionRequest.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			return AppMessages.MSG_SERVICE_SECTION_ADDED;
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		
	}

	@Override
	public GetServiceSectionListResponse getServiceSectionsList(
			@Valid GetServiceSectionListRequest getServiceSectionListRequest, UserDTO userDTO) {
		logger.info("GetInvolvedServiceImpl - Inside getServiceSectionsList method");
		try {
			GetServiceSectionListResponse getServiceSectionListResponse = new GetServiceSectionListResponse();
			List<ServiceSection> serviceSectionList = new ArrayList<ServiceSection>();
			if(getServiceSectionListRequest.getSectionId() != null  && getServiceSectionListRequest.getSectionId() != 0L) 
				serviceSectionList = serviceSectionRepository.findByCommunityIdAndServiceIdAndSectionId(getServiceSectionListRequest.getCommunityId(), getServiceSectionListRequest.getServiceId(),getServiceSectionListRequest.getSectionId());
			else 
				serviceSectionList = serviceSectionRepository.findByCommunityIdAndServiceId(getServiceSectionListRequest.getCommunityId(), getServiceSectionListRequest.getServiceId());
			
			if (serviceSectionList != null && serviceSectionList.size() > 0) {
				getServiceSectionListResponse.setCommunityId(getServiceSectionListRequest.getCommunityId());
				getServiceSectionListResponse.setServiceId(getServiceSectionListRequest.getServiceId());
				getServiceSectionListResponse.setServiceSectionList(serviceSectionList);
			}

			return getServiceSectionListResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@Override
	public GetDashboardOverviewStatsResponse getDashboardOverviewStats(@Valid GetDashboardOverviewStatsRequest getDashboardOverviewStatsRequest, UserDTO userDTO) {
		logger.info("GetInvolvedServiceImpl - Inside getDashboardOverviewStats method");
		try {
			if(getDashboardOverviewStatsRequest.getCommunityId()!=null) {
				
				Query query = new Query();
				query.addCriteria(Criteria.where("communityId").is(getDashboardOverviewStatsRequest.getCommunityId()));
				query.addCriteria(Criteria.where("isActive").is(true));			
				long caseCount = mongoTemplate.count(query, CaseSetForService.class);
				
				//int users = mongoTemplate.findDistinct(query, "userId", CaseSetForService.class, Integer.class).size();
				AggregationOperation match = Aggregation.match(Criteria.where("communityId").is(getDashboardOverviewStatsRequest.getCommunityId()).andOperator(Criteria.where("isActive").is(true)));
				GroupOperation groupOperation = Aggregation.group("userId");
				CountOperation countOperation = Aggregation.count().as("total");
				Aggregation aggregation = Aggregation.newAggregation(match, groupOperation, countOperation);

				Document result = mongoTemplate.aggregate(aggregation, "caseset_service", Document.class)
				        .getUniqueMappedResult();
				Integer users = Objects.nonNull(result) ? result.getInteger("total") : 0;
				
				long userCount = mongoTemplate.count(query, User.class);
			
				GetDashboardOverviewStatsResponse getDashboardOverviewStatsResponse = new GetDashboardOverviewStatsResponse((int)caseCount,(int)users,(int) userCount);
			
			return getDashboardOverviewStatsResponse;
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
	public GetServiceEvidenceCaptureFlagsResponse getServiceEvidenceCaptureFlags(GetServiceEvidenceCaptureFlagsRequest getServiceEvidenceCaptureFlagsRequest,UserDTO userDTO) {

		logger.info("MasterServiceImpl - Inside getServiceEvidenceCaptureFlags method");
		
		try {
			
			if(getServiceEvidenceCaptureFlagsRequest.getCommunityId() != null && getServiceEvidenceCaptureFlagsRequest.getServiceId()!=null) {
				MasterService masterService = new MasterService();
			if(getServiceEvidenceCaptureFlagsRequest.getLanguageId() != null) {
				masterService = masterServiceRepository.findByCommunityIdAndLanguageIdAndServiceId(getServiceEvidenceCaptureFlagsRequest.getCommunityId(), getServiceEvidenceCaptureFlagsRequest.getLanguageId(), getServiceEvidenceCaptureFlagsRequest.getServiceId());
			}
			
			else {
				 masterService = masterServiceRepository.findByCommunityIdAndLanguageIdAndServiceId(getServiceEvidenceCaptureFlagsRequest.getCommunityId(),(long)1, getServiceEvidenceCaptureFlagsRequest.getServiceId());
			}
			
			if(masterService == null)
				throw new BadRequestException(ErrorMessages.NO_DATA_FOUND);
			
			GetServiceEvidenceCaptureFlagsResponse getServiceEvidenceCaptureFlagsResponse= new GetServiceEvidenceCaptureFlagsResponse(masterService.getIsImageCapture()!=null?masterService.getIsImageCapture():Boolean.TRUE,
					masterService.getIsCameraCapture()!=null?masterService.getIsCameraCapture():Boolean.TRUE,
							masterService.getIsVideoCapture()!=null?masterService.getIsVideoCapture():Boolean.TRUE,
									masterService.getIsAudioCapture()!=null?masterService.getIsAudioCapture():Boolean.TRUE);
			
			return getServiceEvidenceCaptureFlagsResponse;
		    
			}
				
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@Override
	public List<ServiceFilters> getQuestionsForAllService(
			GetQuestionsForAllServiceRequest getQuestionsForAllServiceRequest, UserDTO userDTO) {

		logger.info("GetInvolvedServiceImpl - Inside getQuestionsForAllService method");

		try {
			
			if(getQuestionsForAllServiceRequest.getCommunityId()!=null && getQuestionsForAllServiceRequest.getLanguageId()!=null) {
			List<ServiceFilters> serviceFiltersList = new ArrayList();
			
			List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderByServiceIdAsc(getQuestionsForAllServiceRequest.getCommunityId(),getQuestionsForAllServiceRequest.getLanguageId());
			
			for(MasterService ms : masterServiceList) {
				
				ServiceFilters serviceFilters = new ServiceFilters();
				
				GetQuestionsByServiceRequest request = new GetQuestionsByServiceRequest();
				
				request.setCommunityId(getQuestionsForAllServiceRequest.getCommunityId());	
				request.setServiceId(ms.getServiceId());
				request.setLanguageId(getQuestionsForAllServiceRequest.getLanguageId());
				List<GetQuestionsByServiceResponse> currentFilter = getQuestionsByServiceId(request, userDTO);
				serviceFilters.setServiceQuestions(currentFilter);	
				serviceFiltersList.add(serviceFilters);				
			}
			
			return serviceFiltersList;}
			
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String addOptionLabelMap( AddOptionLabelMapRequest addOptionLabelMapRequest, UserDTO userDTO) {
		logger.info("GetInvolvedServiceImpl - Inside  addOptionLabelMapService method");
		
		try {
			if(addOptionLabelMapRequest.getCommunityId()!=null) {
				
				if(optionLabelMapRepository.existsByCommunityId(addOptionLabelMapRequest.getCommunityId())) {
					
					//OptionsLabel optionLabel=optionLabelMapRepository.findByCommunityId(addOptionLabelMapRequest.getCommunityId());
					List<Label> existingLabel= new ArrayList();
					OptionsLabel newOptionsLabel= new OptionsLabel();
					
					
					newOptionsLabel.setCommunityId(addOptionLabelMapRequest.getCommunityId());
					newOptionsLabel.setId(addOptionLabelMapRequest.getId());
					for(Label reqLabel:addOptionLabelMapRequest.getOptionName()) {
						if(reqLabel.getLableId()!=null){
					existingLabel.add(reqLabel);
					newOptionsLabel.setOptionName(existingLabel);
					
					
					
				
					
				}else {
					Label lable=new Label();
				
					lable.setLableId(SequenceGenerator.generateSequence(Label.SEQUENCE_NAME_LABLEID));
					lable.setIsActive(reqLabel.getIsActive());
					lable.setLableName(reqLabel.getLableName());
					existingLabel.add(lable);
					newOptionsLabel.setOptionName(existingLabel);
					
					
				}
				optionLabelMapRepository.save(newOptionsLabel);
			}
				}
				else {
					
						
						OptionsLabel newOptionsLabel= new OptionsLabel();
						newOptionsLabel.setCommunityId(addOptionLabelMapRequest.getCommunityId());
						newOptionsLabel.setId(SequenceGenerator.generateSequence(OptionsLabel.SEQUENCE_NAME));
						List<Label> option=new ArrayList();
						Label lable=new Label();
						
						for(Label reqLabel:addOptionLabelMapRequest.getOptionName()) {
						if(reqLabel.getLableName()!=null) {
						lable.setIsActive(reqLabel.getIsActive());
						lable.setLableId(SequenceGenerator.generateSequence(Label.SEQUENCE_NAME_LABLEID));
						lable.setLableName(reqLabel.getLableName());
						option.add(lable);
						
						}
					}	newOptionsLabel.setOptionName(option);
						optionLabelMapRepository.save(newOptionsLabel);
				
				}
			}
			
			return AppMessages.MSG_OPTIONLABEL_ADDED;
		}
		catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	

	@Override
	public OptionsLabel getOptionLabelList(GetOptionLabelListRequest getOptionLabelListRequest, UserDTO userDTO) {
try {
			
			if(getOptionLabelListRequest.getCommunityId()!=null) {
			
			OptionsLabel optionsLabelList = optionLabelMapRepository.findByCommunityId(getOptionLabelListRequest.getCommunityId());
		
			return optionsLabelList;
			
			

		} 
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
}
	catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		
	}
	
	
	private void updateServiceData(MasterService masterService) {
		try {
			boolean checkServiceIndicatorData = serviceIndicatorDataRepository.existsByCommunityIdAndServiceIdAndLanguageId(
					masterService.getCommunityId(),masterService.getServiceId(),masterService.getLanguageId());
			
			if(checkServiceIndicatorData) {
				ServiceIndicatorData serviceIndicatorData = serviceIndicatorDataRepository.findByCommunityIdAndServiceIdAndLanguageId(masterService.getCommunityId(),masterService.getServiceId(),masterService.getLanguageId());
				serviceIndicatorData.setServiceName(masterService.getName());
				serviceIndicatorDataRepository.save(serviceIndicatorData);
			}
			else {
				List<ServiceIndicatorQuestionData> serviceIndicatorQuestionDataList = new LinkedList<>();
				
				ServiceIndicatorData serviceIndicatorData = new ServiceIndicatorData(SequenceGenerator.generateSequence(ServiceIndicatorData.SEQUENCE_NAME), 
						masterService.getCommunityId(), serviceIndicatorQuestionDataList, masterService.getServiceId(), masterService.getName() != null ? masterService.getName() : "", masterService.getLanguageId(),Boolean.TRUE);
				redisKeyUtils.deleteDataFromCache(masterService.getCommunityId(), RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
				redisKeyUtils.deleteDataFromCache(masterService.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

				serviceIndicatorDataRepository.save(serviceIndicatorData);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	private void addServiceAndIndicatorData(AddServiceQuestionRequest addServiceQuestionRequest,
			ServiceQuestions serviceQuestions) {
		try {
			List<ServiceIndicatorQuestionData> serviceIndicatorQuestionDataList = new LinkedList<>();
			
			MasterService masterService = masterServiceRepository.findByServiceIdAndLanguageId(addServiceQuestionRequest.getServiceId(),serviceQuestions.getLanguageId());
			
			ServiceIndicatorQuestionData serviceIndicatorQuestionData = new ServiceIndicatorQuestionData();
			serviceIndicatorQuestionData.setQuestionId(serviceQuestions.getServiceQuestionId());
			serviceIndicatorQuestionData.setQuestionName(serviceQuestions.getQuestion() != null ? serviceQuestions.getQuestion() : "");
			serviceIndicatorQuestionData.setSubQuestionId(0L);
			serviceIndicatorQuestionData.setLanguageId(serviceQuestions.getLanguageId());
			serviceIndicatorQuestionData.setOptionMap(addOptionMap(serviceQuestions.getOptionMap()));
			
			serviceIndicatorQuestionDataList.add(serviceIndicatorQuestionData);
			
			ServiceIndicatorData serviceIndicatorData = new ServiceIndicatorData(SequenceGenerator.generateSequence(ServiceIndicatorData.SEQUENCE_NAME), 
					addServiceQuestionRequest.getCommunityId(), serviceIndicatorQuestionDataList, addServiceQuestionRequest.getServiceId(), masterService.getName() != null ? masterService.getName() : "", serviceQuestions.getLanguageId(),Boolean.TRUE);
			
			serviceIndicatorDataRepository.save(serviceIndicatorData);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}

	private void addServiceIndicatorQuestionData(ServiceQuestions serviceQuestions) {
		try {
			ServiceIndicatorData serviceIndicatorData = serviceIndicatorDataRepository.findByCommunityIdAndServiceIdAndLanguageId(serviceQuestions.getCommunityId(),
					serviceQuestions.getServiceId(), serviceQuestions.getLanguageId());
			
			List<ServiceIndicatorQuestionData> updateServiceIndicatorQuestionList = serviceIndicatorData.getServiceIndicatorQuestionData();
			
			ServiceIndicatorQuestionData serviceIndicatorQuestionData = new ServiceIndicatorQuestionData();
			serviceIndicatorQuestionData.setQuestionId(serviceQuestions.getServiceQuestionId());
			serviceIndicatorQuestionData.setQuestionName(serviceQuestions.getQuestion() != null ? serviceQuestions.getQuestion() : "");
			serviceIndicatorQuestionData.setSubQuestionId(0L);
			serviceIndicatorQuestionData.setLanguageId(serviceQuestions.getLanguageId());
			serviceIndicatorQuestionData.setOptionMap(addOptionMap(serviceQuestions.getOptionMap()));
			updateServiceIndicatorQuestionList.add(serviceIndicatorQuestionData);
			
			serviceIndicatorData.setServiceIndicatorQuestionData(updateServiceIndicatorQuestionList);
			serviceIndicatorDataRepository.save(serviceIndicatorData);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}

	private LinkedHashMap<String, Integer> addOptionMap(Map<String, String> optionMap) {
		LinkedHashMap<String, Integer> optionDataMap = new LinkedHashMap<>();
		try {
			for (String keys : optionMap.values()) {
				optionDataMap.put(keys, 0);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return optionDataMap;
	}
	
	private void addServiceIndicatorDependentQuestionData(
			AddServiceDependentQuestionRequest addServiceDependentQuestionRequest,
			ServiceDependentQuestions serviceDependentQuestions) {
		try {
			ServiceIndicatorData serviceIndicatorData = serviceIndicatorDataRepository.findByCommunityIdAndServiceIdAndLanguageId(serviceDependentQuestions.getCommunityId(),
					addServiceDependentQuestionRequest.getServiceId(), serviceDependentQuestions.getLanguageId());
			
			List<ServiceIndicatorQuestionData> updateServiceIndicatorQuestionList = serviceIndicatorData.getServiceIndicatorQuestionData();
			
			ServiceIndicatorQuestionData serviceIndicatorQuestionData = new ServiceIndicatorQuestionData();
			serviceIndicatorQuestionData.setQuestionId(serviceDependentQuestions.getId());
			serviceIndicatorQuestionData.setQuestionName(serviceDependentQuestions.getQuestion() != null ? serviceDependentQuestions.getQuestion() : "");
			serviceIndicatorQuestionData.setSubQuestionId(serviceDependentQuestions.getSubQuestionId());
			serviceIndicatorQuestionData.setLanguageId(serviceDependentQuestions.getLanguageId());
			serviceIndicatorQuestionData.setOptionMap(addOptionMap(serviceDependentQuestions.getOptionMap()));
			updateServiceIndicatorQuestionList.add(serviceIndicatorQuestionData);
			
			serviceIndicatorData.setServiceIndicatorQuestionData(updateServiceIndicatorQuestionList);
			serviceIndicatorDataRepository.save(serviceIndicatorData);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	private void updateServiceIndicatorDependentQuestionData(
			@Valid EditServiceDependentQuestionRequest editServiceDependentQuestionRequest,
			ServiceDependentQuestions serviceDependentQuestions) {
		try {
			ServiceIndicatorData serviceIndicatorData = serviceIndicatorDataRepository.findByCommunityIdAndServiceIdAndLanguageId(editServiceDependentQuestionRequest.getCommunityId(),
					editServiceDependentQuestionRequest.getServiceId(), serviceDependentQuestions.getLanguageId());
			
			List<ServiceIndicatorQuestionData> updateServiceIndicatorQuestionList = serviceIndicatorData.getServiceIndicatorQuestionData();
			
			if(updateServiceIndicatorQuestionList.size()>0) {
				for(ServiceIndicatorQuestionData serviceIndicatorQuestionData : updateServiceIndicatorQuestionList) {
					if(serviceIndicatorQuestionData.getQuestionId().equals(serviceDependentQuestions.getId())) {
						LinkedHashMap<String,Integer> updateOptionMap= updateKeysOfServiceQuestionId(serviceIndicatorQuestionData.getOptionMap(),serviceDependentQuestions.getOptionMap());
						serviceIndicatorQuestionData.setOptionMap(updateOptionMap);
						updateServiceIndicatorQuestionList.add(serviceIndicatorQuestionData);
					}
					else {
						updateServiceIndicatorQuestionList.add(serviceIndicatorQuestionData);
					}
				}
			}
			serviceIndicatorData.setServiceIndicatorQuestionData(updateServiceIndicatorQuestionList);
			serviceIndicatorDataRepository.save(serviceIndicatorData);
		} catch (Exception e) {
			e.printStackTrace();
		}
	
		
	}

	private LinkedHashMap<String, Integer> updateKeysOfServiceQuestionId(LinkedHashMap<String, Integer> optionMap,Map<String, String> updateOptionMapForQuestionId) {
		LinkedHashMap<String,Integer> updateOptionMap = new LinkedHashMap<>();
		try {
			for (String keys : optionMap.keySet()) {
				for(String updateKeys : updateOptionMapForQuestionId.values()) {
					if(updateKeys.equalsIgnoreCase(keys)) {
						updateOptionMap.put(updateKeys, optionMap.get(updateKeys));
					}
					else {
						updateOptionMap.put(updateKeys,0);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return updateOptionMap;
	}


	private void updateServiceIndicatorQuestionData(ServiceQuestions serviceQuestions) {
		try {
			ServiceIndicatorData serviceIndicatorData = serviceIndicatorDataRepository.findByCommunityIdAndServiceIdAndLanguageId(serviceQuestions.getCommunityId(),
					serviceQuestions.getServiceId(), serviceQuestions.getLanguageId());
			
			List<ServiceIndicatorQuestionData> updateServiceIndicatorQuestionDataList = new LinkedList<>();
			
			List<ServiceIndicatorQuestionData> updateServiceIndicatorQuestionList = serviceIndicatorData.getServiceIndicatorQuestionData();
			
			if(updateServiceIndicatorQuestionList.size()>0) {
				for(ServiceIndicatorQuestionData serviceIndicatorQuestionData : updateServiceIndicatorQuestionList) {
					if(serviceIndicatorQuestionData.getQuestionId().equals(serviceQuestions.getServiceQuestionId())) {
						LinkedHashMap<String,Integer> updateOptionMap= updateKeysOfServiceQuestionId(serviceIndicatorQuestionData.getOptionMap(),serviceQuestions.getOptionMap());
						serviceIndicatorQuestionData.setQuestionName(serviceQuestions.getQuestion());
						serviceIndicatorQuestionData.setOptionMap(updateOptionMap);
						updateServiceIndicatorQuestionDataList.add(serviceIndicatorQuestionData);
					}
					else {
						updateServiceIndicatorQuestionDataList.add(serviceIndicatorQuestionData);
					}
				}
			}
			else {
				ServiceIndicatorQuestionData serviceIndicatorQuestionData = new ServiceIndicatorQuestionData();
				serviceIndicatorQuestionData.setQuestionId(serviceQuestions.getServiceQuestionId());
				serviceIndicatorQuestionData.setQuestionName(serviceQuestions.getQuestion() != null ? serviceQuestions.getQuestion() : "");
				serviceIndicatorQuestionData.setSubQuestionId(0L);
				serviceIndicatorQuestionData.setOptionMap(addOptionMap(serviceQuestions.getOptionMap()));
				serviceIndicatorQuestionData.setLanguageId(serviceQuestions.getLanguageId());
				serviceIndicatorQuestionData.setIsActive(Boolean.TRUE);
				updateServiceIndicatorQuestionDataList.add(serviceIndicatorQuestionData);
			}
			serviceIndicatorData.setServiceIndicatorQuestionData(updateServiceIndicatorQuestionDataList);

			serviceIndicatorDataRepository.save(serviceIndicatorData);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	private void deleteServiceData(String communityId, Long serviceId, Long languageId, Boolean isActive) {
try {
			
			if(Objects.isNull(languageId)) {
				List<ServiceIndicatorData> serviceIndicatorDataList = serviceIndicatorDataRepository.findByCommunityIdAndServiceId(communityId,
						serviceId);
				
				for(ServiceIndicatorData serviceIndicatorData : serviceIndicatorDataList) {
					List<ServiceIndicatorQuestionData> updateServiceIndicatorQuestionList = serviceIndicatorData.getServiceIndicatorQuestionData();
					
					List<ServiceIndicatorQuestionData> updateServiceIndicatorQuestionDataList = new LinkedList<>();
					
					if(updateServiceIndicatorQuestionList.size()>0) {
						for(ServiceIndicatorQuestionData serviceIndicatorQuestionData : updateServiceIndicatorQuestionList) {
							serviceIndicatorQuestionData.setIsActive(isActive);
							updateServiceIndicatorQuestionDataList.add(serviceIndicatorQuestionData);
						}
					}
					serviceIndicatorData.setServiceIndicatorQuestionData(updateServiceIndicatorQuestionDataList);
					serviceIndicatorData.setIsActive(isActive);
					redisKeyUtils.deleteDataFromCache(communityId, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
					redisKeyUtils.deleteDataFromCache(communityId, RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

					serviceIndicatorDataRepository.save(serviceIndicatorData);
				}
			}
			else {
				ServiceIndicatorData serviceIndicatorData = serviceIndicatorDataRepository.findByCommunityIdAndServiceIdAndLanguageId(communityId,
						serviceId, languageId);
				
				List<ServiceIndicatorQuestionData> updateServiceIndicatorQuestionList = serviceIndicatorData.getServiceIndicatorQuestionData();
				
				List<ServiceIndicatorQuestionData> updateServiceIndicatorQuestionDataList = new LinkedList<>();
				
				if(updateServiceIndicatorQuestionList.size()>0) {
					for(ServiceIndicatorQuestionData serviceIndicatorQuestionData : updateServiceIndicatorQuestionList) {
						serviceIndicatorQuestionData.setIsActive(isActive);
						updateServiceIndicatorQuestionDataList.add(serviceIndicatorQuestionData);
					}
				}
				serviceIndicatorData.setServiceIndicatorQuestionData(updateServiceIndicatorQuestionDataList);
				serviceIndicatorData.setIsActive(isActive);
				redisKeyUtils.deleteDataFromCache(communityId, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

				serviceIndicatorDataRepository.save(serviceIndicatorData);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	
		
	}
	
	
	private void deleteServiceIndicatorQuestionData(ServiceQuestions serviceQuestions) {
		try {
			ServiceIndicatorData serviceIndicatorData = serviceIndicatorDataRepository.findByCommunityIdAndServiceIdAndLanguageId(serviceQuestions.getCommunityId(),
					serviceQuestions.getServiceId(), serviceQuestions.getLanguageId());
			
			List<ServiceIndicatorQuestionData> updateServiceIndicatorQuestionList = serviceIndicatorData.getServiceIndicatorQuestionData();
			Integer index = 0;
			for(ServiceIndicatorQuestionData serviceIndicatorQuestionData : updateServiceIndicatorQuestionList) {
				if(serviceIndicatorQuestionData.getQuestionId().equals(serviceQuestions.getServiceQuestionId())) {
					serviceIndicatorQuestionData.setIsActive(serviceQuestions.getIsActive());
					updateServiceIndicatorQuestionList.set(index, serviceIndicatorQuestionData);
				}
				index++;
			}
			serviceIndicatorData.setServiceIndicatorQuestionData(updateServiceIndicatorQuestionList);
			redisKeyUtils.deleteDataFromCache(serviceQuestions.getCommunityId(),RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
			redisKeyUtils.deleteDataFromCache(serviceQuestions.getCommunityId(), RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			serviceIndicatorDataRepository.save(serviceIndicatorData);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	
	private void deleteServiceIndicatorDependentQuestionData(String communityId, Long serviceId, Long languageId,Long questionId,Boolean isActive) {
		try {
			ServiceIndicatorData serviceIndicatorData = serviceIndicatorDataRepository.findByCommunityIdAndServiceIdAndLanguageId(communityId,
					serviceId, languageId);
			
			List<ServiceIndicatorQuestionData> updateServiceIndicatorQuestionList = serviceIndicatorData.getServiceIndicatorQuestionData();
			Integer index = 0;
			for(ServiceIndicatorQuestionData serviceIndicatorQuestionData : updateServiceIndicatorQuestionList) {
				if(serviceIndicatorQuestionData.getQuestionId().equals(questionId)) {
					serviceIndicatorQuestionData.setIsActive(isActive);
					updateServiceIndicatorQuestionList.set(index, serviceIndicatorQuestionData);
				}
				index++;
			}
			serviceIndicatorData.setServiceIndicatorQuestionData(updateServiceIndicatorQuestionList);
			redisKeyUtils.deleteDataFromCache(communityId,RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);
			redisKeyUtils.deleteDataFromCache(communityId, RedisKeyUtils.GLOBAL_FILTERS, RedisKeyUtils.GET_INVOLVED_SERVICE_BY_COMMUNITY_ID_KEY);

			serviceIndicatorDataRepository.save(serviceIndicatorData);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public List<GetQuestionsByServiceResponse> getAllQuestionsByServiceIdForDashboard(
			@Valid GetAllQuestionsByServiceIdForDashboardRequest getAllQuestionsByServiceIdForDashboardRequest,
			UserDTO userDTO) {
		
		try {
		GetQuestionsByServiceRequest request = new GetQuestionsByServiceRequest();
		request.setCommunityId(getAllQuestionsByServiceIdForDashboardRequest.getCommunityId());
		request.setLanguageId(getAllQuestionsByServiceIdForDashboardRequest.getLanguageId());
		
		List<GetQuestionsByServiceResponse> response = new ArrayList<GetQuestionsByServiceResponse>();
		
		for(long serviceId : getAllQuestionsByServiceIdForDashboardRequest.getServiceIds()){
			
			try {
			request.setServiceId(serviceId);
			
			List<GetQuestionsByServiceResponse> currentQuestions = getQuestionsByServiceIdForDashboard(request,null);
			
			response.addAll(currentQuestions);
			}
			
			catch(Exception e) {
				logger.error(e);
			}
			
		}
		
		return response;
		
	} catch (BaseException e) {
		logger.error(e);
		throw e;

	} catch (Exception e) {
		logger.error(e);
		throw new InternalServerException();
	}
	
	}

	@Override
	public ServiceInfoFilter getServiceFilterQuestion(
			@Valid GetServiceFilterQuestion getAllQuestionsByServiceIdForDashboardRequest, UserDTO userDTO) {
		// TODO Auto-generated method stub
		ServiceInfoFilter responseFilter = new ServiceInfoFilter();

//		Query masterServiceQuery = new Query(
//				Criteria.where("communityId").is(getAllQuestionsByServiceIdForDashboardRequest.getCommunityId()))
//				.addCriteria(Criteria.where("languageId").is(getAllQuestionsByServiceIdForDashboardRequest.getLanguageId()))
//				.addCriteria(Criteria.where("isActive").is(true));
//		List<MasterService> serviceList = mongoTemplate.find(masterServiceQuery, MasterService.class);

		Query serviceQuestionQuery = new Query(
				Criteria.where("communityId").is(getAllQuestionsByServiceIdForDashboardRequest.getCommunityId()))
				.addCriteria(Criteria.where("languageId").is(getAllQuestionsByServiceIdForDashboardRequest.getLanguageId()))
				.addCriteria(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("commonIdentifier").regex("ForServiceFilter", "i"));
		List<ServiceQuestions> serviceQuestionList = mongoTemplate.find(serviceQuestionQuery, ServiceQuestions.class);
		List<Long> filteredQuestionId = new ArrayList<>();
				
		try {
		filteredQuestionId = serviceQuestionList.stream().map(ServiceQuestions::getServiceQuestionId).collect(Collectors.toList());
		}
		catch(Exception ex)
		{
			logger.error("Exception while getting questions ");
		}
//		Map<Long, String> serviceIdToNameMap = serviceList.stream()
//				.collect(Collectors.toMap(MasterService::getServiceId, MasterService::getName));

//		for (ServiceQuestions serviceQuestion : serviceQuestionList) {
//			if (responseMap.containsKey(serviceIdToNameMap.get(serviceQuestion.getServiceId()) + "_" + serviceQuestion.getServiceId())) {
//				
//				ServiceInfoFilter filter = new ServiceInfoFilter();
//				filter.setQuestionId(serviceQuestion.getId());
//				filter.setServiceId(serviceQuestion.getServiceId());
//				filter.setQuestion(serviceQuestion.getTitle());
//				filter.setOptionMap(serviceQuestion.getOptionMap());
//				List<ServiceInfoFilter> listFilter = responseMap.get(serviceIdToNameMap.get(serviceQuestion.getServiceId()) + "_" + serviceQuestion.getServiceId());
//				listFilter.add(filter);
//				responseMap.put(serviceIdToNameMap.get(serviceQuestion.getServiceId()) + "_" + serviceQuestion.getServiceId(),listFilter);
//			} else {
//
//				List<ServiceInfoFilter> listFilter = new LinkedList<ServiceInfoFilter>();
//				ServiceInfoFilter filter = new ServiceInfoFilter();
//				filter.setQuestionId(serviceQuestion.getId());
//				filter.setServiceId(serviceQuestion.getServiceId());
//				filter.setQuestion(serviceQuestion.getTitle());
//				filter.setOptionMap(serviceQuestion.getOptionMap());
//				listFilter.add(filter);
//				responseMap.put(serviceIdToNameMap.get(serviceQuestion.getServiceId()) + "_" + serviceQuestion.getServiceId(),listFilter);
//			}
//		}
		responseFilter.setOptionMap((serviceQuestionList!=null && !serviceQuestionList.isEmpty())? serviceQuestionList.get(0).getOptionMap():null);
		responseFilter.setQuestionIds(filteredQuestionId);
		responseFilter.setQuestionName((serviceQuestionList!=null && !serviceQuestionList.isEmpty())? serviceQuestionList.get(0).getQuestion():null);
		responseFilter.setQuestionTitle((serviceQuestionList!=null && !serviceQuestionList.isEmpty())? serviceQuestionList.get(0).getTitle():null);
		return responseFilter;

	}
	

	@Override
	public List<ThematicQuestionResponse> getThematicQuestionResponses(String communityId) {

		if (communityId == null || communityId.trim().isEmpty()) {
			logger.warn("Empty communityId received");
			return Collections.emptyList();
		}

		try {
			Query thematicQuery = new Query();
			thematicQuery.addCriteria(Criteria.where("communityId").is("fee5c0c217af285485abb2e583cb806c")
					.and("commonIdentifier").regex("Thematic area"));
			ServiceQuestions sq = mongoTemplate.findOne(thematicQuery, ServiceQuestions.class);

			if (sq == null) {
				logger.info("No thematic question found for communityId={}", communityId);
				return Collections.emptyList();
			}

			ThematicQuestionResponse response = new ThematicQuestionResponse(sq.getServiceQuestionId(),
					sq.getOptionMap());

			return Collections.singletonList(response);

		} catch (Exception e) {
			logger.error("Error fetching thematic questions for communityId={}", communityId, e);
			return Collections.emptyList();
		}
	}
	
	@Override
	public String updateCommonIdentifier(
			UpdateCommonIdentifierRequest request, 
	        UserDTO userDTO) {

	    logger.info("Service - updateCommonIdentifier - CommunityId: {}, SubQuestionId: {}, QuestionId: {}",
	            request.getCommunityId(), request.getSubQuestionId(), request.getQuestionId());

	    String result;

	    if (request.getSubQuestionId() != null) {
	        // Update in service_dependent_questions collection
	        result = updateServiceDependentQuestion(request);
	        
	    } else if (request.getQuestionId() != null) {
	        // Update in service_questions collection
	        result = updateServiceQuestion(request);
	        
	    } else {
	        throw new IllegalArgumentException("Either subQuestionId or questionId must be provided");
	    }

	    return result;
	}
	
	
	private String updateServiceDependentQuestion(UpdateCommonIdentifierRequest request) {

		Query query = new Query();
		query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
		query.addCriteria(Criteria.where("subQuestionId").is(request.getSubQuestionId()));

		Update update = new Update();

		if (request.getCommonIdentifier() != null && !request.getCommonIdentifier().isEmpty())
			update.set("commonIdentifier", request.getCommonIdentifier());

//		if (request.getGetCounterOptionMap() != null && !request.getGetCounterOptionMap().isEmpty()) {
//			update.set("getCounterOptionMap", request.getGetCounterOptionMap());
//		}
		
		if (request.getGetCounterOptionMap() != null 
		        && !request.getGetCounterOptionMap().isEmpty()) {

		    request.getGetCounterOptionMap().forEach((indicatorKey, optionMap) -> {

		        if (optionMap != null && !optionMap.isEmpty()) {
		            optionMap.forEach((optionKey, optionValue) -> {

		                update.set(
		                    "getCounterOptionMap." + indicatorKey + "." + optionKey,
		                    optionValue
		                );
		            });
		        }
		    });
		}
		if (request.getTimeFrameFilter() != null && !request.getTimeFrameFilter().isEmpty()) {

			// Fetch existing documents first
			List<Document> docs = mongoTemplate.find(query, Document.class, "survey_section_questions");

			for (Document doc : docs) {

				Map<String, String> existing = (Map<String, String>) doc.getOrDefault("timeFrameFilter",
						new HashMap<>());

				// Create merged map
				Map<String, String> merged = new HashMap<>(existing);
				merged.putAll(request.getTimeFrameFilter()); // new values override old ones
				update.set("timeFrameFilter", merged);
			}
		}

		UpdateResult updateResult = mongoTemplate.updateMulti(query, update, "survey_dependent_questions");

		if (updateResult.getModifiedCount() > 0) {
			return "Common Identifier updated successfully in survey_dependent_questions";
		} else {
			throw new ResourceNotFoundException("No record found in survey_dependent_questions with given criteria");
		}
	}
	
	private String updateServiceQuestion(UpdateCommonIdentifierRequest request) {

		Query query = new Query();
		query.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
		query.addCriteria(Criteria.where("surveySectionQuestionId").is(request.getQuestionId()));

		Update update = new Update();
		if (request.getCommonIdentifier() != null && !request.getCommonIdentifier().isEmpty())
			update.set("commonIdentifier", request.getCommonIdentifier());

		if (request.getGetCounterOptionMap() != null 
		        && !request.getGetCounterOptionMap().isEmpty()) {

		    request.getGetCounterOptionMap().forEach((indicatorKey, optionMap) -> {

		        if (optionMap != null && !optionMap.isEmpty()) {
		            optionMap.forEach((optionKey, optionValue) -> {

		                update.set(
		                    "getCounterOptionMap." + indicatorKey + "." + optionKey,
		                    optionValue
		                );
		            });
		        }
		    });
		}

		if (request.getTimeFrameFilter() != null && !request.getTimeFrameFilter().isEmpty()) {

			// Fetch existing documents first
			List<Document> docs = mongoTemplate.find(query, Document.class, "survey_section_questions");

			for (Document doc : docs) {

				Map<String, String> existing = (Map<String, String>) doc.getOrDefault("timeFrameFilter",
						new HashMap<>());

				// Create merged map
				Map<String, String> merged = new HashMap<>(existing);
				merged.putAll(request.getTimeFrameFilter()); // new values override old ones
				update.set("timeFrameFilter", merged);
			}
		}
	    
	    
	    UpdateResult updateResult = mongoTemplate.updateMulti(
	            query,
	            update,
	            "survey_section_questions"
	    );
 
	    if (updateResult.getModifiedCount() > 0) {
	        return "Common Identifier updated successfully in survey_section_questions";
	    } else {
	        throw new ResourceNotFoundException(
	            "No record found in survey_section_questions with given criteria"
	        );
	    }
	}

	
	
}