	package com.dure.imonitor.cases.service.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ValueRange;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.dure.imonitor.cases.pojo.*;
import com.dure.imonitor.cases.request.*;
import com.dure.imonitor.cases.response.*;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.*;
import org.bson.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.async.service.impl.CaseSurveyAggeratedAsyncImpl;
import com.dure.imonitor.async.service.impl.CasesetSurveyAsyncImpl;
import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.async.service.impl.UserServiceAsyncImpl;
import com.dure.imonitor.cases.dto.AnalyticCaseSetSurveyDateWiseDTO;
import com.dure.imonitor.cases.dto.SurveyBasicDetailsResponseDTO;
import com.dure.imonitor.cases.model.AnalyticCaseSetSurveyDateWise;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.CaseSetSurveySubmissionType;
import com.dure.imonitor.cases.model.ChannelCount;
import com.dure.imonitor.cases.model.SurveyAggregatedData;
import com.dure.imonitor.cases.model.SurveyIndicatorData;
import com.dure.imonitor.cases.model.SurveyIndicatorQuestionData;
import com.dure.imonitor.cases.model.TempSurveyIndicatorQuestionData;
import com.dure.imonitor.cases.repos.AnalyticCaseSetSurveyDateWiseRepository;
import com.dure.imonitor.cases.repos.AnalyticCaseSetSurveyRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveySubmissionTypeRepository;
import com.dure.imonitor.cases.repos.SurveyAggregatedDataRepository;
import com.dure.imonitor.cases.repos.SurveyIndicatorDataRepository;
import com.dure.imonitor.cases.service.CaseSetSurveyService;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.model.ServerConfiguration;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.community.pojo.SurveyInfoFilters;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.request.GetIndicatorCountQuestionWiseRequest;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.config.FileToByteArray;
import com.dure.imonitor.core.config.PermissionConfig;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.DatabaseSequence;
import com.dure.imonitor.core.utils.ExcelToJSONConverter;
import com.dure.imonitor.core.utils.ResponseUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.core.utils.analytics.CaseSetSurveyAnalyticsUtils;
import com.dure.imonitor.getinvolved.model.MasterSurvey;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveyScoreDetails;
import com.dure.imonitor.getinvolved.model.SurveySection;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.model.SurveyWeightageLegends;
import com.dure.imonitor.getinvolved.repos.MasterSurveyRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveyDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveySectionQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveySectionRepository;
import com.dure.imonitor.getinvolved.repos.SurveyWeightageLegendsRepository;
import com.dure.imonitor.getinvolved.repos.SuvreyScoreDetailsRepository;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.request.GetSurveySectionQuestionsBySectionIdRequest;
import com.dure.imonitor.getinvolved.response.DependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.GetSurveySectionQuestionsBySectionIdResponse;
import com.dure.imonitor.getinvolved.response.RegistrationDependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionResponse;
import com.dure.imonitor.getinvolved.response.SurveyQuestionnaireResponse;
import com.dure.imonitor.getinvolved.service.impl.RegistrationServiceImpl;
import com.dure.imonitor.getinvolved.service.impl.SurveyServiceImpl;
import com.dure.imonitor.master.model.MasterChannelType;
import com.dure.imonitor.master.model.MasterCountryCommunitywise;
import com.dure.imonitor.master.model.MasterDistrictCommunitywise;
import com.dure.imonitor.master.model.MasterFacilitySurveyLinking;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.master.pojo.NearmeWiseIndicator;
import com.dure.imonitor.master.repos.MasterChannelTypeRepository;
import com.dure.imonitor.master.repos.MasterCountryCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterDistrictCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterFacilitySurveyLinkingRepository;
import com.dure.imonitor.master.repos.MasterProvinceCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterRoleTypeRepository;
import com.dure.imonitor.nearme.model.GeoCodeParser;
import com.dure.imonitor.nearme.model.Nearme;
import com.dure.imonitor.nearme.repos.NearmeRepository;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.opendashboard.pojo.GlobalFilter;
import com.dure.imonitor.opendashboard.request.GlobalCountersRequest;
import com.dure.imonitor.twilio.survey.models.TwilioRequestResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.dure.imonitor.user.pojo.UserRegQuestionOptionData;
import com.dure.imonitor.user.pojo.UserRegistrationQuestion;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.repos.RoleSpecificContentRepository;
import com.dure.imonitor.user.repos.UserAggregatedDataRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.request.AddApplicantRequest;
import com.dure.imonitor.user.request.GetApplicantByFilterRequest;
import com.dure.imonitor.user.response.AddApplicantResponse;
import com.dure.imonitor.user.response.GetApplicantByFilterResponse;
import com.dure.imonitor.user.service.impl.RoleAuthorityServiceImpl;
import com.dure.imonitor.user.service.impl.UserServiceImpl;
import com.dure.imonitor.user.service.impl.UserServiecImplHelper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.gson.Gson;
import com.mongodb.BasicDBObject;
import com.mongodb.client.result.UpdateResult;

import jakarta.validation.Valid;
import net.sf.json.JSONArray;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;

@Service
public class CaseSetSurveyServiceImpl implements CaseSetSurveyService {

	private static final Logger logger = LogManager.getLogger(CaseSetSurveyServiceImpl.class);

	@Autowired
	CaseSetSurveyRepository caseSetSurveyRepository;

	@Autowired
	MasterSurveyRepository masterSurveyRepository;

	@Autowired
	CaseSetSurveySubmissionTypeRepository caseSetSurveySubmissionTypeRepository;

	@Autowired
	AnalyticCaseSetSurveyRepository analyticCaseSetSurveyRepository;

	@Autowired
	AnalyticCaseSetSurveyDateWiseRepository analyticCaseSetSurveyDateWiseRepository;

	@Autowired
	CaseSetSurveyAnalyticsUtils caseSetSurveyAnalyticsUtils;

	@Autowired
	SurveySectionQuestionsRepository surveySectionQuestionsRepository;

	@Autowired
	CommunityRepository communityRepository;

	@Autowired
	SurveyDependentQuestionsRepository surveyDependentQuestionsRepository;
	
	@Autowired
	MasterChannelTypeRepository masterChannelTypeRepository;
	
	@Autowired
	UserRegistrationInfoRepository userRegistrationInfoRepository;
	
	@Autowired
	SurveyWeightageLegendsRepository surveyWeightageLegendsRepository;
	
	@Autowired
	SuvreyScoreDetailsRepository suvreyScoreDetailsRepository;
	
	@Autowired
	UserRepository userRepository;
	
	@Autowired
	SurveyServiceImpl surveyServiceImpl;

	@Autowired
	MongoTemplate mongoTemplate;

	@Autowired
	RegistrationQuestionsRepository registrationQuestionsRepository;
	
	@Autowired
	RegistrationDependentQuestionsRepository registrationDependentQuestionsRepository;
	
	@Autowired
	MasterRoleTypeRepository masterRoleTypeRepository;
	
	@Autowired
	MasterCommunityRoleRepository masterCommunityRoleRepo;
	
	@Autowired
	RegistrationServiceImpl registrationServiceImpl;
	
	@Value("${dure.community.linelist.excel.path}")
    private String communitylinelistpath;
	
	@Autowired
	UserServiceImpl userServiceImpl;
	

	@Value("${dure.survey.cases.upload.path}")
	private String surveyCasesUploadPath;
	
	@Autowired
	private FileToByteArray fileToByteArray;
	
	@Autowired
	private CaseSetServiceImpl caseSetServiceImpl;
	
	@Autowired
	private SurveyIndicatorDataRepository surveyIndicatorDataRepository;
	
	@Autowired 
	MasterFacilitySurveyLinkingRepository masterFacilitySurveyLinkingRepository;
	
	@Autowired
	NearmeRepository nearmeRepository;

	@Autowired
	CommunityServiceImpl communityServiceImpl;

  @Value("${dure.survey.analytics.excel.path}")
	private String surveyAnalyticsExcelPath;
	
	//@Autowired
	//private ChangeStreamConfig changeStreamConfig;
  
  	@Autowired
	private RoleSpecificContentRepository roleSpecificContentRepository;
  	
  	@Autowired
	private RoleAuthorityServiceImpl roleAuthorityServiceImpl;
  	
	@Autowired
	private MasterCountryCommunitywiseRepository masterCountryCommunitywiseRepository;
	
	@Autowired
	private MasterProvinceCommunitywiseRepository masterProvinceCommunitywiseRepository;
	
	@Autowired
	private MasterDistrictCommunitywiseRepository masterDistrictCommunitywiseRepository;
	
	@Autowired
	private UserAggregatedDataRepository userAggregatedDataRepository;
	
	@Autowired
	private SurveyAggregatedDataRepository surveyAggregatedDataRepository;

	@Autowired
	private com.dure.imonitor.project.service.ProjectTaggingService projectTaggingService;
	
	@Value("${dure.bulk.surveys.upload.path}")
	private String downloadBulkSurveysUploadPath;
	
	@Autowired
	private MasterCommunityRoleRepository communityRoleRepository;
	
	@Autowired
	private SurveySectionRepository surveySectionRepository;
	
	@Value("${dure.reversegeocode.apikey}")
	private String apikey;
	
	@Autowired
	CasesetSurveyAsyncImpl casesetSurveyAsyncImpl;
	
	@Autowired
	private CacheManager cacheManager;
	
	@Autowired
	private CaseSurveyAggeratedAsyncImpl caseSurveyAggeratedAsyncImpl;
	
	@Value("${dure.report.assistedUser.excel.path:null}")
	private String assistedUserFilePath;
		
	@Value("${assisted.communityId:e35272e4e1c3a84cf32dc071240d80b6}")
	private String communityId;
	
	@Value("${dure.isScheduled:true}")
	private boolean isScheduled;
	
	@Lazy
	@Autowired
	private PDFAsyncServiceImpl asyncServiceImpl;
	
	@Autowired
	private UserServiceAsyncImpl userServiceAsyncImpl ;
	
	@Autowired
	private UserServiecImplHelper userServiecImplHelper;
	
	@Override
	public AddCaseSetForSurveyResponse addCaseSetForSurvey(AddCaseSetSurveyRequest addCaseSetSurveyRequest, UserDTO userDTO) {

		logger.info("CaseSetSurveyServiceImpl - Inside addCaseSetSurvey method");
		try {
			Integer score=0;
			AddCaseSetForSurveyResponse addCaseSetForSurveyResponse=new AddCaseSetForSurveyResponse();
			
			if (masterSurveyRepository.existsBySurveyIdAndLanguageId(addCaseSetSurveyRequest.getSurveyId(),
					addCaseSetSurveyRequest.getLanguageId())) {

				MasterSurvey masterSurvey = masterSurveyRepository.findBySurveyIdAndLanguageId(
						addCaseSetSurveyRequest.getSurveyId(), addCaseSetSurveyRequest.getLanguageId());

				if (caseSetSurveySubmissionTypeRepository.existsByName(addCaseSetSurveyRequest.getSubmissionType())) {
					CaseSetSurveySubmissionType caseSetSurveySubmissionType = caseSetSurveySubmissionTypeRepository
							.findByName(addCaseSetSurveyRequest.getSubmissionType());
					addCaseSetSurveyRequest.setSubmissionTypeId(caseSetSurveySubmissionType.getId());
				} else {
					CaseSetSurveySubmissionType caseSetSurveySubmissionType = new CaseSetSurveySubmissionType(
							SequenceGenerator.generateSequence(CaseSetSurveySubmissionType.SEQUENCE_NAME),
							addCaseSetSurveyRequest.getSubmissionType());
					caseSetSurveySubmissionType.setCreatedDate(CommonUtils.getCurrentDate());
					CaseSetSurveySubmissionType savedCaseSetSurveySubmissionType = caseSetSurveySubmissionTypeRepository
							.save(caseSetSurveySubmissionType);
					addCaseSetSurveyRequest.setSubmissionTypeId(savedCaseSetSurveySubmissionType.getId());
				}

				if (addCaseSetSurveyRequest.getCommunicationDetails() != null
						&& addCaseSetSurveyRequest.getCommunicationDetails().getChannel() != null
						&& addCaseSetSurveyRequest.getServiceType() != null
						&& addCaseSetSurveyRequest.getCommunicationDetails().getChannel().equalsIgnoreCase("bot")) {
					addCaseSetSurveyRequest.getCommunicationDetails()
							.setChannel("bot_".concat(addCaseSetSurveyRequest.getServiceType()));
				}
				Date offlineDate = null;
				if (Objects.nonNull(addCaseSetSurveyRequest.getOfflineDate())
						&& !addCaseSetSurveyRequest.getOfflineDate().isEmpty()) {
					offlineDate = CommonUtils.getDate(addCaseSetSurveyRequest.getOfflineDate());
				}
				
				Long caseSetSurvyeId=null;
				if(Objects.isNull(addCaseSetSurveyRequest.getId()))
					caseSetSurvyeId = SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME);
				else
					caseSetSurvyeId = addCaseSetSurveyRequest.getId();
				
				CaseSetSurvey caseSetSurvey = new CaseSetSurvey(
						caseSetSurvyeId,null,
						addCaseSetSurveyRequest.getCommunityId(), addCaseSetSurveyRequest.getLanguageId(),
						addCaseSetSurveyRequest.getUserId(),
						addCaseSetSurveyRequest.getSocialUID() != null ? addCaseSetSurveyRequest.getSocialUID() : null,
						addCaseSetSurveyRequest.getSurveyId(), masterSurvey.getName(),
						addCaseSetSurveyRequest.getSectionId(), addCaseSetSurveyRequest.getSubmissionTypeId(),
						addCaseSetSurveyRequest.getSubmissionType(), addCaseSetSurveyRequest.getUserDetails(),
						addCaseSetSurveyRequest.getQuestionResponse(), offlineDate,
						addCaseSetSurveyRequest.getSnatchbotUserId() != null
								? addCaseSetSurveyRequest.getSnatchbotUserId()
								: "",
						true, addCaseSetSurveyRequest.getCommunicationDetails() != null ? addCaseSetSurveyRequest.getCommunicationDetails() : null, null, null, null, 0, null, null, false, addCaseSetSurveyRequest.getSurveyStatus() != null ? addCaseSetSurveyRequest.getSurveyStatus() : null, null, null, null,
						addCaseSetSurveyRequest.getHealthWorkerId() != null ? addCaseSetSurveyRequest.getHealthWorkerId() : null,
								addCaseSetSurveyRequest.getHealthWorkerUserName() != null ? addCaseSetSurveyRequest.getHealthWorkerUserName() : null, addCaseSetSurveyRequest.getName(),                        // ✅ added here
									    addCaseSetSurveyRequest.getOrganizationName() );

				caseSetSurvey.setCreatedDate(CommonUtils.getCurrentDate());
				
				
				if(caseSetSurvey.getUserId() != null) {
					User user = userRepository.findByIdAndIsActiveTrue(caseSetSurvey.getUserId());
					if(user != null) {
						caseSetSurvey.setUserName(user.getUserName() != null ? user.getUserName() : "");
					}
				}
				if(addCaseSetSurveyRequest.getLocationDetails()!=null
						&& addCaseSetSurveyRequest.getLocationDetails().getProvince()!=null)				{
					caseSetSurvey.setLocationDetails(addCaseSetSurveyRequest.getLocationDetails());
				}
				else
				{
				LocationDetails locationDetails = new LocationDetails();
				if (addCaseSetSurveyRequest.getUserDetails() != null
						&& addCaseSetSurveyRequest.getUserDetails().getLocation() != null
						&& addCaseSetSurveyRequest.getUserDetails().getLocation().getCoordinates() != null
						&& !addCaseSetSurveyRequest.getUserDetails().getLocation().getCoordinates().isEmpty()
						&& addCaseSetSurveyRequest.getUserDetails().getLocation().getCoordinates().get(0) != null
						&& !addCaseSetSurveyRequest.getUserDetails().getLocation().getCoordinates().get(0)
								.toString().isEmpty()
						&& addCaseSetSurveyRequest.getUserDetails().getLocation().getCoordinates().get(1) != null
						&& !addCaseSetSurveyRequest.getUserDetails().getLocation().getCoordinates().get(1)
								.toString().isEmpty()) {
					try {
						Query querynew = new Query(Criteria.where("_id").is(addCaseSetSurveyRequest.getCommunityId()));
						ServerConfiguration serverConfiguration = mongoTemplate.findOne(querynew, ServerConfiguration.class);
						
						locationDetails = new GeoCodeParser().getLocationInfo(
								addCaseSetSurveyRequest.getUserDetails().getLocation().getCoordinates().get(0)
										.toString(),
										addCaseSetSurveyRequest.getUserDetails().getLocation().getCoordinates().get(1)
										.toString(),
								apikey, serverConfiguration);
					} catch (Exception e) {
						locationDetails = new LocationDetails();
					}
				} else {
					locationDetails = new LocationDetails();
				}
				caseSetSurvey.setLocationDetails(locationDetails);
			}
				if(addCaseSetSurveyRequest.getNearmeCaseIdDetails()!=null) {
					caseSetSurvey.setNearmeCaseIdDetails(addCaseSetSurveyRequest.getNearmeCaseIdDetails());
				}	
				
				if (addCaseSetSurveyRequest.getCurrentAppVersion() != null)
					caseSetSurvey.setCurrentAppVersion(addCaseSetSurveyRequest.getCurrentAppVersion());
				if (addCaseSetSurveyRequest.getCountryfromSurvey() != null)
					caseSetSurvey.setCountryfromSurvey(addCaseSetSurveyRequest.getCountryfromSurvey());
				try {
					caseSetSurvey.setProjectIds(projectTaggingService.resolveProjectIds(
							caseSetSurvey.getCommunityId(), caseSetSurvey.getSurveyId(),
							com.dure.imonitor.project.service.impl.ProjectTaggingServiceImpl.ITEM_TYPE_SURVEY,
							caseSetSurvey.getCreatedDate(), null, caseSetSurvey.getLocationDetails()));
				} catch (Exception projectTagEx) {
					logger.error("Project tagging failed for survey case", projectTagEx);
				}
				CaseSetSurvey tempSurvey=caseSetSurveyRepository.save(caseSetSurvey);
				if(masterSurvey.getIsSectionEnabled() != null && masterSurvey.getIsSectionEnabled()) {
					tempSurvey.setSectionRefId(addCaseSetSurveyRequest.getRefIdForMultipleSections()!=null?addCaseSetSurveyRequest.getRefIdForMultipleSections():tempSurvey.getId());
					caseSetSurveyRepository.save(tempSurvey);
				}
				if(masterSurvey.getSurveyScoreFlag()) {
					if(!addCaseSetSurveyRequest.getUnAdisFlag()) {
					addCaseSetForSurveyResponse.setScoreFlag(Boolean.TRUE);
					if(surveyWeightageLegendsRepository.existsByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveTrue(addCaseSetSurveyRequest.getCommunityId(),addCaseSetSurveyRequest.getSurveyId(),
							addCaseSetSurveyRequest.getSectionId(),addCaseSetSurveyRequest.getLanguageId())) {
						SurveyWeightageLegends swl = surveyWeightageLegendsRepository.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveTrue(
										addCaseSetSurveyRequest.getCommunityId(), addCaseSetSurveyRequest.getSurveyId(),
										addCaseSetSurveyRequest.getSectionId(),
										addCaseSetSurveyRequest.getLanguageId());
						score = getScore(caseSetSurvey); // to calculate the score of survey
						for (Map.Entry<String, String> legends : swl.getLegends().entrySet()) {
							String[] range = legends.getValue().split("-", 2);
							ValueRange vr = ValueRange.of(Long.valueOf(range[0]), Long.valueOf(range[1]));
							if (vr.isValidIntValue(score)) {
								addCaseSetForSurveyResponse.setMessasge(legends.getKey());
							}
						}
						Map<String, Integer> scoreDetails = new HashMap<>();
						if(addCaseSetForSurveyResponse.getMessasge() != null)
							scoreDetails.put(addCaseSetForSurveyResponse.getMessasge(), score);
						else
							scoreDetails = new HashMap<>();
						SurveyScoreDetails ssd = new SurveyScoreDetails(
								SequenceGenerator.generateSequence(SurveyScoreDetails.SURVEY_SEQUENCE_NAME),
								caseSetSurvey.getCommunityId(), caseSetSurvyeId, caseSetSurvey.getUserId(),
								caseSetSurvey.getSurveyId(),
								caseSetSurvey.getSectionId() != null ? caseSetSurvey.getSectionId() : 0L,
								caseSetSurvey.getLanguageId(), scoreDetails);
						suvreyScoreDetailsRepository.save(ssd);
						}
					/*if (surveyWeightageLegendsRepository.existsByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveTrue(
							addCaseSetSurveyRequest.getCommunityId(), addCaseSetSurveyRequest.getSurveyId(),
							addCaseSetSurveyRequest.getLanguageId())) {
						SurveyWeightageLegends swl = surveyWeightageLegendsRepository
								.findByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveTrue(
										addCaseSetSurveyRequest.getCommunityId(), addCaseSetSurveyRequest.getSurveyId(),
										addCaseSetSurveyRequest.getLanguageId());
						score = getScore(caseSetSurvey); // to calculate the score of survey

						for (Map.Entry<String, String> legends : swl.getLegends().entrySet()) {
							String[] range = legends.getValue().split("-", 2);
							ValueRange vr = ValueRange.of(Long.valueOf(range[0]), Long.valueOf(range[1]));
							if (vr.isValidIntValue(score)) {
								addCaseSetForSurveyResponse.setMessasge(legends.getKey());

							}
						}
						Map<String, Integer> scoreDetails = new HashMap<>();
						scoreDetails.put(addCaseSetForSurveyResponse.getMessasge(), score);
						SurveyScoreDetails ssd = new SurveyScoreDetails(
								SequenceGenerator.generateSequence(SurveyScoreDetails.SURVEY_SEQUENCE_NAME),
								caseSetSurvey.getCommunityId(), caseSetSurvyeId, caseSetSurvey.getUserId(),
								caseSetSurvey.getSurveyId(),
								caseSetSurvey.getSectionId() != null ? caseSetSurvey.getSurveyId() : 0L,
								caseSetSurvey.getLanguageId(), scoreDetails);
						suvreyScoreDetailsRepository.save(ssd);
					}*/
					}
					else {
						
						if(userRegistrationInfoRepository.existsByUserIdAndCommunityId(addCaseSetSurveyRequest.getUserId(), addCaseSetSurveyRequest.getCommunityId())) {
							Boolean existingFlag=Boolean.FALSE;
							String nearmeName=null;
						UserRegistrationInfo userRegInfo=userRegistrationInfoRepository.findByCommunityIdAndUserId(addCaseSetSurveyRequest.getCommunityId(),addCaseSetSurveyRequest.getUserId());
						for(RegistrationInfo qr:userRegInfo.getRegistrationInfoList().getRegistrationInfo()) {
							if(qr.getName().equalsIgnoreCase("Name and address of the center")) {
								nearmeName=qr.getResponse().get(0);
							}
						}
						List<Long> surveyIds=new ArrayList<>();
						surveyIds.add(addCaseSetSurveyRequest.getSurveyId());
						if(masterFacilitySurveyLinkingRepository.existsByCommunityIdAndSurveyIdIn(addCaseSetSurveyRequest.getCommunityId() ,surveyIds)){
							MasterFacilitySurveyLinking facilityDetails=masterFacilitySurveyLinkingRepository.findBySurveyIdInAndCommunityId(surveyIds, addCaseSetSurveyRequest.getCommunityId());
							if(facilityDetails.getNearmeCaseCount()!=null && facilityDetails.getNearmeCaseCount().size()>0 && !facilityDetails.getNearmeCaseCount().isEmpty()){
						for(NearmeWiseIndicator nearmeCasesCount :facilityDetails.getNearmeCaseCount()) {
							if(nearmeCasesCount.getNearmeName().equalsIgnoreCase(nearmeName)) {
								existingFlag=Boolean.TRUE;
							Map<String, Map<String,Integer>> indicatorCountTemp=new HashMap<>();
							Map<String, Map<String,Integer>> indicatorCount=getIndicatorWiseScore(caseSetSurvey,nearmeCasesCount.getIndicatorCountFacilityWise()!=null?nearmeCasesCount.getIndicatorCountFacilityWise():indicatorCountTemp);
							nearmeCasesCount.setSurveySubmiitedCount(nearmeCasesCount.getSurveySubmiitedCount()+1l);
							nearmeCasesCount.setIndicatorCountFacilityWise(indicatorCount);
							masterFacilitySurveyLinkingRepository.save(facilityDetails);					
							}
						}
						if(!existingFlag) {
							NearmeWiseIndicator nearmeWiseIndicator=new NearmeWiseIndicator();
							nearmeWiseIndicator.setNearmeName(nearmeName);
							nearmeWiseIndicator.setSurveySubmiitedCount(1l);
							Map<String, Map<String,Integer>> indicatorCountTemp=new HashMap<>();
							Map<String, Map<String,Integer>> indicatorCount=getIndicatorWiseScore(caseSetSurvey,indicatorCountTemp);
							nearmeWiseIndicator.setIndicatorCountFacilityWise(indicatorCount);			
							facilityDetails.getNearmeCaseCount().add(nearmeWiseIndicator);
							masterFacilitySurveyLinkingRepository.save(facilityDetails);		
							
						}
						}
							else {
								NearmeWiseIndicator nearmeWiseIndicator=new NearmeWiseIndicator();
								List<NearmeWiseIndicator> nearmeCaseCountList=new ArrayList<>();
								nearmeWiseIndicator.setNearmeName(nearmeName);
								nearmeWiseIndicator.setSurveySubmiitedCount(1l);
								Map<String, Map<String,Integer>> indicatorCountTemp=new HashMap<>();
								Map<String, Map<String,Integer>> indicatorCount=getIndicatorWiseScore(caseSetSurvey,indicatorCountTemp);
								nearmeWiseIndicator.setIndicatorCountFacilityWise(indicatorCount);			
								nearmeCaseCountList.add(nearmeWiseIndicator);
								facilityDetails.setNearmeCaseCount(nearmeCaseCountList);
								masterFacilitySurveyLinkingRepository.save(facilityDetails);		
							}
						}
					}
					}
				}
				addCaseSetForSurveyResponse.setScore(score);
				caseSetSurveyAnalyticsUtils.addCaseSetSurveyAnalytics(addCaseSetSurveyRequest, masterSurvey.getName());
				logger.info(score);
				
				try {
					/* casesetSurveyAsyncImpl.addSurveyIndicatorData(addCaseSetSurveyRequest); */
					casesetSurveyAsyncImpl.addSurveysAggregatedData(caseSetSurvey);
				} catch (Exception e) {
					// TODO: handle exception
				}
				try {
					//userServiceAsyncImpl.trackNewSurvey(addCaseSetSurveyRequest.getCommunityId());
				} catch (Exception e) {

				}
				
				//changeStreamConfig.getStreamData();
				addCaseSetForSurveyResponse.setCaseRefId(tempSurvey.getId());
				return addCaseSetForSurveyResponse;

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
	

	/*private Integer getIndexFromSurveyIndicatorQuestionData(Integer dataIndex, JSONArray dataArray,
			String communityId,Long surveyId,Long languageId) {
		Integer index = 0;
		try {
			SurveyIndicatorData surveyIndicatorLanguageSpecificData = surveyIndicatorDataRepository.findByCommunityIdAndSurveyIdAndLanguageId(
					communityId,surveyId,languageId);	
			if(surveyIndicatorLanguageSpecificData.getSurveyIndicatorQuestionData() != null && surveyIndicatorLanguageSpecificData.getSurveyIndicatorQuestionData().size()>0) {
				SurveyIndicatorQuestionData surveyIndicatorQuestionData = surveyIndicatorLanguageSpecificData.getSurveyIndicatorQuestionData().get(dataIndex);
				for(int h=0;h<dataArray.size();h++) {
					if(dataArray != null && dataArray.size()>0) {
						if(Long.valueOf(String.valueOf(dataArray.getJSONObject(h).get("surveyQuestionId"))).equals(surveyIndicatorQuestionData.getQuestionId())) {
							index = h;
							break;
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return index;
	}*/

	
	
	private Integer getScore(CaseSetSurvey caseSetSurvey) {
		// to calculate the score of survey section questionso
		int count = 0;
		List<SurveySectionQuestions> ssq = surveySectionQuestionsRepository.findByCommunityIdAndSurveyIdAndLanguageId(
				caseSetSurvey.getCommunityId(), caseSetSurvey.getSurveyId(), caseSetSurvey.getLanguageId());
		if (caseSetSurvey.getQuestionResponse() != null) {
			for (QuestionResponse qr : caseSetSurvey.getQuestionResponse()) {
				for (SurveySectionQuestions ss : ssq) {
					if (ss.getSurveySectionQuestionId().equals(qr.getId()))
						if (!qr.getType().equalsIgnoreCase("checkbox") && ss.getOptionWeightageMap() != null
								&& !ss.getOptionWeightageMap().isEmpty()) {
							for (Map.Entry<String, Integer> entry : ss.getOptionWeightageMap().entrySet()) {
								if (entry.getKey().equalsIgnoreCase(qr.getResponse().getValue().getString(0))) {
									count = count + entry.getValue();
								}
							}
							if (qr.getDependentQuestionResponse() != null
									&& !qr.getDependentQuestionResponse().isEmpty()) {
								count = count + getDepQuesCount(qr.getDependentQuestionResponse(), count);
							}

						}else if (qr.getType().equalsIgnoreCase("checkbox") && ss.getOptionWeightageMap() != null
								&& !ss.getOptionWeightageMap().isEmpty()) {
							for (Object response : qr.getResponse().getValue()) {
								for (Map.Entry<String, Integer> entry : ss.getOptionWeightageMap().entrySet()) {
									if (entry.getKey().equalsIgnoreCase(response.toString())) {
										count = count + entry.getValue();
									}
								}

							}

							if (qr.getDependentQuestionResponse() != null
									&& !qr.getDependentQuestionResponse().isEmpty()) {
								count = count + getDepQuesCount(qr.getDependentQuestionResponse(), count);

							}
						}
				}
			}

		}
		return count;
	}

	private int getDepQuesCount(List<QuestionResponse> dependentQuestionResponse, int count) {
		// to calculate the score of dependent survey section questions

		for (QuestionResponse depQr : dependentQuestionResponse) {
			if (surveyDependentQuestionsRepository.existsById(depQr.getId())) {
				SurveyDependentQuestions ssq = surveyDependentQuestionsRepository.findById(depQr.getId()).get();
				if (!depQr.getType().equalsIgnoreCase("checkbox") && !ssq.getOptionWeightageMap().isEmpty()) {
					for (Map.Entry<String, Integer> entry : ssq.getOptionWeightageMap().entrySet()) {
						if (entry.getKey() == depQr.getResponse().getValue().getString(0)) {
							count = count + entry.getValue();
						}
					}
				} else if (depQr.getType().equalsIgnoreCase("checkbox") && !ssq.getOptionWeightageMap().isEmpty()) {
					for (Object response : depQr.getResponse().getValue()) {
						for (Map.Entry<String, Integer> entry : ssq.getOptionWeightageMap().entrySet()) {
							if (entry.getKey().equalsIgnoreCase(response.toString())) {
								count = count + entry.getValue();
							}
						}

					}

				}

				if (depQr.getDependentQuestionResponse() != null && !depQr.getDependentQuestionResponse().isEmpty()) {
					count = count + getDepQuesCount(depQr.getDependentQuestionResponse(), count);
				}
			}
		}

		return count;
	}
	
	
	private Map<String, Map<String,Integer>> getIndicatorWiseScore(CaseSetSurvey caseSetSurvey,Map<String, Map<String,Integer>> indicatorCount) {
		// to calculate the score of survey section questionso
		//int count = 0;

		List<SurveySectionQuestions> ssq = surveySectionQuestionsRepository.findByCommunityIdAndSurveyIdAndLanguageId(
				caseSetSurvey.getCommunityId(), caseSetSurvey.getSurveyId(), caseSetSurvey.getLanguageId());
		if (caseSetSurvey.getQuestionResponse() != null) {
			for (QuestionResponse qr : caseSetSurvey.getQuestionResponse()) {
				int count = 0;
				for (SurveySectionQuestions ss : ssq) {
					if (ss.getSurveySectionQuestionId().equals(qr.getId()))
						if (!qr.getType().equalsIgnoreCase("checkbox") && ss.getOptionWeightageMap() != null
								&& !ss.getOptionWeightageMap().isEmpty() && qr.getResponse()!=null && qr.getResponse().getValue()!=null) {
							Map<String, Integer> updatedCount=new HashMap<>();
							for (Map.Entry<String, Integer> entry : ss.getOptionWeightageMap().entrySet()) {
								if (entry.getKey().equalsIgnoreCase(qr.getResponse().getValue().getString(0))) {
									count = count + entry.getValue();
									if(qr.getQuestionIndicator()!=null) {
										if(indicatorCount.containsKey(qr.getQuestionIndicator())) {
											
											int maxValueInMap = (Collections.max(ss.getOptionWeightageMap().values()));
											
											
											for (Map.Entry<String, Integer> innerCount : indicatorCount.get(qr.getQuestionIndicator()).entrySet()) {
											//int	numerator=count+Integer.valueOf(innerCount.getKey());		
												int	numerator=count+Integer.valueOf(innerCount.getKey());
											int denominator=maxValueInMap+Integer.valueOf(innerCount.getValue());
											updatedCount.put(String.valueOf(numerator),denominator);
											}
											//indicatorCount.put(qr.getQuestionIndicator(), updatedCount);			
											}
										else {
											//Map<String, Integer> updatedCount=new HashMap<>();
											int maxValueInMap = (Collections.max(ss.getOptionWeightageMap().values()));
											updatedCount.put(String.valueOf(count), maxValueInMap);
											
										}
									 
									}
									
									
								}
							}
							if (qr.getDependentQuestionResponse() != null
									&& !qr.getDependentQuestionResponse().isEmpty()) {
								updatedCount = getDepIndicatorWiseScore(qr.getDependentQuestionResponse(), count,updatedCount);
								
							}
							if(qr.getQuestionIndicator()!=null) {
							indicatorCount.put(qr.getQuestionIndicator(), updatedCount);
							}
							break;
							
						}else if (qr.getType().equalsIgnoreCase("checkbox") && ss.getOptionWeightageMap() != null
								&& !ss.getOptionWeightageMap().isEmpty() && qr.getResponse()!=null && qr.getResponse().getValue()!=null) {
							Map<String, Integer> updatedCount=new HashMap<>();
							for (Object response : qr.getResponse().getValue()) {
								for (Map.Entry<String, Integer> entry : ss.getOptionWeightageMap().entrySet()) {
									if (entry.getKey().equalsIgnoreCase(response.toString())) {
										count = count + entry.getValue();
									}
								}

							}
							if(qr.getQuestionIndicator()!=null) {
							if(indicatorCount.containsKey(qr.getQuestionIndicator())) {
								
								int maxValueInMap = (Collections.max(ss.getOptionWeightageMap().values()));
								
							//	Map<String, Integer> updatedCount=new HashMap<>();
								for (Map.Entry<String, Integer> innerCount : indicatorCount.get(qr.getQuestionIndicator()).entrySet()) {
								//int	numerator=count+Integer.valueOf(innerCount.getKey());		
								int	numerator=count+Integer.valueOf(innerCount.getKey());;
								int denominator=maxValueInMap+Integer.valueOf(innerCount.getValue());
								updatedCount.put(String.valueOf(numerator),denominator);
								}
							//	indicatorCount.put(qr.getQuestionIndicator(), updatedCount);			
								}
							else {
							
								int maxValueInMap = (Collections.max(ss.getOptionWeightageMap().values()));
								updatedCount.put(String.valueOf(count), maxValueInMap);
							//	indicatorCount.put(qr.getQuestionIndicator(), updatedCount);
								
							}
							}
							if (qr.getDependentQuestionResponse() != null
									&& !qr.getDependentQuestionResponse().isEmpty()) {
								updatedCount = getDepIndicatorWiseScore(qr.getDependentQuestionResponse(), count,updatedCount);

							}
							indicatorCount.put(qr.getQuestionIndicator(), updatedCount);
							break;
						}
					
				}
			}

		}
		return indicatorCount;
	}

	private Map<String, Integer> getDepIndicatorWiseScore(List<QuestionResponse> dependentQuestionResponse, int count, Map<String, Integer> updatedCount) {
		// to calculate the score of dependent survey section questions

		for (QuestionResponse depQr : dependentQuestionResponse) {
			if (surveyDependentQuestionsRepository.existsById(depQr.getId())) {
				SurveyDependentQuestions ssq = surveyDependentQuestionsRepository.findById(depQr.getId()).get();
				if (!depQr.getType().equalsIgnoreCase("checkbox") && !ssq.getOptionWeightageMap().isEmpty() && depQr.getResponse()!=null && depQr.getResponse().getValue()!=null) {
					for (Map.Entry<String, Integer> entry : ssq.getOptionWeightageMap().entrySet()) {
						if (entry.getKey() == depQr.getResponse().getValue().getString(0)) {
							count = count + entry.getValue();
							int maxValueInMap = (Collections.max(ssq.getOptionWeightageMap().values()));
							for (Map.Entry<String, Integer> innerCount : updatedCount.entrySet()) {
								
								//int	numerator=count+Integer.valueOf(innerCount.getKey());		
								int	numerator=count;
								int denominator=maxValueInMap+Integer.valueOf(innerCount.getValue());
								updatedCount.put(String.valueOf(numerator),denominator);
								}
						}
					}
				} else if (depQr.getType().equalsIgnoreCase("checkbox") && !ssq.getOptionWeightageMap().isEmpty()
						&& depQr.getResponse()!=null && depQr.getResponse().getValue()!=null) {
					for (Object response : depQr.getResponse().getValue()) {
						for (Map.Entry<String, Integer> entry : ssq.getOptionWeightageMap().entrySet()) {
							if (entry.getKey().equalsIgnoreCase(response.toString())) {
								int maxValueInMap = (Collections.max(ssq.getOptionWeightageMap().values()));
								count = count + entry.getValue();
								for (Map.Entry<String, Integer> innerCount : updatedCount.entrySet()) {
									
									//int	numerator=count+Integer.valueOf(innerCount.getKey());		
									int	numerator=count;
									int denominator=maxValueInMap+Integer.valueOf(innerCount.getValue());
									updatedCount.put(String.valueOf(numerator),denominator);
									}
							}
						}

					}

				}

				if (depQr.getDependentQuestionResponse() != null && !depQr.getDependentQuestionResponse().isEmpty()) {
					 updatedCount =  getDepIndicatorWiseScore(depQr.getDependentQuestionResponse(), count, updatedCount);
				}
			}
		}

		return  updatedCount;
	}
	
	
	

	@Override
	public List<GetSurveyDashboardUsingCommunityIdRequest> getSurveyDashboardUsingCommunityId(String communityId,
			UserDTO userDTO) {

		logger.info("CaseSurveyImpl - Inside getSurveyInfoForDashboardUsingCommunityId method");

		try {

			List<GetSurveyDashboardUsingCommunityIdRequest> responseList = new ArrayList<GetSurveyDashboardUsingCommunityIdRequest>();

			List<CaseSetSurvey> listOfCaseSetForService = caseSetSurveyRepository.findByCommunityId(communityId);

			if (listOfCaseSetForService == null || listOfCaseSetForService.size() == 0)
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
			else {
				Map<Object, Object> mapCount = listOfCaseSetForService.stream()
						.collect(Collectors.groupingBy(
								p -> Arrays.asList(p.getSurveyId(), p.getSurveyName(), p.getUserId()),
								Collectors.collectingAndThen(Collectors.toSet(), set -> set.size())));

				List<Object> mapList = mapCount.keySet().stream().collect(Collectors.toCollection(ArrayList::new));
				mapList.forEach(obj -> {
					String outValue = obj.toString().substring(1, obj.toString().length() - 1);
					List<String> list = Pattern.compile(",").splitAsStream(outValue).collect(Collectors.toList());
					GetSurveyDashboardUsingCommunityIdRequest request = responseList.stream()
							.filter(l -> Long.parseLong(list.get(0)) == l.getSurveyId()).findAny().orElse(null);
					if (request == null) {
						request = new GetSurveyDashboardUsingCommunityIdRequest();
						request.setNumberOfUsers(Long.parseLong("1"));
						request.setSurveyId(Long.parseLong(list.get(0)));
						request.setSurveyName(list.get(1));
						responseList.add(request);
					} else
						request.setNumberOfUsers(request.getNumberOfUsers() + 1);

				});

				return responseList;
			}

		}

		catch (

		BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetCaseSetSurveyByCommunityIdResponse> getCaseSetForSurveyByCommunityId(
			GetCaseSetSurveyByCommunityIdRequest getCaseSetSurveyByCommunityIdRequest, UserDTO userDTO) {

		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyByCommunityId method");

		try {

			List<CaseSetSurvey> caseSetSurveyList = caseSetSurveyRepository.findByCommunityIdAndLanguageId(
					getCaseSetSurveyByCommunityIdRequest.getCommunityId(),
					getCaseSetSurveyByCommunityIdRequest.getLanguageId());

			if (Objects.nonNull(caseSetSurveyList) && caseSetSurveyList.size() > 0)
				return ResponseUtils.getCaseSetSurveyByCommunityIdResponse(caseSetSurveyList.stream()
						.map(CaseSetSurvey::getCaseSetSurveyDTO).collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.CASE_SET_SURVEY_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<GetCaseSetSurveyByUserIdResponse> getCaseSetForSurveyByUserId(
			GetCaseSetSurveyByUserIdRequest getCaseSetSurveyByUserIdRequest, UserDTO userDTO) {

		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyByUserId method");

		try {

			List<CaseSetSurvey> caseSetSurvey = new ArrayList<CaseSetSurvey>();
			caseSetSurvey = caseSetSurveyRepository.findByCommunityIdAndUserId(
					getCaseSetSurveyByUserIdRequest.getCommunityId(),
					getCaseSetSurveyByUserIdRequest.getUserId());

			if (getCaseSetSurveyByUserIdRequest.getSocialUID() != null)
				caseSetSurvey = caseSetSurveyRepository.findByCommunityIdAndLanguageIdAndSocialUID(
						getCaseSetSurveyByUserIdRequest.getCommunityId(),
						getCaseSetSurveyByUserIdRequest.getLanguageId(),
						getCaseSetSurveyByUserIdRequest.getSocialUID());
			
			

			List<CaseSetSurvey> caseSetSurveyList = new ArrayList<CaseSetSurvey>();
	//		List<CaseSetSurvey> tempCaseSetSurveyList = new ArrayList<CaseSetSurvey>();
			Set<Long> sectionRefId=new HashSet<>();
			for(CaseSetSurvey cases:caseSetSurvey) {
				if(cases.getSectionRefId()!=null && !sectionRefId.isEmpty() && !sectionRefId.contains(cases.getSectionRefId())){
					caseSetSurveyList.add(cases);
					sectionRefId.add(cases.getSectionRefId());
					}
				else if(sectionRefId.isEmpty() && cases.getSectionRefId()!=null) {
					caseSetSurveyList.add(cases);
					sectionRefId.add(cases.getSectionRefId());
				}
				else if(cases.getSectionRefId()==null){
					caseSetSurveyList.add(cases);
				}
				}
			
			
			List<SurveyScoreDetails> surveyScoreDetailsList=suvreyScoreDetailsRepository.findByCommunityIdAndUserId(getCaseSetSurveyByUserIdRequest.getCommunityId(),getCaseSetSurveyByUserIdRequest.getUserId());
		
			
				
			if (Objects.nonNull(caseSetSurveyList) && caseSetSurveyList.size() > 0)
				return ResponseUtils.getCaseSetSurveyByUserIdResponse(caseSetSurveyList.stream()
						.map(CaseSetSurvey::getCaseSetSurveyDTO).collect(Collectors.toList()),getCaseSetSurveyByUserIdRequest,surveyScoreDetailsList);

			throw new NotFoundException(ErrorMessages.CASE_SET_SURVEY_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetCaseSetSurveyDetailsResponse getCaseSetSurveyDetails(
			GetCaseSetSurveyDetailsRequest getCaseSetSurveyDetailsRequest, UserDTO userDTO) {

		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyDetails method");

		try {
			
//			CaseSetSurvey caseSetSurvey = caseSetSurveyRepository.findByIdAndLanguageId(
//					getCaseSetSurveyDetailsRequest.getCaseSetSurveyId(),
//					getCaseSetSurveyDetailsRequest.getLanguageId());
			
			Query query= new Query(Criteria.where("_id").is(getCaseSetSurveyDetailsRequest.getCaseSetSurveyId()));
			CaseSetSurvey caseSetSurvey = mongoTemplate.findOne(query,CaseSetSurvey.class);
			//nkedList<QuestionResponse>questionResponse=new LinkedList<>();
			LinkedList<Long> sectionIds=new LinkedList<>();
			LinkedList<Long> surveyPrimaryIds=new LinkedList<>();
			List<LinkedList<QuestionResponse>> questionResponses=new LinkedList<>();
			LinkedList<String> sectionIdNameMap=new LinkedList<>();
			Map<Long,String> sectionIdName=new HashMap<>();
			List<SurveySection> sectionList=surveySectionRepository.findBySurveyIdAndLanguageId(caseSetSurvey.getSurveyId(),getCaseSetSurveyDetailsRequest.getLanguageId());	
					if(caseSetSurvey.getSectionRefId()!=null) {
		for(SurveySection section:sectionList) {
					sectionIdName.put(section.getSectionId(),section.getName());
					}
				List<CaseSetSurvey> surveyList=caseSetSurveyRepository.findBySectionRefIdOrderBySectionIdAsc(caseSetSurvey.getSectionRefId());
				for(CaseSetSurvey caseset:surveyList) {
				sectionIds.add(caseset.getSectionId());
				sectionIdNameMap.add(sectionIdName.get(caseset.getSectionId()));
				surveyPrimaryIds.add(caseset.getId());
				LinkedList<QuestionResponse>questionResponse=new LinkedList<>();
				questionResponse.addAll(caseset.getQuestionResponse());
				questionResponses.add(questionResponse);
				}
				caseSetSurvey.setSectionId(null);
				caseSetSurvey.setSectionIds(sectionIds);
				caseSetSurvey.setQuestionResponses(questionResponses);
				caseSetSurvey.setQuestionResponse(null);	
				caseSetSurvey.setSurveyPrimaryIds(surveyPrimaryIds);
			//	getCaseSetSurveyDetailsRequest.setMultipleSections(Boolean.TRUE);
				}
			
			if (Objects.nonNull(caseSetSurvey))
				return ResponseUtils.getCaseSetSurveyDetailsResponse(caseSetSurvey.getCaseSetSurveyDTO(),getCaseSetSurveyDetailsRequest,sectionIdNameMap);

			throw new NotFoundException(ErrorMessages.CASE_SET_SURVEY_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public GetDashboardStatsForSurveyResponse getDashboardStats(
			GetDashboardStatsForSurveyRequest getDashboardStatsForSurveyRequest, UserDTO userDTO) {

		logger.info("CaseSetSurveyServiceImpl - Inside getDashboardStatsForCaseSetSurvey method");

		try {

			List<CaseSetStatsForSurvey> caseSetStatsForSurveyList = analyticCaseSetSurveyRepository
					.getCaseSetStatsForSurvey(getDashboardStatsForSurveyRequest.getCommunityId(),
							getDashboardStatsForSurveyRequest.getLanguageId());

			for (CaseSetStatsForSurvey caseSetStatsForSurvey : caseSetStatsForSurveyList) {
				Long totalCountOfSubmissions = caseSetStatsForSurvey.getSubmissions().stream()
						.mapToLong(CaseSetSurveySubmission::getTotalCount).sum();
				caseSetStatsForSurvey.setTotalCount(totalCountOfSubmissions);
			}

			List<CaseSetSurveySubmission> submissionTypeTotalCounts = analyticCaseSetSurveyRepository
					.getSubmissionTypeTotalCounts(getDashboardStatsForSurveyRequest.getCommunityId(),
							getDashboardStatsForSurveyRequest.getLanguageId());

			Long totalCount = caseSetSurveyRepository.countByCommunityIdAndLanguageId(
					getDashboardStatsForSurveyRequest.getCommunityId(),
					getDashboardStatsForSurveyRequest.getLanguageId());

			LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
			LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

			Long caseSetCountForToday = caseSetSurveyRepository.countByCommunityIdAndLanguageIdAndCreatedDateBetween(
					getDashboardStatsForSurveyRequest.getCommunityId(),
					getDashboardStatsForSurveyRequest.getLanguageId(),
					Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant()),
					Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant()));

			GetDashboardStatsForSurveyResponse getDashboardStatsForSurveyResponse = new GetDashboardStatsForSurveyResponse(
					totalCount, caseSetCountForToday, caseSetStatsForSurveyList, submissionTypeTotalCounts);

			if (Objects.nonNull(getDashboardStatsForSurveyResponse))
				return getDashboardStatsForSurveyResponse;

			throw new NotFoundException(ErrorMessages.DASHBOARD_STATS_SURVEY_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}

	@Override
	public List<GraphStatsForCaseSetSurveyResponse> getGraphStats(
			GraphStatsForCaseSetSurveyRequest graphStatsForCaseSetSurveyRequest, UserDTO userDTO) {

		logger.info("CaseSetSurveyServiceImpl - Inside getGraphStatsForCaseSetSurveyResponse method");

		try {

			List<AnalyticCaseSetSurveyDateWise> analyticCaseSetSurveyDateWiseList = analyticCaseSetSurveyDateWiseRepository
					.findByCommunityIdAndLanguageIdAndCreatedDateGreaterThanEqual(
							graphStatsForCaseSetSurveyRequest.getCommunityId(),
							graphStatsForCaseSetSurveyRequest.getLanguageId(),
							CommonUtils.getStartDateForLastGivenDays(graphStatsForCaseSetSurveyRequest.getGivenDays()));

			if (Objects.nonNull(analyticCaseSetSurveyDateWiseList) && analyticCaseSetSurveyDateWiseList.size() > 0)
				return getGraphDetailsForCaseSetSurvey(analyticCaseSetSurveyDateWiseList.stream()
						.map(AnalyticCaseSetSurveyDateWise::getAnalyticCaseSetSurveyDateWiseDTO)
						.collect(Collectors.toList()));

			throw new NotFoundException(ErrorMessages.GRAPH_STATS_SURVEY_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	private List<GraphStatsForCaseSetSurveyResponse> getGraphDetailsForCaseSetSurvey(
			List<AnalyticCaseSetSurveyDateWiseDTO> analyticCaseSetSurveyDateWiseDTOList) {

		List<GraphStatsForCaseSetSurveyResponse> graphStatsForCaseSetSurveyResponseList = new LinkedList();

		for (AnalyticCaseSetSurveyDateWiseDTO analyticCaseSetSurveyDateWiseDTO : analyticCaseSetSurveyDateWiseDTOList) {

			SimpleDateFormat format = new SimpleDateFormat("yyyy-MMM-dd");
			String submissionDate = format.format(analyticCaseSetSurveyDateWiseDTO.getCreatedDate());

			GraphStatsForCaseSetSurveyResponse graphStatsForCaseSetSurveyResponse = new GraphStatsForCaseSetSurveyResponse(
					submissionDate, analyticCaseSetSurveyDateWiseDTO.getSubmissionType(),
					analyticCaseSetSurveyDateWiseDTO.getTotalCount());
			graphStatsForCaseSetSurveyResponseList.add(graphStatsForCaseSetSurveyResponse);

		}

		return graphStatsForCaseSetSurveyResponseList;
	}

//	@Override
//	public JSONArray getDashboardChartInfoUsingCommunityId(
//			GetDashboardChartInfoUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest,
//			UserDTO userDTO) {
//		logger.info("CaseSetSurveyServiceImpl - Inside getDashboardChartInfoUsingCommunityId method");
//		JSONArray mainArray = new JSONArray();
//		JSONObject mainObject = new JSONObject();
//		JSONArray surveyArray = new JSONArray();
//		JSONObject surveyObject = new JSONObject();
//		JSONObject optionMapObject = new JSONObject();
//		JSONObject languageObject = new JSONObject();
//		JSONArray languageArray = new JSONArray();
//		JSONObject questionId = new JSONObject();
//		SurveySectionQuestions surveySectionQuestions = new SurveySectionQuestions();
//		Integer index = 0;
//		Long surveyId = 0L;
//		Long languageId = 0L;
//		String surveyName = "";
//		String languageName = "";
//		JSONObject tempdata = new JSONObject();
//		JSONArray responseArray = new JSONArray();
//		JSONObject dependantQuestionIndexObj = new JSONObject();
//		
//
//		try {
//			Community community = communityRepository.findById(getDashboardChartInfoUsingCommunityIdRequest.getCommunityId()).get();
//			List<CommunityLanguageLinking> communityLanguageList = community.getCommunityLanguageLinking();
//			for (CommunityLanguageLinking communityLangaugeId : communityLanguageList) {
//				List<CaseSetSurvey> caseSetSurveyList = caseSetSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveTrueOrderBySurveyIdAsc(getDashboardChartInfoUsingCommunityIdRequest.getCommunityId(),communityLangaugeId.getLanguageId());
//				for (int i = 0; i < caseSetSurveyList.size(); i++) {
//					CaseSetSurvey caseSetSurvey = caseSetSurveyList.get(i);
//
//					if (!languageId.equals(caseSetSurvey.getLanguageId())) {
//						if (languageId > 0L) {
//							surveyObject.put("surveyId", surveyId);
//							surveyObject.put("surveyName", surveyName);
//							surveyObject.put("Data", mainArray);
//							surveyArray.add(surveyObject);
//							languageObject.put(languageName, surveyArray);
//							languageObject.put("languageId", languageId);
//							languageArray.add(languageObject);
//
//							languageObject = new JSONObject();
//							surveyObject = new JSONObject();
//							surveyArray = new JSONArray();
//						}
//
//						optionMapObject = new JSONObject();
//						questionId = new JSONObject();
//						mainArray = new JSONArray();
//						mainObject = new JSONObject();
//						index = 0;
//						languageId = caseSetSurvey.getLanguageId();
//						languageName = communityLangaugeId.getLanguageName();
//						surveyId = caseSetSurvey.getSurveyId();
//						surveyName = caseSetSurvey.getSurveyName() != null ? caseSetSurvey.getSurveyName() : "";
//					}
//					if (!surveyId.equals(caseSetSurvey.getSurveyId())) {
//						if (surveyId > 0L) {
//							surveyObject.put("surveyId", surveyId);
//							surveyObject.put("surveyName", surveyName);
//							surveyObject.put("Data", mainArray);
//							surveyArray.add(surveyObject);
//							surveyObject = new JSONObject();
//
//						}
//						optionMapObject = new JSONObject();
//						questionId = new JSONObject();
//						mainArray = new JSONArray();
//						mainObject = new JSONObject();
//						index = 0;
//						surveyId = caseSetSurvey.getSurveyId();
//						surveyName = caseSetSurvey.getSurveyName() != null ? caseSetSurvey.getSurveyName() : "";
//
//					}
//
//					List<QuestionResponse> questionResponseList = caseSetSurvey.getQuestionResponse();
//					for (int j = 0; j < questionResponseList.size(); j++) {
//
//						QuestionResponse questionResponse = questionResponseList.get(j);
//
//						if(questionResponse.getType().equalsIgnoreCase("radio") || questionResponse.getType().equalsIgnoreCase("dropdown") || questionResponse.getType().equalsIgnoreCase("checkbox")) {
//							
//							if(questionId.containsKey(String.valueOf(questionResponse.getId()))){
//								mainObject = new JSONObject();
//								Integer tempindex = (Integer) questionId.get(String.valueOf(questionResponse.getId()));
//								mainObject = (JSONObject) mainArray.get(tempindex);
//								optionMapObject = new JSONObject();
//								optionMapObject = mainObject.getJSONObject("optionMap");
//								
//								for(int k=0;k<questionResponse.getResponse().getValue().size();k++)
//								{
//									if((!String.valueOf(questionResponse.getResponse().getValue().get(k)).equalsIgnoreCase("")) && (!String.valueOf(questionResponse.getResponse().getValue().get(k)).equalsIgnoreCase(null)))
//									{
//										String optionkey = questionResponse.getOptionMap().get(questionResponse.getResponse().getValue().get(k));
//										Integer oldCount = 0;
//										if(tempdata.containsKey(caseSetSurvey.getSurveyId()+"_"+questionResponse.getId()+"_"+optionkey)) {
//											oldCount = tempdata.getInt(caseSetSurvey.getSurveyId()+"_"+questionResponse.getId()+"_"+optionkey);
//										}
//										Integer newcount = oldCount>0?oldCount+1:1;
//										optionMapObject.put(optionkey, newcount);
//										tempdata.put(caseSetSurvey.getSurveyId()+"_"+questionResponse.getId()+"_"+optionkey, newcount);
//									}
//								}
//								
//								QuestionResponse questionResponsetemp = questionResponse;
//
//								if (questionResponsetemp.getDependentQuestionResponse() != null && !questionResponsetemp.getDependentQuestionResponse().isEmpty() && questionResponse.getDependentQuestionResponse().size()>0 ) {
//									
//									JSONArray oldDependentQuestionResponse = new JSONArray();
//									
//									if(mainObject.containsKey("dependentQuestionResponse")) {
//										oldDependentQuestionResponse = mainObject.getJSONArray("dependentQuestionResponse");
//									}
//									
//									List<QuestionResponse> dependentQuestionResponse = new ArrayList<QuestionResponse>();
//									dependentQuestionResponse = questionResponsetemp.getDependentQuestionResponse();
//
//									JSONArray tempDependentQuestionRes = new JSONArray();
//									
//									tempDependentQuestionRes = oldDependentQuestionResponse;
//
//									Integer level = 1;
//									for (QuestionResponse questionresponsetemp1 : dependentQuestionResponse) {
//										
//										if(oldDependentQuestionResponse.size()>0 && dependantQuestionIndexObj.containsKey(caseSetSurvey.getSurveyId() + "_" + questionresponsetemp1.getId()+ "_" + level)) 
//										{
//											JSONArray tempDependentQuestionRes2 = new JSONArray();
//											
//											JSONObject tempobj = new JSONObject(); 
//											tempobj = oldDependentQuestionResponse.getJSONObject(dependantQuestionIndexObj.getInt(caseSetSurvey.getSurveyId() + "_" + questionresponsetemp1.getId()+ "_" + level));
//											if(tempobj.containsKey("dependentQuestionResponse")) {
//												tempDependentQuestionRes2 = tempobj.getJSONArray("dependentQuestionResponse");
//											}
//
//											JSONObject questionDataRes = sortedQuestionData(questionResponse.getId(),level,dependantQuestionIndexObj,tempDependentQuestionRes2, questionresponsetemp1,questionId, mainArray, caseSetSurvey, tempdata, index,getDashboardChartInfoUsingCommunityIdRequest, communityLangaugeId);
//											if(!questionDataRes.getJSONObject("mainObject").isEmpty()) {
//												tempDependentQuestionRes.set(dependantQuestionIndexObj.getInt(caseSetSurvey.getSurveyId() + "_" + questionresponsetemp1.getId()+ "_" + level), questionDataRes.getJSONObject("mainObject"));
//												tempdata = questionDataRes.getJSONObject("tempdata");
//												index = questionDataRes.getInt("index");
//												questionId = questionDataRes.getJSONObject("questionId");
//											}
//										}else{
//											JSONObject questionDataRes = sortedQuestionData(questionResponse.getId(),level,dependantQuestionIndexObj,new JSONArray(),questionresponsetemp1,questionId, mainArray, caseSetSurvey, tempdata, index,getDashboardChartInfoUsingCommunityIdRequest, communityLangaugeId);
//											if(!questionDataRes.getJSONObject("mainObject").isEmpty()) {
//												tempDependentQuestionRes.add(questionDataRes.getJSONObject("mainObject"));
//												dependantQuestionIndexObj.put(caseSetSurvey.getSurveyId() + "_" + questionresponsetemp1.getId()+ "_" + level, tempDependentQuestionRes.size()-1);
//												tempdata = questionDataRes.getJSONObject("tempdata");
//												index = questionDataRes.getInt("index");
//												questionId = questionDataRes.getJSONObject("questionId");
//											}
//										}
//										
//									}
//
//									mainObject.put("dependentQuestionResponse", tempDependentQuestionRes);
//								}
//								
//								mainObject.put("optionMap", optionMapObject);
//								mainArray.set(tempindex,mainObject);
//							}
//							else
//							{
//								if (questionResponse.getType().equalsIgnoreCase("radio") || questionResponse.getType().equalsIgnoreCase("dropdown") || questionResponse.getType().equalsIgnoreCase("checkbox")) {
//		
//									surveySectionQuestions = surveySectionQuestionsRepository.findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdAndLanguageId(getDashboardChartInfoUsingCommunityIdRequest.getCommunityId(),caseSetSurvey.getSurveyId(), caseSetSurvey.getSectionId(),questionResponse.getId(), communityLangaugeId.getLanguageId());
//									if (surveySectionQuestions != null && surveySectionQuestions.getQuestion() != null) {
//										if (surveySectionQuestions.getQuestion()
//												.equalsIgnoreCase(questionResponse.getQuestion())) {
//											questionId.put(String.valueOf(questionResponse.getId()), index);
//											index++;
//											mainObject.put("questionId", surveySectionQuestions.getSurveySectionQuestionId());
//											mainObject.put("questionName", surveySectionQuestions.getQuestion());
//											optionMapObject = new JSONObject();
//		
//											for (Map.Entry<String, String> entry : surveySectionQuestions.getOptionMap()
//													.entrySet()) {
//												if (!tempdata.containsKey(caseSetSurvey.getSurveyId() + "_"
//														+ questionResponse.getId() + "_" + entry.getValue())) {
//													tempdata.put(caseSetSurvey.getSurveyId() + "_" + questionResponse.getId()
//													+ "_" + entry.getValue(), 0);
//													optionMapObject.put(entry.getValue(), 0);
//												} else {
//													optionMapObject.put(entry.getValue(),
//															tempdata.getInt(caseSetSurvey.getSurveyId() + "_"
//																	+ questionResponse.getId() + "_" + entry.getValue()));
//												}
//											}
//											for (int k = 0; k < questionResponse.getResponse().getValue().size(); k++) {
//												if ((!String.valueOf(questionResponse.getResponse().getValue().get(k))
//														.equalsIgnoreCase(""))
//														&& (!String.valueOf(questionResponse.getResponse().getValue().get(k))
//																.equalsIgnoreCase(null))) {
//													String optionkey = questionResponse.getOptionMap()
//															.get(questionResponse.getResponse().getValue().get(k));
//													Integer oldCount = 0;
//													if (tempdata.containsKey(caseSetSurvey.getSurveyId() + "_"
//															+ questionResponse.getId() + "_" + optionkey)) {
//														oldCount = tempdata.getInt(caseSetSurvey.getSurveyId() + "_"
//																+ questionResponse.getId() + "_" + optionkey);
//		
//													}
//													Integer newcount = oldCount > 0 ? oldCount + 1 : 1;
//													optionMapObject.put(optionkey, newcount);
//													tempdata.put(caseSetSurvey.getSurveyId() + "_" + questionResponse.getId()
//															+ "_" + optionkey, newcount);
//												}
//											}
//		
//											QuestionResponse questionResponsetemp = questionResponse;
//		
//											if (questionResponsetemp.getDependentQuestionResponse() !=null && !questionResponsetemp.getDependentQuestionResponse().isEmpty() && questionResponsetemp.getDependentQuestionResponse().size()>0 ) {
//												
//												List<QuestionResponse> dependentQuestionResponse = new ArrayList<QuestionResponse>();
////												if(dependentQuestionResponse.size()>0) {
//														dependentQuestionResponse = questionResponsetemp.getDependentQuestionResponse();
//			
//													Integer level = 1;
//													JSONArray tempDependentQuestionRes = new JSONArray();
//													int l = 0;
//													for (QuestionResponse questionresponsetemp1 : dependentQuestionResponse) {
//			
//														JSONObject questionDataRes = sortedQuestionData(surveySectionQuestions.getSurveySectionQuestionId(),index,dependantQuestionIndexObj,new JSONArray(),questionresponsetemp1,
//																questionId, mainArray, caseSetSurvey, tempdata, index,
//																getDashboardChartInfoUsingCommunityIdRequest, communityLangaugeId);
//														if(!questionDataRes.getJSONObject("mainObject").isEmpty()) {
//															
//															
//														tempdata = questionDataRes.getJSONObject("tempdata");
//														tempDependentQuestionRes.add(questionDataRes.getJSONObject("mainObject"));
//														index = questionDataRes.getInt("index");
//														questionId = questionDataRes.getJSONObject("questionId");
//														//mainArray = questionDataRes.getJSONArray("mainArray");
//														dependantQuestionIndexObj.put(caseSetSurvey.getSurveyId() + "_" + questionresponsetemp1.getId()+ "_" + level, l);
//														l++;}
//													}
//			
//													mainObject.put("dependentQuestionResponse", tempDependentQuestionRes);
////												}
//											}
//		
//											mainObject.put("optionMap", optionMapObject);
//											mainArray.add(mainObject);
//										}
//		
//									}
//								}
//		
//							}
//						}
//
//					}
//	
//					languageName = communityLangaugeId.getLanguageName();
//				}
//			}
//	
//			if (mainArray.size() > 0) {
//				surveyObject.put("surveyId", surveyId);
//				surveyObject.put("surveyName", surveyName);
//				surveyObject.put("Data", mainArray);
//				surveyArray.add(surveyObject);
//			}
//			if (surveyArray.size() > 0) {
//				languageObject.put(languageName, surveyArray);
//				languageObject.put("languageId", languageId);
//				languageArray.add(languageObject);
//			}
//	
//			for (int t = 0; t < languageArray.size(); t++) {
//				JSONObject languagObject = languageArray.getJSONObject(t);
//				if (languagObject.getInt("languageId") == Integer
//						.parseInt(String.valueOf(getDashboardChartInfoUsingCommunityIdRequest.getLanguageId() != null
//								? getDashboardChartInfoUsingCommunityIdRequest.getLanguageId()
//								: 1L))) {
//	
//					Set langarrName = languagObject.keySet();
//					Iterator<String> Langarrname_it = langarrName.iterator();
//					while (Langarrname_it.hasNext()) {
//						String Langname = Langarrname_it.next();
//						if (!Langname.equalsIgnoreCase("languageId")) {
//							JSONArray surveyarr = languagObject.getJSONArray(Langname);
//							for (int r = 0; r < surveyarr.size(); r++) {
//								JSONObject surveyobj = surveyarr.getJSONObject(r);
//								JSONArray mainarr = surveyobj.getJSONArray("Data");
//								Integer SurveyId1 = surveyobj.getInt("surveyId");
//	
//								for (int s = 0; s < mainarr.size(); s++) {
//	
//									JSONObject mainobj = mainarr.getJSONObject(s);
//									JSONObject optionobj = mainobj.getJSONObject("optionMap");
//									Integer questionid1 = mainobj.getInt("questionId");
//									Set optionarr = optionobj.keySet();
//									Iterator<String> optionarr_it = optionarr.iterator();
//									while (optionarr_it.hasNext()) {
//										String optionkey = optionarr_it.next();
//										Integer newCount = tempdata
//												.getInt(SurveyId1 + "_" + questionid1 + "_" + optionkey);
//										optionobj.put(optionkey, newCount);
//									}
//									
//									if(mainobj.containsKey("dependentQuestionResponse")) {
//										JSONArray dependentQuestionResponsetemp1 = mainobj.getJSONArray("dependentQuestionResponse");
//										for (int k=0;k<dependentQuestionResponsetemp1.size();k++ ) {
//											JSONObject dependentQuestionData = dependentQuestionResponsetemp1.getJSONObject(k);
//											JSONObject depQueRes = updatequestiondata(dependentQuestionData,tempdata,SurveyId1);
//											dependentQuestionResponsetemp1.set(k, depQueRes);
//										}
//										mainobj.put("dependentQuestionResponse",dependentQuestionResponsetemp1);
//									}
//									
//									mainobj.put("optionMap", optionobj);
//									mainarr.set(s, mainobj);
//								}
//	
//								surveyobj.put("Data", mainarr);
//								surveyarr.set(r, surveyobj);
//							}
//							languagObject.put(Langname, surveyarr);
//							responseArray.add(surveyarr);
//						}
//					}
//				}
//			}
//			
//
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return responseArray;
//	}

	public JSONObject updatequestiondata(JSONObject dependentQuestionData, JSONObject tempdata, Integer SurveyId1) {

		JSONObject mainobj = dependentQuestionData;
		JSONObject optionobj = mainobj.getJSONObject("optionMap");
		Integer questionid1 = mainobj.getInt("questionId");
		Set optionarr = optionobj.keySet();
		Iterator<String> optionarr_it = optionarr.iterator();
		while (optionarr_it.hasNext()) {
			String optionkey = optionarr_it.next();
			Integer newCount = tempdata.getInt(SurveyId1 + "_" + questionid1 + "_" + optionkey);
			optionobj.put(optionkey, newCount);
		}

		if (mainobj.containsKey("dependentQuestionResponse")) {
			JSONArray dependentQuestionResponsetemp1 = mainobj.getJSONArray("dependentQuestionResponse");
			for (int k = 0; k < dependentQuestionResponsetemp1.size(); k++) {
				JSONObject dependentQuestionData1 = dependentQuestionResponsetemp1.getJSONObject(k);
				JSONObject resd = updatequestiondata(dependentQuestionData1, tempdata, SurveyId1);
				JSONObject depQueRes = updatequestiondata(dependentQuestionData, tempdata, SurveyId1);
				dependentQuestionResponsetemp1.set(k, depQueRes);
			}
			mainobj.put("dependentQuestionResponse", dependentQuestionResponsetemp1);
		}

		mainobj.put("optionMap", optionobj);

		return mainobj;
	}

	public JSONObject sortedQuestionData(Long quId, Integer level, JSONObject dependantQuestionIndexObj,
			JSONArray oldDependentQuestionResponse, QuestionResponse questionResponse, JSONObject questionId,
			JSONArray mainArray, CaseSetSurvey caseSetSurvey, JSONObject tempdata, Integer index,
			GetDashboardChartInfoUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest,
			CommunityLanguageLinking communityLangaugeId) {

		SurveyDependentQuestions surveyDependentQuestions = new SurveyDependentQuestions();
		JSONObject resObject = new JSONObject();
		JSONObject mainObject = new JSONObject();
		JSONObject optionMapObject = new JSONObject();

		if (questionResponse.getType().equalsIgnoreCase("radio")
				|| questionResponse.getType().equalsIgnoreCase("dropdown")
				|| questionResponse.getType().equalsIgnoreCase("checkbox")) {

			surveyDependentQuestions = surveyDependentQuestionsRepository
					.findByIdAndQuestionId(questionResponse.getId(), quId);
			if (surveyDependentQuestions != null && surveyDependentQuestions.getQuestion() != null) {
				if (surveyDependentQuestions.getQuestion().equalsIgnoreCase(questionResponse.getQuestion())) {
					questionId.put(String.valueOf(questionResponse.getId()), index);
					index++;
					mainObject.put("questionId", surveyDependentQuestions.getId());
					mainObject.put("questionName", surveyDependentQuestions.getQuestion());
					optionMapObject = new JSONObject();

					for (Map.Entry<String, String> entry : surveyDependentQuestions.getOptionMap().entrySet()) {
						if (!tempdata.containsKey(caseSetSurvey.getSurveyId() + "_" + questionResponse.getId() + "_"
								+ entry.getValue())) {
							tempdata.put(caseSetSurvey.getSurveyId() + "_" + questionResponse.getId() + "_"
									+ entry.getValue(), 0);
							optionMapObject.put(entry.getValue(), 0);
						} else {
							optionMapObject.put(entry.getValue(), tempdata.getInt(caseSetSurvey.getSurveyId() + "_"
									+ questionResponse.getId() + "_" + entry.getValue()));
						}
					}
					for (int k = 0; k < questionResponse.getResponse().getValue().size(); k++) {
						if ((!String.valueOf(questionResponse.getResponse().getValue().get(k)).equalsIgnoreCase(""))
								&& (!String.valueOf(questionResponse.getResponse().getValue().get(k))
										.equalsIgnoreCase(null))) {
							String optionkey = questionResponse.getOptionMap()
									.get(questionResponse.getResponse().getValue().get(k));
							Integer oldCount = 0;
							if (tempdata.containsKey(
									caseSetSurvey.getSurveyId() + "_" + questionResponse.getId() + "_" + optionkey)) {
								oldCount = tempdata.getInt(
										caseSetSurvey.getSurveyId() + "_" + questionResponse.getId() + "_" + optionkey);

							}
							Integer newcount = oldCount > 0 ? oldCount + 1 : 1;
							optionMapObject.put(optionkey, newcount);
							tempdata.put(caseSetSurvey.getSurveyId() + "_" + questionResponse.getId() + "_" + optionkey,
									newcount);
						}
					}

					QuestionResponse questionResponsetemp = questionResponse;

					if (questionResponsetemp.getDependentQuestionResponse() != null
							&& !questionResponsetemp.getDependentQuestionResponse().isEmpty()) {
						List<QuestionResponse> dependentQuestionResponse = new ArrayList<QuestionResponse>();
						dependentQuestionResponse = questionResponsetemp.getDependentQuestionResponse();
						level++;
						JSONArray tempDependentQuestionRes = new JSONArray();

						for (QuestionResponse questionresponsetemp1 : dependentQuestionResponse) {

							if (oldDependentQuestionResponse.size() > 0 && dependantQuestionIndexObj.containsKey(
									caseSetSurvey.getSurveyId() + "_" + questionresponsetemp1.getId() + "_" + level)) {
								JSONArray tempDependentQuestionRes2 = new JSONArray();

								JSONObject tempobj = new JSONObject();
								tempobj = oldDependentQuestionResponse
										.getJSONObject(dependantQuestionIndexObj.getInt(caseSetSurvey.getSurveyId()
												+ "_" + questionresponsetemp1.getId() + "_" + level));
								if (tempobj.containsKey("dependentQuestionResponse")) {
									tempDependentQuestionRes2 = tempobj.getJSONArray("dependentQuestionResponse");
								}

								JSONObject questionDataRes = sortedQuestionData(surveyDependentQuestions.getId(), level,
										dependantQuestionIndexObj, tempDependentQuestionRes2, questionresponsetemp1,
										questionId, mainArray, caseSetSurvey, tempdata, index,
										getDashboardChartInfoUsingCommunityIdRequest, communityLangaugeId);
								tempDependentQuestionRes.set(
										dependantQuestionIndexObj.getInt(caseSetSurvey.getSurveyId() + "_"
												+ questionresponsetemp1.getId() + "_" + level),
										questionDataRes.getJSONObject("mainObject"));
								tempdata = questionDataRes.getJSONObject("tempdata");
								index = questionDataRes.getInt("index");
								questionId = questionDataRes.getJSONObject("questionId");
							} else {
								JSONObject questionDataRes = sortedQuestionData(surveyDependentQuestions.getId(), level,
										dependantQuestionIndexObj, new JSONArray(), questionresponsetemp1, questionId,
										mainArray, caseSetSurvey, tempdata, index,
										getDashboardChartInfoUsingCommunityIdRequest, communityLangaugeId);
								tempDependentQuestionRes.add(questionDataRes.getJSONObject("mainObject"));
								dependantQuestionIndexObj.put(
										caseSetSurvey.getSurveyId() + "_" + questionresponsetemp1.getId() + "_" + level,
										tempDependentQuestionRes.size() - 1);
								tempdata = questionDataRes.getJSONObject("tempdata");
								index = questionDataRes.getInt("index");
								questionId = questionDataRes.getJSONObject("questionId");
								dependantQuestionIndexObj = questionDataRes.getJSONObject("dependantQuestionIndexObj");
							}
						}

						mainObject.put("dependentQuestionResponse", tempDependentQuestionRes);

					}

					mainObject.put("optionMap", optionMapObject);
				}
			}

		}

		resObject.put("mainObject", mainObject);
		resObject.put("tempdata", tempdata);
		resObject.put("index", index);
		resObject.put("questionId", questionId);
		resObject.put("dependantQuestionIndexObj", dependantQuestionIndexObj);

		return resObject;
	}

	@Override
	public Optional<CaseSetSurvey> getCaseSetSurveyById(Long id) {

		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyById method");

		try {

			return caseSetSurveyRepository.findById(id);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@Override
	public List<CaseSetSurvey> getCaseListbyCaseId(Long id) {

		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyById method");

		try {

			return caseSetSurveyRepository.findByIdOrSectionRefId(id,id);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<CaseSetSurvey> getCaseSetSurveyByFromNumberUsingLanguageId(String fromNumber, String surveyType,
			String surveyStatus,TwilioRequestResponse twilioRequest) {

		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyById method");

		try {

//			return caseSetSurveyRepository
//					.findByFromNumberAndServiceTypeAndSurveyStatusAndLanguageId(fromNumber, surveyType, surveyStatus,twilioRequest.getLanguage() != null ? twilioRequest.getLanguage() : 1l);

			/*Query query = new Query(Criteria.where("fromNumber").is(fromNumber)).
									addCriteria(Criteria.where("surveyStatus").is(surveyStatus)).
									addCriteria(Criteria.where("languageId").is(twilioRequest.getLanguage() != null ? twilioRequest.getLanguage() : 1l));
			List<CaseSetSurvey> caseSetSurveyList= mongoTemplate.find(query, CaseSetSurvey.class);
			////System.out.println(caseSetSurveyList);*/
			
			return caseSetSurveyRepository
					.findByFromNumberAndSurveyStatusAndLanguageIdAndCommunityIdAndSurveyIdAndSectionIdAndIsActiveIsTrue(fromNumber, surveyStatus,twilioRequest.getLanguage() != null ? twilioRequest.getLanguage() : 1l,
							twilioRequest.getCommunityId(),twilioRequest.getCaseSurveyId(),twilioRequest.getSectionId());
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<CaseSetSurvey> getCaseSetSurveyBySurveyTypeAndCommunityDetails(TwilioRequestResponse requestResponse) {

		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyById method");

		try {
			return caseSetSurveyRepository.findByServiceTypeAndCommunityIdAndSectionIdAndSurveyId(
					requestResponse.getSurveyType(), requestResponse.getCommunityId(), requestResponse.getSectionId(),
					requestResponse.getCaseSurveyId());
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<SurveyDependentQuestions> getSurveyDependentQuestionsByQuestionId(Long questionId, Long language) {

		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyById method");

		try {
			return surveyDependentQuestionsRepository.findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(questionId,
					language);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public Optional<MasterSurvey> getMasterSurveyById(Long surveyId, Long languageId) {

		logger.info("CaseSetSurveyServiceImpl - Inside getSurveyDependentQuestionsByQuestionId method");

		try {
			return masterSurveyRepository.findBySurveyIdAndLanguageIdAndIsActiveTrue(surveyId, languageId);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public CaseSetSurvey create(CaseSetSurvey survey) {
		caseSetSurveyRepository.save(survey);
		return survey;
	}

	@Override
	public void SaveAll(List<CaseSetSurvey> surveys) {
		caseSetSurveyRepository.saveAll(surveys);

	}

	//@Cacheable("getSurveyAnalysisByCommunityId")
	@Override
	public List<GetSurveyAnalysisByCommunityIdResponse> getSurveyAnalysisByCommunityId(
			GetSurveyAnalysisByCommunityIdRequest getSurveyAnalysisByCommunityIdRequest, UserDTO userDTO) {
		logger.info("CaseServiceImpl - Inside getSurveyAnalysisByCommunityId method");

		List<SurveySectionQuestions> masterSurveys = surveySectionQuestionsRepository
				.findByCommunityIdAndIsActiveIsTrue(getSurveyAnalysisByCommunityIdRequest.getCommunityId());
		try {

			if (getSurveyAnalysisByCommunityIdRequest.getCommunityId() != null) {

				List<CaseSetSurvey> dashboardAnalysisList = new ArrayList<CaseSetSurvey>();
				if (getSurveyAnalysisByCommunityIdRequest.getLanguageId() == null && getSurveyAnalysisByCommunityIdRequest.getSurveyId()==null){
					Query query = new Query(Criteria.where("communityId").is(getSurveyAnalysisByCommunityIdRequest.getCommunityId())).addCriteria(Criteria.where("isActive").is(Boolean.TRUE)).addCriteria(Criteria.where("userId").ne(null)).with(Sort.by(Sort.Direction.DESC, "_id"));
					 dashboardAnalysisList=mongoTemplate.find(query,CaseSetSurvey.class);
				//dashboardAnalysisList=caseSetSurveyRepository.findByCommunityIdAndSectionRefId(getSurveyAnalysisByCommunityIdRequest.getCommunityId(),1l);			
					/*dashboardAnalysisList = caseSetSurveyRepository
				.findByCommunityIdAndIsActiveTrueAndUserIdNotNullOrderByIdDesc(getSurveyAnalysisByCommunityIdRequest.getCommunityId());*/
				}
				else if(getSurveyAnalysisByCommunityIdRequest.getLanguageId() != null && getSurveyAnalysisByCommunityIdRequest.getSurveyId()==null) {
					
					Query query = new Query(Criteria.where("communityId").is(getSurveyAnalysisByCommunityIdRequest.getCommunityId())).addCriteria(Criteria.where("isActive").is(Boolean.TRUE)).addCriteria(Criteria.where("userId").ne(null)).with(Sort
							.by(Sort.Direction.DESC, "_id"));
					dashboardAnalysisList=mongoTemplate.find(query,CaseSetSurvey.class);
					/*
					 * dashboardAnalysisList = caseSetSurveyRepository.
					 * findByCommunityIdAndIsActiveTrueAndUserIdNotNullOrderByIdDesc(
					 * getSurveyAnalysisByCommunityIdRequest.getCommunityId());
					 */
				}	
				else if(getSurveyAnalysisByCommunityIdRequest.getLanguageId() == null && getSurveyAnalysisByCommunityIdRequest.getSurveyId()!=null) {
					Query query = new Query(Criteria.where("communityId").is(getSurveyAnalysisByCommunityIdRequest.getCommunityId())).addCriteria(Criteria.where("isActive").is(Boolean.TRUE)).addCriteria(Criteria.where("surveyId").is(getSurveyAnalysisByCommunityIdRequest.getSurveyId())).addCriteria(Criteria.where("userId").ne(null)).with(Sort.by(Sort.Direction.DESC, "_id"));
					 dashboardAnalysisList=mongoTemplate.find(query,CaseSetSurvey.class);
					
				}
				else if(null!=getSurveyAnalysisByCommunityIdRequest.getLanguageId()  && null!=getSurveyAnalysisByCommunityIdRequest.getSurveyId()) {
					Query query = new Query(Criteria.where("communityId").is(getSurveyAnalysisByCommunityIdRequest.getCommunityId())).addCriteria(Criteria.where("isActive").is(Boolean.TRUE)).addCriteria(Criteria.where("surveyId").is(getSurveyAnalysisByCommunityIdRequest.getSurveyId())).addCriteria(Criteria.where("userId").ne(null)).with(Sort
							.by(Sort.Direction.DESC, "_id"));
					dashboardAnalysisList=mongoTemplate.find(query,CaseSetSurvey.class);
					
				}
				
				
				List<CaseSetSurvey> updatedCaseList = new ArrayList<CaseSetSurvey>();

				for (CaseSetSurvey caseSetForSurvey : dashboardAnalysisList) {
					CaseSetSurvey caseSetSurvey=null;
					getSurveyAnalysisByCommunityIdRequest
								.setSelectedLanguage(getSurveyAnalysisByCommunityIdRequest.getLanguageId());
					if(getSurveyAnalysisByCommunityIdRequest.getLanguageId()!=caseSetForSurvey.getLanguageId()) {
					 caseSetSurvey = translateSurveyToSelectedLanguage(caseSetForSurvey,getSurveyAnalysisByCommunityIdRequest);
					}
						updatedCaseList.add(caseSetSurvey!=null?caseSetSurvey:caseSetForSurvey);
				}
				List<SurveyScoreDetails> surveyScoreList=new ArrayList<>();
				List<GetSurveyAnalysisByCommunityIdResponse> getSurveyAnalysisByCommunityIdResponseList = ResponseUtils
						.getSurveyAnalysisByCommunityId(masterSurveys,surveyScoreList, updatedCaseList.stream()
								.map(relation -> relation.getCaseSetSurveyDTO()).collect(Collectors.toList()));

				return getSurveyAnalysisByCommunityIdResponseList;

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

	//@Cacheable("getDashboardChartInfoUsingCommunityId")
	@Override
	public JSONArray getDashboardChartInfoUsingCommunityId(
			GetDashboardChartInfoUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest,
			UserDTO userDTO) {
		logger.info("CaseSetSurveyServiceImpl - Inside getDashboardChartInfoUsingCommunityId method");

		JSONArray responseArray = new JSONArray();
		try {
			Long reqLanguageId = getDashboardChartInfoUsingCommunityIdRequest.getLanguageId();
			JSONObject surveyList = new JSONObject();
			JSONObject questionList = new JSONObject();
			JSONObject optionTotalCount = new JSONObject();
			JSONObject allOptionMap = new JSONObject();
			JSONObject surveyIdName = new JSONObject();
			Map<Long,List<MasterSurvey>> surveyData = new HashMap<>();
			
			JSONObject optionTotalCount_Dep = new JSONObject();
			
			Long surveyId = 0l;
			Long languageId = 0l;
			
			
			
			Community community = communityRepository.findById(getDashboardChartInfoUsingCommunityIdRequest.getCommunityId()).get();
			
			List<CommunityLanguageLinking> communityLanguageList = community.getCommunityLanguageLinking(); // Languages in community

			List<SurveySectionQuestions> masterSurveyQuestions = surveySectionQuestionsRepository.findByCommunityIdAndIsActiveIsTrue(getDashboardChartInfoUsingCommunityIdRequest.getCommunityId()); // Get all master active service Questions
			
			
			for (CommunityLanguageLinking communityLangaugeId : communityLanguageList) {
				List<MasterSurvey> masterSurveyList = masterSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySurveyIdAsc(getDashboardChartInfoUsingCommunityIdRequest.getCommunityId(),reqLanguageId);
				Set<Long> activeSurveyIds = new HashSet<Long>();
				List<MasterSurvey> masterSurveyDataList = new ArrayList<>();
				for(MasterSurvey masterSurvey : masterSurveyList) {
					activeSurveyIds.add(masterSurvey.getSurveyId());
					masterSurveyDataList.add(masterSurvey);
				}
				
				surveyData.put(reqLanguageId, masterSurveyDataList);
				List<Long> activeSurveyIdsList = activeSurveyIds.stream().collect(Collectors.toList());
				List<String> surveyStatusList = new ArrayList<>();
				surveyStatusList.add("COMPLETE");surveyStatusList.add("INCOMPLETE");
				List<CaseSetSurvey> activeAppCaseSetSurveyList = caseSetSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyIdInAndSurveyStatusNotInOrderBySurveyIdAsc(getDashboardChartInfoUsingCommunityIdRequest.getCommunityId(),communityLangaugeId.getLanguageId(),activeSurveyIdsList,surveyStatusList); // Service list for community id and corresponding languages
				List<CaseSetSurvey> activeBotCaseSetSurveyList = caseSetSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyIdInAndSurveyStatusOrderBySurveyIdAsc(getDashboardChartInfoUsingCommunityIdRequest.getCommunityId(),communityLangaugeId.getLanguageId(),activeSurveyIdsList,"COMPLETE"); // Service list for community id and corresponding languages
				List<CaseSetSurvey> caseSetSurveyList = getAppBotSurveyListing(activeAppCaseSetSurveyList,activeBotCaseSetSurveyList);
				
				for (int i = 0; i < caseSetSurveyList.size(); i++) {
					CaseSetSurvey caseSetSurvey = caseSetSurveyList.get(i);
					//if(Objects.isNull(caseSetSurvey.getCommunicationDetails()) || Objects.isNull(caseSetSurvey.getCommunicationDetails().getChannel())) {
						surveyId = caseSetSurvey.getSurveyId();
						languageId = caseSetSurvey.getLanguageId();
						if(languageId.equals(reqLanguageId))
							surveyIdName.put(surveyId.toString(), caseSetSurvey.getSurveyName());  
						List<QuestionResponse> questionResponseList = caseSetSurvey.getQuestionResponse(); // Question list for service
						
						JSONObject data= getQuestionListData(getDashboardChartInfoUsingCommunityIdRequest.getCommunityId(),caseSetSurvey,questionResponseList, masterSurveyQuestions, surveyList, optionTotalCount, allOptionMap, surveyId, surveyId, reqLanguageId, languageId,0);
						
						optionTotalCount = data.getJSONObject("optionTotalCount");
						allOptionMap = data.getJSONObject("allOptionMap");
						surveyList = data.getJSONObject("resQuestionList");
					//}
				}
			}
			
			JSONArray surveyArray = new JSONArray();
			JSONObject surveyObject = new JSONObject();
			
			Iterator<String> SurveyIdKeys = surveyList.keys();
			
			while (SurveyIdKeys.hasNext()) {
				
				surveyId = Long.valueOf(SurveyIdKeys.next());
				questionList = surveyList.getJSONObject(surveyId.toString());
				
				//JSONObject res= getQuestionListData(questionList, allOptionMap, optionTotalCount, serviceId);
				
				surveyObject.put("surveyId", surveyId);
				if(surveyData.containsKey(reqLanguageId)) {
					List<MasterSurvey> surveyDataList =(List<MasterSurvey>) surveyData.get(reqLanguageId);
					for(int k=0;k<surveyDataList.size();k++) {
						if(surveyDataList.get(k).getSurveyId().equals(surveyObject.getLong("surveyId"))) {
							surveyObject.put("surveyName",surveyDataList.get(k).getName());
						}
					}
					
				}
				surveyObject.put("Data", getQuestionListData(getDashboardChartInfoUsingCommunityIdRequest.getCommunityId(),questionList, allOptionMap, optionTotalCount, surveyId,surveyId,optionTotalCount_Dep,0,0l,reqLanguageId));
				surveyArray.add(surveyObject);
						
			}
			responseArray.add(surveyArray);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseArray;
	}




public JSONArray getQuestionListData(String communityId,JSONObject questionList, JSONObject allOptionMap, JSONObject optionTotalCount, Long parentId, Long surveyId, JSONObject optionTotalCount_Dep, Integer depFlag,Long deptParentId,Long reqLanguageId) {
		
		Iterator<String> QuestionIdKeys = questionList.keys();
		JSONArray questionArray = new JSONArray();
		
		while (QuestionIdKeys.hasNext()) {
			Long questionId = Long.valueOf(QuestionIdKeys.next());
			JSONObject questionData = questionList.getJSONObject(questionId.toString());
			
			JSONObject questionResopnse = new JSONObject();
			
			JSONObject optionMap = allOptionMap.getJSONObject(questionId.toString());
			
			Iterator<String> OptionIdKeys = optionMap.keys();
			
			JSONObject surveySectionQuestionOptionObj = new JSONObject();
			
			try {
				SurveySectionQuestions surveySectionQuestions = surveySectionQuestionsRepository.findByCommunityIdAndSurveySectionQuestionIdAndLanguageId(communityId,Long.valueOf(questionData.getString("questionId")), reqLanguageId);
				
				if(surveySectionQuestions != null && surveySectionQuestions.getOptionMap() != null) {
					 for (String optionId : surveySectionQuestions.getOptionMap().keySet()) {
				          surveySectionQuestionOptionObj.put(optionId, surveySectionQuestions.getOptionMap().get(optionId));
				     }
				}
			} catch (Exception e) {
				Optional<SurveyDependentQuestions> surveySectionQuestions = surveyDependentQuestionsRepository.findById(Long.valueOf(questionData.getString("questionId")));
				
				if(surveySectionQuestions != null && surveySectionQuestions.get().getOptionMap() != null) {
					 for (String optionId : surveySectionQuestions.get().getOptionMap().keySet()) {
				          surveySectionQuestionOptionObj.put(optionId, surveySectionQuestions.get().getOptionMap().get(optionId));
				     }
				}
			}
			
			
				
			
			while (OptionIdKeys.hasNext()) {
				String optionId = OptionIdKeys.next().toString();
				int value = 0;
				if(optionTotalCount.containsKey(surveyId.toString() + "_" + questionId.toString() + "_" + optionId.toString())) {
					value = Integer.parseInt(optionTotalCount.getString(surveyId.toString() + "_" + questionId.toString() + "_" + optionId.toString()));
					
					if(depFlag > 0 ) {
						if(optionTotalCount_Dep.containsKey(deptParentId+"_"+depFlag+"_"+optionId)) {
							optionTotalCount_Dep.put(deptParentId+"_"+depFlag+"_" +optionId, optionTotalCount_Dep.getInt(deptParentId+"_"+depFlag+"_"+optionId)+value);
						}
					}
				}
				if(surveySectionQuestionOptionObj.containsKey(optionId))
					questionResopnse.put(surveySectionQuestionOptionObj.getString(optionId),value);
			}
			
			questionData.put("optionMap", questionResopnse);
			
			if(questionData.containsKey("dependentQuestionResponse") && questionData.getJSONObject("dependentQuestionResponse") != null) {
				JSONObject depQue = questionData.getJSONObject("dependentQuestionResponse");
				
				//JSONObject res = getQuestionListData(depQue, allOptionMap, optionTotalCount, questionId);
				Long deptParentId_new = questionId;
				if(depFlag > 0) {
					deptParentId_new = parentId;
				}
				JSONObject deptOptionMap = new JSONObject();
				JSONObject depResponse = getDependentQuestionListData(depQue, allOptionMap, optionTotalCount, questionId,surveyId,optionTotalCount_Dep,1,deptParentId_new,deptOptionMap);
				optionTotalCount_Dep = depResponse.getJSONObject("optionTotalCount_Dep");
				deptOptionMap = depResponse.getJSONObject("deptOptionMap");
				JSONArray depResponseSorted = sortDependentQuestionListData(depResponse.getJSONArray("questionArray"),optionTotalCount_Dep,reqLanguageId,deptParentId_new,1,deptOptionMap);
				questionData.put("dependentQuestionResponse",depResponseSorted);	
				
			}
			
			questionArray.add(questionData);
		}
		
		//response.put("questionArray",questionArray);
		
		return questionArray;
	}
	
	public JSONObject getQuestionListData(String communityId,CaseSetSurvey caseSetSurvey,List<QuestionResponse> questionResponseList, List<SurveySectionQuestions> surveySectionQuestions, JSONObject allQuestionList, JSONObject optionTotalCount, JSONObject allOptionMap, Long surveyId, Long parentId, Long reqLanguageId,Long languageId,Integer flag){
		
		JSONObject response = new JSONObject();
		JSONObject questionList = new JSONObject();
		JSONObject questionData = new JSONObject();
		
		for (int j = 0; j < questionResponseList.size(); j++) { // Question list
			
			QuestionResponse questionResponse = questionResponseList.get(j);
			
			/*if (questionResponse.getQuestion() != null && (questionResponse.getQuestion()
					.contains("https")
					|| (questionResponse.getResponse() != null && questionResponse.getResponse().getValue() != null && questionResponse
							.getResponse().getValue().toString().contains("https://api.twilio.com"))
					|| (caseSetSurvey.getServiceType() != null && (caseSetSurvey.getServiceType()
							.equalsIgnoreCase("IVR")
							|| caseSetSurvey.getServiceType().equalsIgnoreCase("USSD")
							|| caseSetSurvey.getServiceType().equalsIgnoreCase("whatsapp"))))) {
				if (questionResponse.getDescription() != null)
					questionResponse.setQuestion(questionResponse.getDescription());

			}*/
			
			Long questionId = questionResponse.getId();
			String questionName = questionResponse.getQuestion() != null ? questionResponse.getQuestion() : null;
			
			
			if ((surveySectionQuestions.stream() // Check if Question is active in master records with // all other existing checks
					.anyMatch(item -> item.getSurveySectionQuestionId().equals(questionResponse.getId()))
					&& questionResponse.getResponse() != null
					&& questionResponse.getResponse().getValue() != null
					&& questionResponse.getResponse().getValue().size() > 0) || flag==1) { 
				
				if (questionResponse.getType().equalsIgnoreCase("radio")
						|| questionResponse.getType().equalsIgnoreCase("dropdown")
						|| questionResponse.getType().equalsIgnoreCase("checkbox")) {
					
					
					for (int k = 0; k < questionResponse.getResponse().getValue().size(); k++) {
					
						if ((!String.valueOf(questionResponse.getResponse().getValue().get(k)).equalsIgnoreCase(""))
								&& (!String.valueOf(questionResponse.getResponse().getValue().get(k)).equalsIgnoreCase(null))) {
							
							String optionkey = (String) questionResponse.getResponse().getValue().get(k);
							Integer oldCount = 0;
							
							if (optionTotalCount.containsKey(surveyId.toString() + "_" + questionId.toString() + "_" + optionkey)) {
								oldCount = optionTotalCount.getInt(surveyId.toString() + "_" + questionId.toString() + "_" + optionkey);
							}
							Integer newcount = oldCount > 0 ? oldCount + 1 : 1;
							optionTotalCount.put(surveyId.toString() + "_" + questionId.toString() + "_" + optionkey, newcount);
						}
					}
						
					
					//if(languageId.equals(reqLanguageId)) {
						
						//serviceIdName.put(serviceId.toString(), caseSetForService.getServiceName());									
						JSONObject optionMap = new JSONObject();
						
						if(allOptionMap.containsKey(questionId)) {
							optionMap = allOptionMap.getJSONObject(questionId.toString());
						}
						
						for (Map.Entry<String, String> entry : questionResponse.getOptionMap().entrySet()) {
							if(!optionMap.containsKey(entry.getKey())) {
								optionMap.put(entry.getKey(), entry.getValue());
							}
						}
						
						allOptionMap.put(questionId.toString(),optionMap);
						if(flag==0) {
							if(allQuestionList.containsKey(parentId.toString())) {										
								questionList = allQuestionList.getJSONObject(parentId.toString());
								
								if(questionList.containsKey(questionId.toString())) {
									questionData = questionList.getJSONObject(questionId.toString());
									
								}else {
									questionData = new JSONObject();
									questionData.put("questionId",questionId);
									questionData.put("languageId",languageId);
									
									if(flag == 1) {
										questionData.put("questionName", surveyDependentQuestionsRepository.findById(questionId).get().getQuestion());
									}
									else {
										questionData.put("questionName", surveySectionQuestionsRepository.findByCommunityIdAndSurveySectionQuestionIdAndLanguageId(communityId, questionId, reqLanguageId).getQuestion());	
									}
									
									
									
									//--questionData.put("dependentQuestionResponse", dependentQuestionList); //---
									
								}
							}else {
								questionData = new JSONObject();
								questionData.put("questionId",questionId );
								questionData.put("languageId",languageId);
								if(flag == 1) {
									questionData.put("questionName", surveyDependentQuestionsRepository.findById(questionId).get().getQuestion());
								}
								else {
									questionData.put("questionName", surveySectionQuestionsRepository.findByCommunityIdAndSurveySectionQuestionIdAndLanguageId(communityId, questionId, reqLanguageId).getQuestion());	
								}
								
								
							}
							
						}
						else {
							
							if(questionList.containsKey(questionId.toString())) {
								questionData = questionList.getJSONObject(questionId.toString());
								
							}else {
								questionData = new JSONObject();
								questionData.put("questionId", questionId);
								questionData.put("languageId",languageId);
								if(flag == 1) {
									questionData.put("questionName", surveyDependentQuestionsRepository.findById(questionId).get().getQuestion());
								}
								else {
									questionData.put("questionName", surveySectionQuestionsRepository.findByCommunityIdAndSurveySectionQuestionIdAndLanguageId(communityId, questionId, reqLanguageId).getQuestion());	
								}
								
								
								//--questionData.put("dependentQuestionResponse", dependentQuestionList); //---
								
							}
						}
						
						

						List<QuestionResponse> dependentquestionList = new ArrayList<QuestionResponse>();						
						dependentquestionList = questionResponse.getDependentQuestionResponse();
						
						if ( dependentquestionList!= null && !dependentquestionList.isEmpty() && dependentquestionList.size() > 0) {
							
							JSONObject oldallQuestionList = new JSONObject();
							
							if(questionData.containsKey("dependentQuestionResponse")) {
								oldallQuestionList = questionData.getJSONObject("dependentQuestionResponse");
							}
							 
							JSONObject data= getQuestionListData(communityId,caseSetSurvey,dependentquestionList, surveySectionQuestions, oldallQuestionList, optionTotalCount, allOptionMap, surveyId, surveyId, reqLanguageId, languageId,1);
							
							optionTotalCount = data.getJSONObject("optionTotalCount");
							allOptionMap = data.getJSONObject("allOptionMap");
							if(data.getJSONObject("resQuestionList") != null ) {
								questionData.put("dependentQuestionResponse",data.getJSONObject("resQuestionList"));
							}
						}
						
						if(flag == 1) {
							//questionList.put(questionId.toString(),questionData);
							questionData.put("subQuestionId", surveyDependentQuestionsRepository.findById(questionId).get().getSubQuestionId());
							allQuestionList.put(questionId.toString(),questionData);
						}else {
							questionData.put("subQuestionId", 0l);
							questionList.put(questionId.toString(),questionData);
							allQuestionList.put(parentId.toString(),questionList);
						}
						
						
						
					}
				//}
			}						
		}
		
		response.put("optionTotalCount",optionTotalCount);
		response.put("allOptionMap",allOptionMap);
		response.put("resQuestionList",allQuestionList);
		
		return response;
	}

	@Override
	public String addCaseSetForSurveyWithMultipleSections(
			AddCaseSetForSurveyWithMultipleSectionsRequest addCaseSetForSurveyWithMultipleSectionsRequest,
			UserDTO userDTO) {
		logger.info("CaseSetSurveyServiceImpl - Inside addCaseSetSurvey method");
		try {

			if (masterSurveyRepository.existsBySurveyIdAndLanguageId(
					addCaseSetForSurveyWithMultipleSectionsRequest.getSurveyId(),
					addCaseSetForSurveyWithMultipleSectionsRequest.getLanguageId())) {

				MasterSurvey masterSurvey = masterSurveyRepository.findBySurveyIdAndLanguageId(
						addCaseSetForSurveyWithMultipleSectionsRequest.getSurveyId(),
						addCaseSetForSurveyWithMultipleSectionsRequest.getLanguageId());

				if (caseSetSurveySubmissionTypeRepository
						.existsByName(addCaseSetForSurveyWithMultipleSectionsRequest.getSubmissionType())) {
					CaseSetSurveySubmissionType caseSetSurveySubmissionType = caseSetSurveySubmissionTypeRepository
							.findByName(addCaseSetForSurveyWithMultipleSectionsRequest.getSubmissionType());
					addCaseSetForSurveyWithMultipleSectionsRequest
							.setSubmissionTypeId(caseSetSurveySubmissionType.getId());
				} else {
					CaseSetSurveySubmissionType caseSetSurveySubmissionType = new CaseSetSurveySubmissionType(
							SequenceGenerator.generateSequence(CaseSetSurveySubmissionType.SEQUENCE_NAME),
							addCaseSetForSurveyWithMultipleSectionsRequest.getSubmissionType());
					caseSetSurveySubmissionType.setCreatedDate(CommonUtils.getCurrentDate());
					CaseSetSurveySubmissionType savedCaseSetSurveySubmissionType = caseSetSurveySubmissionTypeRepository
							.save(caseSetSurveySubmissionType);
					addCaseSetForSurveyWithMultipleSectionsRequest
							.setSubmissionTypeId(savedCaseSetSurveySubmissionType.getId());
				}

				if (addCaseSetForSurveyWithMultipleSectionsRequest.getCommunicationDetails() != null
						&& addCaseSetForSurveyWithMultipleSectionsRequest.getCommunicationDetails().getChannel() != null
						&& addCaseSetForSurveyWithMultipleSectionsRequest.getServiceType() != null
						&& addCaseSetForSurveyWithMultipleSectionsRequest.getCommunicationDetails().getChannel()
								.equalsIgnoreCase("bot")) {
					addCaseSetForSurveyWithMultipleSectionsRequest.getCommunicationDetails()
							.setChannel("bot_".concat(addCaseSetForSurveyWithMultipleSectionsRequest.getServiceType()));
				}
				Date offlineDate = null;
				if (Objects.nonNull(addCaseSetForSurveyWithMultipleSectionsRequest.getOfflineDate())
						&& !addCaseSetForSurveyWithMultipleSectionsRequest.getOfflineDate().isEmpty()) {
					offlineDate = CommonUtils.getDate(addCaseSetForSurveyWithMultipleSectionsRequest.getOfflineDate());
				}
				if (addCaseSetForSurveyWithMultipleSectionsRequest.getSectionId().size() > 0) {
					CaseSetSurvey caseSetSurvey = new CaseSetSurvey(
							SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME),null,
							addCaseSetForSurveyWithMultipleSectionsRequest.getCommunityId(),
							addCaseSetForSurveyWithMultipleSectionsRequest.getLanguageId(),
							addCaseSetForSurveyWithMultipleSectionsRequest.getUserId(),
							addCaseSetForSurveyWithMultipleSectionsRequest.getSocialUID() != null
									? addCaseSetForSurveyWithMultipleSectionsRequest.getSocialUID()
									: null,
							addCaseSetForSurveyWithMultipleSectionsRequest.getSurveyId(), masterSurvey.getName(), null,
							addCaseSetForSurveyWithMultipleSectionsRequest.getSubmissionTypeId(),
							addCaseSetForSurveyWithMultipleSectionsRequest.getSubmissionType(),
							addCaseSetForSurveyWithMultipleSectionsRequest.getUserDetails(), null, offlineDate,
							addCaseSetForSurveyWithMultipleSectionsRequest.getSnatchbotUserId() != null
									? addCaseSetForSurveyWithMultipleSectionsRequest.getSnatchbotUserId()
									: "",
							true, null, null, null, null, 0, null, null, false, null, null,
							addCaseSetForSurveyWithMultipleSectionsRequest.getSectionId(),
							addCaseSetForSurveyWithMultipleSectionsRequest.getQuestionResponse(),
							addCaseSetForSurveyWithMultipleSectionsRequest.getHealthWorkerId() != null ? addCaseSetForSurveyWithMultipleSectionsRequest.getHealthWorkerId() : null,
							addCaseSetForSurveyWithMultipleSectionsRequest.getHealthWorkerUserName() != null ? addCaseSetForSurveyWithMultipleSectionsRequest.getHealthWorkerUserName() : null
							);
					caseSetSurvey.setCreatedDate(CommonUtils.getCurrentDate());
					if(caseSetSurvey.getUserId() != null) {
						User user = userRepository.findByIdAndIsActiveTrue(caseSetSurvey.getUserId());
						if(user != null) {
							caseSetSurvey.setUserName(user.getUserName() != null ? user.getUserName() : "");
						}
					}
					LocationDetails locationDetails = new LocationDetails();
					if (addCaseSetForSurveyWithMultipleSectionsRequest.getUserDetails() != null
							&& addCaseSetForSurveyWithMultipleSectionsRequest.getUserDetails().getLocation() != null
							&& addCaseSetForSurveyWithMultipleSectionsRequest.getUserDetails().getLocation().getCoordinates() != null
							&& !addCaseSetForSurveyWithMultipleSectionsRequest.getUserDetails().getLocation().getCoordinates().isEmpty()
							&& addCaseSetForSurveyWithMultipleSectionsRequest.getUserDetails().getLocation().getCoordinates().get(0) != null
							&& !addCaseSetForSurveyWithMultipleSectionsRequest.getUserDetails().getLocation().getCoordinates().get(0)
									.toString().isEmpty()
							&& addCaseSetForSurveyWithMultipleSectionsRequest.getUserDetails().getLocation().getCoordinates().get(1) != null
							&& !addCaseSetForSurveyWithMultipleSectionsRequest.getUserDetails().getLocation().getCoordinates().get(1)
									.toString().isEmpty()) {
						try {
							Query querynew = new Query(Criteria.where("_id").is(addCaseSetForSurveyWithMultipleSectionsRequest.getCommunityId()));
							ServerConfiguration serverConfiguration = mongoTemplate.findOne(querynew, ServerConfiguration.class);
							
							locationDetails = new GeoCodeParser().getLocationInfo(
									addCaseSetForSurveyWithMultipleSectionsRequest.getUserDetails().getLocation().getCoordinates().get(0)
											.toString(),
											addCaseSetForSurveyWithMultipleSectionsRequest.getUserDetails().getLocation().getCoordinates().get(1)
											.toString(),
									apikey, serverConfiguration);
						} catch (Exception e) {
							locationDetails = new LocationDetails();
						}
					} else {
						locationDetails = new LocationDetails();
					}
					caseSetSurvey.setLocationDetails(locationDetails);
					caseSetSurveyRepository.save(caseSetSurvey);
					
					caseSetSurveyAnalyticsUtils.addCaseSetSurveyWithMultipleSectionsAnalytics(
							addCaseSetForSurveyWithMultipleSectionsRequest, masterSurvey.getName());
					
					
					try {
						//casesetSurveyAsyncImpl.addSurveyIndicatorData(addCaseSetSurveyRequest);
						casesetSurveyAsyncImpl.addSurveysAggregatedData(caseSetSurvey);
					} catch (Exception e) {
						// TODO: handle exception
					}
					
					return AppMessages.MSG_ADDED_CASESET_SURVEY;
				}
				throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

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

	/*
	 * Survey Indicator data
	 */
	@Override
	public List<IndicatorResponse> getDashboardChartInfoUsingCommunity(
			GetDashboardChartInfoUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest,
			UserDTO userDTO) {
		List<IndicatorResponse> surveyIndicatorResponses = new ArrayList<IndicatorResponse>();
		
		try {
		// Get all master active survey Questions
		List<SurveySectionQuestions> masterSurveyQuestions = surveySectionQuestionsRepository
				.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(
						getDashboardChartInfoUsingCommunityIdRequest.getCommunityId(),
						getDashboardChartInfoUsingCommunityIdRequest.getLanguageId());

		Map<Long, List<SurveyDependentQuestions>> deptQusetionListMap = new HashMap<Long, List<SurveyDependentQuestions>>();

		// Get all cases by community, language id
		List<CaseSetSurvey> caseSetSurveyList = caseSetSurveyRepository
				.findByCommunityIdAndLanguageIdAndIsActiveTrueAndUserIdNotNullOrderBySurveyIdAsc(
						getDashboardChartInfoUsingCommunityIdRequest.getCommunityId(),
						getDashboardChartInfoUsingCommunityIdRequest.getLanguageId());

		// Create response objects
		caseSetSurveyList.forEach(survey -> {
			// check if survey id is already present in list
			IndicatorResponse surveyIndicatorResponse = surveyIndicatorResponses.stream()
					.filter(surveyRes -> survey.getSurveyId().equals(surveyRes.getSurveyId())).findFirst()
					.orElse(new IndicatorResponse());

			// add details to response object
			surveyIndicatorResponse.setSurveyId(survey.getSurveyId());
			surveyIndicatorResponse.setSurveyName(survey.getSurveyName());
			// set channel count
			if (survey.getCommunicationDetails() == null || survey.getCommunicationDetails().getChannel() == null)
				survey.setCommunicationDetails(new CommunicationDetails("WebApp"));
			if (surveyIndicatorResponse.getChannelCount().containsKey(survey.getCommunicationDetails().getChannel()))
				surveyIndicatorResponse.getChannelCount().put(survey.getCommunicationDetails().getChannel(),
						surveyIndicatorResponse.getChannelCount().get(survey.getCommunicationDetails().getChannel())
								+ 1);
			else
				surveyIndicatorResponse.getChannelCount().put(survey.getCommunicationDetails().getChannel(), 1);
			if(survey.getQuestionResponse()!=null && survey.getQuestionResponse().size()>0)
			survey.getQuestionResponse().forEach(questionResponse -> {
				if (questionResponse.getType() != null && (questionResponse.getType().equalsIgnoreCase("numeric")
						|| questionResponse.getType().equalsIgnoreCase("radio")
						|| questionResponse.getType().equalsIgnoreCase("dropdown")
						|| questionResponse.getType().equalsIgnoreCase("checkbox"))) {
					// check if question already exist
					QuestionResponseCount questionResponseCount = surveyIndicatorResponse.getData().stream()
							.filter(qtRes -> questionResponse.getId().equals(qtRes.getQuestionId())).findFirst()
							.orElse(new QuestionResponseCount());
					// get question count
					SurveySectionQuestions masterQt = masterSurveyQuestions.stream()
							.filter(masterQs -> masterQs.getSurveySectionQuestionId().equals(questionResponse.getId()))
							.findFirst().orElse(null);
					if (masterQt != null) {
						questionResponseCount.setQuestionId(questionResponse.getId());
						questionResponseCount.setQuestionName(masterQt.getQuestion());
						questionResponseCount
								.setLanguageId(getDashboardChartInfoUsingCommunityIdRequest.getLanguageId());
						// get the question from master list
						if (questionResponse.getResponse() != null && questionResponse.getResponse().getValue() != null
								&& questionResponse.getResponse().getValue().size() > 0
								&& questionResponse.getResponse().getValue().get(0) != null
								&& !questionResponse.getResponse().getValue().get(0).toString().isEmpty()) {
							extractedSurveyQuestionResponses(getDashboardChartInfoUsingCommunityIdRequest,
									deptQusetionListMap, surveyIndicatorResponse, questionResponse,
									questionResponseCount, masterQt);
						}
					}
				}
			});
			IndicatorResponse surveyRep = surveyIndicatorResponses.stream()
					.filter(surveyRes -> survey.getSurveyId().equals(surveyRes.getSurveyId())).findFirst().orElse(null);
			if (surveyRep == null)
				surveyIndicatorResponses.add(surveyIndicatorResponse);
			else
				surveyIndicatorResponses.forEach(surveys -> {
					if (surveyIndicatorResponse.getSurveyId().equals(surveys.getSurveyId())) {
						surveys.setChannelCount(surveyIndicatorResponse.getChannelCount());
						surveys.setData(surveyIndicatorResponse.getData());
					}
				});

		});

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		return surveyIndicatorResponses;

	}

	private void extractedSurveyQuestionResponses(
			GetDashboardChartInfoUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest,
			Map<Long, List<SurveyDependentQuestions>> deptQusetionListMap, IndicatorResponse surveyIndicatorResponse,
			QuestionResponse questionResponse, QuestionResponseCount questionResponseCount,
			SurveySectionQuestions masterQt) {
		// check if response is option_
		if (questionResponse.getResponse().getValue().get(0).toString().toLowerCase().contains("option_"))
			for (Map.Entry<String, String> entry : masterQt.getOptionMap().entrySet())

				if (questionResponse.getResponse().getValue().get(0).toString().toLowerCase()
						.equalsIgnoreCase(entry.getKey().toLowerCase())) {
					JSONArray array = new JSONArray();
					array.add(entry.getValue());
					questionResponse.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
				}

		if (questionResponseCount.getOptionMap()
				.containsKey(questionResponse.getResponse().getValue().get(0).toString()))
			questionResponseCount.getOptionMap().put(questionResponse.getResponse().getValue().get(0).toString(),
					questionResponseCount.getOptionMap()
							.get(questionResponse.getResponse().getValue().get(0).toString()) + 1);
		else
			questionResponseCount.getOptionMap().put(questionResponse.getResponse().getValue().get(0).toString(), 1);

		// check for subquestions
		if (questionResponse.getDependentQuestionResponse() != null
				&& questionResponse.getDependentQuestionResponse().size() > 0) {

			extractedDependentQuestions(getDashboardChartInfoUsingCommunityIdRequest, deptQusetionListMap,
					questionResponse, questionResponseCount, masterQt);
		}
		// set question count
		QuestionResponseCount questionTestCount = surveyIndicatorResponse.getData().stream()
				.filter(qtRes -> questionResponse.getId().equals(qtRes.getQuestionId())).findFirst().orElse(null);
		if (questionTestCount == null)
			surveyIndicatorResponse.getData().add(questionResponseCount);
		else
			surveyIndicatorResponse.getData().forEach(question -> {
				if (question.getQuestionId().equals(questionResponseCount.getQuestionId())) {
					question.setOptionMap(questionResponseCount.getOptionMap());
					question.setLanguageId(questionResponseCount.getLanguageId());
					question.setDependentQuestionResponse(questionResponseCount.getDependentQuestionResponse());
				}
			});
	}

	private void extractedDependentQuestions(
			GetDashboardChartInfoUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest,
			Map<Long, List<SurveyDependentQuestions>> deptQusetionListMap, QuestionResponse questionResponse,
			QuestionResponseCount questionResponseCount, SurveySectionQuestions masterQt) {
		questionResponse.getDependentQuestionResponse().forEach(deptResponse -> {
			if (deptResponse.getType().equalsIgnoreCase("numeric") || deptResponse.getType().equalsIgnoreCase("radio")
					|| deptResponse.getType().equalsIgnoreCase("dropdown")
					|| deptResponse.getType().equalsIgnoreCase("checkbox")) {
				List<SurveyDependentQuestions> dependentSurveyQuestions = new ArrayList<SurveyDependentQuestions>();
				if (deptQusetionListMap.containsKey(masterQt.getSurveySectionQuestionId()))
					dependentSurveyQuestions = deptQusetionListMap.get(masterQt.getSurveySectionQuestionId());
				else {// Get all dependent master active survey Questions
					dependentSurveyQuestions = surveyDependentQuestionsRepository
							.findByQuestionIdAndLanguageIdAndIsActiveIsTrue(masterQt.getSurveySectionQuestionId(),
									getDashboardChartInfoUsingCommunityIdRequest.getLanguageId());
					deptQusetionListMap.put(masterQt.getSurveySectionQuestionId(), dependentSurveyQuestions);
				}
				// check if question already exist
				QuestionResponseCount questionDeptResponseCount = questionResponseCount.getDependentQuestionResponse()
						.stream().filter(qtRes -> deptResponse.getId().equals(qtRes.getQuestionId())).findFirst()
						.orElse(new QuestionResponseCount());
				// get question count
				SurveyDependentQuestions masterDeptQt = dependentSurveyQuestions.stream()
						.filter(masterQs -> deptResponse.getId().equals(masterQs.getId()))
						.findFirst().orElse(null);
				if (masterDeptQt != null) {
					questionDeptResponseCount.setQuestionId(deptResponse.getId());
					questionDeptResponseCount.setQuestionName(masterDeptQt.getQuestion());
					questionDeptResponseCount.setLanguageId(masterDeptQt.getLanguageId());
					// get the question from master list
					if (deptResponse.getResponse() != null && deptResponse.getResponse().getValue() != null
							&& deptResponse.getResponse().getValue().size() > 0
							&& deptResponse.getResponse().getValue().get(0) != null
							&& !deptResponse.getResponse().getValue().get(0).toString().isEmpty()) {
						// check if response is option_
						if (deptResponse.getResponse().getValue().get(0).toString().toLowerCase().contains("option_"))
							for (Map.Entry<String, String> entry : masterDeptQt.getOptionMap().entrySet())

								if (deptResponse.getResponse().getValue().get(0).toString().toLowerCase()
										.equalsIgnoreCase(entry.getKey().toLowerCase())) {
									JSONArray array = new JSONArray();
									array.add(entry.getValue());
									deptResponse.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
								}

						if (questionDeptResponseCount.getOptionMap()
								.containsKey(deptResponse.getResponse().getValue().get(0).toString()))
							questionDeptResponseCount.getOptionMap().put(
									deptResponse.getResponse().getValue().get(0).toString(),
									questionDeptResponseCount.getOptionMap()
											.get(deptResponse.getResponse().getValue().get(0).toString()) + 1);
						else
							questionDeptResponseCount.getOptionMap()
									.put(deptResponse.getResponse().getValue().get(0).toString(), 1);

						// set dependent questions
						QuestionResponseCount questionDeptTestCount = questionResponseCount
								.getDependentQuestionResponse().stream()
								.filter(qtRes -> deptResponse.getId().equals(qtRes.getQuestionId())).findFirst()
								.orElse(null);
						if (questionDeptTestCount == null)
							questionResponseCount.getDependentQuestionResponse().add(questionDeptResponseCount);
						else
							questionResponseCount.getDependentQuestionResponse().forEach(question -> {
								if (question.getQuestionId().equals(questionDeptResponseCount.getQuestionId())) {
									question.setOptionMap(questionDeptResponseCount.getOptionMap());
									question.setLanguageId(questionDeptResponseCount.getLanguageId());
									question.setDependentQuestionResponse(
											questionDeptResponseCount.getDependentQuestionResponse());
								}
							});

					}
					// check for subquestions
					if (deptResponse.getDependentQuestionResponse() != null
							&& deptResponse.getDependentQuestionResponse().size() > 0) {

						extractedDependentQuestions(getDashboardChartInfoUsingCommunityIdRequest, deptQusetionListMap,
								deptResponse, questionResponseCount, masterDeptQt);
					}
				}
			}
			
		});
	}

	private void extractedDependentQuestions(
			GetDashboardChartInfoUsingCommunityIdRequest getDashboardChartInfoUsingCommunityIdRequest,
			Map<Long, List<SurveyDependentQuestions>> deptQusetionListMap, QuestionResponse questionResponse,
			QuestionResponseCount questionResponseCount, SurveyDependentQuestions masterQt) {

		questionResponse.getDependentQuestionResponse().forEach(deptResponse -> {
			if (deptResponse.getType().equalsIgnoreCase("numeric") || deptResponse.getType().equalsIgnoreCase("radio")
					|| deptResponse.getType().equalsIgnoreCase("dropdown")
					|| deptResponse.getType().equalsIgnoreCase("checkbox")) {
				List<SurveyDependentQuestions> dependentSurveyQuestions = new ArrayList<SurveyDependentQuestions>();
				if (deptQusetionListMap.containsKey(masterQt.getId()))
					dependentSurveyQuestions = deptQusetionListMap.get(masterQt.getQuestionId());
				else {// Get all dependent master active survey Questions
					dependentSurveyQuestions = surveyDependentQuestionsRepository
							.findByQuestionIdAndLanguageIdAndIsActiveIsTrue(masterQt.getQuestionId(),
									getDashboardChartInfoUsingCommunityIdRequest.getLanguageId());
					deptQusetionListMap.put(masterQt.getQuestionId(), dependentSurveyQuestions);
				}
				// check if question already exist
				QuestionResponseCount questionDeptResponseCount = questionResponseCount.getDependentQuestionResponse()
						.stream().filter(qtRes -> deptResponse.getId().equals(qtRes.getQuestionId())).findFirst()
						.orElse(new QuestionResponseCount());
				// get question count
				SurveyDependentQuestions masterDeptQt = dependentSurveyQuestions.stream()
						.filter(masterQs -> deptResponse.getId().equals(masterQs.getId()))
						.findFirst().orElse(null);
				if (masterDeptQt != null) {
					questionDeptResponseCount.setQuestionId(deptResponse.getId());
					questionDeptResponseCount.setQuestionName(masterDeptQt.getQuestion());
					// get the question from master list
					if (deptResponse.getResponse() != null && deptResponse.getResponse().getValue() != null
							&& deptResponse.getResponse().getValue().size() > 0
							&& deptResponse.getResponse().getValue().get(0) != null
							&& !deptResponse.getResponse().getValue().get(0).toString().isEmpty()) {
						// check if response is option_
						if (deptResponse.getResponse().getValue().get(0).toString().toLowerCase().contains("option_"))
							for (Map.Entry<String, String> entry : masterDeptQt.getOptionMap().entrySet())

								if (deptResponse.getResponse().getValue().get(0).toString().toLowerCase()
										.equalsIgnoreCase(entry.getKey().toLowerCase())) {
									JSONArray array = new JSONArray();
									array.add(entry.getValue());
									deptResponse.setResponse(new com.dure.imonitor.cases.pojo.Response(array));
								}

						if (questionDeptResponseCount.getOptionMap()
								.containsKey(deptResponse.getResponse().getValue().get(0).toString()))
							questionDeptResponseCount.getOptionMap().put(
									deptResponse.getResponse().getValue().get(0).toString(),
									questionDeptResponseCount.getOptionMap()
											.get(deptResponse.getResponse().getValue().get(0).toString()) + 1);
						else
							questionDeptResponseCount.getOptionMap()
									.put(deptResponse.getResponse().getValue().get(0).toString(), 1);

						// set dependent questions
						QuestionResponseCount questionDeptTestCount = questionResponseCount
								.getDependentQuestionResponse().stream()
								.filter(qtRes -> deptResponse.getId().equals(qtRes.getQuestionId())).findFirst()
								.orElse(null);
						if (questionDeptTestCount == null)
							questionResponseCount.getDependentQuestionResponse().add(questionDeptResponseCount);
						else
							questionResponseCount.getDependentQuestionResponse().forEach(question -> {
								if (question.getQuestionId().equals(questionDeptResponseCount.getQuestionId())) {
									question.setOptionMap(questionDeptResponseCount.getOptionMap());
									question.setLanguageId(questionDeptResponseCount.getLanguageId());
									question.setDependentQuestionResponse(
											questionDeptResponseCount.getDependentQuestionResponse());
								}
							});

					}
					// check for subquestions
					if (deptResponse.getDependentQuestionResponse() != null
							&& deptResponse.getDependentQuestionResponse().size() > 0) {

						extractedDependentQuestions(getDashboardChartInfoUsingCommunityIdRequest, deptQusetionListMap,
								deptResponse, questionResponseCount, masterDeptQt);
					}
				}
			}
			
		});
	
		
	}

	@Override
	public Optional<CaseSetSurvey> getCaseSetSurveyByCommunityFromNumber(String communityId, Long serviceId, Long surveyId, Long languageId, String fromNumber,
			String surveyType, String surveyStatus) {

		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyByCommunityFromNumber method");

		try {

			return Optional.ofNullable(caseSetSurveyRepository
					.findByCommunityIdAndSectionIdAndSurveyIdAndLanguageIdAndFromNumberAndServiceTypeAndSurveyStatus(communityId, serviceId, surveyId,languageId,fromNumber, surveyType, surveyStatus).orElse(null));

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public List<MasterSurvey> getmasterSurveysByCommunityId(String communityId,Long langaugeId) {

		logger.info("CaseSetSurveyServiceImpl - Inside getmasterSurveysByCommunityId method");

		try {

			List<MasterSurvey> masterSurveyList = masterSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveTrue(communityId,langaugeId);

			if (Objects.nonNull(masterSurveyList) && masterSurveyList.size() > 0)
				return masterSurveyList;

			throw new NotFoundException(ErrorMessages.MASTER_SURVEY_NOT_FOUND);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	@Override
	public GetSurveyAnalysisByChannelTypeResponse getSurveyAnalysisByChannelType(
			GetSurveyAnalysisByChannelTypeRequest getSurveyAnalysisByChannelTypeRequest, UserDTO userDTO) {
		// TODO Auto-generated method stub
		logger.info("CaseSetSurveyServiceImpl - Inside getSurveyAnalysisByChannelType method");
		try {
		List<MasterChannelType> masterChannelTypeList = masterChannelTypeRepository.findAll();
		int arr[] = new int[masterChannelTypeList.size()+1];
		int broadcastArr[] = new int[masterChannelTypeList.size()+1];
		GetSurveyAnalysisByChannelTypeResponse getSurveyAnalysisByChannelTypeResponse = new GetSurveyAnalysisByChannelTypeResponse();
		
		List<CaseSetSurvey> surveyList = caseSetSurveyRepository.findByCommunityIdAndIsActiveTrue(getSurveyAnalysisByChannelTypeRequest.getCommunityId());
		
		Integer count=0;
		for(CaseSetSurvey caseSetSurvey : surveyList ) {
			
								if(caseSetSurvey.getCommunicationDetails()!=null && 
								caseSetSurvey.getCommunicationDetails().getChannel()!=null && 
								!caseSetSurvey.getCommunicationDetails().getChannel().isEmpty()) {
							
							if(masterChannelTypeRepository.existsByChannelName(caseSetSurvey.getCommunicationDetails().getChannel())) {
								
								MasterChannelType masterChannelType = masterChannelTypeRepository.findByChannelName(caseSetSurvey.getCommunicationDetails().getChannel());
								Integer i = masterChannelType.getId().intValue();
								arr[i]++;
								count++;
								if(caseSetSurvey.getQuestionResponse()!=null && caseSetSurvey.getQuestionResponse().size() > 0 &&
										caseSetSurvey.getQuestionResponse().get(0) != null && 
										caseSetSurvey.getQuestionResponse().get(0).getResponse()!=null && 
										caseSetSurvey.getQuestionResponse().get(0).getResponse().getValue() !=null && 
										!caseSetSurvey.getQuestionResponse().get(0).getResponse().getValue().isEmpty()) {
										
									broadcastArr[i]++;
					}
				}
			}
		}
					for(int i=0 ; i<arr.length;++i) {
					
					if(masterChannelTypeRepository.existsById(i)) {
						
					MasterChannelType masterChannelType = masterChannelTypeRepository.findById(i).get();
					
					ChannelCount channelCount = new ChannelCount();
					channelCount.setChannelId(masterChannelType.getId());
					channelCount.setChannelName(masterChannelType.getChannelName());
					channelCount.setCount(arr[masterChannelType.getId().intValue()]);
					channelCount.setResponseCount(broadcastArr[masterChannelType.getId().intValue()]);
					List<ChannelCount> list = new ArrayList<>();
					list.add(channelCount);
					if(getSurveyAnalysisByChannelTypeResponse.getChannelCount()==null) {
						getSurveyAnalysisByChannelTypeResponse.setChannelCount(list);
					}else {
						
						getSurveyAnalysisByChannelTypeResponse.getChannelCount().add(channelCount);
					}
				}
			}
		getSurveyAnalysisByChannelTypeResponse.setTotalCount(count);
		return getSurveyAnalysisByChannelTypeResponse;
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
	public List<CaseSetSurvey> getCaseSetSurveyByFromNumber(String fromNumber, String surveyType, String surveyStatus) {
		logger.info("CaseSetSurveyServiceImpl - Inside getCaseSetSurveyById method");

		try {

			return caseSetSurveyRepository
					.findByFromNumberAndServiceTypeAndSurveyStatus(fromNumber, surveyType, surveyStatus);

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	
	//@Cacheable("getDashboardChartInfoUsingCommunityIdWithGlobalFilters")
	@Override
	public JSONArray getDashboardChartInfoUsingCommunityIdWithGlobalFilters(
			GetDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest,
			UserDTO userDTO) {
		logger.info("CaseSetSurveyServiceImpl - Inside getDashboardChartInfoUsingCommunityId method");

		JSONArray responseArray = new JSONArray();
		try {
			Long reqLanguageId = getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getLanguageId();
			JSONObject surveyList = new JSONObject();
			JSONObject questionList = new JSONObject();
			JSONObject optionTotalCount = new JSONObject();
			JSONObject allOptionMap = new JSONObject();
			JSONObject surveyIdName = new JSONObject();
			Map<Long,List<MasterSurvey>> surveyData = new HashMap<>();
			JSONObject optionTotalCount_Dep = new JSONObject();
			Long surveyId = 0l;
			Long languageId = 0l;
			
			
			
			Community community = communityRepository.findById(getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getCommunityId()).get();
			
			List<CommunityLanguageLinking> communityLanguageList = community.getCommunityLanguageLinking(); // Languages in community

			List<SurveySectionQuestions> masterSurveyQuestions = surveySectionQuestionsRepository.findByCommunityIdAndIsActiveIsTrue(getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getCommunityId()); // Get all master active service Questions
			
			
			for (CommunityLanguageLinking communityLangaugeId : communityLanguageList) {
				List<MasterSurvey> masterSurveyList = masterSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySurveyIdAsc(getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(),reqLanguageId);
				Set<Long> activeSurveyIds = new HashSet<Long>();
				List<MasterSurvey> masterSurveyDataList = new ArrayList<>();
				for(MasterSurvey masterSurvey : masterSurveyList) {
					activeSurveyIds.add(masterSurvey.getSurveyId());
					masterSurveyDataList.add(masterSurvey);
				}
				
				surveyData.put(reqLanguageId, masterSurveyDataList);
				List<Long> activeSurveyIdsList = activeSurveyIds.stream().collect(Collectors.toList());
				
				List<String> surveyStatusList = new ArrayList<>();
				surveyStatusList.add("COMPLETE");surveyStatusList.add("INCOMPLETE");
				
				List<CaseSetSurvey> activeAppCaseSetSurveyList = new ArrayList<>();
				List<CaseSetSurvey> activeBotCaseSetSurveyList = new ArrayList<>();
				
				if(getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters()!=null && getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter() != null){
					
					activeAppCaseSetSurveyList = caseSetSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyIdInAndSurveyStatusNotInAndCreatedDateBetweenOrderBySurveyIdAsc(getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(),communityLangaugeId.getLanguageId(),activeSurveyIdsList,surveyStatusList,getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(),getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());
					
					activeBotCaseSetSurveyList = caseSetSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyIdInAndSurveyStatusAndCreatedDateBetweenOrderBySurveyIdAsc(getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(),communityLangaugeId.getLanguageId(),activeSurveyIdsList,"COMPLETE",getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(),getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());
				}
				
				else {
					activeAppCaseSetSurveyList = caseSetSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyIdInAndSurveyStatusNotInOrderBySurveyIdAsc(getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(),communityLangaugeId.getLanguageId(),activeSurveyIdsList,surveyStatusList); // Service list for community id and corresponding languages
					
					activeBotCaseSetSurveyList = caseSetSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveTrueAndSurveyIdInAndSurveyStatusOrderBySurveyIdAsc(getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(),communityLangaugeId.getLanguageId(),activeSurveyIdsList,"COMPLETE"); // Service list for community id and corresponding languages
				}
				
				List<CaseSetSurvey> caseSetSurveyList = getAppBotSurveyListing(activeAppCaseSetSurveyList,activeBotCaseSetSurveyList);
				
				
				if(getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters() != null && getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getRegistrationInfoFilter()!=null) {
					List<CaseSetSurvey> caseSetSurveyListAfterRegistrationFilter = new ArrayList<CaseSetSurvey>();
                    for(CaseSetSurvey currentCase : caseSetSurveyList) {
						
						UserRegistrationInfo info = userRegistrationInfoRepository.findByUserIdAndCommunityId(currentCase.getUserId() , getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getCommunityId());
						if(info !=null && info.getRegistrationInfoList() != null && info.getRegistrationInfoList().getRegistrationInfo() != null) {
							for(RegistrationInfo currentInfo : info.getRegistrationInfoList().getRegistrationInfo() ) {
								
								for(RegistrationInfoFilter currentFilter : getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getRegistrationInfoFilter()) {
								
								if(currentInfo.getQuestionId() == currentFilter.getQuestionId()){
									if(!currentInfo.getOptionMap().isEmpty() && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0)))!=null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0))).equalsIgnoreCase(currentFilter.getOption())){
										if(!caseSetSurveyListAfterRegistrationFilter.contains(currentCase)) {
										caseSetSurveyListAfterRegistrationFilter.add(currentCase);
										}}
								
								}
								
							}
							}
						
						}
						}
                    caseSetSurveyList = caseSetSurveyListAfterRegistrationFilter;
					
					
				}
				
				if(getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters() != null && getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getSurveyFilters()!=null) {
					
					List<CaseSetSurvey> caseSetSurveyListAfterSurveyFilter = new ArrayList<CaseSetSurvey>();
					
					for(CaseSetSurvey currentCase : caseSetSurveyList) {
						for(SurveyInfoFilters currentFilter : getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getSurveyFilters()) {
							//////System.out.println(currentCase.getSurveyId());
							//////System.out.println(currentFilter.getSurveyId());
							if(currentCase.getSurveyId() == currentFilter.getSurveyId() ) {
								if(currentCase.getQuestionResponse()!=null) {
									for(QuestionResponse currentQuestion : currentCase.getQuestionResponse()) {
										if(currentQuestion.getId() == currentFilter.getQuestionId() && currentQuestion.getResponse()!=null && currentQuestion.getResponse().getValue()!=null) {
											//////System.out.println(currentQuestion.getOptionMap().get(currentQuestion.getResponse().getValue().get(0)));
											if(currentQuestion.getOptionMap().get(currentQuestion.getResponse().getValue().get(0))!=null && currentQuestion.getOptionMap().get(currentQuestion.getResponse().getValue().get(0)).equalsIgnoreCase(currentFilter.getOption())) {
											caseSetSurveyListAfterSurveyFilter.add(currentCase);
											}
											}
										else if(currentQuestion.getDependentQuestionResponse()!=null ) {
											for(QuestionResponse currentDependantQuestion : currentQuestion.getDependentQuestionResponse() ) {
												if(currentDependantQuestion.getId() == currentFilter.getQuestionId()&& currentDependantQuestion.getResponse()!=null && currentDependantQuestion.getResponse().getValue()!=null) {
													if(currentDependantQuestion.getOptionMap().get(currentDependantQuestion.getResponse().getValue().getString(0))!=null && currentDependantQuestion.getOptionMap().get(currentDependantQuestion.getResponse().getValue().getString(0)).equalsIgnoreCase(currentFilter.getOption())) {
													caseSetSurveyListAfterSurveyFilter.add(currentCase);
													}
												}
											}
										}
									}
								}
							}
						}
					}
					
					caseSetSurveyList = caseSetSurveyListAfterSurveyFilter;
					
				}
				
				
				
				for (int i = 0; i < caseSetSurveyList.size(); i++) {
					CaseSetSurvey caseSetSurvey = caseSetSurveyList.get(i);
					//if(Objects.isNull(caseSetSurvey.getCommunicationDetails()) || Objects.isNull(caseSetSurvey.getCommunicationDetails().getChannel())) {
						surveyId = caseSetSurvey.getSurveyId();
						languageId = caseSetSurvey.getLanguageId();
						if(languageId.equals(reqLanguageId))
							surveyIdName.put(surveyId.toString(), caseSetSurvey.getSurveyName());  
						List<QuestionResponse> questionResponseList = caseSetSurvey.getQuestionResponse(); // Question list for service
						
						JSONObject data= getQuestionListData(getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(),caseSetSurvey,questionResponseList, masterSurveyQuestions, surveyList, optionTotalCount, allOptionMap, surveyId, surveyId, reqLanguageId, languageId,0);
						
						optionTotalCount = data.getJSONObject("optionTotalCount");
						allOptionMap = data.getJSONObject("allOptionMap");
						surveyList = data.getJSONObject("resQuestionList");
					}
				//}
			}
			
			JSONArray surveyArray = new JSONArray();
			JSONObject surveyObject = new JSONObject();
			
			Iterator<String> SurveyIdKeys = surveyList.keys();
			
			while (SurveyIdKeys.hasNext()) {
				
				surveyId = Long.valueOf(SurveyIdKeys.next());
				questionList = surveyList.getJSONObject(surveyId.toString());
				
				//JSONObject res= getQuestionListData(questionList, allOptionMap, optionTotalCount, serviceId);
				
				surveyObject.put("surveyId", surveyId);
				if(surveyData.containsKey(reqLanguageId)) {
					List<MasterSurvey> surveyDataList =(List<MasterSurvey>) surveyData.get(reqLanguageId);
					for(int k=0;k<surveyDataList.size();k++) {
						if(surveyDataList.get(k).getSurveyId().equals(surveyObject.getLong("surveyId"))) {
							surveyObject.put("surveyName",surveyDataList.get(k).getName());
						}
					}
					
				}
				surveyObject.put("Data", getQuestionListData(getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.getCommunityId(),questionList, allOptionMap, optionTotalCount, surveyId,surveyId,optionTotalCount_Dep,0,0l,reqLanguageId));
				surveyArray.add(surveyObject);
						
			}
			responseArray.add(surveyArray);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseArray;
	}
	

	private List<CaseSetSurvey> getAppBotSurveyListing(List<CaseSetSurvey> activeAppCaseSetSurveyList,List<CaseSetSurvey> activeBotCaseSetSurveyList) {
		List<CaseSetSurvey> responseList = new ArrayList<>();
		try {
			responseList.addAll(activeAppCaseSetSurveyList);responseList.addAll(activeBotCaseSetSurveyList);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseList;

	}
	
	private CaseSetSurvey translateSurveyToSelectedLanguage(CaseSetSurvey survey,GetSurveyAnalysisByCommunityIdRequest getSurveyAnalysisByCommunityIdRequest) {
		List<SurveySectionQuestions> surveyQuestionsList = surveySectionQuestionsRepository.findBySurveyIdAndAndLanguageIdOrderBySequenceIdAsc(
				survey.getSurveyId(),
				getSurveyAnalysisByCommunityIdRequest.getSelectedLanguage() != null
						? getSurveyAnalysisByCommunityIdRequest.getSelectedLanguage()
						: 1);

		Map<Long, Object> questionMap = new HashMap<>();
		for (SurveySectionQuestions surveyQuestion : surveyQuestionsList) {
			questionMap.put(surveyQuestion.getSurveySectionQuestionId(), surveyQuestion);
		}

		MasterSurvey masterSurvey = masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(
				survey.getCommunityId(), survey.getSurveyId(),
				getSurveyAnalysisByCommunityIdRequest.getSelectedLanguage() != null
						? getSurveyAnalysisByCommunityIdRequest.getSelectedLanguage()
						: 1);
		
		if(masterSurvey!=null) {

		survey.setSurveyName(masterSurvey.getName());
		}

		for (QuestionResponse questionResponse : survey.getQuestionResponse()) {

			if (questionMap.containsKey(questionResponse.getId())) {

				SurveySectionQuestions surveyQuestion = (SurveySectionQuestions) questionMap.get(questionResponse.getId());
				questionResponse.setOptionMap(surveyQuestion.getOptionMap() != null ? surveyQuestion.getOptionMap()
						: questionResponse.getOptionMap());
				questionResponse
						.setDescription(surveyQuestion.getDescription() != null ? surveyQuestion.getDescription()
								: questionResponse.getDescription());
				questionResponse.setQuestion(surveyQuestion.getQuestion());
				questionResponse.setTitle(surveyQuestion.getTitle() != null ? surveyQuestion.getTitle() : "");
				questionResponse.setType(surveyQuestion.getType());

				if (questionResponse.getDependentQuestionResponse() != null
						&& questionResponse.getDependentQuestionResponse().size() > 0) {

					List<SurveyDependentQuestions> surveyDependentQuestionsList = surveyDependentQuestionsRepository
							.findByQuestionIdAndLanguageId(questionResponse.getId(),getSurveyAnalysisByCommunityIdRequest.getSelectedLanguage() != null
									? getSurveyAnalysisByCommunityIdRequest.getSelectedLanguage()
											: 1);
					Map<Long, Object> dependantQuestionResponseMap = new HashMap<Long, Object>();
					Map<Long, String> subQuestionSelectedOptionMap = new HashMap<Long, String>();
					Map<String, Long> reverseSubQuestionSelectedOptionMap = new HashMap<String, Long>();

					for (SurveyDependentQuestions surveyDependentQuestions : surveyDependentQuestionsList) {

						dependantQuestionResponseMap.put(surveyDependentQuestions.getDependentSubQuestionId(), surveyDependentQuestions);

						subQuestionSelectedOptionMap.put(surveyDependentQuestions.getId(),
								surveyDependentQuestions.getQuestionId() + "-"
										+ surveyDependentQuestions.getSelectedOption() + "-"
										+ surveyDependentQuestions.getLanguageId());

						reverseSubQuestionSelectedOptionMap.put(surveyDependentQuestions.getQuestionId() + "-"
								+ surveyDependentQuestions.getSelectedOption() + "-"
								+ surveyDependentQuestions.getLanguageId(), surveyDependentQuestions.getId());
					}

					for (QuestionResponse childQuestionResponse : questionResponse.getDependentQuestionResponse()) {
						SurveyDependentQuestions surveyDepQues = surveyDependentQuestionsRepository
								.findById(childQuestionResponse.getId()).get();
						Long responseId = surveyDepQues.getDependentSubQuestionId();
						/*if (subQuestionSelectedOptionMap.containsKey(childQuestionResponse.getId())) {

							List<String> keyvalues = new ArrayList<>();

							for (String s : subQuestionSelectedOptionMap.get(childQuestionResponse.getId()).split("-"))
								keyvalues.add(s);
							if (reverseSubQuestionSelectedOptionMap.containsKey(keyvalues.get(0) + "-"
									+ keyvalues.get(1) + "-" + getCaseDetailsForServiceRequest.getSelectedLanguage()))
								responseId = reverseSubQuestionSelectedOptionMap
										.get(keyvalues.get(0) + "-" + keyvalues.get(1) + "-"
												+ getCaseDetailsForServiceRequest.getSelectedLanguage());
						}*/

						if (dependantQuestionResponseMap.containsKey(responseId)) {

							SurveyDependentQuestions surveyDependentQuestions = (SurveyDependentQuestions) dependantQuestionResponseMap
									.get(responseId);
							childQuestionResponse.setOptionMap(surveyDependentQuestions.getOptionMap() != null
									? surveyDependentQuestions.getOptionMap()
									: childQuestionResponse.getOptionMap());
							childQuestionResponse.setQuestion(surveyDependentQuestions.getQuestion());
							childQuestionResponse.setTitle(
									surveyDependentQuestions.getTitle() != null ? surveyDependentQuestions.getTitle()
											: "");
							childQuestionResponse.setType(surveyDependentQuestions.getType());

						}

					}

				}
			}
		}
		return survey;
	}
		
	public List<CaseSetSurvey> getCaseSetSurveyListAfterGlobalFilters(List<CaseSetSurvey> caseList, String communityId, GlobalFilters globalFilters ) {
		
		
		if(globalFilters.getRegistrationInfoFilter()!=null) {
			
			Map<Long,List<String>> options  = new HashMap<>();
			
			for(RegistrationInfoFilter currentFilter : globalFilters.getRegistrationInfoFilter()) {
				if(options.containsKey((long)currentFilter.getQuestionId())){
					List<String> optionMap = options.get((long)currentFilter.getQuestionId());
					optionMap.add(currentFilter.getOption());
					options.put((long)currentFilter.getQuestionId(), optionMap);
					}
				
				else {
					List<String> optionMap = new ArrayList<>();
					optionMap.add(currentFilter.getOption());
					options.put((long)currentFilter.getQuestionId(), optionMap);
				}
						}
			
				List<CaseSetSurvey> caseSetSurveyListAfterRegistrationFilter = new ArrayList<CaseSetSurvey>();
	          
				for(Map.Entry<Long, List<String>> currentFilter : options.entrySet()) {
					caseSetSurveyListAfterRegistrationFilter = getCaseSurveyListAfterRegistrationGlobalFilter(caseList,communityId,currentFilter);
					caseList = caseSetSurveyListAfterRegistrationFilter;
					
				}
	       
			}
		
		if(globalFilters.getSurveyFilters()!=null) {
			
			List<CaseSetSurvey> caseSetSurveyListAfterSurveyFilter = new ArrayList<CaseSetSurvey>();
			
			for(CaseSetSurvey currentCase : caseList) {
				for(SurveyInfoFilters currentFilter : globalFilters.getSurveyFilters()) {
					//////System.out.println(currentCase.getSurveyId());
					//////System.out.println(currentFilter.getSurveyId());
					if((long)currentCase.getSurveyId() == (long)currentFilter.getSurveyId() ) {
						if(currentCase.getQuestionResponse()!=null) {
							for(QuestionResponse currentQuestion : currentCase.getQuestionResponse()) {
								if((long)currentQuestion.getId() == (long)currentFilter.getQuestionId() && currentQuestion.getResponse()!=null && currentQuestion.getResponse().getValue()!=null) {
									//////System.out.println(currentQuestion.getOptionMap().get(currentQuestion.getResponse().getValue().get(0)));
									if(currentQuestion.getOptionMap().get(currentQuestion.getResponse().getValue().get(0))!=null && currentQuestion.getOptionMap().get(currentQuestion.getResponse().getValue().get(0)).equalsIgnoreCase(currentFilter.getOption())) {
									caseSetSurveyListAfterSurveyFilter.add(currentCase);
									}
									}
								else if(currentQuestion.getDependentQuestionResponse()!=null ) {
									for(QuestionResponse currentDependantQuestion : currentQuestion.getDependentQuestionResponse() ) {
										if((long)currentDependantQuestion.getId() == (long)currentFilter.getQuestionId()&& currentDependantQuestion.getResponse()!=null && currentDependantQuestion.getResponse().getValue()!=null) {
											if(currentDependantQuestion.getOptionMap().get(currentDependantQuestion.getResponse().getValue().getString(0))!=null && currentDependantQuestion.getOptionMap().get(currentDependantQuestion.getResponse().getValue().getString(0)).equalsIgnoreCase(currentFilter.getOption())) {
											caseSetSurveyListAfterSurveyFilter.add(currentCase);
											}
										}
									}
								}
							}
						}
					}
				}
			}
			
			caseList = caseSetSurveyListAfterSurveyFilter;
			
			
		}
		
		if(globalFilters.getLocationFilters() != null) {
			caseList = filteredCaseSetListByLocations(communityId,
					globalFilters.getLocationFilters(), caseList);
		}
		
		return caseList;
		
	}
	
	private List<CaseSetSurvey> filteredCaseSetListByLocations(String communityId,
			FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations, List<CaseSetSurvey> caseList) {

		List<CaseSetSurvey> caseSetList = new ArrayList<CaseSetSurvey>();
		
		if (filterCriteriaBasedOnLocations.getCountry() != null
				&& !filterCriteriaBasedOnLocations.getCountry().isEmpty()
				&& filterCriteriaBasedOnLocations.getProvince() != null
				&& !filterCriteriaBasedOnLocations.getProvince().isEmpty()
				&& filterCriteriaBasedOnLocations.getDistrict() != null
				&& !filterCriteriaBasedOnLocations.getDistrict().isEmpty()) {
			caseSetList = caseList
					.stream().filter(
							service -> service.getLocationDetails() != null
									&& service.getLocationDetails().getCountry() != null
									&& filterCriteriaBasedOnLocations.getCountry()
											.contains(service.getLocationDetails().getCountry())
									&& service.getLocationDetails().getProvince() != null
									&& filterCriteriaBasedOnLocations.getProvince()
											.contains(service.getLocationDetails().getProvince())
									&& service.getLocationDetails().getDistrict() != null
									&& filterCriteriaBasedOnLocations.getDistrict()
											.contains(service.getLocationDetails().getDistrict()))
					.collect(Collectors.toList());

			// caseSetServiceRepository
			// .findByCommunityIdAndLocationDetails_CountryInAndLocationDetails_ProvinceInAndLocationDetails_DistrictIn(
			// communityId, filterCriteriaBasedOnLocations.getCountry(),
			// filterCriteriaBasedOnLocations.getProvince(),
			// filterCriteriaBasedOnLocations.getDistrict());

		} else if (filterCriteriaBasedOnLocations.getProvince() != null
				&& !filterCriteriaBasedOnLocations.getProvince().isEmpty()
				&& filterCriteriaBasedOnLocations.getDistrict() != null
				&& !filterCriteriaBasedOnLocations.getDistrict().isEmpty()) {

			caseSetList = caseList
					.stream().filter(
							service -> service.getLocationDetails() != null
									&& service.getLocationDetails().getProvince() != null
									&& filterCriteriaBasedOnLocations.getProvince()
											.contains(service.getLocationDetails().getProvince())
									&& service.getLocationDetails().getDistrict() != null
									&& filterCriteriaBasedOnLocations.getDistrict()
											.contains(service.getLocationDetails().getDistrict()))
					.collect(Collectors.toList());

			// caseSetServiceRepository
			// .findByCommunityIdAndLocationDetails_ProvinceInAndLocationDetails_DistrictIn(communityId,
			// filterCriteriaBasedOnLocations.getProvince(),
			// filterCriteriaBasedOnLocations.getDistrict());
		} else if (filterCriteriaBasedOnLocations.getDistrict() != null
				&& !filterCriteriaBasedOnLocations.getDistrict().isEmpty()) {

			caseSetList = caseList
					.stream().filter(
							service -> service.getLocationDetails() != null
									&& service.getLocationDetails().getDistrict() != null
									&& filterCriteriaBasedOnLocations.getDistrict()
											.contains(service.getLocationDetails().getDistrict()))
					.collect(Collectors.toList());

			// caseSetServiceRepository.findByCommunityIdAndLocationDetails_DistrictIn(communityId,
			// filterCriteriaBasedOnLocations.getDistrict());
		} else if (filterCriteriaBasedOnLocations.getCountry() != null
				&& !filterCriteriaBasedOnLocations.getCountry().isEmpty()
				&& filterCriteriaBasedOnLocations.getProvince() != null
				&& !filterCriteriaBasedOnLocations.getProvince().isEmpty()) {

			caseSetList = caseList
					.stream().filter(
							service -> service.getLocationDetails() != null
									&& service.getLocationDetails().getCountry() != null
									&& filterCriteriaBasedOnLocations.getCountry()
											.contains(service.getLocationDetails().getCountry())
									&& service.getLocationDetails().getProvince() != null
									&& filterCriteriaBasedOnLocations.getProvince()
											.contains(service.getLocationDetails().getProvince()))
					.collect(Collectors.toList());

			// caseSetServiceRepository
			// .findByCommunityIdAndLocationDetails_CountryInAndLocationDetails_ProvinceIn(communityId,
			// filterCriteriaBasedOnLocations.getCountry(),
			// filterCriteriaBasedOnLocations.getProvince());
		} else if (filterCriteriaBasedOnLocations.getProvince() != null
				&& !filterCriteriaBasedOnLocations.getProvince().isEmpty()) {

			caseSetList = caseList
					.stream().filter(
							service -> service.getLocationDetails() != null
									&& service.getLocationDetails().getProvince() != null
									&& filterCriteriaBasedOnLocations.getProvince()
											.contains(service.getLocationDetails().getProvince()))
					.collect(Collectors.toList());

			// caseSetServiceRepository.findByCommunityIdAndLocationDetails_ProvinceIn(communityId,
			// filterCriteriaBasedOnLocations.getProvince());
		} else if (filterCriteriaBasedOnLocations.getCountry() != null
				&& !filterCriteriaBasedOnLocations.getCountry().isEmpty()) {

			caseSetList = caseList
					.stream().filter(
							service -> service.getLocationDetails() != null
									&& service.getLocationDetails().getCountry() != null
									&& filterCriteriaBasedOnLocations.getCountry()
											.contains(service.getLocationDetails().getCountry()))
					.collect(Collectors.toList());
			// caseSetServiceRepository.findByCommunityIdAndLocationDetails_CountryIn(communityId,
			// filterCriteriaBasedOnLocations.getCountry());
		}

		return caseSetList;
	}


	//@Cacheable("getSurveyAnalysisByCommunityIdWithGlobalFilters")
	@Override
	public List<GetSurveyAnalysisByCommunityIdResponse> getSurveyAnalysisByCommunityIdWithGlobalFilters(
			GetSurveyAnalysisByCommunityIdWithGlobalFiltersRequest getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest,
			UserDTO userDTO) {
		
		logger.info("CaseServiceImpl - Inside getSurveyAnalysisByCommunityIdWithGlobalFilters method");

		List<SurveySectionQuestions> masterSurveys = surveySectionQuestionsRepository
				.findByCommunityIdAndIsActiveIsTrue(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
		try {

			if (getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId() != null) {
				//New Code for role based filternad globle filter
				List<CaseSetSurvey> dashboardAnalysisList = new ArrayList<CaseSetSurvey>();
				getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.setGlobalFilters(new GlobalFilters());
				
				if(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(),getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId())) {
					//New Code for Role based filter 
					GlobalFilters filters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId(), getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
					FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
					JSONArray geoLocationFilterData = filters.getGeoLocationFilter();
						if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
							filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
							if(filterCriteriaBasedOnLocations != null) {
								getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().setLocationFilters(filterCriteriaBasedOnLocations);
							} else {
								getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().setLocationFilters(null);
							}
						}
						if(filters != null && Objects.nonNull(filters) && Objects.nonNull(filters.getDateFilter())){
							getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().setDateFilter(filters.getDateFilter());
						}
						if(filters != null && Objects.nonNull(filters) && Objects.nonNull(filters.getUserRegistrationFilterData())){
							getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().setUserRegistrationFilterData(filters.getUserRegistrationFilterData());
						}
				}else if(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(),getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId())) {
					GlobalFilters filters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId(), getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
					//New Code for Role based filter if filter not active 
					if(!Objects.nonNull(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getLocationFilters())) {
						FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
						JSONArray geoLocationFilterData = filters.getGeoLocationFilter();
						if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
							filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
							if(filterCriteriaBasedOnLocations != null) {
								getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().setLocationFilters(filterCriteriaBasedOnLocations);
							} else {
								getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().setLocationFilters(null);
							}
						}
					}
					if(!Objects.nonNull(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter())) {
						if(filters != null && Objects.nonNull(filters) && Objects.nonNull(filters.getDateFilter())){
							getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().setDateFilter(filters.getDateFilter());
						}
					}
					if(filters != null && Objects.nonNull(filters) && Objects.nonNull(filters.getUserRegistrationFilterData())){
						getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().setUserRegistrationFilterData(filters.getUserRegistrationFilterData());
					}
				}
				//getting filter userID by role based filter
				Query filteredQuery= new Query();
				Set<Long> filteredUsers = new HashSet<>();
				if (getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters() != null && communityServiceImpl.nullCheckUserRegQuestions(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData())) {
					createCriteria(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData().getUserRegQuestionOptionData(),filteredQuery);
					
					filteredQuery.addCriteria(Criteria.where("communityId").is(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId()));
					filteredQuery.fields().include("userId");
					filteredUsers = new HashSet<>(mongoTemplate.findDistinct(filteredQuery, "userId", "userAggregatedData", Long.class));
				}

				Query query1 = new Query();
				GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
						getIndicatorCountQuestionWiseRequest.setCommunityId(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
						getIndicatorCountQuestionWiseRequest.setDateFilter(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters()!=null && getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()!=null?getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter():null);
						getIndicatorCountQuestionWiseRequest.setLocationFilters(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters()!=null && getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getLocationFilters()!=null?getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getLocationFilters():null);
						if(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters()!=null && getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter() != null && getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().getService() != null && !getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter().getService().isEmpty())
							getIndicatorCountQuestionWiseRequest.setDataSourceFilter(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDataSourceFilter());
						if(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters()!=null && getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getServiceIds() != null && !getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getServiceIds().isEmpty())
							getIndicatorCountQuestionWiseRequest.setServiceIds(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getServiceIds());

				query1 = communityServiceImpl.guerywithFiltersforCase(getIndicatorCountQuestionWiseRequest, filteredUsers, query1);
				dashboardAnalysisList = mongoTemplate.find(query1,CaseSetSurvey.class);
				
//				if (getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId() == null)
//					
//					if(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters()!=null && getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()!=null) {
//						dashboardAnalysisList = caseSetSurveyRepository.findByCommunityIdAndIsActiveTrueAndUserIdNotNullAndCreatedDateBetweenOrderByIdDesc(
//						getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(),getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(),getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());
//					} else {
//						dashboardAnalysisList = caseSetSurveyRepository.findByCommunityIdAndIsActiveTrueAndUserIdNotNullOrderByIdDesc(
//						getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
//					} else if(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters()!=null && getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter()!=null) {
//						dashboardAnalysisList = caseSetSurveyRepository.findByCommunityIdAndIsActiveTrueAndUserIdNotNullAndCreatedDateBetweenOrderByIdDesc(
//						getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(),getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getFrom(),getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters().getDateFilter().getTo());
//					} else {
//						dashboardAnalysisList = caseSetSurveyRepository.findByCommunityIdAndIsActiveTrueAndUserIdNotNullOrderByIdDesc(
//							getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
//					}
//				
//					if(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters()!=null) {
//						dashboardAnalysisList = getCaseSetSurveyListAfterGlobalFilters(dashboardAnalysisList,getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId(),getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getGlobalFilters());
//					}
//				
//					if(Objects.nonNull(dashboardAnalysisList) && getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getLimitToApply()) {
//						if (getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getLimitTo() > dashboardAnalysisList.size() || getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getLimitTo() == dashboardAnalysisList.size())
//							dashboardAnalysisList = dashboardAnalysisList.subList(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getLimitFrom(),dashboardAnalysisList.size());
//						else
//							dashboardAnalysisList = dashboardAnalysisList.subList(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getLimitFrom(),getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getLimitTo());
//					}
						
				
				List<CaseSetSurvey> updatedCaseList = new ArrayList<CaseSetSurvey>();
				
				GetSurveyAnalysisByCommunityIdRequest getSurveyAnalysisByCommunityIdRequest = new GetSurveyAnalysisByCommunityIdRequest();
				getSurveyAnalysisByCommunityIdRequest.setCommunityId(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
				getSurveyAnalysisByCommunityIdRequest.setLanguageId(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId()!=null?getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getLanguageId():1);
				getSurveyAnalysisByCommunityIdRequest.setSelectedLanguage(getSurveyAnalysisByCommunityIdRequest.getLanguageId());			
				
			
				for (CaseSetSurvey caseSetForSurvey : dashboardAnalysisList) {
						
					getSurveyAnalysisByCommunityIdRequest
								.setSelectedLanguage(getSurveyAnalysisByCommunityIdRequest.getLanguageId());
					CaseSetSurvey caseSet = translateSurveyToSelectedLanguage(caseSetForSurvey,getSurveyAnalysisByCommunityIdRequest);
						updatedCaseList.add(caseSet);
				}
				List<SurveyScoreDetails> surveyScoreList=suvreyScoreDetailsRepository.findByCommunityId(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getCommunityId());
				List<GetSurveyAnalysisByCommunityIdResponse> getSurveyAnalysisByCommunityIdResponseList = ResponseUtils
						.getSurveyAnalysisByCommunityId(masterSurveys,surveyScoreList, updatedCaseList.stream()
								.map(relation -> relation.getCaseSetSurveyDTO()).collect(Collectors.toList()));

				return getSurveyAnalysisByCommunityIdResponseList;

			}
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);

		} catch (BaseException e) {
			logger.error(e);
			throw e;
		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		
		
	};
	
	
public JSONObject getDependentQuestionListData(JSONObject questionList, JSONObject allOptionMap, JSONObject optionTotalCount, Long parentId, Long surveyId, JSONObject optionTotalCount_Dep, Integer depFlag,Long deptParentId, JSONObject deptOptionMap) {
		JSONObject deptQuestionObject = new JSONObject();
		Iterator<String> QuestionIdKeys = questionList.keys();
		JSONArray questionArray = new JSONArray();
		
		
		while (QuestionIdKeys.hasNext()) {
			Long questionId = Long.valueOf(QuestionIdKeys.next());
			JSONObject questionData = questionList.getJSONObject(questionId.toString());
			
			JSONObject questionResopnse = new JSONObject();
			
			JSONObject optionMap = allOptionMap.getJSONObject(questionId.toString());
			
			Iterator<String> OptionIdKeys = optionMap.keys();
			
			while (OptionIdKeys.hasNext()) {
				
				String optionId = OptionIdKeys.next().toString();
				int value = 0;
				if(optionTotalCount.containsKey(surveyId.toString() + "_" + questionId.toString() + "_" + optionId.toString())) {
					value = Integer.parseInt(optionTotalCount.getString(surveyId.toString() + "_" + questionId.toString() + "_" + optionId.toString()));
				}
				
				if(depFlag > 0 ) {
					if(optionTotalCount_Dep.containsKey(deptParentId+"_"+questionData.getLong("subQuestionId")+"_"+depFlag+"_"+optionId)) {
						
						optionTotalCount_Dep.put(deptParentId+"_"+questionData.getLong("subQuestionId")+"_"+depFlag+"_"+optionId , optionTotalCount_Dep.getInt(deptParentId+"_"+questionData.getLong("subQuestionId")+"_"+depFlag+"_"+optionId)+value);
					}else {
						optionTotalCount_Dep.put(deptParentId+"_"+questionData.getLong("subQuestionId")+"_"+depFlag+"_"+optionId ,value);							
					}
					deptOptionMap.put(deptParentId+"_"+questionData.getLong("subQuestionId")+"_"+depFlag+"_"+optionMap.get(optionId), deptParentId+"_"+questionData.getLong("subQuestionId")+"_"+depFlag+"_"+optionId);
				}
				
				questionResopnse.put(optionMap.get(optionId),value);
			}
			
			questionData.put("optionMap", questionResopnse);
			
			if(questionData.containsKey("dependentQuestionResponse") && questionData.getJSONObject("dependentQuestionResponse") != null) {
				JSONObject depQue = questionData.getJSONObject("dependentQuestionResponse");
				
				JSONObject respData = getDependentQuestionListData(depQue, allOptionMap, optionTotalCount, questionId,surveyId,optionTotalCount_Dep,depFlag+1,deptParentId,deptOptionMap);
				JSONArray getQuestionDependentData = respData.getJSONArray("questionArray");
				optionTotalCount_Dep = respData.getJSONObject("optionTotalCount_Dep");
				deptOptionMap = respData.getJSONObject("deptOptionMap");
				//JSONObject res = getQuestionListData(depQue, allOptionMap, optionTotalCount, questionId);
				
				questionData.put("dependentQuestionResponse",getQuestionDependentData);
					
			}
			
			questionArray.add(questionData);
		}
		
		deptQuestionObject.put("optionTotalCount_Dep", optionTotalCount_Dep);
		deptQuestionObject.put("questionArray", questionArray);
		deptQuestionObject.put("deptOptionMap", deptOptionMap);
		//response.put("questionArray",questionArray);
		
		return deptQuestionObject;
	}
	
public JSONArray sortDependentQuestionListData(JSONArray depQuestionObject,JSONObject optionTotalCount_Dep,Long reqLanguageId,Long parent_id,Integer flag,JSONObject deptOptionMap) {
	
	JSONArray response = new JSONArray();
	
	for (int i=0; i<depQuestionObject.size(); i++) {
		JSONObject questionData = depQuestionObject.getJSONObject(i);
		Long languagId = Long.valueOf(String.valueOf(questionData.get("languageId")));
		
		if(languagId.equals(reqLanguageId)) {
			JSONObject optionMap = questionData.getJSONObject("optionMap");
			JSONObject newOptionMap = new JSONObject();
			Iterator<String> OptionIdKeys = optionMap.keys();
			
			while (OptionIdKeys.hasNext()) {
				String optionId = OptionIdKeys.next().toString();
				int value = 0;
				String getkey = deptOptionMap.getString(parent_id+"_"+questionData.getLong("subQuestionId")+"_"+flag+"_"+optionId);
				if(optionTotalCount_Dep.containsKey(getkey)) {
					value = Integer.parseInt(optionTotalCount_Dep.getString(getkey));
				}	
				newOptionMap.put(optionId,value);				
			}
			questionData.put("optionMap",newOptionMap);
			if(questionData.has("dependentQuestionResponse")) {
				JSONArray dependentQuestionResponse = questionData.getJSONArray("dependentQuestionResponse");
				if(dependentQuestionResponse.size() > 0) {
					JSONArray dependentQuestionResponse_new = sortDependentQuestionListData(dependentQuestionResponse,optionTotalCount_Dep,reqLanguageId,parent_id,flag+1,deptOptionMap);
					questionData.put("dependentQuestionResponse",dependentQuestionResponse_new);
				}
			}
			response.add(questionData);
		}
	}
	
	return response;
}

@Override
public String bulkCasesRaises(String communityId, Long languageId, MultipartFile file,
		String questionIdsData,String questionDependentQuestionFlagData,
		Long surveyId,Long sectionId,Boolean healthWorkerFlag, UserDTO userDTO) {
	String response = null;
	try {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();
		String fileUploadPath = surveyCasesUploadPath;
		file.transferTo(new File(fileUploadPath+file.getOriginalFilename()));
		File uploadfileObj = new File(fileUploadPath+file.getOriginalFilename());
		FileInputStream fis = new FileInputStream(uploadfileObj);
		XSSFWorkbook workbook = null;
		if (file.getOriginalFilename().contains("xlsx") || file.getOriginalFilename().contains("xls"))
			workbook = new XSSFWorkbook(fis);
		
		
		
		List<User> userDataList = new ArrayList<>();
		
		Sheet sheet = workbook.getSheetAt(0);
		Iterator<Row> rowIterator = sheet.iterator();
		Cell cell = null;
		Row row = null;
		
		
		
		Sheet userData = workbook.getSheetAt(1);
		Iterator<Row> userDataRowIterator = userData.iterator();
		Cell userDataCell = null;
		Row userDataRow = null;
		
			while (userDataRowIterator.hasNext()) {
				userDataRow = userDataRowIterator.next();
				if (userDataRow.getRowNum() != 0) {
					for (int cn = 0; cn < userDataRow.getLastCellNum(); cn++) {
						cell = row.getCell(cn, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
						cell.setCellType(CellType.STRING);
						switch (cn) {
						case 0:
							userDataList.add(userRepository.findByUserName(userDataCell.toString()));
						}
					}
				}
			}
		
		List<AddCaseSetSurveyRequest> addCaseSetSurveyRequests = new ArrayList<>();
		LinkedList<QuestionResponse> questionResponseList = new LinkedList<>();
		List<String> questionNames = new ArrayList<>();
		List<String> questionType = new ArrayList<>();
		List<Map<String,String>> questionOptionMap = new ArrayList<>();
		List<String> questionDependentQuestionFlag = new ArrayList<>();
		List<Long> questionIds = new ArrayList<>();
		String splitIds[] = questionIdsData.split(",");
		for(String str : splitIds)
			questionIds.add(Long.valueOf(str));
		
		String splitQuestionTypes[] = questionDependentQuestionFlagData.split(",");
		for(int j=0;j<splitQuestionTypes.length;j++) {
			if(splitQuestionTypes[j].equalsIgnoreCase("nonDependent")) {
				SurveySectionQuestions surveySectionQuestion = surveySectionQuestionsRepository.findBySurveySectionQuestionId(questionIds.get(j));
				questionNames.add(surveySectionQuestion.getQuestion());
				questionType.add(surveySectionQuestion.getType());
				if(!surveySectionQuestion.getType().equalsIgnoreCase("text"))
					questionOptionMap.add(surveySectionQuestion.getOptionMap());
				else
					questionOptionMap.add(null);
				
			}
			else {
				SurveyDependentQuestions surveyDependentQuestions = surveyDependentQuestionsRepository.findBySubQuestionId(questionIds.get(j));
				questionNames.add(surveyDependentQuestions.getQuestion());
				questionType.add(surveyDependentQuestions.getType());
				if(!surveyDependentQuestions.getType().equalsIgnoreCase("text"))
					questionOptionMap.add(surveyDependentQuestions.getOptionMap());
				else
					questionOptionMap.add(null);
			}
			questionDependentQuestionFlag.add(splitQuestionTypes[j]);
		}
		
		
		
			while (rowIterator.hasNext()) {
				row = rowIterator.next();
				if (row.getRowNum() != 0) {
					questionResponseList = new LinkedList<>();
					AddCaseSetSurveyRequest addCaseSetSurveyRequest = new AddCaseSetSurveyRequest();
					addCaseSetSurveyRequest.setCommunityId(communityId);
					addCaseSetSurveyRequest.setLanguageId(languageId);
					addCaseSetSurveyRequest.setSurveyId(surveyId);
					addCaseSetSurveyRequest.setSectionId(sectionId);
					addCaseSetSurveyRequest.setSubmissionTypeId(1l);
					UserDetails userDetails = new UserDetails();
					userDetails.setSerialNumber(userDataList.get(row.getRowNum()-1).getDeviceDetails().getSerialNumber());
					addCaseSetSurveyRequest.setUserDetails(userDetails);
					addCaseSetSurveyRequest.setUserId(userDataList.get(row.getRowNum()-1).getId());
					if(healthWorkerFlag)
						addCaseSetSurveyRequest.setHealthWorkerId(addCaseSetSurveyRequest.getUserId());
					
					
					for (int i = 0; i < questionIds.size(); i++) {
						QuestionResponse questionResponse = new QuestionResponse();
						questionResponse.setId(questionIds.get(i));
						questionResponse.setQuestion(questionNames.get(i));
						questionResponse.setTitle(questionNames.get(i));
						questionResponse.setDescription(questionNames.get(i));
						questionResponse.setType(questionType.get(i));
						if(!questionType.get(i).equalsIgnoreCase("text"))
							questionResponse.setOptionMap(questionOptionMap.get(i));

						questionResponseList.add(questionResponse);
					}
					

					for (int cn = 0; cn < row.getLastCellNum(); cn++) {
						cell = row.getCell(cn, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
						cell.setCellType(CellType.STRING);

						switch (cn) {
						case 0:
							if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
								if(questionType.get(cn).equalsIgnoreCase("text")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(cell.toString());
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
								}
								else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("radio")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
							}
							else {
								
							}
							break;
						case 1:
							if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
								if(questionType.get(cn).equalsIgnoreCase("text")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(cell.toString());
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
								}
								else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("radio")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
							}
							else {
								
							}
							break;
						case 2:
							if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
								if(questionType.get(cn).equalsIgnoreCase("text")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(cell.toString());
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
								}
								else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("radio")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
							}
							else {
								
							}
							break;
						case 3:
							if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
								if(questionType.get(cn).equalsIgnoreCase("text")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(cell.toString());
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
								}
								else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("radio")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
							}
							else {
								
							}
							break;
						case 4:
							if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
								if(questionType.get(cn).equalsIgnoreCase("text")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(cell.toString());
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
								}
								else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("radio")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
							}
							
							break;
						case 5:
							if(!sectionId.equals(348l)) {
								if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
									if(questionType.get(cn).equalsIgnoreCase("text")) {
										Response responseValue = new Response();
										JSONArray jsonArray = new JSONArray();
										jsonArray.add(cell.toString());
										responseValue.setValue(jsonArray);
										questionResponseList.get(cn).setResponse(responseValue);
									}
									else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
										Response responseValue = new Response();
										JSONArray jsonArray = new JSONArray();
										jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
										responseValue.setValue(jsonArray);
										questionResponseList.get(cn).setResponse(responseValue);
										
									}
									else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
										Response responseValue = new Response();
										JSONArray jsonArray = new JSONArray();
										jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
										responseValue.setValue(jsonArray);
										questionResponseList.get(cn).setResponse(responseValue);
										
									}
									else if(questionType.get(cn).equalsIgnoreCase("radio")) {
										Response responseValue = new Response();
										JSONArray jsonArray = new JSONArray();
										jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
										responseValue.setValue(jsonArray);
										questionResponseList.get(cn).setResponse(responseValue);
										
									}
								}
							}
							else {
								if(sectionId.equals(348l)) {
									if(questionType.get(cn).equalsIgnoreCase("radio") || questionType.get(cn).equalsIgnoreCase("dropdown")) {
										if(String.valueOf(questionResponseList.get(cn-1).getResponse().getValue().get(0)).equalsIgnoreCase("option_2")){
											List<QuestionResponse> dependentQuestionResponseList = new ArrayList<>();
											Response dependentNoOptionValue = new Response();
											JSONArray jsonArrayNoOption = new JSONArray();
											jsonArrayNoOption.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
											dependentNoOptionValue.setValue(jsonArrayNoOption);
											questionResponseList.get(cn).setResponse(dependentNoOptionValue);
											dependentQuestionResponseList.add(questionResponseList.get(cn)); 
											questionResponseList.get(cn-1).setDependentQuestionResponse(dependentQuestionResponseList);
										}
									}
								}
							}
							break;
						case 6:
							if(!sectionId.equals(348l)) {
								if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
									if(questionType.get(cn).equalsIgnoreCase("text")) {
										Response responseValue = new Response();
										JSONArray jsonArray = new JSONArray();
										jsonArray.add(cell.toString());
										responseValue.setValue(jsonArray);
										questionResponseList.get(cn).setResponse(responseValue);
									}
									else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
										Response responseValue = new Response();
										JSONArray jsonArray = new JSONArray();
										jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
										responseValue.setValue(jsonArray);
										questionResponseList.get(cn).setResponse(responseValue);
										
									}
									else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
										Response responseValue = new Response();
										JSONArray jsonArray = new JSONArray();
										jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
										responseValue.setValue(jsonArray);
										questionResponseList.get(cn).setResponse(responseValue);
										
									}
									else if(questionType.get(cn).equalsIgnoreCase("radio")) {
										Response responseValue = new Response();
										JSONArray jsonArray = new JSONArray();
										jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
										responseValue.setValue(jsonArray);
										questionResponseList.get(cn).setResponse(responseValue);
										
									}
								}	
							}
							else if(String.valueOf(questionResponseList.get(cn-2).getResponse().getValue().get(0)).equalsIgnoreCase("option_1")) {
								List<QuestionResponse> dependentQuestionResponseList = new ArrayList<>();
								Response dependentNoOptionValue = new Response();
								JSONArray jsonArrayNoOption = new JSONArray();
								jsonArrayNoOption.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
								dependentNoOptionValue.setValue(jsonArrayNoOption);
								questionResponseList.get(cn).setResponse(dependentNoOptionValue);
								dependentQuestionResponseList.add(questionResponseList.get(cn)); 
								questionResponseList.get(cn-2).setDependentQuestionResponse(dependentQuestionResponseList);
							}
							
							break;
						case 7:
							if(!sectionId.equals(348l)) {
								if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
									if(questionType.get(cn).equalsIgnoreCase("text")) {
										Response responseValue = new Response();
										JSONArray jsonArray = new JSONArray();
										jsonArray.add(cell.toString());
										responseValue.setValue(jsonArray);
										questionResponseList.get(cn).setResponse(responseValue);
									}
									else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
										Response responseValue = new Response();
										JSONArray jsonArray = new JSONArray();
										jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
										responseValue.setValue(jsonArray);
										questionResponseList.get(cn).setResponse(responseValue);
										
									}
									else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
										Response responseValue = new Response();
										JSONArray jsonArray = new JSONArray();
										jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
										responseValue.setValue(jsonArray);
										questionResponseList.get(cn).setResponse(responseValue);
										
									}
									else if(questionType.get(cn).equalsIgnoreCase("radio")) {
										Response responseValue = new Response();
										JSONArray jsonArray = new JSONArray();
										jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
										responseValue.setValue(jsonArray);
										questionResponseList.get(cn).setResponse(responseValue);
										
									}
								}
									
							}
							else if(String.valueOf(questionResponseList.get(cn-3).getResponse().getValue().get(0)).equalsIgnoreCase("option_1")) {
								List<QuestionResponse> dependentQuestionResponseList = new ArrayList<>();
								Response dependentNoOptionValue = new Response();
								JSONArray jsonArrayNoOption = new JSONArray();
								jsonArrayNoOption.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
								dependentNoOptionValue.setValue(jsonArrayNoOption);
								questionResponseList.get(cn).setResponse(dependentNoOptionValue);
								dependentQuestionResponseList.add(questionResponseList.get(cn)); 
								questionResponseList.get(cn-3).getDependentQuestionResponse().get(0).setDependentQuestionResponse(dependentQuestionResponseList);
							}
							break;
						case 8:
							if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
								if(questionType.get(cn).equalsIgnoreCase("text")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(cell.toString());
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
								}
								else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("radio")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
							}
							else {
								
							}
							break;
						case 9:
							if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
								if(questionType.get(cn).equalsIgnoreCase("text")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(cell.toString());
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
								}
								else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("radio")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
							}
							else {
								
							}
							break;
						case 10:
							if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
								if(questionType.get(cn).equalsIgnoreCase("text")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(cell.toString());
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
								}
								else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("radio")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
							}
							else {
								
							}
							break;
						case 11:
							if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
								if(questionType.get(cn).equalsIgnoreCase("text")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(cell.toString());
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
								}
								else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("radio")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
							}
							else {
								
							}
							break;
						case 12:
							if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
								if(questionType.get(cn).equalsIgnoreCase("text")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(cell.toString());
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
								}
								else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("radio")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
							}
							else {
								
							}
							break;
						case 13:
							if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
								if(questionType.get(cn).equalsIgnoreCase("text")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(cell.toString());
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
								}
								else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("radio")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
							}
							else {
								
							}
							break;
						case 14:
							if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
								if(questionType.get(cn).equalsIgnoreCase("text")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(cell.toString());
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
								}
								else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("radio")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
							}
							else {
								
							}
							break;
						case 15:
							if(questionDependentQuestionFlag.get(cn).equalsIgnoreCase("nonDependent")) {
								if(questionType.get(cn).equalsIgnoreCase("text")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(cell.toString());
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
								}
								else if(questionType.get(cn).equalsIgnoreCase("dropdown")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("checkbox")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
								else if(questionType.get(cn).equalsIgnoreCase("radio")) {
									Response responseValue = new Response();
									JSONArray jsonArray = new JSONArray();
									jsonArray.add(getKeyFromMap(questionResponseList.get(cn).getOptionMap(),cell.toString()));
									responseValue.setValue(jsonArray);
									questionResponseList.get(cn).setResponse(responseValue);
									
								}
							}
							else {
								
							}
							break;
						}
					}
					if(sectionId.equals(348l)) {
						questionResponseList.remove(7);
						questionResponseList.remove(6);
						questionResponseList.remove(5);
					}
						
					addCaseSetSurveyRequest.setQuestionResponse(questionResponseList);
					addCaseSetForSurvey(addCaseSetSurveyRequest, userDTO);
				}
			}
			
			logger.error(addCaseSetSurveyRequests.size());
			stopWatch.stop();
			logger.error(
					"CommunityController - Inside getCommunityDetails method time taken " + stopWatch.getTotalTimeMillis());
		
	} catch (Exception e) {
		e.printStackTrace();
	}
	return response;
}

private String getKeyFromMap(Map<String, String> optionMap, String cellValue) {
	String mapKey = "";
	try {
		for(String key: optionMap.keySet()) {
		    if(optionMap.get(key).equalsIgnoreCase(cellValue)) {
		    	mapKey = key; 
		    }
		}
	} catch (Exception e) {
		e.printStackTrace();
	}
	return mapKey;
	
}

@Override
public Boolean getSurveyScoreFlagForCommunitys(
		GetSurveyScoreFlagForCommunityRequest getSurveyScoreFlagForCommunityRequest, UserDTO userDTO) {
	try {
		List<MasterSurvey> masterSurvey=masterSurveyRepository.findByCommunityIdAndSurveyScoreFlagIsTrue(getSurveyScoreFlagForCommunityRequest.getCommunityId());
		
		return masterSurvey.size()>0 && masterSurvey!=null ? Boolean.TRUE: Boolean.FALSE;
	}
	catch (BaseException e) {
		logger.error(e);
		throw e;
	} catch (Exception e) {
		logger.error(e);
		throw new InternalServerException();
	}
	
}



//@CacheEvict(value = {"getDashboardChartInfoUsingCommunityId" ,"getDashboardChartInfoUsingCommunityIdWithGlobalFilters"},allEntries = true)
@Override
public void removeDataFromCache() {
	logger.error("cache evict for getDashboardChartInfoUsingCommunityId api call");
	logger.error("cache evict for getDashboardChartInfoUsingCommunityIdWithGlobalFilters api call");
	logger.error("cache evict for getSurveyAnalysisByCommunityIdWithGlobalFilters api call");
	logger.error("cache evict for getSurveyAnalysisByCommunityId api call");
}


//@CacheEvict(value = {"getDashboardChartInfoUsingCommunityId" ,"getDashboardChartInfoUsingCommunityIdWithGlobalFilters"},allEntries = true)
@Override
public String removeSurveyCache() {
	logger.error("cache evict for getDashboardChartInfoUsingCommunityId api call");
	logger.error("cache evict for getDashboardChartInfoUsingCommunityIdWithGlobalFilters api call");
	logger.error("cache evict for getSurveyAnalysisByCommunityIdWithGlobalFilters api call");
	logger.error("cache evict for getSurveyAnalysisByCommunityId api call");
	return "Survey Cache Removal Done";
}

@Override
public List<Long> updateAgeService() {
	Query query = new Query(Criteria.where("communityId").is("7e7ba747d9ad46812eadd87af6af6a0e"))
			.addCriteria(Criteria.where("questionResponse.0._id").is(260)).addCriteria(
					Criteria.where("questionResponse.0.response.value.0").nin("option_1", "option_2", "option_3"));
	List<CaseSetSurvey> toupdateList = mongoTemplate.find(query, CaseSetSurvey.class);
	List<Long> actualId = new ArrayList<Long>();
	for (CaseSetSurvey caseset : toupdateList) {
		try {

			// ////System.out.println(caseset.getId());
			if ("Miaka 0 - 4".equalsIgnoreCase(caseset.getQuestionResponse().get(0).getResponse().getValue().getString(0))
					|| "0 - 5 years".equalsIgnoreCase(caseset.getQuestionResponse().get(0).getResponse().getValue().getString(0))) {

				actualId.add(caseset.getId());
				caseset.getQuestionResponse().get(0).getResponse().getValue().clear();
				caseset.getQuestionResponse().get(0).getResponse().getValue().add(0, "option_1");
				mongoTemplate.save(caseset, "caseset_survey");

			} else if ("Miaka 5 - 14".equalsIgnoreCase(caseset.getQuestionResponse().get(0).getResponse().getValue().getString(0))
					|| "5 - 14 years".equalsIgnoreCase(caseset.getQuestionResponse().get(0).getResponse().getValue().getString(0))) {

				actualId.add(caseset.getId());
				caseset.getQuestionResponse().get(0).getResponse().getValue().clear();
				caseset.getQuestionResponse().get(0).getResponse().getValue().add(0, "option_2");
				mongoTemplate.save(caseset, "caseset_survey");

			} else if ("Miaka 15+".equalsIgnoreCase(caseset.getQuestionResponse().get(0).getResponse().getValue().getString(0))
					|| "Above 14 years".equalsIgnoreCase(caseset.getQuestionResponse().get(0).getResponse().getValue().getString(0))) {

				actualId.add(caseset.getId());
				caseset.getQuestionResponse().get(0).getResponse().getValue().clear();
				caseset.getQuestionResponse().get(0).getResponse().getValue().add(0, "option_3");
				mongoTemplate.save(caseset, "caseset_survey");

			} else {
				if (Integer.parseInt(caseset.getQuestionResponse().get(0).getResponse().getValue().getString(0)) <= 4) {
					actualId.add(caseset.getId());
					caseset.getQuestionResponse().get(0).getResponse().getValue().clear();
					caseset.getQuestionResponse().get(0).getResponse().getValue().add(0, "option_1");
					mongoTemplate.save(caseset, "caseset_survey");
				} else if (Integer.parseInt(caseset.getQuestionResponse().get(0).getResponse().getValue().getString(0)) >= 5
						&& Integer.parseInt(caseset.getQuestionResponse().get(0).getResponse().getValue().getString(0)) <= 14) {
					actualId.add(caseset.getId());
					caseset.getQuestionResponse().get(0).getResponse().getValue().clear();
					caseset.getQuestionResponse().get(0).getResponse().getValue().add(0, "option_2");
					mongoTemplate.save(caseset, "caseset_survey");
				} else if (Integer.parseInt(caseset.getQuestionResponse().get(0).getResponse().getValue().getString(0)) >= 15) {
					actualId.add(caseset.getId());
					caseset.getQuestionResponse().get(0).getResponse().getValue().clear();
					caseset.getQuestionResponse().get(0).getResponse().getValue().add(0, "option_3");
					mongoTemplate.save(caseset, "caseset_survey");
				}
			}
		} catch (Exception ex) {
			logger.error("Error Caught {} , _id {}", ex, caseset.getId());
		}
	}

	////System.out.print(actualId);
	////System.out.println("count updated " + actualId.size());
	return actualId;

}



@Override
public SurveyExcelGenerationResponse surveyExcelGeneration(SurveyExcelGenerationRequest surveyExcelGenerationRequest, UserDTO userDTO) {
	logger.info("UserServiceImpl - Inside communityExcelGeneration method");
	
	try {
		//scheduledExcelgeneration();
		SurveyExcelGenerationResponse surveyExcelGenerationResponse=new SurveyExcelGenerationResponse();
		if(!surveyExcelGenerationRequest.getScheduledFlag()) {
		Long surveyId=null;
		if(null!=surveyExcelGenerationRequest.getSurveyId()) {
			surveyId=surveyExcelGenerationRequest.getSurveyId();
		}
		
		GetApplicantByFilterRequest getApplicantByFilterRequest = new GetApplicantByFilterRequest();
		
		getApplicantByFilterRequest.setCommunityId(surveyExcelGenerationRequest.getCommunityId());
		getApplicantByFilterRequest.setIsactive(Boolean.TRUE);
		getApplicantByFilterRequest.setLanguageId(surveyExcelGenerationRequest.getLanguageId()!=null?surveyExcelGenerationRequest.getLanguageId():1L);

		if(surveyExcelGenerationRequest.getRoleId()!=null && masterCommunityRoleRepo.existsByCommunityIdAndId(getApplicantByFilterRequest.getCommunityId(),surveyExcelGenerationRequest.getRoleId())){
			getApplicantByFilterRequest.setRoleId(surveyExcelGenerationRequest.getRoleId());
		}
		getApplicantByFilterRequest.setRoleType(surveyExcelGenerationRequest.getRoleType());
		
		List<GetApplicantByFilterResponse> list =userServiceImpl.getApplicantByFilter(getApplicantByFilterRequest,userDTO);
		
		GetSurveyAnalysisByCommunityIdWithGlobalFiltersRequest getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest = new GetSurveyAnalysisByCommunityIdWithGlobalFiltersRequest();
		getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.setCommunityId(surveyExcelGenerationRequest.getCommunityId());
		getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.setRoleId((surveyExcelGenerationRequest.getRoleId()!=null)?surveyExcelGenerationRequest.getRoleId():null);
		getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.setLanguageId(surveyExcelGenerationRequest.getLanguageId());
//		if(surveyExcelGenerationRequest.getSurveyId()!=null) {
//			getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.setSurveyId(surveyExcelGenerationRequest.getSurveyId());	
//		}
		
//		GetSurveyAnalysisByCommunityIdRequest getSurveyAnalysisByCommunityIdRequest=new GetSurveyAnalysisByCommunityIdRequest();
//		getSurveyAnalysisByCommunityIdRequest.setCommunityId(surveyExcelGenerationRequest.getCommunityId());
//		getSurveyAnalysisByCommunityIdRequest.setLanguageId(surveyExcelGenerationRequest.getLanguageId());
//		if(surveyExcelGenerationRequest.getSurveyId()!=null) {
//			getSurveyAnalysisByCommunityIdRequest.setSurveyId(surveyExcelGenerationRequest.getSurveyId());	
//		}
//		Old Code 
//		List<GetSurveyAnalysisByCommunityIdResponse> getSurveyAnalysisByCommunityIdResponses= getSurveyAnalysisByCommunityId(getSurveyAnalysisByCommunityIdRequest,userDTO);		
		
		//change method to Globle filter getSurveyAnalysisByCommunityIdWithGlobleFilter()
		List<GetSurveyAnalysisByCommunityIdResponse> getSurveyAnalysisByCommunityIdResponses= getSurveyAnalysisByCommunityIdWithGlobalFilters(getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest, userDTO);
		List<GetSurveyAnalysisByCommunityIdResponse> getSurveyAnalysisByCommunityIdResponseList=new ArrayList<>();
		Map<Long,GetSurveyAnalysisByCommunityIdResponse> multipleSectionsMap=new HashMap<>();
		for(GetSurveyAnalysisByCommunityIdResponse survey:getSurveyAnalysisByCommunityIdResponses) {
			if(survey.getSectionRefid()!=null)		
			{
				if(multipleSectionsMap.containsKey(survey.getSectionRefid())) {
					
					LinkedList<Long> sectionIds=multipleSectionsMap.get(survey.getSectionRefid()).getSectionIds();
					sectionIds.add(survey.getSectionId());
					multipleSectionsMap.get(survey.getSectionRefid()).setSectionIds(sectionIds);
					LinkedList<QuestionResponse>questionResponse=new LinkedList<>();
					List<LinkedList<QuestionResponse>> questionResponses=multipleSectionsMap.get(survey.getSectionRefid()).getQuestionResponses();
					
					questionResponse.addAll(survey.getQuestionResponseAnalysis());
					questionResponses.add(questionResponse);
					multipleSectionsMap.get(survey.getSectionRefid()).setQuestionResponses(questionResponses);			
					multipleSectionsMap.put(survey.getSectionRefid(), multipleSectionsMap.get(survey.getSectionRefid()));
				}
				else {
					LinkedList<Long> sectionIds=new LinkedList<>();
					sectionIds.add(survey.getSectionId());
					survey.setSectionIds(sectionIds);
				LinkedList<QuestionResponse>questionResponses=new LinkedList<>();
				List<LinkedList<QuestionResponse>> questionResponse=new ArrayList<LinkedList<QuestionResponse>>();
					questionResponses.addAll(survey.getQuestionResponseAnalysis());
					questionResponse.add(questionResponses);
					survey.setQuestionResponses(questionResponse);			
					multipleSectionsMap.put(survey.getSectionRefid(), survey);
				}
			}	
			else {
				getSurveyAnalysisByCommunityIdResponseList.add(survey);
				}
			
			
		}
		for(Map.Entry<Long, GetSurveyAnalysisByCommunityIdResponse> iterator:multipleSectionsMap.entrySet()) {
			getSurveyAnalysisByCommunityIdResponseList.add(iterator.getValue());
			}
		
		Map<Long,GetApplicantByFilterResponse> userApplication=new HashMap<>();
				for(GetApplicantByFilterResponse response:list) {
					userApplication.put(response.getUserId(),response);
				}
				
				
		String fileData=null;
		
		String filePath = analyticsExcelGeneration(userApplication,getSurveyAnalysisByCommunityIdResponseList,surveyExcelGenerationRequest.getCommunityId(),surveyExcelGenerationRequest.getLanguageId(),surveyExcelGenerationRequest.getScheduledFlag(),surveyId,userDTO,getSurveyAnalysisByCommunityIdWithGlobalFiltersRequest.getRoleId());
		if(filePath != null){
			fileData = fileToByteArray.encoder(filePath);	
		}
		
		
		
		surveyExcelGenerationResponse.setPath(filePath);
		
		surveyExcelGenerationResponse.setFileData(filePath != null ? fileData : null);
		
		return surveyExcelGenerationResponse;
		
		}else{
			String fileData=null;
		//	File file =new File(surveyAnalyticsExcelPath+"survey"+"-"+surveyExcelGenerationRequest.getCommunityId()+"-"+String.valueOf(surveyExcelGenerationRequest.getLanguageId())+ ".xlsx");
			//String filePath=surveyAnalyticsExcelPath+"survey"+"-"+surveyExcelGenerationRequest.getCommunityId()+"-"+String.valueOf(surveyExcelGenerationRequest.getLanguageId())+".xlsx";
			
//			String fileName = (surveyExcelGenerationRequest.getRoleId()!=null && masterCommunityRoleRepo.existsByCommunityIdAndId(surveyExcelGenerationRequest.getCommunityId(),surveyExcelGenerationRequest.getRoleId()))?
//								"/survey-" + surveyExcelGenerationRequest.getCommunityId() + "-" + surveyExcelGenerationRequest.getLanguageId() +"-"+surveyExcelGenerationRequest.getRoleId() + ".xlsx":
//								"/survey-" + surveyExcelGenerationRequest.getCommunityId() + "-" + surveyExcelGenerationRequest.getLanguageId() +".xlsx";
			
			StringBuilder fileNameBuilder = new StringBuilder("/survey-")
			        .append(surveyExcelGenerationRequest.getCommunityId())
			        .append("-")
			        .append(surveyExcelGenerationRequest.getLanguageId());

			boolean hasRole = surveyExcelGenerationRequest.getRoleId() != null 
			        && masterCommunityRoleRepo.existsByCommunityIdAndId(
			                surveyExcelGenerationRequest.getCommunityId(),
			                surveyExcelGenerationRequest.getRoleId());

			if (hasRole) {
			    fileNameBuilder.append("-").append(surveyExcelGenerationRequest.getRoleId());
			}

			// add surveyId suffix if present
			if (surveyExcelGenerationRequest.getSurveyId() != null) {
			    fileNameBuilder.append("_").append(surveyExcelGenerationRequest.getSurveyId());
			}

			fileNameBuilder.append(".xlsx");
			
			String filePath = surveyAnalyticsExcelPath+fileNameBuilder;
			 if (filePath != null) {
			        File file = new File(filePath);
			        if (file.exists() && file.isFile()) { 
			           
			            fileData = fileToByteArray.encoder(filePath);
			            logger.debug("After fileData assignment: {}", fileData);
			        } else {
			        	filePath = surveyAnalyticsExcelPath + "/survey-" + surveyExcelGenerationRequest.getCommunityId() + "-" + surveyExcelGenerationRequest.getLanguageId() +".xlsx";
						file = new File(filePath);
						if(file.exists() && file.isFile()) { 
							fileData = fileToByteArray.encoder(filePath);
						}else{
							throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
						}
			        }
			 }
			
			if(fileData!=null && !fileData.isEmpty()) {
				surveyExcelGenerationResponse.setFileData(filePath != null ? fileData : null);
                }
                else {
                    throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
                }
			
			surveyExcelGenerationResponse.setPath(filePath);
			
			return surveyExcelGenerationResponse;
		}
		} catch (BaseException e) {
		logger.error(e);
		throw e;

	} catch (Exception e) {
		logger.error(e);
		throw new InternalServerException();
	}
	

	
}

private String analyticsExcelGeneration(Map<Long,GetApplicantByFilterResponse> userApplication,List<GetSurveyAnalysisByCommunityIdResponse> getSurveyAnalysisByCommunityIdResponseList, String communityId, Long languageId,Boolean scheduledFlag,Long surveyId,UserDTO userDTO,Long roleId) throws IOException {
	
try {
	Query query = new Query(Criteria.where("communityId").is(communityId))
			.addCriteria(Criteria.where("languageId").is(languageId))
			.addCriteria(Criteria.where("labelType").is("Dashboard"))
			.addCriteria(Criteria.where("isactive").is(true));
		query.fields().include("label");
		Map<String, String> translations=new HashMap<String, String>();
		try {
		translations = mongoTemplate.findOne(query,Translations.class).getLabel();
		}catch(Exception e)
		{
		logger.info("Translation Not found");
		}
		SXSSFWorkbook workbook = new SXSSFWorkbook();
		Sheet sheet = workbook.createSheet("ServiceyAnalysis");
		SXSSFSheet sxssfSheet = (SXSSFSheet) sheet;
		sxssfSheet.setRandomAccessWindowSize(100);
	SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yyyy-HH-mm-ss");
	SimpleDateFormat time = new SimpleDateFormat("HH:mm:ss");
	String fileName = "report-" + formatter.format(new Date()) + ".xlsx";
	formatter=new SimpleDateFormat("dd-MMM-yy");
	sheet = workbook.createSheet("SurveyAnalysis");
	Row rowhead = sheet.createRow(0);
	
	rowhead.createCell(0).setCellValue(translations.containsKey("Survey ID")?translations.get("Survey ID"):"Survey ID");
	rowhead.createCell(1).setCellValue(translations.containsKey("UserId")?translations.get("UserId"):"UserId");
	rowhead.createCell(2).setCellValue(translations.containsKey("UserName")?translations.get("UserName"):"UserName");
	rowhead.createCell(3).setCellValue(translations.containsKey("healthWorkerUsername")?translations.get("healthWorkerUsername"):"healthWorkerUsername");
	rowhead.createCell(4).setCellValue(translations.containsKey("healthWorkerId")?translations.get("healthWorkerId"):"healthWorkerId");
	
	rowhead.createCell(5).setCellValue(translations.containsKey("Created Date")?translations.get("Created Date"):"Created Date");
	rowhead.createCell(6).setCellValue(translations.containsKey("Survey Name")?translations.get("Survey Name"):"Survey Name");
	rowhead.createCell(7).setCellValue(translations.containsKey("Channel Type")?translations.get("Channel Type"):"Channel Type");
	rowhead.createCell(8).setCellValue("Onboarding Date");
	

	
	Map<Long, String> resultMap =new HashMap();
	Map<Long, DeviceDetails> deviceDetailsByUserId = new HashMap<>();
	if (!getSurveyAnalysisByCommunityIdResponseList.isEmpty()) {
	    List<Long> userIds = getSurveyAnalysisByCommunityIdResponseList.stream()
	            .map(res -> res.getUserId())
	            .filter(Objects::nonNull)
	            .collect(Collectors.toList());
 
	    Query q =new Query(	Criteria.where("_id").in(userIds).and("communityId").is(communityId));
	    q.fields().include("userName").include("deviceDetails");
	    List<User> users = mongoTemplate.find(q, User.class);
 
	    resultMap = users.stream()
	            .collect(Collectors.toMap(User::getId, user -> user.getUserName() != null ? user.getUserName() : "", (a, b) -> a));
	    for (User user : users) {
	    	deviceDetailsByUserId.put(user.getId(), user.getDeviceDetails());
	    }
 
	}
	//logger.info("Before sorting: " + getSurveyAnalysisByCommunityIdResponseList);
	

	Collections.sort(getSurveyAnalysisByCommunityIdResponseList, (data1, data2) -> {
        if (data1.getCreatedDate() == null && data2.getCreatedDate() == null) {
            return 0;
        } else if (data1.getCreatedDate() == null) {
            return 1;
        } else if (data2.getCreatedDate() == null) {
            return -1;
        }
        return data2.getCreatedDate().compareTo(data1.getCreatedDate());
    });
	
	int count=8;
	HashMap<String, Long> column = new HashMap<>();
	HashSet<String> columnName = new HashSet<>();
	List<RegistrationQuestions> reqQues = registrationQuestionsRepository
			.findByCommunityIdAndLanguageIdAndIsActiveTrue(communityId, languageId);
	List<RegistrationDependentQuestions> depRegQues = registrationDependentQuestionsRepository
			.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(communityId, languageId);
//	List<SurveySectionQuestions> surveySecQues=new ArrayList<>();
//	
//	
//			if(surveyId==null) {
//	 surveySecQues=surveySectionQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(communityId, languageId);
//	}
//	else {
//		 surveySecQues=surveySectionQuestionsRepository.findByCommunityIdAndLanguageIdAndSurveyIdAndIsActiveIsTrue(communityId, languageId,surveyId);
//	}
	
	
	GetSurveySectionQuestionsBySectionIdRequest getSurveySectionQuestionsBySectionIdRequest=new GetSurveySectionQuestionsBySectionIdRequest();
	getSurveySectionQuestionsBySectionIdRequest.setCommunityId(communityId);
	getSurveySectionQuestionsBySectionIdRequest.setLanguageId(languageId);
	
	List<GetSurveySectionQuestionsBySectionIdResponse> surveyQuestionnaire=surveyServiceImpl.getSurveyQuestionsForDashboard(getSurveySectionQuestionsBySectionIdRequest,userDTO);

	for(GetSurveySectionQuestionsBySectionIdResponse survey:surveyQuestionnaire) {
		
		if(survey.getQuestionnaire()!=null)
			for(SurveyQuestionnaireResponse question:survey.getQuestionnaire()){
			if (question.getQuestion()!=null &&!columnName.contains(String.valueOf(question.getId())+"_"+question.getQuestion().trim())) {
				count++;
				
				columnName.add(String.valueOf(String.valueOf(question.getId()))+"_"+question.getQuestion().trim());

				column.put(String.valueOf(String.valueOf(question.getId()))+"_"+question.getQuestion().trim(), Long.valueOf(count));
				rowhead.createCell(count).setCellValue(question.getQuestion());
			}
			if(question.getDependentQuestionsList()!=null && question.getDependentQuestionsList().size()>0) {
				for(DependentQuestionsResponse depQues:question.getDependentQuestionsList()) {
					if (depQues.getIsActive() &&   depQues.getQuestion()!=null &&
							!columnName.contains(String.valueOf(depQues.getQuestionId())+"_"+depQues.getQuestion().trim())) {
						count = surveyDepQuesCreation(rowhead, count, column, columnName, depQues);
					}
				}
			}		
			}
	}
	
	//Registration Question Headers
	for (int ques = 0; ques < reqQues.size(); ques++) {
		
		if(reqQues.get(ques).getName()!=null)
			if (!columnName.contains(reqQues.get(ques).getName().trim()) && !reqQues.get(ques).getType().equalsIgnoreCase("Image")) {
			count++;
			
			columnName.add(reqQues.get(ques).getName().trim());

			column.put(reqQues.get(ques).getName().trim(), Long.valueOf(count));
			rowhead.createCell(count).setCellValue(reqQues.get(ques).getTitle());
		}
	}
//	Set<String> ignoreColumns = Set.of(
//		    "User type", "Gender", "District",
//		    "RHC Sargodha", "RHC Muzaffargarh", "RHC Jhang", "Age"
//		);
//
//		for (int ques = 0; ques < reqQues.size(); ques++) {
//		    String questionName = reqQues.get(ques).getName();
//		    String questionTitle = reqQues.get(ques).getTitle();
//
//		    if (questionName != null && !reqQues.get(ques).getType().equalsIgnoreCase("Image")) {
//
//		        // Check if we should ignore the column only for a specific community
//		        boolean shouldIgnore = "6b35af9c8d47f9beebc5d0535dc09cd5".equals(communityId) &&
//		                               ignoreColumns.contains(questionTitle.trim());
//
//		        if (!columnName.contains(questionName.trim()) && !shouldIgnore) {
//		            count++;
//		            columnName.add(questionName.trim());
//		            column.put(questionName.trim(), (long) count);
//		            rowhead.createCell(count).setCellValue(questionTitle);
//		        }
//		    }
//		}
//	
	
	//Dependent Question Headers
	for (int depQues = 0; depQues < depRegQues.size(); depQues++) {
		
		if(depRegQues.get(depQues).getName()!=null)
		if (!columnName.contains(depRegQues.get(depQues).getName().trim())) {
			count++;
			
			columnName.add(depRegQues.get(depQues).getName().trim());
			column.put(depRegQues.get(depQues).getName().trim(), Long.valueOf(count));
			rowhead.createCell(count).setCellValue(depRegQues.get(depQues).getName());
		}

	}
	int deviceDetailsStartColumn = count + 1;
	addSurveyDeviceDetailsHeaders(rowhead, translations, deviceDetailsStartColumn);
//	CellStyle dateStyle = workbook.createCellStyle();
//	dateStyle.setDataFormat(workbook.getCreationHelper().createDataFormat().getFormat("dd-MMM-yy"));
	
	CellStyle cellStyle = workbook.createCellStyle();
	CreationHelper createHelper = workbook.getCreationHelper();
	cellStyle.setDataFormat(createHelper.createDataFormat().getFormat("dd-MMM-yy"));

//////System.out.println("+++++++++++++---------------++++++++++++="+ getSurveyAnalysisByCommunityIdResponseList);
	for (int i = 0; i < getSurveyAnalysisByCommunityIdResponseList.size(); i++) { 
		if(getSurveyAnalysisByCommunityIdResponseList.get(i).getUserId()!=null) {
		
		Row rows = sheet.createRow(i + 1);
		rows.createCell(0).setCellValue(getSurveyAnalysisByCommunityIdResponseList.get(i).getCaseId());
		
		rows.createCell(1).setCellValue(getSurveyAnalysisByCommunityIdResponseList.get(i).getUserId());
		
		rows.createCell(2).setCellValue(getSurveyAnalysisByCommunityIdResponseList.get(i).getUserName());
		
		rows.createCell(3).setCellValue(
			    (getSurveyAnalysisByCommunityIdResponseList.get(i) != null && getSurveyAnalysisByCommunityIdResponseList.get(i).getHealthWorkerUserName() != null)
			        ? getSurveyAnalysisByCommunityIdResponseList.get(i).getHealthWorkerUserName()
			        : null
			);
		
		if (getSurveyAnalysisByCommunityIdResponseList.get(i) != null) {
		    Long healthWorkerId = getSurveyAnalysisByCommunityIdResponseList.get(i).getHealthWorkerId();
		    
		    if (healthWorkerId != null && healthWorkerId != 0) {
		        rows.createCell(4).setCellValue(healthWorkerId);
		    } else {
		        rows.createCell(4).setCellValue((String) null); 
		    }
		}
		

//		Cell cell = rows.createCell(5);
//		cell.setCellStyle(dateStyle);
//		cell.setCellValue(getSurveyAnalysisByCommunityIdResponseList.get(i).getCreatedDate());
		
		 Cell cell = rows.createCell(5);
	        cell.setCellStyle(cellStyle);

	        if (getSurveyAnalysisByCommunityIdResponseList.get(i).getCreatedDate() != null) {
	            cell.setCellValue(getSurveyAnalysisByCommunityIdResponseList.get(i).getCreatedDate());
	        } else {
	            cell.setCellValue(""); 
	        }

				
//		if(getSurveyAnalysisByCommunityIdResponseList.get(i) != null ) {
//			rows.createCell(4)
//		.setCellValue(( 0 !=getSurveyAnalysisByCommunityIdResponseList.get(i).getHealthWorkerId() && Objects.nonNull(getSurveyAnalysisByCommunityIdResponseList.get(i).getHealthWorkerId()) )
//				? getSurveyAnalysisByCommunityIdResponseList.get(i).getHealthWorkerId().longValue()
//						: null);
//		}
	
rows.createCell(6).setCellValue(getSurveyAnalysisByCommunityIdResponseList.get(i).getSurveyName());
if(Objects.nonNull( getSurveyAnalysisByCommunityIdResponseList.get(i).getChannelType()))
{
rows.createCell(7).setCellValue( translations.containsKey(getSurveyAnalysisByCommunityIdResponseList.get(i).getChannelType())?translations.get(getSurveyAnalysisByCommunityIdResponseList.get(i).getChannelType()):getSurveyAnalysisByCommunityIdResponseList.get(i).getChannelType());
}
else
{
	rows.createCell(7).setCellValue(translations.containsKey("Mobile App")?translations.get("Mobile App"):"Mobile App");
	
}
		
		//rows.createCell(3).setCellValue(getSurveyAnalysisByCommunityIdResponseList.get(i).getUser().get(i).getUserName() != null ? getSurveyAnalysisByCommunityIdResponseList.get(i).getUser().get(i).getUserName() : "");	
		
		//rows.createCell(2).setCellValue(user.get(i).getUserName() != null ? user.get(i).getUserName() : "");
		
		
//		rows.createCell(2).setCellValue(
//				resultMap
//				.get(getSurveyAnalysisByCommunityIdResponseList.get(i).getUserName())!=
//				null
//				?
//				resultMap
//				.get(getSurveyAnalysisByCommunityIdResponseList.get(i).getUserName()):
//				null
//	
		if(getSurveyAnalysisByCommunityIdResponseList.get(i).getQuestionResponseAnalysis()!=null  && getSurveyAnalysisByCommunityIdResponseList.get(i).getQuestionResponses().isEmpty() ) {
			for(QuestionResponse qr:getSurveyAnalysisByCommunityIdResponseList.get(i).getQuestionResponseAnalysis()) {
				if(qr.getQuestion()!=null)
					surveyQuesMapping(column, columnName, i, rows, qr);
				if(qr.getDependentQuestionResponse()!=null && qr.getDependentQuestionResponse().size()>0){
					surveyDepQues(column, columnName, i, rows, qr.getDependentQuestionResponse(),qr.getId());
				}
			}
			if(userApplication.containsKey(getSurveyAnalysisByCommunityIdResponseList.get(i).getUserId())){	
				GetApplicantByFilterResponse regDetails=userApplication.get(getSurveyAnalysisByCommunityIdResponseList.get(i).getUserId());
				if(regDetails.getRegistrationInfoList()!=null && regDetails.getRegistrationInfoList()
						.getQuestionAnswerList()!=null) {
				regestrationInfoMapping(column, columnName, rows, regDetails,workbook,cellStyle);
				
				}
			}
			}
		if(getSurveyAnalysisByCommunityIdResponseList.get(i).getQuestionResponses()!=null && !getSurveyAnalysisByCommunityIdResponseList.get(i).getQuestionResponses().isEmpty()) 
		{
			for(LinkedList<QuestionResponse> responseList:getSurveyAnalysisByCommunityIdResponseList.get(i).getQuestionResponses()) {
				for(QuestionResponse qr:responseList) {
					if(qr.getQuestion()!=null)
						
						surveyQuesMapping(column, columnName, i, rows, qr);
					if(qr.getDependentQuestionResponse()!=null && qr.getDependentQuestionResponse().size()>0){
						surveyDepQues(column, columnName, i, rows, qr.getDependentQuestionResponse(),qr.getId());
					}
				}
				if(userApplication.containsKey(getSurveyAnalysisByCommunityIdResponseList.get(i).getUserId())){	
					GetApplicantByFilterResponse regDetails=userApplication.get(getSurveyAnalysisByCommunityIdResponseList.get(i).getUserId());
					if(regDetails.getRegistrationInfoList()!=null && regDetails.getRegistrationInfoList()
							.getQuestionAnswerList()!=null) {
					regestrationInfoMapping(column, columnName, rows, regDetails,workbook,cellStyle);
					
					}
				}
			}
			if (i % 100 == 0) {
				sxssfSheet.flushRows();
			}
		}
		populateSurveyDeviceDetailsCells(rows, getSurveyAnalysisByCommunityIdResponseList.get(i).getUserId(),
				deviceDetailsByUserId, deviceDetailsStartColumn);
	}
		
	}
	if(scheduledFlag!=true) {
	fileName = (roleId!=null && masterCommunityRoleRepo.existsByCommunityIdAndId(communityId,roleId))?
				"/survey-" + communityId + "-" + languageId +"-"+roleId + ".xlsx":
				"/survey-" + communityId + "-" + languageId + ".xlsx";
	File file = new File(surveyAnalyticsExcelPath.concat(fileName));
	File directory = new File(surveyAnalyticsExcelPath);
	if (!directory.exists())
		directory.mkdir();

	FileOutputStream fileOut = new FileOutputStream(surveyAnalyticsExcelPath.concat(fileName));
	workbook.write(fileOut);
	fileOut.close();
	workbook.dispose();
	workbook.close();
	new PermissionConfig(surveyAnalyticsExcelPath.concat(fileName));
	return surveyAnalyticsExcelPath.concat(fileName);
	}
	else
	{
		fileName = (roleId!=null && masterCommunityRoleRepo.existsByCommunityIdAndId(communityId,roleId))?
					"/survey-" + communityId + "-" + languageId +"-"+roleId + ".xlsx":
					"/survey-" + communityId + "-" + languageId + ".xlsx";
		File file = new File(surveyAnalyticsExcelPath);
		File directory = new File(surveyAnalyticsExcelPath);
		if (!directory.exists())
			directory.mkdir();
		FileOutputStream fileOut = new FileOutputStream(surveyAnalyticsExcelPath.concat(fileName));
		workbook.write(fileOut);
		fileOut.close();
		workbook.dispose();
		workbook.close();
		new PermissionConfig(surveyAnalyticsExcelPath.concat(fileName));
		return surveyAnalyticsExcelPath.concat(fileName);
	}
	
}
	catch (BaseException e) {
		logger.error(e);
		throw e;

	} catch (Exception e) {
		logger.error(e);
		throw new InternalServerException();
	}
	
}


private static final String[] SURVEY_DEVICE_DETAIL_HEADERS = {
		"Device Version",
		"Cordova Version",
		"Device Model",
		"Device Manufacturer",
		"Device Serial Number",
		"Device UUID",
		"Device Platform"
};

private void addSurveyDeviceDetailsHeaders(Row rowhead, Map<String, String> translations, int startColumn) {
	for (int i = 0; i < SURVEY_DEVICE_DETAIL_HEADERS.length; i++) {
		String header = SURVEY_DEVICE_DETAIL_HEADERS[i];
		rowhead.createCell(startColumn + i)
				.setCellValue(translations.containsKey(header) ? translations.get(header) : header);
	}
}

private void populateSurveyDeviceDetailsCells(Row rows, Long userId,
		Map<Long, DeviceDetails> deviceDetailsByUserId, int startColumn) {
	DeviceDetails deviceDetails = null;
	if (userId != null) {
		deviceDetails = deviceDetailsByUserId.get(userId);
	}
	rows.createCell(startColumn).setCellValue(safeSurveyDeviceField(deviceDetails != null ? deviceDetails.getVersion() : null));
	rows.createCell(startColumn + 1).setCellValue(safeSurveyDeviceField(deviceDetails != null ? deviceDetails.getCordova() : null));
	rows.createCell(startColumn + 2).setCellValue(safeSurveyDeviceField(deviceDetails != null ? deviceDetails.getModel() : null));
	rows.createCell(startColumn + 3).setCellValue(safeSurveyDeviceField(deviceDetails != null ? deviceDetails.getManufacturer() : null));
	rows.createCell(startColumn + 4).setCellValue(safeSurveyDeviceField(deviceDetails != null ? deviceDetails.getSerialNumber() : null));
	rows.createCell(startColumn + 5).setCellValue(safeSurveyDeviceField(deviceDetails != null ? deviceDetails.getUuid() : null));
	rows.createCell(startColumn + 6).setCellValue(safeSurveyDeviceField(deviceDetails != null ? deviceDetails.getPlatform() : null));
}

private String safeSurveyDeviceField(String value) {
	return value != null ? value : "";
}

public int surveyDepQuesCreation(Row rowhead, int count, HashMap<String, Long> column, HashSet<String> columnName,
		DependentQuestionsResponse depQues) {
	count++;
	
	 String question = depQues.getQuestion();
	    if (question != null) {
	        columnName.add(String.valueOf(depQues.getQuestionId()) + "_" + question.trim());

	        column.put(String.valueOf(depQues.getQuestionId()) + "_" + question.trim(), Long.valueOf(count));
	        rowhead.createCell(count).setCellValue(question);
	    }
	if(depQues.getDependentQuestionsList()!=null &&	!depQues.getDependentQuestionsList().isEmpty()) {
		for(DependentQuestionsResponse depQuestion:depQues.getDependentQuestionsList()) {
			if(depQuestion.getIsActive())
		count = surveyDepQuesCreation(rowhead, count, column, columnName, depQuestion);
		}
	}
	return count;
}

private void regestrationInfoMapping(HashMap<String, Long> column, HashSet<String> columnName, Row rows,
		GetApplicantByFilterResponse regDetails,SXSSFWorkbook workbook, CellStyle dateStyle) {
//
//	CellStyle cellStyle = workbook.createCellStyle();
//	CreationHelper createHelper = workbook.getCreationHelper();
//	cellStyle.setDataFormat(
//	    createHelper.createDataFormat().getFormat("dd-MMM-yy"));
//	
	
			List<JSONObject> list= regDetails.getRegistrationInfoList().getQuestionAnswerList();
	for (JSONObject data1 : list) {
		try {

			JSONArray dependentQuesAns = data1.getJSONArray("dependentQuestionsList");

			if (data1.get("name") != null && data1.get("responseList") != null) {
				for (String c : columnName) {
					if (c.equalsIgnoreCase(data1.get("name").toString().trim())) {
						JSONArray jsonArray = (JSONArray) data1.get("responseList");
						if (jsonArray.size() != 0)
							rows.createCell(Integer.valueOf(Long.toString(column.get(c))))
									.setCellValue(jsonArray.getString(0));
						break;
					}
				}
			}
			for (int k = 0; k < dependentQuesAns.size(); k++) {

				JSONArray data2 = new JSONArray();
				// JSONObject data=new JSONObject();

				if (dependentQuesAns.get(k) instanceof JSONArray) {

					data2 = dependentQuesAns.getJSONArray(k);
					if (!data2.isEmpty()) {
						for (int q = 0; q < data2.size(); q++) {
							JSONArray arrayData = new JSONArray();
							// JSONObject dependentData=new JSONObject();

							if (data2.get(q) instanceof JSONArray) {
								arrayData = data2.getJSONArray(q);

								for (int m = 0; m < arrayData.size(); m++) {
									JSONObject arrayData1 = arrayData.getJSONObject(m);

									if (arrayData1.get("name") != null
											&& arrayData1.get("responseList") != null) {
										for (String c : columnName) {

											if (c.equalsIgnoreCase(arrayData1.get("name").toString().trim())) {
												JSONArray jsonArray = (JSONArray) arrayData1
														.get("responseList");
												if (jsonArray.size() != 0) {
													rows.createCell(Integer
															.valueOf(Long.toString(column.get(c))))
															.setCellValue(jsonArray.getString(0));
													break;
												}
											}
										}
									}
								}
							}
							if (data2.get(q) instanceof JSONObject) {
								JSONObject dependentData = data2.getJSONObject(q);

								if (dependentData.get("name") != null
										&& dependentData.get("responseList") != null) {
									for (String c : columnName) {
										if (c.equalsIgnoreCase(dependentData.get("name").toString().trim())) {
											JSONArray jsonArray = (JSONArray) dependentData
													.get("responseList");
											if (jsonArray.size() != 0)
												rows.createCell(
														Integer.valueOf(Long.toString(column.get(c))))
														.setCellValue(jsonArray.getString(0));
											break;
										}
									}
								}
							}
						}
					}
				}

				if (dependentQuesAns.get(k) instanceof JSONObject) {
					JSONObject data = dependentQuesAns.getJSONObject(k);

					if (data.get("name") != null && data.get("responseList") != null) {
						
						for (String c : columnName) {
							
							if (c.equalsIgnoreCase(data.get("name").toString().trim())) {
								
								JSONArray jsonArray = (JSONArray) data.get("responseList");
							
								if (jsonArray.size() != 0)
									
									
									rows.createCell(Integer.valueOf(Long.toString(column.get(c))))
											.setCellValue(jsonArray.getString(0));
								break;
							}
						}
					}

				}

			}
		}

		catch (JSONException e) {

			if (data1.get("name") != null && data1.get("responseList") != null) {
				for (String c : columnName) {
					if (c.equalsIgnoreCase(data1.get("name").toString().trim())) {
						JSONArray jsonArray = (JSONArray) data1.get("responseList");
						if (jsonArray.size() != 0)
							
							rows.createCell(Integer.valueOf(Long.toString(column.get(c))))
									.setCellValue(jsonArray.getString(0));
						break;
					}
				}
			}

		}
	}

}

private void surveyDepQues(HashMap<String, Long> column, HashSet<String> columnName, int i, Row rows,
		List<QuestionResponse> qr,Long questionId) {
	for(QuestionResponse quesRespo:qr) {
		surveyDepQuesMapping(column, columnName, i, rows, quesRespo,questionId);
	if(quesRespo.getDependentQuestionResponse()!=null && quesRespo.getDependentQuestionResponse().size()>0) {
		for(QuestionResponse quesResp:quesRespo.getDependentQuestionResponse()) {
		surveyDepQuesMapping(column, columnName, i, rows, quesResp,questionId);
		}
	}
	}
}

private void surveyQuesMapping(HashMap<String, Long> column, HashSet<String> columnName, int i, Row rows,
		QuestionResponse qr) {
	for(String columnNam:columnName) {
		if(null!=qr.getQuestion() && columnNam.equalsIgnoreCase(String.valueOf(qr.getId())+"_"+qr.getQuestion().trim())) {
			if(qr.getResponse()!=null &&  qr.getResponse().getValue()!=null && !qr.getResponse().getValue().isEmpty()) {
				if(qr.getType()!=null && qr.getType().equalsIgnoreCase("checkbox") && !qr.getResponse().getValue().get(0).toString().equalsIgnoreCase("")) 
				{
					String response []= new String [qr.getResponse().getValue().size()];
					for(int j=0;j<qr.getResponse().getValue().size();j++) 
					{
						response[j]=qr.getOptionMap().get(qr.getResponse().getValue().get(j))+",";
						//qr.getOptionMap().get(qr.getResponse().getValue().get(j)));
					}
					String resp = String.join(",", response);
					
					rows.createCell(Integer.valueOf(Long.toString(column.get(columnNam))))
					.setCellValue(resp);
				}
				else if(qr.getType()!=null && qr.getType().equalsIgnoreCase("text") ||  qr.getType().equalsIgnoreCase("number") || qr.getType().equalsIgnoreCase("date")
						|| qr.getType().equalsIgnoreCase("nearme") || qr.getType().equalsIgnoreCase("number")) {
					
					rows.createCell(Integer.valueOf(Long.toString(column.get(columnNam))))
					.setCellValue(String.valueOf(qr.getResponse().getValue().get(0)));
				}
				else {
					rows.createCell(Integer.valueOf(Long.toString(column.get(columnNam))))
					.setCellValue(qr.getOptionMap().get(qr.getResponse().getValue().get(0)));
				}
			}
			break;
			}
		
	}
}

private void surveyDepQuesMapping(HashMap<String, Long> column, HashSet<String> columnName, int i, Row rows,
		QuestionResponse qr,Long questionId) {
	for(String columnNam:columnName) {
		if(null!=qr.getQuestion() && columnNam.equalsIgnoreCase(String.valueOf(questionId)+"_"+qr.getQuestion().trim())) {
			if(qr.getResponse()!=null &&  qr.getResponse().getValue()!=null && !qr.getResponse().getValue().isEmpty()) {
				if(qr.getType()!=null && qr.getType().equalsIgnoreCase("checkbox") && !qr.getResponse().getValue().get(0).toString().equalsIgnoreCase("")) 
				{
					String response []= new String [qr.getResponse().getValue().size()];
					for(int j=0;j<qr.getResponse().getValue().size();j++) 
					{
						response[j]=qr.getOptionMap().get(qr.getResponse().getValue().get(j))+",";
						//qr.getOptionMap().get(qr.getResponse().getValue().get(j)));
					}
					String resp = String.join(",", response);
					
					rows.createCell(Integer.valueOf(Long.toString(column.get(columnNam))))
					.setCellValue(resp);
				}
				else if(qr.getType()!=null && qr.getType().equalsIgnoreCase("text") ||  qr.getType().equalsIgnoreCase("number") || 
						qr.getType().equalsIgnoreCase("date") || qr.getType().equalsIgnoreCase("nearme") || qr.getType().equalsIgnoreCase("number")) {
					
					rows.createCell(Integer.valueOf(Long.toString(column.get(columnNam))))
					.setCellValue(String.valueOf(qr.getResponse().getValue().get(0)));
				}
				else {
					rows.createCell(Integer.valueOf(Long.toString(column.get(columnNam))))
					.setCellValue(qr.getOptionMap().get(qr.getResponse().getValue().get(0)));
				}
			}
			break;
			}
		
	}
}


//@Scheduled(cron = "0 59 23 * * *")
@Scheduled(cron = "${cron.surveyExcel:0 07 11 * * *}")
public void scheduledExcelgeneration() {
    try {
    	if(isScheduled) {
    	StopWatch stopWatch = new StopWatch();
    	stopWatch.start();
            Query cacheQuery = new Query(Criteria.where("keyIdentifier").regex("getApplicantByFilter"));
            mongoTemplate.remove(cacheQuery, CommunityCacheData.class);

            UserDTO userDTO = new UserDTO();
            Boolean scheduledFlag = Boolean.TRUE;
            List<Community> communityList = communityRepository.findAllBySchedulerFlagIsTrue();
            List<String> roleType = Constants.APPLICANT_ROLE_TYPE;
            Map<String, List<Long>> communityWiseLang = new HashMap<>();
            logger.error("Started Schedulor for Survey LineList {} ", System.currentTimeMillis());
            for (Community com : communityList) {
                List<Long> langIds = new ArrayList<>();
                for (CommunityLanguageLinking lang : com.getCommunityLanguageLinking()) {
                    langIds.add(lang.getLanguageId());
                }
                communityWiseLang.put(com.getId(), langIds);
            }

            for (Map.Entry<String, List<Long>> commWiseMap : communityWiseLang.entrySet()) {
            	for (Long langId : commWiseMap.getValue()) {
            	logger.error("Survey LineList Excel Started for commnunityId {} , Time Started {} ",commWiseMap.getKey(), System.currentTimeMillis());
				SurveyExcelGenerationRequest surveyExcelGenerationRequest = new SurveyExcelGenerationRequest();
				surveyExcelGenerationRequest.setCommunityId(commWiseMap.getKey());
				surveyExcelGenerationRequest.setLanguageId(langId);
				try {
				updateSurveyExcelGeneration(surveyExcelGenerationRequest,null) ;
				
				}
				catch(Exception ex)
				{
					logger.error(ex);
				}
            	}
            	logger.error("Survey LineList Excel Ended for communityId {} , Time Started {} ",commWiseMap.getKey(), System.currentTimeMillis());
               // scheduledSurveyExcelGeneration(userDTO, scheduledFlag, roleType, commWiseMap);
            }
            stopWatch.stop();
			
            logger.error("Ended Schedulor for Survey LineList {} ", stopWatch.getTotalTimeMillis());
    	}
    } catch (BaseException e) {
        logger.error(e);
        throw e;
    } catch (Exception e) {
        logger.error(e);
        throw new InternalServerException();
    }
}

public void scheduledSurveyExcelGeneration(UserDTO userDTO, boolean scheduledFlag,
		List<String> roleType, Entry<String, List<Long>> commWiseMap) {
	 for (Long langId : commWiseMap.getValue()) {
	        GetApplicantByFilterRequest getApplicantByFilterRequest = new GetApplicantByFilterRequest();

	        getApplicantByFilterRequest.setCommunityId(commWiseMap.getKey());
	        getApplicantByFilterRequest.setIsactive(Boolean.TRUE);
	        getApplicantByFilterRequest.setLanguageId(langId != null ? langId : 1L);

			getApplicantByFilterRequest.setRoleId(null);
	        getApplicantByFilterRequest.setRoleType(roleType);

	        List<GetApplicantByFilterResponse> list = userServiceImpl.getApplicantByFilter(getApplicantByFilterRequest,
	                userDTO);
	        GetSurveyAnalysisByCommunityIdRequest getSurveyAnalysisByCommunityIdRequest = new GetSurveyAnalysisByCommunityIdRequest();
	        getSurveyAnalysisByCommunityIdRequest.setCommunityId(commWiseMap.getKey());
	        getSurveyAnalysisByCommunityIdRequest.setLanguageId(langId);
	        List<GetSurveyAnalysisByCommunityIdResponse> getSurveyAnalysisByCommunityIdResponseList =
	                getSurveyAnalysisByCommunityId(getSurveyAnalysisByCommunityIdRequest, userDTO);

	        Map<Long, GetApplicantByFilterResponse> userApplication = new HashMap<>();
	        for (GetApplicantByFilterResponse response : list) {
	            userApplication.put(response.getUserId(), response);
	        }

	        Long surveyId = null;
	        try {
	            String filePath = analyticsExcelGeneration(userApplication, getSurveyAnalysisByCommunityIdResponseList,
	                    commWiseMap.getKey(), langId, scheduledFlag, surveyId, userDTO,getApplicantByFilterRequest.getRoleId());
	            logger.error("Analytics Survey Excel Generated for:" + commWiseMap.getKey() + "-" + langId);
	        } catch (Exception e) {
	            logger.error(e);
	            logger.error("Analytics Survey Excel Not Generated for:" + commWiseMap.getKey() + "-" + langId);
	        }
	    }
	
}





@Override
public List<SurveyDependentQuestions> getSurveySectionDependentQuestionsByQuestionId(Long questionId, Long languageId) {
	logger.info("CaseSetServiceImpl - Inside getServiceDependentQuestionsByQuestionId method");

	try {
		return surveyDependentQuestionsRepository.findByQuestionIdAndLanguageIdAndIsActiveIsTrueOrderByIdAsc(questionId,
				languageId);
	} catch (BaseException e) {
		logger.error(e);
		throw e;
	}
	catch (Exception e) {
		logger.error(e);
		throw new InternalServerException();
	}
}

@Override
public CaseSetSurvey getExistingData(Long surveyId, TwilioRequestResponse twilioRequest) {
	CaseSetSurvey getExistingData = new CaseSetSurvey();
	try {
		getExistingData = caseSetSurveyRepository.findByFromNumberAndId(twilioRequest.getFrom(),surveyId);
	} catch (Exception e) {
		e.printStackTrace();
	}
	return getExistingData;
}

	@Override
	public SurveyDependentQuestions getSurveySectionSubQuestionId(Long surveySectionQuestionId, String responseValue,
			Long languageId,Long dependentSubQuestionId) {
		SurveyDependentQuestions responseData = new SurveyDependentQuestions();
		try {
			responseData = surveyDependentQuestionsRepository.findByQuestionIdAndSelectedOptionAndLanguageIdAndDependentSubQuestionIdAndIsActiveIsTrueOrderByIdAsc(
					surveySectionQuestionId, responseValue, languageId, dependentSubQuestionId);
			return responseData;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String dumpSurveyIndicatorDataUsingCommunityId(
			DumpSurveyIndicatorDataUsingCommunityIdRequest dumpSurveyIndicatorDataUsingCommunityIdRequest,
			UserDTO userDTO) {
		try {
			List<SurveyIndicatorData> surveyIndicatorDataList = new ArrayList<>();
			List<SurveyIndicatorQuestionData> surveyIndicatorQuestionDataList = new ArrayList<>();
			Set<Long> surveyIds = new HashSet<>();
			Set<Long> apiResponseSurveyIds = new HashSet<>();
			
			if (dumpSurveyIndicatorDataUsingCommunityIdRequest.getCommunityId() != null
					&& dumpSurveyIndicatorDataUsingCommunityIdRequest.getLanguageId() != null) {
				if(surveyIndicatorDataRepository.existsByCommunityIdAndLanguageId(dumpSurveyIndicatorDataUsingCommunityIdRequest.getCommunityId(),dumpSurveyIndicatorDataUsingCommunityIdRequest.getLanguageId())) {
					surveyIndicatorDataRepository.deleteByCommunityIdAndLanguageId(dumpSurveyIndicatorDataUsingCommunityIdRequest.getCommunityId(),dumpSurveyIndicatorDataUsingCommunityIdRequest.getLanguageId());
				}
				GetDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest = new GetDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest();
				getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.setCommunityId(dumpSurveyIndicatorDataUsingCommunityIdRequest.getCommunityId());
				getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest.setLanguageId(dumpSurveyIndicatorDataUsingCommunityIdRequest.getLanguageId());
				JSONArray surveyIndicatorDataArray = getDashboardChartInfoUsingCommunityIdWithGlobalFilters(
						getDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest, userDTO);
				List<MasterSurvey> masterSurveyList = masterSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySurveyIdAsc(dumpSurveyIndicatorDataUsingCommunityIdRequest.getCommunityId(), 
						dumpSurveyIndicatorDataUsingCommunityIdRequest.getLanguageId());
				for(MasterSurvey masterSurvey : masterSurveyList) {
					surveyIds.add(masterSurvey.getSurveyId());
				}
				for (int i = 0; i < surveyIndicatorDataArray.size(); i++) {
					JSONArray surveyIdDataArray = surveyIndicatorDataArray.getJSONArray(i);
					for (int o = 0; o < surveyIdDataArray.size(); o++) {
						JSONObject surveyDataObj = surveyIdDataArray.getJSONObject(o);
						apiResponseSurveyIds.add(Long.valueOf(String.valueOf(surveyDataObj.get("surveyId"))));
					}
				}
				Set<Long> commonSurveyIds = new HashSet<>(surveyIds);
				commonSurveyIds.retainAll(apiResponseSurveyIds);
				List<Long> commonSurveyIdsList = new ArrayList<>(commonSurveyIds);
				Set<Long> removeSurveyIds = new HashSet<>(surveyIds);
				removeSurveyIds.removeAll(apiResponseSurveyIds);
				List<Long> removeSurveyIdsList = new ArrayList<>(removeSurveyIds);
				
				for (int i = 0; i < surveyIndicatorDataArray.size(); i++) {
					JSONArray dataArray = surveyIndicatorDataArray.getJSONArray(i);
					for (int j = 0; j < dataArray.size(); j++) {
						SurveyIndicatorData surveyIndicatorData = new SurveyIndicatorData();
						surveyIndicatorQuestionDataList = new ArrayList<>();
						JSONObject surveyDataObj = dataArray.getJSONObject(j);
						if(commonSurveyIdsList.contains(Long.valueOf(String.valueOf(surveyDataObj.get("surveyId"))))) {
							surveyIndicatorData.setSurveyId(Long.valueOf(String.valueOf(surveyDataObj.get("surveyId"))));
							surveyIndicatorData.setSurveyName(surveyDataObj.getString("surveyName"));
							surveyIndicatorData.setSurveyIndicatorQuestionData(processData(surveyDataObj.getJSONArray("Data"),dumpSurveyIndicatorDataUsingCommunityIdRequest));
							List<TempSurveyIndicatorQuestionData> getAllSurveyIdQuestions = getAllSurveyIdQuestions(dumpSurveyIndicatorDataUsingCommunityIdRequest.getCommunityId(),
									dumpSurveyIndicatorDataUsingCommunityIdRequest.getLanguageId(),surveyIndicatorData.getSurveyId());
							surveyIndicatorData.setCommunityId(dumpSurveyIndicatorDataUsingCommunityIdRequest.getCommunityId());
							surveyIndicatorData.setLanguageId(dumpSurveyIndicatorDataUsingCommunityIdRequest.getLanguageId());
							surveyIndicatorData.setId(SequenceGenerator.generateSequence(SurveyIndicatorData.SEQUENCE_NAME));
							surveyIndicatorQuestionDataList = mergeSurveyIndicatorQuestionData(surveyIndicatorData.getSurveyIndicatorQuestionData(),getAllSurveyIdQuestions);
							surveyIndicatorData.setSurveyIndicatorQuestionData(surveyIndicatorQuestionDataList);
							surveyIndicatorData.setIsActive(Boolean.TRUE);
							surveyIndicatorDataList.add(surveyIndicatorData);
						}
					}
				}
				
				if(Objects.nonNull(removeSurveyIdsList) && removeSurveyIdsList.size()>0) {
					for(int v=0;v<removeSurveyIdsList.size();v++) {
						SurveyIndicatorData surveyIndicatorData = new SurveyIndicatorData();
						surveyIndicatorQuestionDataList = new ArrayList<>();
						surveyIndicatorData.setSurveyId(removeSurveyIdsList.get(v));
						surveyIndicatorData.setSurveyName(masterSurveyRepository.findBySurveyIdAndLanguageId(removeSurveyIdsList.get(v),dumpSurveyIndicatorDataUsingCommunityIdRequest.getLanguageId()).getName());
						//serviceIndicatorData.setServiceIndicatorQuestionData(processData(serviceDataObj.getJSONArray("Data"),dumpServiceIndicatorDataUsingCommunityIdRequest));
						List<TempSurveyIndicatorQuestionData> getAllServiceIdQuestions = getAllSurveyIdQuestions(dumpSurveyIndicatorDataUsingCommunityIdRequest.getCommunityId(),
								dumpSurveyIndicatorDataUsingCommunityIdRequest.getLanguageId(),surveyIndicatorData.getSurveyId());
						surveyIndicatorData.setCommunityId(dumpSurveyIndicatorDataUsingCommunityIdRequest.getCommunityId());
						surveyIndicatorData.setLanguageId(dumpSurveyIndicatorDataUsingCommunityIdRequest.getLanguageId());
						surveyIndicatorData.setId(SequenceGenerator.generateSequence(SurveyIndicatorData.SEQUENCE_NAME));
						surveyIndicatorQuestionDataList = mergeSurveyIndicatorQuestionData(new ArrayList<>(),getAllServiceIdQuestions);
						surveyIndicatorData.setSurveyIndicatorQuestionData(surveyIndicatorQuestionDataList);
						surveyIndicatorData.setIsActive(Boolean.TRUE);
						surveyIndicatorDataList.add(surveyIndicatorData);
					}
				}
				
				surveyIndicatorDataRepository.saveAll(surveyIndicatorDataList);
				return "Data Migrated";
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

	private List<SurveyIndicatorQuestionData> mergeSurveyIndicatorQuestionData(List<SurveyIndicatorQuestionData> surveyIndicatorQuestionDataList,
			List<TempSurveyIndicatorQuestionData> getAllSurveyIdQuestions) {
		List<SurveyIndicatorQuestionData> mergeSurveyIndicatorQuestionDataList = new LinkedList<>();
		SurveyIndicatorQuestionData surveyIndicatorQuestData = new SurveyIndicatorQuestionData();
		try {
			for(int i=0;i<getAllSurveyIdQuestions.size();i++) {
				if(checkDataPresent(getAllSurveyIdQuestions.get(i).getQuestionId(),surveyIndicatorQuestionDataList)) {
					Integer index = getIndexSurveyIndicatorData(getAllSurveyIdQuestions.get(i).getQuestionId(),surveyIndicatorQuestionDataList);
					surveyIndicatorQuestData = surveyIndicatorQuestionDataList.get(index);
					mergeSurveyIndicatorQuestionDataList.add(surveyIndicatorQuestData);
					}
					else {
						surveyIndicatorQuestData = new SurveyIndicatorQuestionData();
						surveyIndicatorQuestData.setQuestionId(getAllSurveyIdQuestions.get(i).getQuestionId());
						surveyIndicatorQuestData.setLanguageId(getAllSurveyIdQuestions.get(i).getLanguageId());
						surveyIndicatorQuestData.setQuestionName(getAllSurveyIdQuestions.get(i).getQuestionName() != null ? getAllSurveyIdQuestions.get(i).getQuestionName(): null );
						surveyIndicatorQuestData.setSubQuestionId(getAllSurveyIdQuestions.get(i).getSubQuestionId());
						surveyIndicatorQuestData.setOptionMap(getAllSurveyIdQuestions.get(i).getOptionMap());
						surveyIndicatorQuestData.setIsActive(Boolean.TRUE);
						mergeSurveyIndicatorQuestionDataList.add(surveyIndicatorQuestData);
					}
				}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return mergeSurveyIndicatorQuestionDataList;

	}

	private boolean checkDataPresent(Long questionId,
			List<SurveyIndicatorQuestionData> surveyIndicatorQuestionDataList) {
		boolean flag = false;
		Set<Long> questionIds = new HashSet<>();
		try {
			for(SurveyIndicatorQuestionData surveyIndicatorQuestionData : surveyIndicatorQuestionDataList) {
				questionIds.add(surveyIndicatorQuestionData.getQuestionId());
			}
			
			if(questionIds.contains(questionId)) {
				flag = true;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return flag;
	}

	private List<SurveyIndicatorQuestionData> processData(JSONArray dataArray,
			DumpSurveyIndicatorDataUsingCommunityIdRequest dumpSurveyIndicatorDataUsingCommunityIdRequest) {
		JSONObject dependentQuestionJsonData = new JSONObject();
		SurveyIndicatorQuestionData  surveyIndicatorDependentQuestionData = new SurveyIndicatorQuestionData ();
		List<SurveyIndicatorQuestionData> surveyIndicatorQuestionDataList = new ArrayList<>();
		SurveyIndicatorQuestionData surveyIndicatorQuestionData = new SurveyIndicatorQuestionData();
		Set<Long> parentQuestionIds = new HashSet<>();
		Set<Long> dependentQuestionIds = new HashSet<>();
		LinkedHashMap<String,Integer> questionOptionData = new LinkedHashMap<>();
		try {
			if(dataArray.size()>0) {
				for(int i=0;i<dataArray.size();i++) {
					surveyIndicatorQuestionData = new SurveyIndicatorQuestionData();
					parentQuestionIds = new HashSet<>();
					if(!parentQuestionIds.contains(dataArray.getJSONObject(i).getLong("questionId"))) {
						questionOptionData = new LinkedHashMap<>();
						surveyIndicatorQuestionData.setQuestionId(dataArray.getJSONObject(i).getLong("questionId"));
						surveyIndicatorQuestionData.setLanguageId(dumpSurveyIndicatorDataUsingCommunityIdRequest.getLanguageId());
						surveyIndicatorQuestionData.setQuestionName(dataArray.getJSONObject(i).containsKey("questionName") ? dataArray.getJSONObject(i).getString("questionName") != null ? dataArray.getJSONObject(i).getString("questionName") : null : null);
						surveyIndicatorQuestionData.setSubQuestionId(dataArray.getJSONObject(i).containsKey("subQuestionId") ? Objects.nonNull(dataArray.getJSONObject(i).getLong("subQuestionId")) ? dataArray.getJSONObject(i).getLong("subQuestionId") : null : null);
						if(dataArray.getJSONObject(i).containsKey("optionMap") && dataArray.getJSONObject(i).get("optionMap") != null) {
							for (Map.Entry<String,Integer> entry : ((Map<String,Integer>) dataArray.getJSONObject(i).get("optionMap")).entrySet()){  
								questionOptionData.put(entry.getKey().replace(".", ""), entry.getValue());  
							}   
						}
						surveyIndicatorQuestionData.setOptionMap(questionOptionData != null ? questionOptionData : null);
						surveyIndicatorQuestionData.setIsActive(Boolean.TRUE);
						surveyIndicatorQuestionDataList.add(surveyIndicatorQuestionData);
						parentQuestionIds.add(dataArray.getJSONObject(i).getLong("questionId"));
						if(dataArray.getJSONObject(i).containsKey("dependentQuestionResponse") && dataArray.getJSONObject(i).getJSONArray("dependentQuestionResponse") != null && dataArray.getJSONObject(i).getJSONArray("dependentQuestionResponse").size()>0) {
							dependentQuestionJsonData.put("surveyDependentQuestionResponse", getDependentQuestionDataArray(dataArray.getJSONObject(i).getJSONArray("dependentQuestionResponse"),new JSONArray()));
							for(int j=0;j<dependentQuestionJsonData.getJSONArray("surveyDependentQuestionResponse").size();j++) {
								surveyIndicatorDependentQuestionData = new SurveyIndicatorQuestionData();
								if(!dependentQuestionIds.contains(dependentQuestionJsonData.getJSONArray("surveyDependentQuestionResponse").getJSONObject(j).getLong("questionId"))) {
									questionOptionData = new LinkedHashMap<>();
									surveyIndicatorDependentQuestionData.setQuestionId(dependentQuestionJsonData.getJSONArray("surveyDependentQuestionResponse").getJSONObject(j).getLong("questionId"));
									surveyIndicatorDependentQuestionData.setLanguageId(dumpSurveyIndicatorDataUsingCommunityIdRequest.getLanguageId());
									surveyIndicatorDependentQuestionData.setQuestionName(dependentQuestionJsonData.getJSONArray("surveyDependentQuestionResponse").getJSONObject(j).containsKey("questionName") ? dependentQuestionJsonData.getJSONArray("surveyDependentQuestionResponse").getJSONObject(j).getString("questionName") != null ? dependentQuestionJsonData.getJSONArray("surveyDependentQuestionResponse").getJSONObject(j).getString("questionName") : null : null);
									surveyIndicatorDependentQuestionData.setSubQuestionId(dependentQuestionJsonData.getJSONArray("surveyDependentQuestionResponse").getJSONObject(j).containsKey("subQuestionId") ? Objects.nonNull(dependentQuestionJsonData.getJSONArray("surveyDependentQuestionResponse").getJSONObject(j).getLong("subQuestionId")) ? dependentQuestionJsonData.getJSONArray("surveyDependentQuestionResponse").getJSONObject(j).getLong("subQuestionId") : null : null);
									if(dependentQuestionJsonData.getJSONArray("surveyDependentQuestionResponse").getJSONObject(j).containsKey("optionMap")
											&& dependentQuestionJsonData.getJSONArray("surveyDependentQuestionResponse").getJSONObject(j).get("optionMap") != null) {
										for (Map.Entry<String,Integer> entry : ((Map<String,Integer>)dependentQuestionJsonData.getJSONArray("surveyDependentQuestionResponse").getJSONObject(j).get("optionMap")).entrySet()){  
											questionOptionData.put(entry.getKey().replace(".", ""), entry.getValue());  
										}   
									}
									
									
									surveyIndicatorDependentQuestionData.setOptionMap(questionOptionData != null ?  questionOptionData : null);
									surveyIndicatorDependentQuestionData.setIsActive(Boolean.TRUE);
									surveyIndicatorQuestionDataList.add(surveyIndicatorDependentQuestionData);
									dependentQuestionIds.add(dependentQuestionJsonData.getJSONArray("surveyDependentQuestionResponse").getJSONObject(j).getLong("questionId"));
								}
							}
						}	
					}
					
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return surveyIndicatorQuestionDataList;

	}

	private JSONArray getDependentQuestionDataArray(JSONArray dependentQuestionResponse, JSONArray depQuestionIdArr) {
		JSONObject depJsonData = new JSONObject();
		try {
			if(dependentQuestionResponse != null && dependentQuestionResponse.size()>0) {
				for(int i=0;i<dependentQuestionResponse.size();i++) {
					depJsonData = new JSONObject();
					LinkedHashMap<String,Integer> questionOptionData = new LinkedHashMap<>();
					depJsonData.put("questionId", dependentQuestionResponse.getJSONObject(i).getLong("questionId"));
					depJsonData.put("languageId", dependentQuestionResponse.getJSONObject(i).getLong("languageId"));
					depJsonData.put("questionName",dependentQuestionResponse.getJSONObject(i).containsKey("questionName")  ? dependentQuestionResponse.getJSONObject(i).getString("questionName") != null ? dependentQuestionResponse.getJSONObject(i).getString("questionName") : null : null);
					depJsonData.put("subQuestionId",dependentQuestionResponse.getJSONObject(i).containsKey("subQuestionId") ?  Objects.nonNull(dependentQuestionResponse.getJSONObject(i).getLong("subQuestionId")) ?  dependentQuestionResponse.getJSONObject(i).getLong("subQuestionId") : null : null);
					//depJsonData.put("optionMap", dependentQuestionResponse.getJSONObject(i).containsKey("optionMap") ? dependentQuestionResponse.getJSONObject(i).get("optionMap")  != null ? dependentQuestionResponse.getJSONObject(i).get("optionMap") : null : null);
					if(dependentQuestionResponse.getJSONObject(i).containsKey("optionMap") && dependentQuestionResponse.getJSONObject(i).get("optionMap")  != null) {
						for (Map.Entry<String,Integer> entry : ((Map<String,Integer>)dependentQuestionResponse.getJSONObject(i).get("optionMap")).entrySet()){  
							questionOptionData.put(entry.getKey().replace(".", ""), entry.getValue());  
						}   
					}
					depJsonData.put("optionMap",questionOptionData != null ?  questionOptionData : null);
					depJsonData.put("isActive", Boolean.TRUE);
					depQuestionIdArr.add(depJsonData);
					if(dependentQuestionResponse.getJSONObject(i).containsKey("dependentQuestionResponse") && dependentQuestionResponse.getJSONObject(i).getJSONArray("dependentQuestionResponse") != null && dependentQuestionResponse.getJSONObject(i).getJSONArray("dependentQuestionResponse").size()>0) {
						depQuestionIdArr = getDependentQuestionDataArray(dependentQuestionResponse.getJSONObject(i).getJSONArray("dependentQuestionResponse"),depQuestionIdArr);
					}
				}
			}
		}catch (Exception e) {
			e.printStackTrace();
		}
		return depQuestionIdArr;
	}

	private List<TempSurveyIndicatorQuestionData> getAllSurveyIdQuestions(String communityId, Long languageId,
			Long surveyId) {
		List<TempSurveyIndicatorQuestionData> tempSurveyIndicatorQuestionDataList = new LinkedList<>();
		try {
			TempSurveyIndicatorQuestionData tempSurveyIndicatorQuestionData = new TempSurveyIndicatorQuestionData();
			LinkedHashMap<String,Integer> questionOptionMap = new LinkedHashMap<>();
			
				List<SurveySectionQuestions> surveySectionQuestionList = surveySectionQuestionsRepository.findByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveTrueOrderBySurveyId(communityId,surveyId, languageId);
				for(SurveySectionQuestions surveySectionQuestions : surveySectionQuestionList) {
					tempSurveyIndicatorQuestionData = new TempSurveyIndicatorQuestionData();
					tempSurveyIndicatorQuestionData.setQuestionId(surveySectionQuestions.getSurveySectionQuestionId());
					tempSurveyIndicatorQuestionData.setLanguageId(languageId);
					tempSurveyIndicatorQuestionData.setSubQuestionId(surveySectionQuestions.getSurveySectionQuestionId());
					tempSurveyIndicatorQuestionData.setQuestionName(surveySectionQuestions.getQuestion() != null ? surveySectionQuestions.getQuestion() : null);
					questionOptionMap = new LinkedHashMap<>();
					for (Map.Entry<String,String> mapElement : surveySectionQuestions.getOptionMap().entrySet()) {
						questionOptionMap.put(mapElement.getValue().contains(".") ? mapElement.getValue().replace(".", "") :mapElement.getValue()  , 0);
					}
					tempSurveyIndicatorQuestionData.setOptionMap(questionOptionMap);
					tempSurveyIndicatorQuestionData.setIsActive(Boolean.TRUE);
					tempSurveyIndicatorQuestionDataList.add(tempSurveyIndicatorQuestionData);
					tempSurveyIndicatorQuestionDataList = addDependentServiceQuestions(tempSurveyIndicatorQuestionDataList,tempSurveyIndicatorQuestionData.getQuestionId(),languageId);
				}
			
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tempSurveyIndicatorQuestionDataList;
	}

	private List<TempSurveyIndicatorQuestionData> addDependentServiceQuestions(
			List<TempSurveyIndicatorQuestionData> tempSurveyIndicatorQuestionDataList, Long questionId,
			Long languageId) {
		try {
			if(tempSurveyIndicatorQuestionDataList != null && tempSurveyIndicatorQuestionDataList.size()>0 
					&& Objects.nonNull(questionId)) {
				List<String> questionTypeList = new ArrayList<>();
				LinkedHashMap<String,Integer> depQuestionOptionMap = new LinkedHashMap<>();
				questionTypeList.add("radio");questionTypeList.add("checkbox");questionTypeList.add("dropdown");
				List<SurveyDependentQuestions> surveyDependentQuestionsList = surveyDependentQuestionsRepository.findByQuestionIdAndLanguageIdAndTypeInAndIsActiveTrue(questionId,languageId,questionTypeList);
				for(SurveyDependentQuestions surveyDependentQuestions : surveyDependentQuestionsList) {
					if(surveyDependentQuestions.getSubQuestionId()>0L && (Objects.isNull(surveyDependentQuestions.getDependentSubQuestionId()) || surveyDependentQuestions.getDependentSubQuestionId().equals(0L))) {
						TempSurveyIndicatorQuestionData tempSurveyIndicatorQuestionData = new TempSurveyIndicatorQuestionData();
						tempSurveyIndicatorQuestionData.setQuestionId(surveyDependentQuestions.getId());
						tempSurveyIndicatorQuestionData.setLanguageId(languageId);
						tempSurveyIndicatorQuestionData.setQuestionName(surveyDependentQuestions.getQuestion() != null ? surveyDependentQuestions.getQuestion() : null);
						tempSurveyIndicatorQuestionData.setSubQuestionId(Objects.nonNull(surveyDependentQuestions.getSubQuestionId()) ? surveyDependentQuestions.getSubQuestionId() : null);
						depQuestionOptionMap = new LinkedHashMap<>();
						for (Map.Entry<String,String> mapElement : surveyDependentQuestions.getOptionMap().entrySet()) {
							depQuestionOptionMap.put(mapElement.getValue().contains(".") ? mapElement.getValue().replace(".", "") :mapElement.getValue(),0);
						}
						tempSurveyIndicatorQuestionData.setOptionMap(depQuestionOptionMap);
						tempSurveyIndicatorQuestionData.setIsActive(Boolean.TRUE);
						tempSurveyIndicatorQuestionDataList.add(tempSurveyIndicatorQuestionData);	
						List<SurveyDependentQuestions> subQuestionDependentQuestionsList = getSubDependentQuestionIdDataList(new ArrayList<SurveyDependentQuestions>(), surveyDependentQuestions.getSubQuestionId(),languageId,questionTypeList);
						for(SurveyDependentQuestions surveyDependentQues  : subQuestionDependentQuestionsList) {
							TempSurveyIndicatorQuestionData tempSurveyIndicatorDependentQuestionData = new TempSurveyIndicatorQuestionData();
							tempSurveyIndicatorDependentQuestionData.setQuestionId(surveyDependentQues.getId());
							tempSurveyIndicatorDependentQuestionData.setLanguageId(languageId);
							tempSurveyIndicatorDependentQuestionData.setQuestionName(surveyDependentQues.getQuestion() != null ? surveyDependentQues.getQuestion() : null);
							tempSurveyIndicatorDependentQuestionData.setSubQuestionId(Objects.nonNull(surveyDependentQues.getSubQuestionId()) ? surveyDependentQues.getSubQuestionId() : null);
							depQuestionOptionMap = new LinkedHashMap<>();
							for (Map.Entry<String,String> mapElement : surveyDependentQues.getOptionMap().entrySet()) {
								depQuestionOptionMap.put(mapElement.getValue().contains(".") ? mapElement.getValue().replace(".", "") :mapElement.getValue(),0);
							}
							tempSurveyIndicatorDependentQuestionData.setOptionMap(depQuestionOptionMap);
							tempSurveyIndicatorDependentQuestionData.setIsActive(Boolean.TRUE);
							tempSurveyIndicatorQuestionDataList.add(tempSurveyIndicatorDependentQuestionData);	
						}
					}
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tempSurveyIndicatorQuestionDataList;

	}

	private List<SurveyDependentQuestions> getSubDependentQuestionIdDataList(
			List<SurveyDependentQuestions> surveyDependentQuestionsList, Long subQuestionId, Long languageId,
			List<String> questionTypeList) {
		try {
			List<SurveyDependentQuestions> innerSubQuestionDataList = surveyDependentQuestionsRepository.findByDependentSubQuestionIdAndLanguageIdAndTypeInAndIsActiveTrueOrderByIdAsc(subQuestionId, languageId, questionTypeList);
			for(SurveyDependentQuestions surveyDepQues : innerSubQuestionDataList) {
				surveyDependentQuestionsList.add(surveyDepQues);
				if(surveyDepQues.getSubQuestionId()>0L) {
					surveyDependentQuestionsList = getSubDependentQuestionIdDataList(surveyDependentQuestionsList,surveyDepQues.getSubQuestionId(),languageId,questionTypeList);
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return surveyDependentQuestionsList;
	}

	@Override
	public SurveyIndicatorDataResponse getSurveyIndicatorData(SurveyIndicatorDataRequest surveyIndicatorDataRequest,
			UserDTO userDTO) {
		try {
			SurveyIndicatorDataResponse surveyIndicatorDataResponse = new SurveyIndicatorDataResponse();
			if(surveyIndicatorDataRequest.getCommunityId() != null && surveyIndicatorDataRequest.getLanguageId() != null) {
				List<SurveyIndicatorData> surveyIndicatorDataList = new ArrayList<>();
				
				if(!surveyIndicatorDataRepository.existsByCommunityId(surveyIndicatorDataRequest.getCommunityId())) {
					surveyIndicatorDataRepository.deleteByCommunityId(surveyIndicatorDataRequest.getCommunityId());
					DumpSurveyIndicatorDataUsingCommunityIdRequest dumpSurveyIndicatorDataUsingCommunityIdRequest = 
							new DumpSurveyIndicatorDataUsingCommunityIdRequest();
					List<CommunityLanguageLinking> communityLanguageLinkingList= communityRepository.findById(surveyIndicatorDataRequest.getCommunityId()).get().getCommunityLanguageLinking();
					for(CommunityLanguageLinking communityLanguageLinking : communityLanguageLinkingList) {
						dumpSurveyIndicatorDataUsingCommunityIdRequest = new DumpSurveyIndicatorDataUsingCommunityIdRequest();
						dumpSurveyIndicatorDataUsingCommunityIdRequest.setCommunityId(surveyIndicatorDataRequest.getCommunityId());
						dumpSurveyIndicatorDataUsingCommunityIdRequest.setLanguageId(communityLanguageLinking.getLanguageId());
						dumpSurveyIndicatorDataUsingCommunityId(dumpSurveyIndicatorDataUsingCommunityIdRequest, new UserDTO());
					}
					
				}
						
				if(surveyIndicatorDataRequest.getSurveyIds() !=null)
					surveyIndicatorDataList = surveyIndicatorDataRepository.findByCommunityIdAndLanguageIdAndSurveyIdIn(
							surveyIndicatorDataRequest.getCommunityId(),surveyIndicatorDataRequest.getLanguageId(),surveyIndicatorDataRequest.getSurveyIds());
				else
					surveyIndicatorDataList = surveyIndicatorDataRepository.findByCommunityIdAndLanguageId(
							surveyIndicatorDataRequest.getCommunityId(),surveyIndicatorDataRequest.getLanguageId());
				
				surveyIndicatorDataResponse.setSurveyIndicatorDataList(surveyIndicatorDataList);
				return surveyIndicatorDataResponse;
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
	public String addCaseSetForSurveyMUltipleSections(
			List<AddCaseSetSurveyRequest> addCaseSetSurveyRequest, UserDTO userDTO) {
		logger.info("CaseSetSurveyServiceImpl - Inside addCaseSetForSurveyMUltipleSections method");
		try {
			
			Query query=new Query(Criteria.where("id").is("caseset_survey_sequence"));
			Long refIdForMultipleSections=mongoTemplate.findOne(query, DatabaseSequence.class).getSeq()+1l;
			
			for(AddCaseSetSurveyRequest addCaseSetSurveyRequestMultiple:addCaseSetSurveyRequest) {
			
			
			if (masterSurveyRepository.existsBySurveyIdAndLanguageId(addCaseSetSurveyRequestMultiple.getSurveyId(),
					addCaseSetSurveyRequestMultiple.getLanguageId())) {

				MasterSurvey masterSurvey = masterSurveyRepository.findBySurveyIdAndLanguageId(
						addCaseSetSurveyRequestMultiple.getSurveyId(), addCaseSetSurveyRequestMultiple.getLanguageId());

				if (caseSetSurveySubmissionTypeRepository.existsByName(addCaseSetSurveyRequestMultiple.getSubmissionType())) {
					CaseSetSurveySubmissionType caseSetSurveySubmissionType = caseSetSurveySubmissionTypeRepository
							.findByName(addCaseSetSurveyRequestMultiple.getSubmissionType());
					addCaseSetSurveyRequestMultiple.setSubmissionTypeId(caseSetSurveySubmissionType.getId());
				} else {
					CaseSetSurveySubmissionType caseSetSurveySubmissionType = new CaseSetSurveySubmissionType(
							SequenceGenerator.generateSequence(CaseSetSurveySubmissionType.SEQUENCE_NAME),
							addCaseSetSurveyRequestMultiple.getSubmissionType());
					caseSetSurveySubmissionType.setCreatedDate(CommonUtils.getCurrentDate());
					CaseSetSurveySubmissionType savedCaseSetSurveySubmissionType = caseSetSurveySubmissionTypeRepository
							.save(caseSetSurveySubmissionType);
					addCaseSetSurveyRequestMultiple.setSubmissionTypeId(savedCaseSetSurveySubmissionType.getId());
				}

				if (addCaseSetSurveyRequestMultiple.getCommunicationDetails() != null
						&& addCaseSetSurveyRequestMultiple.getCommunicationDetails().getChannel() != null
						&& addCaseSetSurveyRequestMultiple.getServiceType() != null
						&& addCaseSetSurveyRequestMultiple.getCommunicationDetails().getChannel().equalsIgnoreCase("bot")) {
					addCaseSetSurveyRequestMultiple.getCommunicationDetails()
							.setChannel("bot_".concat(addCaseSetSurveyRequestMultiple.getServiceType()));
				}
				Date offlineDate = null;
				if (Objects.nonNull(addCaseSetSurveyRequestMultiple.getOfflineDate())
						&& !addCaseSetSurveyRequestMultiple.getOfflineDate().isEmpty()) {
					offlineDate = CommonUtils.getDate(addCaseSetSurveyRequestMultiple.getOfflineDate());
				}
				
				CaseSetSurvey caseSetSurvey = new CaseSetSurvey(
						addCaseSetSurveyRequestMultiple.getId() != null ? addCaseSetSurveyRequestMultiple.getId() : SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME) ,
						addCaseSetSurveyRequestMultiple.getRefIdForMultipleSections() != null ?   addCaseSetSurveyRequestMultiple.getRefIdForMultipleSections() :refIdForMultipleSections,
						addCaseSetSurveyRequestMultiple.getCommunityId(), addCaseSetSurveyRequestMultiple.getLanguageId(),
						addCaseSetSurveyRequestMultiple.getUserId(),
						addCaseSetSurveyRequestMultiple.getSocialUID() != null ? addCaseSetSurveyRequestMultiple.getSocialUID() : null,
								addCaseSetSurveyRequestMultiple.getSurveyId(), masterSurvey.getName(),
						addCaseSetSurveyRequestMultiple.getSectionId(), addCaseSetSurveyRequestMultiple.getSubmissionTypeId(),
						addCaseSetSurveyRequestMultiple.getSubmissionType(), addCaseSetSurveyRequestMultiple.getUserDetails(),
						addCaseSetSurveyRequestMultiple.getQuestionResponse(), offlineDate,
						addCaseSetSurveyRequestMultiple.getSnatchbotUserId() != null
								? addCaseSetSurveyRequestMultiple.getSnatchbotUserId()
								: "",
						true, null, null, null, null, 0, null, null, false, addCaseSetSurveyRequestMultiple.getSurveyStatus() != null ? addCaseSetSurveyRequestMultiple.getSurveyStatus() : null, null, null, null,
						addCaseSetSurveyRequestMultiple.getHealthWorkerId() != null ? addCaseSetSurveyRequestMultiple.getHealthWorkerId() : null,
								addCaseSetSurveyRequestMultiple.getHealthWorkerUserName() != null ? addCaseSetSurveyRequestMultiple.getHealthWorkerUserName() : null,addCaseSetSurveyRequestMultiple.getName(),
										addCaseSetSurveyRequestMultiple.getOrganizationName()	,
										addCaseSetSurveyRequestMultiple.getState(),
										addCaseSetSurveyRequestMultiple.getLga(),
										addCaseSetSurveyRequestMultiple.getHospital()
						);

				caseSetSurvey.setCreatedDate(CommonUtils.getCurrentDate());
				if(caseSetSurvey.getUserId() != null) {
					User user = userRepository.findByIdAndIsActiveTrue(caseSetSurvey.getUserId());
					if(user != null) {
						caseSetSurvey.setUserName(user.getUserName() != null ? user.getUserName() : "");
					}
				}
				if(addCaseSetSurveyRequestMultiple.getLocationDetails()!=null
						&& addCaseSetSurveyRequestMultiple.getLocationDetails().getProvince()!=null)				{
					caseSetSurvey.setLocationDetails(addCaseSetSurveyRequestMultiple.getLocationDetails());
				}
				else
				{
				LocationDetails locationDetails = new LocationDetails();
				if (addCaseSetSurveyRequestMultiple.getUserDetails() != null
						&& addCaseSetSurveyRequestMultiple.getUserDetails().getLocation() != null
						&& addCaseSetSurveyRequestMultiple.getUserDetails().getLocation().getCoordinates() != null
						&& !addCaseSetSurveyRequestMultiple.getUserDetails().getLocation().getCoordinates().isEmpty()
						&& addCaseSetSurveyRequestMultiple.getUserDetails().getLocation().getCoordinates().get(0) != null
						&& !addCaseSetSurveyRequestMultiple.getUserDetails().getLocation().getCoordinates().get(0)
								.toString().isEmpty()
						&& addCaseSetSurveyRequestMultiple.getUserDetails().getLocation().getCoordinates().get(1) != null
						&& !addCaseSetSurveyRequestMultiple.getUserDetails().getLocation().getCoordinates().get(1)
								.toString().isEmpty()) {
					try {
						Query querynew = new Query(Criteria.where("_id").is(addCaseSetSurveyRequestMultiple.getCommunityId()));
						ServerConfiguration serverConfiguration = mongoTemplate.findOne(querynew, ServerConfiguration.class);
						
						locationDetails = new GeoCodeParser().getLocationInfo(
								addCaseSetSurveyRequestMultiple.getUserDetails().getLocation().getCoordinates().get(0)
										.toString(),
										addCaseSetSurveyRequestMultiple.getUserDetails().getLocation().getCoordinates().get(1)
										.toString(),
								apikey, serverConfiguration);
						} catch (Exception e) {
						locationDetails = new LocationDetails();
					}
				} else {
					locationDetails = new LocationDetails();
				}
				caseSetSurvey.setLocationDetails(locationDetails);
			}
				caseSetSurveyRepository.save(caseSetSurvey);
				
				
				caseSetSurveyAnalyticsUtils.addCaseSetSurveyAnalytics(addCaseSetSurveyRequestMultiple, masterSurvey.getName());
				
				
				try {
					casesetSurveyAsyncImpl.addSurveysAggregatedData(caseSetSurvey);
				} catch (Exception e) {
					// TODO: handle exception
				}
				
				

			}
			else{throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);}
		}
			return "Survey Submmited";
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

	@Override
	public String bulkSurveyUNAIDS(String communityId, Long languageId, MultipartFile file,
			 Long surveyId, Long sectionId, Boolean healthWorkerFlag,
			Long healthWorkerId, UserDTO userDTO) {
		try {
		// TODO Auto-generated method stub
			String fileUploadPath = surveyCasesUploadPath;
			file.transferTo(new File(fileUploadPath+file.getOriginalFilename()));
			File uploadfileObj = new File(fileUploadPath+file.getOriginalFilename());
			
			
			
		GetRegistrationQuestionsRequest request =new GetRegistrationQuestionsRequest();
		GetSurveySectionQuestionsBySectionIdRequest surveyRequest=new GetSurveySectionQuestionsBySectionIdRequest();
		AddApplicantRequest addApplicantRequest = new AddApplicantRequest();
		addApplicantRequest.setCommunityId(communityId);
		addApplicantRequest.setSurveyId(surveyId);
		addApplicantRequest.setHealthWorkerId(healthWorkerId);
		addApplicantRequest.setHealthWorkerFlag(healthWorkerFlag);
		addApplicantRequest.setPreferredLanguageId((long)languageId);
		
		
		AddCaseSetSurveyRequest addCaseSetSurveyRequest = new AddCaseSetSurveyRequest();
		
		RegistrationInfoList  regInfoListObj=new RegistrationInfoList();
		RegistrationInfo registrationInfo=new RegistrationInfo();
		List<RegistrationInfo> regInfoList=new ArrayList<RegistrationInfo>();
		List<LinkedList<QuestionResponse>> surveysList=new ArrayList<LinkedList<QuestionResponse>>();
		List<RegistrationInfoList> registrationList =new ArrayList<RegistrationInfoList>();
		LinkedList<QuestionResponse> questionResponseList= new LinkedList<QuestionResponse>();
	
		QuestionResponse quesResp= new QuestionResponse();
		QuestionResponse depQuesResp= new QuestionResponse();
		List<QuestionResponse>depQuesList= new ArrayList<>();
		request.setCommunityId(communityId);
		request.setLanguageId(languageId);
		request.setIsFilters(true);
        ExcelToJSONConverter converter = new ExcelToJSONConverter();
        JsonNode data = converter.excelToJson(uploadfileObj);

       

       
        surveyRequest.setCommunityId(communityId);
        surveyRequest.setLanguageId(languageId);
        surveyRequest.setSurveyId(surveyId);
        surveyRequest.setSectionId(sectionId);
      //  List<SurveySectionQuestions> surveyQues=surveySectionQuestionsRepository.findByCommunityIdAndSurveyIdAndLanguageId(communityId, surveyId, languageId);
		List<GetRegistrationQuestionsResponse> regQuesList=registrationServiceImpl.getRegistrationQuestionsForDashboard(request, userDTO);
		List<GetSurveySectionQuestionsBySectionIdResponse>surveyQuesList=surveyServiceImpl.getSurveyQuestionsForDashboard(surveyRequest, userDTO);
	
		for(GetSurveySectionQuestionsBySectionIdResponse surveyList:surveyQuesList) {
			
			for(SurveyQuestionnaireResponse survey:surveyList.getQuestionnaire()){
			
				if(survey.getIsActive()) {
				quesResp= new QuestionResponse();
				quesResp.setId(survey.getId());
				quesResp.setQuestion(survey.getQuestion());
				quesResp.setDescription(survey.getDescription());	
				quesResp.setType(survey.getType());
				quesResp.setTitle(survey.getTitle());
				quesResp.setOptionMap(survey.getOptionMap());
				quesResp.setOptionWeightageMap(survey.getOptionWeightageMap()!=null	?survey.getOptionWeightageMap():null);	
				quesResp.setQuestionIndicator(survey.getQuestionIndicator() !=null	?survey.getQuestionIndicator():null);	
				//quesResp.setDependentQuestionResponse(survey.getDependentQuestionsList());
				if(survey.getDependentQuestionsList().size()>0 && survey.getDependentQuestionsList()!=null) {
					for(DependentQuestionsResponse depQues:survey.getDependentQuestionsList()) {
						if(depQues.getIsActive())
						depQuesResp= new QuestionResponse();
						depQuesResp.setId(depQues.getId());
						depQuesResp.setQuestion(depQues.getQuestion());
						depQuesResp.setType(depQues.getType());
						depQuesResp.setTitle(depQues.getTitle());
						depQuesResp.setOptionMap(depQues.getOptionMap());
						depQuesResp.setOptionWeightageMap(depQues.getOptionWeightageMap()!=null	?depQues.getOptionWeightageMap():null);	
						depQuesResp.setQuestionIndicator(depQues.getQuestionIndicator() !=null	?depQues.getQuestionIndicator():null);
						depQuesList.add(depQuesResp);
						}
					
				}
				quesResp.setDependentQuestionResponse(depQuesList);
				questionResponseList.add(quesResp);
			}
				}
			
		}
		//tempQuestionResponseList.addAll(questionResponseList);
		RegistrationInfoList registrationInfoList=new RegistrationInfoList();
		for(GetRegistrationQuestionsResponse regQues:regQuesList) {
			for(RegistrationQuestionResponse quesRespo:regQues.getQuestionList()) {
			registrationInfo=new RegistrationInfo();
			registrationInfo.setQuestionId((int)(long)quesRespo.getQuestionId());
			registrationInfo.setQuestionName(quesRespo.getQuestion());
			registrationInfo.setName(quesRespo.getName());
			registrationInfo.setQuestionType(quesRespo.getType());
			registrationInfo.setOptionMap(quesRespo.getOptionMap());
			registrationInfo.setQuestionCategory(quesRespo.getQuestionCategory());
			regInfoList.add(registrationInfo);
			if(quesRespo.getDependentQuestionsList().size()>0 && quesRespo.getDependentQuestionsList()!=null) {
				
			}
			
		}
		}
		registrationInfoList.setRegistrationInfo(regInfoList);
		registrationInfoList.setLanguageId(languageId);
	
		Iterator<Map.Entry<String, JsonNode>> fields = data.fields();
		  while (fields.hasNext()) {
		      Map.Entry<String, JsonNode> field = fields.next();
		      JsonNode array=field.getValue();		      
		      for (JsonNode jsonNode : array) {
		    		List<RegistrationInfo> temp=new ArrayList<RegistrationInfo>();
		    		LinkedList<QuestionResponse> tempQuestionResponseList= new LinkedList<QuestionResponse>();
		    	  regInfoListObj=new RegistrationInfoList();
		    	  Iterator<Map.Entry<String, JsonNode>> subNodes = jsonNode.fields();
		    	   while (subNodes.hasNext()) {
					      Map.Entry<String, JsonNode> subNodesValue = subNodes.next();
					     
					     
					      for(RegistrationInfo ques:regInfoList) {
					    	 
 					    	  if(ques.getQuestionName().trim().equalsIgnoreCase(subNodesValue.getKey().trim())){
 					    		 RegistrationInfo regQues=new RegistrationInfo();
 					    		
 					    		regQues.setQuestionId((int)(long)ques.getQuestionId());
 					    		regQues.setQuestionName(ques.getQuestionName());
 					    		regQues.setName(ques.getName());
 					    		regQues.setQuestionType(ques.getQuestionType());
 					    		regQues.setOptionMap(ques.getOptionMap());
 					    		regQues.setQuestionCategory(ques.getQuestionCategory());
					    		  List<String> responses=new ArrayList<>();
					    		  responses.add(subNodesValue.getValue().asText());
					    		  regQues.setResponse(responses);
					    		  temp.add(regQues);
					    		 
					    	  }			      
 					    	
					    	  }
					      for(QuestionResponse surveyQues:questionResponseList) {
					    
					    	  if(surveyQues.getQuestion().equalsIgnoreCase(subNodesValue.getKey())){
					    		  quesResp= new QuestionResponse();
									quesResp.setId(surveyQues.getId());
									quesResp.setQuestion(surveyQues.getQuestion());
									quesResp.setDescription(surveyQues.getDescription());	
									quesResp.setType(surveyQues.getType());
									quesResp.setTitle(surveyQues.getTitle());
									quesResp.setOptionMap(surveyQues.getOptionMap()!=null?surveyQues.getOptionMap():null);
									quesResp.setOptionWeightageMap(surveyQues.getOptionWeightageMap()!=null	?surveyQues.getOptionWeightageMap():null);	
									quesResp.setQuestionIndicator(surveyQues.getQuestionIndicator() !=null	?surveyQues.getQuestionIndicator():null);	
					    		  
					    		  
					    		  
					    		  Response response=new Response();
					    		  JSONArray value=new JSONArray();
					    		  if(surveyQues.getOptionMap()!=null && !surveyQues.getOptionMap().isEmpty()) {
					    			 // subNodesValue.getValue().asText()
					    			  for(Map.Entry<String, String> option:surveyQues.getOptionMap().entrySet()) {
					    				 
					    				  if(subNodesValue.getValue().asText().replace("\"", " ").trim().equalsIgnoreCase(option.getValue().trim())) {
					    				  value.add(option.getKey());		  
					    				  response.setValue(value);
					    				  }
					    			  }
					    		  }
					    		  else {
					    			  value.add(subNodesValue.getValue().asText());
						    		  response.setValue(value);
					    		  }
					    		  quesResp.setResponse(response);	    		  
					    		  tempQuestionResponseList.add(quesResp);
					    	  }	
					    	  
					    	  }
					      regInfoListObj.setRegistrationInfo(temp);
					    // ////System.out.println("regInfoList:"+regInfoList);
					     
				      }
		    	 
		    	   registrationList.add(regInfoListObj);
		    	   
				    surveysList.add(tempQuestionResponseList);
						/*
						 * regInfoListObj.setRegistrationInfo(regInfoList);
						 * registrationList.add(regInfoListObj); surveysList.add(questionResponseList);
						 */
		      }
		     
		  }
		  for(int i=0;i<registrationList.size();i++) {
		  DeviceDetails dd=new DeviceDetails();
		  dd.setSerialNumber("2a2025b92c1f457d43de8a3cf1d5f436-"+String.valueOf(SequenceGenerator.generateSequence(User.SERIAL_ID)));
		  addApplicantRequest.setCommunityId(communityId);
		  addApplicantRequest.setHealthWorkerFlag(healthWorkerFlag);
		  addApplicantRequest.setHealthWorkerId(healthWorkerId);
		  addApplicantRequest.setDeviceDetails(dd);
		  addApplicantRequest.setRegistrationInfoList(registrationList.get(i));
		  addApplicantRequest.setSurveyId(surveyId);
		  
		  AddApplicantResponse addApplicantResponse=userServiceImpl.addApplicant(addApplicantRequest, userDTO);
		  
		  
		  addCaseSetSurveyRequest.setCommunityId(communityId);
		  addCaseSetSurveyRequest.setHealthWorkerId(healthWorkerId);
		  addCaseSetSurveyRequest.setLanguageId(languageId);
		  addCaseSetSurveyRequest.setQuestionResponse(surveysList.get(i));
		  addCaseSetSurveyRequest.setSurveyId(surveyId);
		  addCaseSetSurveyRequest.setSectionId(sectionId);
		  addCaseSetSurveyRequest.setUserId(addApplicantResponse.getUserId());
		  addCaseSetSurveyRequest.setUnAdisFlag(Boolean.TRUE);
		  
		  addCaseSetForSurvey(addCaseSetSurveyRequest,userDTO);
		  
		 
		
		}
		  return "Registration and Survey Raised";
	}
		catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	
	private Integer getIndexSurveyIndicatorData(Long questionId,
			List<SurveyIndicatorQuestionData> surveyIndicatorQuestionDataList) {
		Integer index = null;
		Integer count = 0;
		try {
			for(SurveyIndicatorQuestionData surveyIndicatorQuestionData : surveyIndicatorQuestionDataList) {
				if(questionId.equals(Long.valueOf(surveyIndicatorQuestionData.getQuestionId()))){
					index = count;
					break;
				}
				count++;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return index;
	}

	//@Cacheable(value = "getSurveyAnalyticsData")
	@Override
	public SurveyAnalyticsDataResponse getSurveyAnalyticsData(
			SurveyAnalyticsDataRequest surveyAnalyticsDataRequest, UserDTO userDTO) {
		SurveyAnalyticsDataResponse surveyAnalyticsDataResponse = new SurveyAnalyticsDataResponse();
		try {
			StopWatch stopWatch = new StopWatch();
			
			List<CaseSetSurvey> userCasesList= new LinkedList<>();
			LinkedList<SurveyQuestionResponseData> surveyQuestionResponseDataList = new LinkedList<>();
			
			
			stopWatch.start();
			//surveyAnalyticsDataRequest.setGlobalFilters(new GlobalFilters());
			
			if(surveyAnalyticsDataRequest.getIndividualQuestionFlag()) {
				SurveyQuestionOptionCount surveyQuestionOptionCount = new SurveyQuestionOptionCount();
				
				
				if ((surveyAnalyticsDataRequest.getDateFilter() != null)
						|| (surveyAnalyticsDataRequest.getLocationFilters() != null)
						|| (nullCheckUserRegQuestions(surveyAnalyticsDataRequest)
							&& surveyAnalyticsDataRequest.getQuestionId() != null
							&& !surveyAnalyticsDataRequest.getQuestionId().isEmpty())
						|| surveyAnalyticsDataRequest.getAssistedModelFlag() != null) {
					Query query = new Query();
					if (surveyAnalyticsDataRequest.getDateFilter() != null
							&& Objects.nonNull(surveyAnalyticsDataRequest.getDateFilter())) {
						query.addCriteria(
								Criteria.where("createdDate").gte(surveyAnalyticsDataRequest.getDateFilter().getFrom())
										.lte(surveyAnalyticsDataRequest.getDateFilter().getTo()));
					}
					if (surveyAnalyticsDataRequest.getLocationFilters() != null
							&& Objects.nonNull(surveyAnalyticsDataRequest.getLocationFilters())) {

						if (null != surveyAnalyticsDataRequest.getLocationFilters().getDistrict()) {
							query.addCriteria(Criteria.where("locationDetails.district")
									.in(surveyAnalyticsDataRequest.getLocationFilters().getDistrict()));
						} else if (null != surveyAnalyticsDataRequest.getLocationFilters().getProvince()) {
							query.addCriteria(Criteria.where("locationDetails.province")
									.in(surveyAnalyticsDataRequest.getLocationFilters().getProvince()));
						} else if (null != surveyAnalyticsDataRequest.getLocationFilters().getCountry()) {
							query.addCriteria(Criteria.where("locationDetails.country")
									.in(surveyAnalyticsDataRequest.getLocationFilters().getCountry()));
						}
					}
					
					
					if (surveyAnalyticsDataRequest.getAssistedModelFlag() != null) {
					    if (surveyAnalyticsDataRequest.getAssistedModelFlag()) {
					        query.addCriteria(Criteria.where("healthWorkerId").ne(null));
					    } else {
					        query.addCriteria(Criteria.where("healthWorkerId").is(null));
					    }
					}
					
					if (nullCheckUserRegQuestions(surveyAnalyticsDataRequest)) {
						createCriteria(surveyAnalyticsDataRequest
								.getUserRegistrationQuestionOptionData().getUserRegQuestionOptionData(),query);
						query.addCriteria(
								Criteria.where("communityId").is(surveyAnalyticsDataRequest.getCommunityId()));
						query.fields().include("surveyCaseId");

					}
					query.addCriteria(Criteria.where("surveyStatus").ne("Draft"));
					query.fields().include("surveyCaseId");
					List<SurveyAggregatedData> surveyAggregatedData = mongoTemplate.find(query,
							SurveyAggregatedData.class);
					BasicDBObject basicDBObject = surveyAggregatedDataRepository
							.questionOptionCountwithRegistrationFilters(surveyAnalyticsDataRequest.getCommunityId(),
									surveyAnalyticsDataRequest.getSurveyId(), surveyAggregatedData.stream()
											.map(surveyIds -> surveyIds.getSurveyCaseId()).collect(Collectors.toList()),
									surveyAnalyticsDataRequest.getQuestionId());
					surveyAnalyticsDataResponse.setQuestionOptionObject(basicDBObject);
				}
				else if(surveyAnalyticsDataRequest.getQuestionId() != null && surveyAnalyticsDataRequest.getQuestionId().size()>0) {
					BasicDBObject basicDBObject =  surveyAggregatedDataRepository.questionOptionCount(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getSurveyId() , surveyAnalyticsDataRequest.getQuestionId());
					surveyAnalyticsDataResponse.setQuestionOptionObject(basicDBObject);
				}
				surveyAnalyticsDataResponse.setSurveyQuestionOptionCount(surveyQuestionOptionCount);
				stopWatch.stop();
				
				//logger.error("CasesSetSurveyServiceImpl - Inside question option method time taken " + stopWatch.getTotalTimeMillis());
			}
			else {
				Map<Long,String> masterSurveyMap = new LinkedHashMap<>();
				
				
				
				List<MasterSurvey> masterSurveyList = masterSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveTrue(surveyAnalyticsDataRequest.getCommunityId(), surveyAnalyticsDataRequest.getLanguageId());
				
				for(MasterSurvey masterSurvey : masterSurveyList) {
					if(masterSurvey.getLanguageId().equals(surveyAnalyticsDataRequest.getLanguageId()))
						masterSurveyMap.put(masterSurvey.getSurveyId(), masterSurvey.getName());
				}
				Map<String,Map<Long,LinkedList<SurveyParentChildQuestionData>>> sectionWiseQuestionIds = new HashMap<>();
				Query getSections = new Query(Criteria.where("communityId").is(surveyAnalyticsDataRequest.getCommunityId()))
						.addCriteria(Criteria.where("isActive").is(true))
						.addCriteria(Criteria.where("surveyId").is(surveyAnalyticsDataRequest.getSurveyId()))
						.addCriteria(Criteria.where("languageId").is(surveyAnalyticsDataRequest.getLanguageId()!=null?surveyAnalyticsDataRequest.getLanguageId():1))
						;
				Map<Long,String> sectionIds = mongoTemplate.find(getSections,SurveySection.class).stream()
				        .collect(Collectors.toMap(SurveySection::getSectionId, SurveySection::getName));
				
				
				Map<Long,LinkedList<SurveyParentChildQuestionData>> getParentChildQuestionIds = getParentChildQuestionIdsByCommunityId(
						surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getSurveyId(),null,surveyAnalyticsDataRequest.getAllTypeDataFlag(),sectionIds);			
				surveyAnalyticsDataResponse.setQuestionIds(getParentChildQuestionIds);
				//Old Code for Role based filter 
				
//				surveyAnalyticsDataRequest.setGlobalFilters(new GlobalFilters());
//				
//				if(surveyAnalyticsDataRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getRoleId())) { 
//					GlobalFilters filters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(surveyAnalyticsDataRequest.getRoleId(), surveyAnalyticsDataRequest.getCommunityId());
//					FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
//					JSONArray geoLocationFilterData = filters.getGeoLocationFilter();
//					if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
//						filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,surveyAnalyticsDataRequest.getCommunityId());
//						if(filterCriteriaBasedOnLocations != null) {
//							surveyAnalyticsDataRequest.getGlobalFilters().setLocationFilters(filterCriteriaBasedOnLocations);
//						} else {
//							surveyAnalyticsDataRequest.getGlobalFilters().setLocationFilters(null);
//						}
//					}
//					if(filters != null && Objects.nonNull(filters) && Objects.nonNull(filters.getDateFilter())){
//						surveyAnalyticsDataRequest.getGlobalFilters().setDateFilter(filters.getDateFilter());
//					}
//					if(filters != null && Objects.nonNull(filters) && Objects.nonNull(filters.getUserRegistrationFilterData())){
//						surveyAnalyticsDataRequest.getGlobalFilters().setUserRegistrationFilterData(filters.getUserRegistrationFilterData());
//					}
//				}else if(surveyAnalyticsDataRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getRoleId())) {
//					GlobalFilters filters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(surveyAnalyticsDataRequest.getRoleId(), surveyAnalyticsDataRequest.getCommunityId());
//					//New Code for Role based filter if filter not active 
//					if(!Objects.nonNull(surveyAnalyticsDataRequest.getGlobalFilters().getLocationFilters())) {
//						FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
//						JSONArray geoLocationFilterData = filters.getGeoLocationFilter();
//						if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
//							filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,surveyAnalyticsDataRequest.getCommunityId());
//							if(filterCriteriaBasedOnLocations != null) {
//								surveyAnalyticsDataRequest.getGlobalFilters().setLocationFilters(filterCriteriaBasedOnLocations);
//							} else {
//								surveyAnalyticsDataRequest.getGlobalFilters().setLocationFilters(null);
//							}
//						}
//					}
//					if(!Objects.nonNull(surveyAnalyticsDataRequest.getGlobalFilters().getDateFilter())) {
//						if(filters != null && Objects.nonNull(filters) && Objects.nonNull(filters.getDateFilter())){
//							surveyAnalyticsDataRequest.getGlobalFilters().setDateFilter(filters.getDateFilter());
//						}
//					}
//					if(filters != null && Objects.nonNull(filters) && Objects.nonNull(filters.getUserRegistrationFilterData())){
//						surveyAnalyticsDataRequest.getGlobalFilters().setUserRegistrationFilterData(filters.getUserRegistrationFilterData());
//					}
//				}
				
				
				// new rolebased filter and global filter code 
				if(surveyAnalyticsDataRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getRoleId()) && surveyAnalyticsDataRequest.getIsDefaultFilters()) {
					GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(surveyAnalyticsDataRequest.getRoleId(),surveyAnalyticsDataRequest.getCommunityId());
					FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
					JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
					if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
						filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,surveyAnalyticsDataRequest.getCommunityId());
						if(filterCriteriaBasedOnLocations != null) {
							globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);				
						}
						else {
							globalFilters.setLocationFilters(null);
						}
					}
					
					if(globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData()))
					{
						globalFilters.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
					}
					surveyAnalyticsDataRequest.setGlobalFilters(globalFilters);   
					logger.info("Location Filter {} ",globalFilters.getLocationFilters());
					surveyAnalyticsDataRequest.setGlobalFilters(globalFilters);

		        }
				
				
				if(surveyAnalyticsDataRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getRoleId()) && !surveyAnalyticsDataRequest.getIsDefaultFilters()) {
					GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(surveyAnalyticsDataRequest.getRoleId(),surveyAnalyticsDataRequest.getCommunityId());
					GlobalFilters aggregatedGlobalFilter = globalFiltersAggregation(globalFilters,surveyAnalyticsDataRequest.getGlobalFilters());
					
					if(surveyAnalyticsDataRequest.getGlobalFilters()!=null && Objects.isNull(surveyAnalyticsDataRequest.getGlobalFilters().getUserRegistrationFilterData())) {
						if(globalFilters != null && Objects.nonNull(globalFilters) && Objects.nonNull(globalFilters.getUserRegistrationFilterData()))
						{
							aggregatedGlobalFilter.setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
						}
					}
					surveyAnalyticsDataRequest.setGlobalFilters(aggregatedGlobalFilter);
					logger.info("Location Filter {} ",globalFilters.getLocationFilters());
					
				}
				
				//getting filtered userID by role based filter
				Set<Long> filteredUsers = new HashSet<>();
				Query filteredQuery= new Query();
				if (surveyAnalyticsDataRequest.getGlobalFilters() != null && communityServiceImpl.nullCheckUserRegQuestions(surveyAnalyticsDataRequest.getGlobalFilters().getUserRegistrationFilterData())) {
					createCriteria(surveyAnalyticsDataRequest.getGlobalFilters().getUserRegistrationFilterData().getUserRegQuestionOptionData(),filteredQuery);
					
					filteredQuery.addCriteria(Criteria.where("communityId").is(surveyAnalyticsDataRequest.getCommunityId()));
					filteredQuery.fields().include("userId");
					filteredUsers = new HashSet<>(mongoTemplate.findDistinct(filteredQuery, "userId", "userAggregatedData", Long.class));
				}
				
				GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
					getIndicatorCountQuestionWiseRequest.setCommunityId(surveyAnalyticsDataRequest.getCommunityId());
					getIndicatorCountQuestionWiseRequest.setDateFilter(surveyAnalyticsDataRequest.getGlobalFilters()!=null && surveyAnalyticsDataRequest.getGlobalFilters().getDateFilter()!=null?surveyAnalyticsDataRequest.getGlobalFilters().getDateFilter():null);
					getIndicatorCountQuestionWiseRequest.setLocationFilters(surveyAnalyticsDataRequest.getGlobalFilters()!=null && surveyAnalyticsDataRequest.getGlobalFilters().getLocationFilters()!=null?surveyAnalyticsDataRequest.getGlobalFilters().getLocationFilters():null);
					if(surveyAnalyticsDataRequest.getGlobalFilters()!=null && surveyAnalyticsDataRequest.getGlobalFilters().getDataSourceFilter() != null && surveyAnalyticsDataRequest.getGlobalFilters().getDataSourceFilter().getService() != null && !surveyAnalyticsDataRequest.getGlobalFilters().getDataSourceFilter().getService().isEmpty())
						getIndicatorCountQuestionWiseRequest.setDataSourceFilter(surveyAnalyticsDataRequest.getGlobalFilters().getDataSourceFilter());
					if(surveyAnalyticsDataRequest.getGlobalFilters()!=null && surveyAnalyticsDataRequest.getGlobalFilters().getServiceIds() != null && !surveyAnalyticsDataRequest.getGlobalFilters().getServiceIds().isEmpty())
						getIndicatorCountQuestionWiseRequest.setServiceIds(surveyAnalyticsDataRequest.getGlobalFilters().getServiceIds());
						
				Query query1 = new Query();			
				//query1 = communityServiceImpl.guerywithFiltersforCase(getIndicatorCountQuestionWiseRequest, filteredUsers, query1);
				query1 = caseSetServiceImpl.queryForCaseFilters(surveyAnalyticsDataRequest.getGlobalFilters(), filteredUsers, query1, surveyAnalyticsDataRequest.getCommunityId(),null,null);
				//Limit filter
				if (surveyAnalyticsDataRequest.getAssistedModelFlag() != null) {
				    if (surveyAnalyticsDataRequest.getAssistedModelFlag()) {
				        query1.addCriteria(Criteria.where("healthWorkerId").ne(null));
				    } else {
				        query1.addCriteria(Criteria.where("healthWorkerId").is(null));
				    }
				}
				
				if(surveyAnalyticsDataRequest.getLimitFlag()) {
					query1.skip(surveyAnalyticsDataRequest.getLimitFrom());
					query1.limit(surveyAnalyticsDataRequest.getLimitTo()-surveyAnalyticsDataRequest.getLimitFrom());
				}
				
				//Draft filter
				if (surveyAnalyticsDataRequest.getSurveyStatusFlag()) {
					query1.addCriteria(Criteria.where("surveyStatus").ne("Draft"));						
	 			}
				if(surveyAnalyticsDataRequest.getSurveyId() != null)
				{
					query1.addCriteria(Criteria.where("surveyId").in(surveyAnalyticsDataRequest.getSurveyId()));	
				}
				else 
				{
					query1.addCriteria(Criteria.where("surveyId").in(masterSurveyMap.keySet()));
				}
				
			
				
				query1.with(Sort.by(Sort.Direction.DESC, "_id"));
				userCasesList = mongoTemplate.find(query1,CaseSetSurvey.class);

				//old Code 
				// if(surveyAnalyticsDataRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getRoleId()) && surveyAnalyticsDataRequest.getIsDefaultFilters()) {
				// 	GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(surveyAnalyticsDataRequest.getRoleId(),surveyAnalyticsDataRequest.getCommunityId());
				// 	FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
				// 	JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
				// 	if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
				// 		filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,surveyAnalyticsDataRequest.getCommunityId());
				// 		if(filterCriteriaBasedOnLocations != null) {
				// 			globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);				
				// 		}
				// 		else {
				// 			globalFilters.setLocationFilters(null);
				// 		}
				// 	}
					
				// 	surveyAnalyticsDataRequest.setGlobalFilters(globalFilters);   

		        // }
				
				
				// if(surveyAnalyticsDataRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getRoleId()) && !surveyAnalyticsDataRequest.getIsDefaultFilters()) {
				// 	GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(surveyAnalyticsDataRequest.getRoleId(),surveyAnalyticsDataRequest.getCommunityId());
				// 	GlobalFilters aggregatedGlobalFilter = globalFiltersAggregation(globalFilters,surveyAnalyticsDataRequest.getGlobalFilters());
				// 	surveyAnalyticsDataRequest.setGlobalFilters(aggregatedGlobalFilter);   
				// }
				
				// if(surveyAnalyticsDataRequest.getGlobalFilters() != null && surveyAnalyticsDataRequest.getGlobalFilters().getDateFilter() != null) {
				// 	if(surveyAnalyticsDataRequest.getGlobalFilters() != null && surveyAnalyticsDataRequest.getGlobalFilters().getSurveyIds() != null && surveyAnalyticsDataRequest.getGlobalFilters().getSurveyIds().size()>0) {
				// 		userCasesList = caseSetSurveyRepository.findByCommunityIdAndSurveyIdInAndIsActiveIsTrueAndUserIdNotNullAndSurveyStatusNotAndCreatedDateBetweenOrderByIdDesc(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getGlobalFilters().getSurveyIds(),surveyAnalyticsDataRequest.getGlobalFilters().getDateFilter().getFrom(),surveyAnalyticsDataRequest.getGlobalFilters().getDateFilter().getTo(),"Draft");
				// 	}else {
				// 		if(surveyAnalyticsDataRequest.getSurveyId() != null)
				// 			userCasesList = caseSetSurveyRepository.findByCommunityIdAndSurveyIdAndIsActiveIsTrueAndUserIdNotNullAndSurveyStatusNotAndCreatedDateBetweenOrderByIdDesc(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getSurveyId(),surveyAnalyticsDataRequest.getGlobalFilters().getDateFilter().getFrom(),surveyAnalyticsDataRequest.getGlobalFilters().getDateFilter().getTo(),"Draft");
				// 		else
				// 			userCasesList = caseSetSurveyRepository.findByCommunityIdAndIsActiveIsTrueAndUserIdNotNullAndSurveyStatusNotAndCreatedDateBetweenOrderByIdDesc(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getGlobalFilters().getDateFilter().getFrom(),surveyAnalyticsDataRequest.getGlobalFilters().getDateFilter().getTo(),"Draft");
				// 	}
				// }
				// else {
				// 	if(surveyAnalyticsDataRequest.getGlobalFilters() != null && surveyAnalyticsDataRequest.getGlobalFilters().getSurveyIds() != null && surveyAnalyticsDataRequest.getGlobalFilters().getSurveyIds().size()>0) {
				// 		userCasesList = caseSetSurveyRepository.findByCommunityIdAndSurveyIdInAndUserIdNotNullAndIsActiveIsTrueAndSurveyStatusNotOrderByIdDesc(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getGlobalFilters().getSurveyIds(),"Draft");
				// 	}else {
				// 		if(surveyAnalyticsDataRequest.getSurveyId() != null)
				// 			userCasesList= caseSetSurveyRepository.findByCommunityIdAndSurveyIdAndUserIdNotNullAndIsActiveIsTrueAndSurveyStatusNotOrderByIdDesc(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getSurveyId(),"Draft");
								    

				// 			//userCasesList = caseSetSurveyRepository.findByCommunityIdAndSurveyIdAndUserIdNotNullAndIsActiveIsTrueOrderByIdDesc(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getSurveyId());
				// 		else {
				// 			//userCasesList = caseSetSurveyRepository.findByCommunityIdAndUserIdNotNullAndIsActiveIsTrueOrderByIdDesc(surveyAnalyticsDataRequest.getCommunityId());
				// 			Query userQuery = new Query(Criteria.where("communityId").is(surveyAnalyticsDataRequest.getCommunityId()))
				// 			        .addCriteria(Criteria.where("isActive").is(Boolean.TRUE))
				// 			        .addCriteria(Criteria.where("userId").ne(null))
				// 			        .addCriteria(Criteria.where("surveyId").in(masterSurveyMap.keySet()))						        
				// 			        .with(Sort.by(Sort.Direction.DESC, "_id"));
							
				// 			if (surveyAnalyticsDataRequest.getSurveyStatusFlag()) {
				// 				userQuery.addCriteria(Criteria.where("surveyStatus").ne("Draft"));						
				// 			}	
				// 			userCasesList = mongoTemplate.find(userQuery,CaseSetSurvey.class);
				// 	}
				// }
				// }
				// if(surveyAnalyticsDataRequest.getGlobalFilters()!=null) {
				// 	userCasesList = getCaseSetSurveyListAfterGlobalFilters(userCasesList,surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getGlobalFilters());
				// }
				
				// if(Objects.nonNull(userCasesList) && surveyAnalyticsDataRequest.getLimitFlag()) {
				// 	if (surveyAnalyticsDataRequest.getLimitTo() > userCasesList.size() || surveyAnalyticsDataRequest.getLimitTo() == userCasesList.size())
				// 		userCasesList = userCasesList.subList(surveyAnalyticsDataRequest.getLimitFrom(),userCasesList.size());
				// 	else
				// 		userCasesList = userCasesList.subList(surveyAnalyticsDataRequest.getLimitFrom(),surveyAnalyticsDataRequest.getLimitTo());
					
				
			
				if(userCasesList != null && userCasesList.size()>0){
					for(CaseSetSurvey caseSetSurvey : userCasesList) {
							SurveyQuestionResponseData surveyQuestionResponseData = new SurveyQuestionResponseData();
							surveyQuestionResponseData.setSurveyId(caseSetSurvey.getSurveyId() != null ? caseSetSurvey.getSurveyId() : null);
							surveyQuestionResponseData.setSurveyRefId(caseSetSurvey.getSectionRefId() != null ? caseSetSurvey.getSectionRefId() : caseSetSurvey.getId());
							surveyQuestionResponseData.setSurveyName(masterSurveyMap.get(caseSetSurvey.getSurveyId()));
							surveyQuestionResponseData.setUserId(caseSetSurvey.getUserId());
							surveyQuestionResponseData.setChannelType(caseSetSurvey.getCommunicationDetails() != null && caseSetSurvey.getCommunicationDetails().getChannel() != null ? caseSetSurvey.getCommunicationDetails().getChannel() : "Mobile App");
							surveyQuestionResponseData.setCreatedDate(caseSetSurvey.getCreatedDate());
							surveyQuestionResponseData.setUserName(caseSetSurvey.getUserName() != null ? caseSetSurvey.getUserName() : "");
							surveyQuestionResponseData.setId(caseSetSurvey.getId() != null ? caseSetSurvey.getId() : null);
							surveyQuestionResponseData.setSectionId(caseSetSurvey.getSectionId() != null ? caseSetSurvey.getSectionId() : null);
							LinkedList<LinkedHashMap<Long,LinkedList<String>>> surveyResponses = getSingleSurveyData(caseSetSurvey,surveyQuestionResponseData);
							
							surveyQuestionResponseData.setSurveyResponses(surveyResponses);
//							surveyQuestionResponseData.setResponseExtension(null);
							surveyQuestionResponseData.setHealthWorkerId(caseSetSurvey.getHealthWorkerId() != null ? caseSetSurvey.getHealthWorkerId() : null);
							surveyQuestionResponseData.setHealthWorkerUserName(caseSetSurvey.getHealthWorkerUserName() != null ? caseSetSurvey.getHealthWorkerUserName(): null);							/*if(surveyAnalyticsDataRequest.getCommunityId()!=null && surveyAnalyticsDataRequest.getCommunityId().equalsIgnoreCase("2a2025b92c1f457d43de8a3cf1d5f436")){
							surveyQuestionResponseData.setIsEditted(caseSetSurvey.getIsEditted() != null?Boolean.TRUE:Boolean.FALSE);
							surveyQuestionResponseData.setEditTimestamp(caseSetSurvey.getLastModifiedDate());
							}*/
							surveyQuestionResponseDataList.add(surveyQuestionResponseData);	
						}
					 userCasesList.clear();
					}
				if (surveyAnalyticsDataRequest.getAnalyticsFlag()) {
				    Map<Long, List<SurveyQuestionResponseData>> surveyQuestionResponseMapData = surveyQuestionResponseDataList.stream()
				            .collect(Collectors.groupingBy(SurveyQuestionResponseData::getSurveyRefId));

				    Map<Long,List<SurveyQuestionResponseData>> sortedTreeMap = new TreeMap<>(Comparator.reverseOrder());
				    sortedTreeMap.putAll(surveyQuestionResponseMapData);
//				    Map<Long, List<SurveyQuestionResponseData>> sortedTreeMap = surveyQuestionResponseMapData.entrySet().stream()
//				            .sorted(Map.Entry.<Long, List<SurveyQuestionResponseData>>comparingByKey(Comparator.reverseOrder()))
//				            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));

				    surveyAnalyticsDataResponse.setSurveyQuestionResponseMapData(sortedTreeMap);
				} else {
					surveyAnalyticsDataResponse.setSurveyQuestionResponseData(surveyQuestionResponseDataList);
				}
				surveyQuestionResponseDataList.clear();
				//List<CaseSetSurvey> countOfSurveyRaised = caseSetSurveyRepository.countByCommunityIdAndIsActiveTrueAndUserIdNotNull(surveyAnalyticsDataRequest.getCommunityId());
				surveyAnalyticsDataResponse.setSurveyQuestionResponseDataSize(caseSetSurveyRepository.countByCommunityIdAndIsActiveTrueAndUserIdNotNull(surveyAnalyticsDataRequest.getCommunityId()));	
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return surveyAnalyticsDataResponse;
	}


	private void createCriteria(List<UserRegQuestionOptionData> listRegQuestionsList, Query query) {
		Criteria criteria = new Criteria();
		List<Criteria> mainCriteria = new ArrayList<>();
		for (UserRegQuestionOptionData questionIndicator : listRegQuestionsList) {
			innerCriteria(mainCriteria, questionIndicator);

		}
		criteria.andOperator(mainCriteria.toArray(new Criteria[mainCriteria.size()]));

		query.addCriteria(criteria);
	}


	private void innerCriteria(List<Criteria> mainCriteria, UserRegQuestionOptionData questionIndicator) {
//		Criteria parentCriteria = new Criteria().andOperator(
//				Criteria.where("userRegistrationQuestionList").elemMatch(
//						Criteria.where("questionId").in(questionIndicator.getQuestionIds())
//								.and("response").in(questionIndicator.getOptionMap())));
//		Criteria dependentcriteria = new Criteria();
//		List<Criteria> dependentCriteria = new ArrayList<>();
//		if (null != questionIndicator.getDependentUserRegQuestionOptionData()
//				&& !questionIndicator.getDependentUserRegQuestionOptionData().isEmpty()) {
//			for (UserRegQuestionOptionData dependent : questionIndicator
//					.getDependentUserRegQuestionOptionData()) {
//				dependentCriteria.add(
//						Criteria.where("userRegistrationQuestionList").elemMatch(
//								Criteria.where("questionId").in(dependent.getQuestionIds())
//										.and("response").in(dependent.getOptionMap())));
//				innerCriteria(dependentCriteria,dependent);
//
//			}
//
//			mainCriteria.add(new Criteria().orOperator(parentCriteria, dependentcriteria.andOperator(
//							dependentCriteria.toArray(new Criteria[dependentCriteria.size()]))));
//		} else {
//			mainCriteria.add(Criteria.where("userRegistrationQuestionList")
//					.elemMatch(Criteria.where("questionId").in(questionIndicator.getQuestionIds())
//							.and("response").in(questionIndicator.getOptionMap())));
//		}
		if(null!=questionIndicator.getOptionMap() && !questionIndicator.getOptionMap().isEmpty())
		{
		mainCriteria.add(Criteria.where("userAggregatedData.userRegistrationQuestionList")
				.elemMatch(Criteria.where("questionId").in(questionIndicator.getQuestionIds())
						.and("response").in(questionIndicator.getOptionMap())));
		}
		if (null != questionIndicator.getDependentUserRegQuestionOptionData()
				&& !questionIndicator.getDependentUserRegQuestionOptionData().isEmpty()) {
			for (UserRegQuestionOptionData dependent : questionIndicator
					.getDependentUserRegQuestionOptionData()) {
				if(null!=dependent.getOptionMap() && !dependent.getOptionMap().isEmpty())
				{
				mainCriteria.add(
						Criteria.where("userAggregatedData.userRegistrationQuestionList").elemMatch(
								Criteria.where("questionId").in(dependent.getQuestionIds())
										.and("response").in(dependent.getOptionMap())));
				}
				if(null != dependent.getDependentUserRegQuestionOptionData()
						&& !dependent.getDependentUserRegQuestionOptionData().isEmpty())
				{
				innerCriteria(mainCriteria,dependent);
				}

			}
		}

	}



	private boolean nullCheckUserRegQuestions(SurveyAnalyticsDataRequest surveyAnalyticsDataRequest) {
		return null != surveyAnalyticsDataRequest.getUserRegistrationQuestionOptionData() && null != surveyAnalyticsDataRequest.getUserRegistrationQuestionOptionData().getUserRegQuestionOptionData() && !surveyAnalyticsDataRequest.getUserRegistrationQuestionOptionData().getUserRegQuestionOptionData().isEmpty();
	}

	private Map<Long, LinkedList<SurveyParentChildQuestionData>> getParentChildQuestionIdsByCommunityId(
			String communityId, Long surveyId, Long sectionId, Boolean allTypeDataFlag, Map<Long, String> sectionIds) {
		Map<Long, LinkedList<SurveyParentChildQuestionData>> languageWiseQuestionIds = new LinkedHashMap<>();

		try {
			List<CommunityLanguageLinking> communityLanguages = communityRepository.findById(communityId)
					.map(Community::getCommunityLanguageLinking).orElse(Collections.emptyList());

			for (CommunityLanguageLinking language : communityLanguages) {
				List<SurveySectionQuestions> surveySectionQuestionsList;

				Criteria criteria = new Criteria().and("communityId").is(communityId)
			            .and("languageId").is(language.getLanguageId())
			            .and("isActive").is(true);

			    if (surveyId != null) {
			        criteria.and("surveyId").is(surveyId);
			    }
			    if (sectionId != null) {
			        criteria.and("sectionId").is(sectionId);
			    }

			    Query query = new Query(criteria).with(Sort.by(
			            Sort.Order.asc("sectionId"),
			            Sort.Order.asc("sequenceId")
			        ));
			    surveySectionQuestionsList = mongoTemplate.find(query, SurveySectionQuestions.class);

				if (surveySectionQuestionsList != null && !surveySectionQuestionsList.isEmpty()) {
					LinkedList<SurveyParentChildQuestionData> surveyParentChildQuestionDataList = new LinkedList<>();

					for (SurveySectionQuestions surveySectionQuestion : surveySectionQuestionsList) {
						if (!allTypeDataFlag && isExcludedType(surveySectionQuestion.getType())) {
							continue;
						}

						SurveyParentChildQuestionData surveyParentChildQuestionData = new SurveyParentChildQuestionData();
						surveyParentChildQuestionData.setId(surveySectionQuestion.getId());
						surveyParentChildQuestionData.setSurveyId(surveySectionQuestion.getSurveyId());
						surveyParentChildQuestionData.setSectionId(surveySectionQuestion.getSectionId());
						surveyParentChildQuestionData
								.setSectionName(sectionIds.get(surveySectionQuestion.getSectionId()));
						surveyParentChildQuestionData.setQuestionId(surveySectionQuestion.getSurveySectionQuestionId());
						surveyParentChildQuestionData.setQuestionName(
								surveySectionQuestion.getQuestion() != null ? surveySectionQuestion.getQuestion() : "");
						surveyParentChildQuestionData.setOptionMap(
								surveySectionQuestion.getOptionMap() != null ? surveySectionQuestion.getOptionMap()
										: null);
						surveyParentChildQuestionData.setQuestionType(
								surveySectionQuestion.getType() != null ? surveySectionQuestion.getType() : "");
						surveyParentChildQuestionData.setIdentifier("Parent");
						surveyParentChildQuestionData
								.setQuestionIdentifier(surveySectionQuestion.getSurveySectionQuestionId() + "_Parent");
						surveyParentChildQuestionData.setCommonIdentifier(surveySectionQuestion.getCommonIdentifier());	
						surveyParentChildQuestionDataList.add(surveyParentChildQuestionData);

						 query = new Query(
								Criteria.where("questionId").is(surveySectionQuestion.getSurveySectionQuestionId()))
								.addCriteria(Criteria.where("languageId").is(language.getLanguageId()))
								.addCriteria(Criteria.where("isActive").is(true))
								.addCriteria(new Criteria().orOperator(
										Criteria.where("dependentSubQuestionId").exists(false),
										Criteria.where("dependentSubQuestionId").is(0)))
								.with(Sort.by(Sort.Direction.ASC, "sequenceId"));

						List<SurveyDependentQuestions> surveyDependentQuestionList = mongoTemplate.find(query,
								SurveyDependentQuestions.class);

						if (surveyDependentQuestionList != null && !surveyDependentQuestionList.isEmpty()) {
							LinkedList<SurveyParentChildQuestionData> dependentQuestionIds = getDependentQuestionIds(
									surveyDependentQuestionList, surveySectionQuestion.getSurveyId(),
									language.getLanguageId(), surveyParentChildQuestionData,
									surveySectionQuestion.getSectionId(),
									sectionIds.get(surveySectionQuestion.getSectionId()), allTypeDataFlag);
							surveyParentChildQuestionDataList.addAll(dependentQuestionIds);
						}
					}

					languageWiseQuestionIds.put(language.getLanguageId(), surveyParentChildQuestionDataList);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return languageWiseQuestionIds;
	}

	private boolean isExcludedType(String type) {
		return type != null && (type.equalsIgnoreCase("nearme") || type.equalsIgnoreCase("facility")
				|| type.equalsIgnoreCase("text") || type.equalsIgnoreCase("number"));
	}


	private LinkedList<SurveyParentChildQuestionData> getDependentQuestionIds(
			List<SurveyDependentQuestions> surveyDependentQuestionList, Long surveyId, Long languageId,
			SurveyParentChildQuestionData surveyParentChildQuestionData, Long sectionId, String sectionName,
			Boolean allTypeDataFlag) {

		LinkedList<SurveyParentChildQuestionData> depQuesIds = new LinkedList<>();

		if (surveyDependentQuestionList == null || surveyDependentQuestionList.isEmpty()) {
			return depQuesIds;
		}

		try {
			for (SurveyDependentQuestions surveyDependentQuestions : surveyDependentQuestionList) {
				Long subQuestionId = surveyDependentQuestions.getSubQuestionId();

				if (subQuestionId != null && subQuestionId > 0L) {
					boolean isValidType = allTypeDataFlag || !(surveyDependentQuestions.getType() != null
							&& (surveyDependentQuestions.getType().equalsIgnoreCase("nearme")
									|| surveyDependentQuestions.getType().equalsIgnoreCase("facility")
									|| surveyDependentQuestions.getType().equalsIgnoreCase("text")
									|| surveyDependentQuestions.getType().equalsIgnoreCase("number")));

					if (isValidType) {
						SurveyParentChildQuestionData depSurveyParentChildQuestionData = buildSurveyParentChildQuestionData(
								surveyDependentQuestions, surveyParentChildQuestionData, sectionId, sectionName,
								surveyId);

						depQuesIds.add(depSurveyParentChildQuestionData);

						List<SurveyDependentQuestions> childDependentQuestionsList = surveyDependentQuestionsRepository
								.findByDependentSubQuestionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(
										subQuestionId, languageId);

						if (childDependentQuestionsList != null && !childDependentQuestionsList.isEmpty()) {
							for (SurveyDependentQuestions childDependentQuestion : childDependentQuestionsList) {
								boolean isChildValidType = allTypeDataFlag || !(childDependentQuestion.getType() != null
										&& (childDependentQuestion.getType().equalsIgnoreCase("nearme")
												|| childDependentQuestion.getType().equalsIgnoreCase("facility")
												|| childDependentQuestion.getType().equalsIgnoreCase("text")
												|| childDependentQuestion.getType().equalsIgnoreCase("number")));

								if (isChildValidType) {
									SurveyParentChildQuestionData childSurveyData = buildSurveyParentChildQuestionData(
											childDependentQuestion, depSurveyParentChildQuestionData, sectionId,
											sectionName, surveyId);

									depQuesIds.add(childSurveyData);

									if (childDependentQuestion.getSubQuestionId() != null
											&& childDependentQuestion.getSubQuestionId() > 0L) {
										LinkedList<SurveyParentChildQuestionData> childLevelDepQuesIds = addChildLevelData(
												childDependentQuestion.getSubQuestionId(), languageId,
												new LinkedList<>(), childSurveyData, sectionId, sectionName,
												allTypeDataFlag, surveyId);

										depQuesIds.addAll(childLevelDepQuesIds);
									}
								}
							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return depQuesIds;
	}

	private SurveyParentChildQuestionData buildSurveyParentChildQuestionData(
			SurveyDependentQuestions surveyDependentQuestions, SurveyParentChildQuestionData parentData, Long sectionId,
			String sectionName, Long surveyId) {

		SurveyParentChildQuestionData surveyParentChildQuestionData = new SurveyParentChildQuestionData();
		surveyParentChildQuestionData.setId(surveyDependentQuestions.getId());
		surveyParentChildQuestionData.setQuestionId(surveyDependentQuestions.getId());
		surveyParentChildQuestionData.setQuestionName(
				surveyDependentQuestions.getQuestion() != null ? surveyDependentQuestions.getQuestion() : "");
		surveyParentChildQuestionData.setOptionMap(
				surveyDependentQuestions.getOptionMap() != null ? surveyDependentQuestions.getOptionMap() : null);
		surveyParentChildQuestionData
				.setQuestionType(surveyDependentQuestions.getType() != null ? surveyDependentQuestions.getType() : "");
		surveyParentChildQuestionData.setParentQuestionId(parentData != null ? parentData.getQuestionId() : null);
		surveyParentChildQuestionData.setSubQuestionId(
				surveyDependentQuestions.getSubQuestionId() != null ? surveyDependentQuestions.getSubQuestionId()
						: null);
		surveyParentChildQuestionData.setSectionId(sectionId);
		surveyParentChildQuestionData.setSurveyId(surveyId);
		surveyParentChildQuestionData.setSectionName(sectionName);
		surveyParentChildQuestionData.setIdentifier("Dependent");
		surveyParentChildQuestionData.setQuestionIdentifier(surveyDependentQuestions.getSubQuestionId() + "_Dependent");
		surveyParentChildQuestionData.setCommonIdentifier(surveyDependentQuestions.getCommonIdentifier());
		return surveyParentChildQuestionData;
	}

	private LinkedList<SurveyParentChildQuestionData> addChildLevelData(Long subQuestionId,Long languageId,LinkedList<SurveyParentChildQuestionData> depQuesIds,SurveyParentChildQuestionData depquesSurveyParentChildQuestionData, Long sectionId, String sectionName, Boolean allTypeDataFlag,Long surveyId) {
		try {
			SurveyParentChildQuestionData depSurveyParentChildQuestionData = new SurveyParentChildQuestionData();
			LinkedList<SurveyParentChildQuestionData> childLevelDepQuesIds = new LinkedList<>();
			List<SurveyDependentQuestions> surveyDependentQuestionsList = surveyDependentQuestionsRepository.findByDependentSubQuestionIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(subQuestionId,languageId);
			if(surveyDependentQuestionsList != null && surveyDependentQuestionsList.size()>0){
				for(SurveyDependentQuestions surveyDepques : surveyDependentQuestionsList) {
					if(allTypeDataFlag || (surveyDepques.getType() != null && !surveyDepques.getType().equalsIgnoreCase("nearme") && 
							!surveyDepques.getType().equalsIgnoreCase("facility") && !surveyDepques.getType().equalsIgnoreCase("text") && 
							!surveyDepques.getType().equalsIgnoreCase("number"))) {
						depSurveyParentChildQuestionData = new SurveyParentChildQuestionData();
						depSurveyParentChildQuestionData.setId(surveyDepques.getId());
						depSurveyParentChildQuestionData.setQuestionId(surveyDepques.getId());
						depSurveyParentChildQuestionData.setQuestionName(surveyDepques.getQuestion() !=null ? surveyDepques.getQuestion() : "");
						depSurveyParentChildQuestionData.setOptionMap(surveyDepques.getOptionMap() != null ? surveyDepques.getOptionMap() : null);
						depSurveyParentChildQuestionData.setQuestionType(surveyDepques.getType() != null ? surveyDepques.getType() : "");
						depSurveyParentChildQuestionData.setSubQuestionId(surveyDepques.getSubQuestionId()!= null ? surveyDepques.getSubQuestionId() : null);
						depSurveyParentChildQuestionData.setSurveyId(surveyId);
						depSurveyParentChildQuestionData.setSectionId(sectionId);
						depSurveyParentChildQuestionData.setSectionName(sectionName);
						depSurveyParentChildQuestionData.setIdentifier("Dependent");
						depSurveyParentChildQuestionData.setQuestionIdentifier(surveyDepques.getSubQuestionId()+"_"+"Dependent");
						depSurveyParentChildQuestionData.setParentQuestionId(depquesSurveyParentChildQuestionData.getQuestionId() != null ? depquesSurveyParentChildQuestionData.getQuestionId() : null);
						depQuesIds.add(depSurveyParentChildQuestionData);
						if(surveyDepques.getSubQuestionId() != null && surveyDepques.getSubQuestionId()>0L) {
							addChildLevelData(surveyDepques.getSubQuestionId(),languageId,depQuesIds,depSurveyParentChildQuestionData,sectionId,sectionName,allTypeDataFlag,surveyId);
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return depQuesIds;
	}

	private LinkedList<LinkedHashMap<Long, LinkedList<String>>> getSingleSurveyData(CaseSetSurvey caseSetSurvey,
			SurveyQuestionResponseData surveyQuestionResponseData) {

		ResponseExtension responseExtension = new ResponseExtension();
		List<String> imageURLs = new ArrayList<>();
		List<String> videoURLs = new ArrayList<>();
		List<String> audioURLs = new ArrayList<>();

		LinkedList<LinkedHashMap<Long, LinkedList<String>>> mainSurveyData = new LinkedList<>();

		if (caseSetSurvey == null || caseSetSurvey.getSurveyId() == null || caseSetSurvey.getQuestionResponse() == null
				|| caseSetSurvey.getQuestionResponse().isEmpty()) {
			return mainSurveyData;
		}

		try {
			for (QuestionResponse questionResponse : caseSetSurvey.getQuestionResponse()) {
				if (questionResponse.getResponse() != null && questionResponse.getResponse().getValue() != null) {
					LinkedList<String> parentResponseData = (LinkedList<String>) questionResponse.getResponse()
							.getValue().stream().map(value -> String.valueOf(value))
							.collect(Collectors.toCollection(LinkedList::new));

					if (Objects.nonNull(questionResponse.getId())) {
						LinkedHashMap<Long, LinkedList<String>> parentQuestionData = new LinkedHashMap<>();
						parentQuestionData.put(questionResponse.getId(), parentResponseData);
						mainSurveyData.add(parentQuestionData);
					}
				}

				if (questionResponse.getDependentQuestionResponse() != null
						&& !questionResponse.getDependentQuestionResponse().isEmpty()) {
					LinkedList<LinkedHashMap<Long, LinkedList<String>>> depqSurveyData = getSurveyIdsDependentQuestionIdsForAnalytics(
							questionResponse.getDependentQuestionResponse(), new LinkedList<>());

					mainSurveyData.addAll(depqSurveyData);
				}

				if (questionResponse.getResponseExtension() != null) {
					ResponseExtension ext = questionResponse.getResponseExtension();
					if (ext.getAudioURLs() != null && !ext.getAudioURLs().isEmpty()) {
						audioURLs.addAll(ext.getAudioURLs());
					}
					if (ext.getImageURLs() != null && !ext.getImageURLs().isEmpty()) {
						imageURLs.addAll(ext.getImageURLs());
					}
					if (ext.getVideoURLs() != null && !ext.getVideoURLs().isEmpty()) {
						videoURLs.addAll(ext.getVideoURLs());
					}
				}
			}

			responseExtension.setAudioURLs(audioURLs);
			responseExtension.setImageURLs(imageURLs);
			responseExtension.setVideoURLs(videoURLs);
			surveyQuestionResponseData.setResponseExtension(responseExtension);

		} catch (Exception e) {
			e.printStackTrace();
		}

		return mainSurveyData;
	}


		
	private LinkedList<LinkedHashMap<Long, LinkedList<String>>> getSurveyIdsDependentQuestionIdsForAnalytics(
			List<QuestionResponse> dependentQuestionResponse,
			LinkedList<LinkedHashMap<Long, LinkedList<String>>> depQuestionIdArr) {

		try {
			if (dependentQuestionResponse == null || dependentQuestionResponse.isEmpty()) {
				return depQuestionIdArr;
			}

			for (QuestionResponse depQuestionResponse : dependentQuestionResponse) {
				LinkedHashMap<Long, LinkedList<String>> jsonData = new LinkedHashMap<>();
				LinkedList<String> responseData = new LinkedList<>();

				if (depQuestionResponse.getResponse() != null && depQuestionResponse.getResponse().getValue() != null
						&& !depQuestionResponse.getResponse().getValue().isEmpty()) {
					responseData = (LinkedList<String>) depQuestionResponse.getResponse().getValue().stream().map(String::valueOf) 
							.collect(Collectors.toCollection(LinkedList::new));
				}

				if (depQuestionResponse.getId() != null) {
					jsonData.put(depQuestionResponse.getId(), responseData);
					depQuestionIdArr.add(jsonData);
				}

				if (depQuestionResponse.getDependentQuestionResponse() != null
						&& !depQuestionResponse.getDependentQuestionResponse().isEmpty()) {
					depQuestionIdArr = getSurveyIdsDependentQuestionIdsForAnalytics(
							depQuestionResponse.getDependentQuestionResponse(), depQuestionIdArr);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return depQuestionIdArr;
	}


		@Override

		public GetSurveyIndicatorUNAIDSDataResponse getSurveyIndicatorUNAIDSData(
				GetSurveyIndicatorUNAIDSDataRequest getSurveyIndicatorUNAIDSDataRequest, UserDTO userDTO) {
			try {
				GetSurveyIndicatorUNAIDSDataResponse response=new GetSurveyIndicatorUNAIDSDataResponse();
				Query query = new Query();
	            Criteria criteria = new Criteria();
	            List<Criteria> allCriteria = new ArrayList<>();
	            allCriteria.add(Criteria.where("communityId").is(getSurveyIndicatorUNAIDSDataRequest.getCommunityId()));
	            allCriteria.add(Criteria.where("type").is(getSurveyIndicatorUNAIDSDataRequest.getFacilityType()));
	            allCriteria.add(Criteria.where("isactive").is(1));
	            
	            if (null!=getSurveyIndicatorUNAIDSDataRequest.getState()) {
	                allCriteria.add(Criteria.where("state").in(getSurveyIndicatorUNAIDSDataRequest.getState()));
	            }
	            if (null!=getSurveyIndicatorUNAIDSDataRequest.getDistrict()) {
	                allCriteria.add(Criteria.where("district").in(getSurveyIndicatorUNAIDSDataRequest.getDistrict()));
	            }
	            criteria.andOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
	            query.addCriteria(criteria);
	            List<Nearme> nearmeList= mongoTemplate.find(query,Nearme.class);
	            response.setFacilityCount(nearmeList.size());
	            Set<String> nearme= new HashSet<>();
	            Set<Long> userId= new HashSet<>();
	            for(Nearme name :nearmeList) {
	            	nearme.add(name.getName());	          
	            	}
	             query = new Query();
	             query.addCriteria(Criteria.where("communityId").is(getSurveyIndicatorUNAIDSDataRequest.getCommunityId()))
	             .addCriteria(Criteria.where("registrationInfoList.registrationInfo.response.0").in(nearme)).addCriteria(Criteria.where("isActive").is(Boolean.TRUE));
	             List<UserRegistrationInfo> userList=mongoTemplate.find(query, UserRegistrationInfo.class);
	             for(UserRegistrationInfo userRegInfo:userList) {
	            	 userId.add(userRegInfo.getUserId());
	             }
	             
	             List<CaseSetSurvey> surveyList=caseSetSurveyRepository.findByCommunityIdAndUserIdInAndIsActiveTrue(getSurveyIndicatorUNAIDSDataRequest.getCommunityId(),userId);
	             response.setSurveySubmiitedCount(surveyList.size());
	             Map<String,List<UnAidsSurveyIndicator>> questionIndicator=new HashMap<String, List<UnAidsSurveyIndicator>>();
	             List<UnAidsSurveyIndicator> surveyIndicator=new ArrayList<>();
	        	 UnAidsSurveyIndicator unAidsSurveyIndicator=new UnAidsSurveyIndicator();
	        	 Map<String,Long> optionCount=new HashMap<>();
	             for(CaseSetSurvey survey:surveyList) {
	            	 
	            	 for(QuestionResponse qr:survey.getQuestionResponse()) {
	            		 if(null!=qr.getQuestionIndicator() && null!=qr.getResponse()&& null!=qr.getResponse().getValue() && !("").equalsIgnoreCase(qr.getResponse().getValue().get(0).toString())) {
	            			 if( questionIndicator.containsKey(qr.getQuestionIndicator())) {
	            				 Boolean existingFlag=Boolean.FALSE;
	            				 for(UnAidsSurveyIndicator indicator:questionIndicator.get(qr.getQuestionIndicator())) {
	            					 if(indicator.getQuestionName().equalsIgnoreCase(qr.getQuestion())){
	            						 existingFlag=Boolean.TRUE;
	            						 optionCount=indicator.getOptionWiseCount();
	            						 Integer denominator=indicator.getDenominator();
	            						 indicator.setDenominator(denominator+Collections.max(qr.getOptionWeightageMap().values()));
	
	            						 if(optionCount.containsKey(qr.getOptionMap().get(qr.getResponse().getValue().get(0)))) {
	            						 optionCount.put(qr.getOptionMap().get(qr.getResponse().getValue().get(0)),optionCount.get(qr.getOptionMap().get(qr.getResponse().getValue().get(0)))+1);
	            						 
	            						 }
	            						 else {
	            							 optionCount.put(qr.getOptionMap().get(qr.getResponse().getValue().get(0)),1l);
	            						 }
	            						 Integer numerator=indicator.getNumerator();
	            						 indicator.setNumerator(numerator+qr.getOptionWeightageMap().get(qr.getResponse().getValue().get(0)));
	            						 break;
	            					 }            				
	            					 }	            				 
	            				 if(!existingFlag) {
	            					 surveyIndicator=new ArrayList<>();
	            					 surveyIndicator=questionIndicator.get(qr.getQuestionIndicator());
	            					 unAidsSurveyIndicator=new UnAidsSurveyIndicator();
	            					 unAidsSurveyIndicator.setDenominator(Collections.max(qr.getOptionWeightageMap().values()));
	    	            			 unAidsSurveyIndicator.setQuestionName(qr.getQuestion());
	    	            			 optionCount=new HashMap<>();
	    	            			 optionCount.put(qr.getOptionMap().get(qr.getResponse().getValue().get(0)), 1l);
	    	            			 for(Map.Entry<String, String> options:qr.getOptionMap().entrySet()) {
	    	            				 if(!optionCount.containsKey(options.getValue())){
	    	            					 optionCount.put(options.getValue(),0l );
	    	            				 }	    	            			 
	    	            				 }
	    	            			 
	    	            			 unAidsSurveyIndicator.setNumerator(qr.getOptionWeightageMap().get(qr.getResponse().getValue().get(0)));
	    	            			 unAidsSurveyIndicator.setOptionWiseCount(optionCount);	  
	    	            			 surveyIndicator.add(unAidsSurveyIndicator);
	    	            			 questionIndicator.put(qr.getQuestionIndicator(),surveyIndicator);   
	            				 }
	            			 }
	            			 
	            		 
	            		 else {
	            			 unAidsSurveyIndicator=new UnAidsSurveyIndicator();
	            			 unAidsSurveyIndicator.setQuestionName(qr.getQuestion());
	            			 unAidsSurveyIndicator.setDenominator(Collections.max(qr.getOptionWeightageMap().values()));
	            			 optionCount=new HashMap<>();
	            			 optionCount.put(qr.getOptionMap().get(qr.getResponse().getValue().get(0)), 1l);
	            			 for(Map.Entry<String, String> options:qr.getOptionMap().entrySet()) {
	            				 if(!optionCount.containsKey(options.getValue())){
	            					 optionCount.put(options.getValue(),0l );
	            				 }	    	            			 
	            				 }
	            			 unAidsSurveyIndicator.setOptionWiseCount(optionCount);	   
	            			 unAidsSurveyIndicator.setNumerator(qr.getOptionWeightageMap().get(qr.getResponse().getValue().get(0)));
	            			 surveyIndicator=new ArrayList<>();
	            			 surveyIndicator.add(unAidsSurveyIndicator);
	            			 questionIndicator.put(qr.getQuestionIndicator(),surveyIndicator);   
	            			 }
	            	 }
	            	 }
	             
	             }
	           response.setQuestionIndicator(questionIndicator);
	             return response;
	             }
			catch (BaseException e) {
				logger.error(e);
				throw e;

			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
		}

		public String editCaseSetForSurvey(EditCaseSetSurveyRequest editCaseSetSurveyRequest, UserDTO userDTO) {
			// TODO Auto-generated method stub
			try {
				if (caseSetSurveyRepository.existsById(editCaseSetSurveyRequest.getId())) {
					
					CaseSetSurvey caseSetSurvey = caseSetSurveyRepository.findById(editCaseSetSurveyRequest.getId()).get();
					
					// calculating old score 
					Map<String, Map<String,Integer>> indicatorCountTemp=new HashMap<>();
					Map<String, Map<String,Integer>> indicatorCountOld=getIndicatorWiseScore(caseSetSurvey,indicatorCountTemp);
					
					caseSetSurvey.setQuestionResponse(editCaseSetSurveyRequest.getQuestionResponse());
					
					caseSetSurvey.setLastModifiedDate(new Date());
					
					caseSetSurvey.setIsEditted(Boolean.TRUE);
					
					caseSetSurveyRepository.save(caseSetSurvey);
					
					// calculating new score
					Map<String, Map<String,Integer>> indicatorCountTemp2=new HashMap<>();
					Map<String, Map<String,Integer>> indicatorCountNew=getIndicatorWiseScore(caseSetSurvey,indicatorCountTemp2);
					
					String nearmeName=null;
					UserRegistrationInfo userRegInfo=userRegistrationInfoRepository.findByCommunityIdAndUserId(editCaseSetSurveyRequest.getCommunityId(),editCaseSetSurveyRequest.getUserId());
					for(RegistrationInfo qr:userRegInfo.getRegistrationInfoList().getRegistrationInfo()) {
						if(qr.getName().equalsIgnoreCase("Name and address of the center")) {
							 nearmeName=qr.getResponse().get(0);
						}
					}
					List<Long> surveyIds=new ArrayList<>();
					surveyIds.add(editCaseSetSurveyRequest.getSurveyId());
					
					// changing data in master facility linking
					MasterFacilitySurveyLinking facilityDetails=masterFacilitySurveyLinkingRepository.findBySurveyIdInAndCommunityId(surveyIds, editCaseSetSurveyRequest.getCommunityId());
					
					
					for(NearmeWiseIndicator nearmeCasesCount :facilityDetails.getNearmeCaseCount()) {
						if(nearmeCasesCount.getNearmeName().equalsIgnoreCase(nearmeName)) {
						
				     nearmeCasesCount.setIndicatorCountFacilityWise(calculateIndicatorCount(nearmeCasesCount.getIndicatorCountFacilityWise(),indicatorCountOld,indicatorCountNew));
				     masterFacilitySurveyLinkingRepository.save(facilityDetails);					
						}
					}
					
					return "survey edited";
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
		
		
		private Map<String, Map<String,Integer>> calculateIndicatorCount(Map<String, Map<String,Integer>> facilityCount, Map<String, Map<String,Integer>> oldCount, Map<String, Map<String,Integer>> newCount){
			
			for(String key : facilityCount.keySet()) {
				if(oldCount.containsKey(key) && newCount.containsKey(key)){
					Map<String ,Integer> finalTemp = new HashMap<>();
					Map<String ,Integer> oldTemp = oldCount.get(key);	
					Map<String ,Integer> newTemp = newCount.get(key);	
					Map<String,Integer> facilityTemp = facilityCount.get(key);
					
					for(String facilitynum : facilityTemp.keySet()) {
						for(String numOld : oldTemp.keySet()) {
							for(String numNew : newTemp.keySet()) {
								finalTemp.put(Integer.toString(Integer.valueOf(facilitynum)-Integer.valueOf(numOld)+Integer.valueOf(numNew)),
										facilityTemp.get(facilitynum) - oldTemp.get(numOld) + newTemp.get(numNew));
								}
						}
					
					}
					
					facilityCount.put(key, finalTemp);	
					
				}
							
					}
			return facilityCount;

		}
		
		public FilterCriteriaBasedOnLocations setLocationBasedData(JSONArray geoLocationFilterData,String communityId) {
			FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
			List<String> countryData = new ArrayList<>();
			List<String> provinceData = new ArrayList<>();
			List<String> districtData = new ArrayList<>();
			try {
				if(geoLocationFilterData != null && geoLocationFilterData.size()>0){
					for (int i = 0; i < geoLocationFilterData.size(); i++) {
						JSONObject countryObject = geoLocationFilterData.getJSONObject(i);
						Set<String> keys = countryObject.keySet();
						for (String countryDataKeys : keys) {
							//countryData.add(masterCountryCommunitywiseRepository.findByCountrynameAndCommunityId(masterCcountryDataKeys);
							MasterCountryCommunitywise masterCountryCommunitywise  = masterCountryCommunitywiseRepository.findByCommunityIdAndCountryname(communityId,countryDataKeys);
							if(masterCountryCommunitywise != null && masterCountryCommunitywise.getCountryaliasname() !=null && masterCountryCommunitywise.getCountryaliasname().size()>0) {
								for(int j=0;j<masterCountryCommunitywise.getCountryaliasname().size();j++) {
									countryData.add(masterCountryCommunitywise.getCountryaliasname().getString(j));					
								}
							}
							else {
								countryData.add(countryDataKeys);
							}
							//
							JSONObject provinceObject = countryObject.getJSONObject(countryDataKeys);
							Set<String> provincekeys = provinceObject.keySet();
							for (String provinceDataKeys : provincekeys) {
								MasterProvinceCommunitywise masterProvinceCommunitywise = masterProvinceCommunitywiseRepository.findByCommunityIdAndProvincename(communityId,provinceDataKeys);
								if(masterProvinceCommunitywise != null && masterProvinceCommunitywise.getProvincealiasname() != null && masterProvinceCommunitywise.getProvincealiasname().size()>0) {
									for(int m=0;m<masterProvinceCommunitywise.getProvincealiasname().size();m++) {
										provinceData.add(masterProvinceCommunitywise.getProvincealiasname().getString(m));					
									}
								}
								else {
									provinceData.add(provinceDataKeys);
								}
								//provinceData.add(provinceDataKeys);
								JSONArray districtArray = provinceObject.getJSONArray(provinceDataKeys);
								for (int k = 0; k < districtArray.size(); k++) {
									MasterDistrictCommunitywise masterDistrictCommunitywise = masterDistrictCommunitywiseRepository.findByCommunityIdAndDistrictname(communityId,districtArray.getString(k));
									if(masterDistrictCommunitywise != null && masterDistrictCommunitywise.getDistrictaliasname() != null && masterDistrictCommunitywise.getDistrictaliasname().size()>0) {
										for(int n=0;n<masterDistrictCommunitywise.getDistrictaliasname().size();n++) {
											districtData.add(masterDistrictCommunitywise.getDistrictaliasname().getString(n));					
										}
									}
									else {
										districtData.add(districtArray.getString(k));
									}
									
								}
							}
						}
					}
					filterCriteriaBasedOnLocations.setCountry(countryData);
					filterCriteriaBasedOnLocations.setProvince(provinceData);	
					filterCriteriaBasedOnLocations.setDistrict(districtData);	
					return filterCriteriaBasedOnLocations;
				}
				else {
					return null;
				}
			} catch (BaseException e) {
				logger.error(e);
				throw e;

			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
		}
		
		public GlobalFilters globalFiltersAggregation(GlobalFilters globalFiltersAssignedForRole, GlobalFilters selectedGlobalFilters) {
			GlobalFilters globalFilters = new GlobalFilters();
			try {
				if(selectedGlobalFilters != null && globalFiltersAssignedForRole != null) {
					if(selectedGlobalFilters.getDateFilter() != null)  {
						globalFilters.setDateFilter(selectedGlobalFilters.getDateFilter());
					}
					else if(Objects.isNull(selectedGlobalFilters.getDateFilter())) {
						globalFilters.setDateFilter(globalFiltersAssignedForRole.getDateFilter() != null ? globalFiltersAssignedForRole.getDateFilter() : null);
					}
					if(selectedGlobalFilters.getRegistrationInfoFilter() != null){
						List<RegistrationInfoFilter> registrationInfoFilterList = getFilterRegistrationList(globalFiltersAssignedForRole,selectedGlobalFilters.getRegistrationInfoFilter());
						globalFilters.setRegistrationInfoFilter(registrationInfoFilterList);				
					}
					else if(Objects.isNull(selectedGlobalFilters.getRegistrationInfoFilter())) {
						globalFilters.setRegistrationInfoFilter(globalFiltersAssignedForRole.getRegistrationInfoFilter() != null ? globalFiltersAssignedForRole.getRegistrationInfoFilter() : null);
					}
					if(selectedGlobalFilters.getServiceFilters() != null){
						globalFilters.setServiceFilters(selectedGlobalFilters.getServiceFilters());				
					}
					else if(Objects.isNull(selectedGlobalFilters.getServiceFilters())) {
						globalFilters.setServiceFilters(globalFiltersAssignedForRole.getServiceFilters() != null ? globalFiltersAssignedForRole.getServiceFilters() : null);
					}
					if(selectedGlobalFilters.getSurveyFilters() != null){
						globalFilters.setSurveyFilters(selectedGlobalFilters.getSurveyFilters());				
					}
					else if(Objects.isNull(selectedGlobalFilters.getSurveyFilters())) {
						globalFilters.setSurveyFilters(globalFiltersAssignedForRole.getSurveyFilters() != null ? globalFiltersAssignedForRole.getSurveyFilters() : null);
					}
					if(selectedGlobalFilters.getCaseStatusFilter() != null){
						globalFilters.setCaseStatusFilter(selectedGlobalFilters.getCaseStatusFilter());				
					}
					else if(Objects.isNull(selectedGlobalFilters.getCaseStatusFilter())) {
						globalFilters.setCaseStatusFilter(globalFiltersAssignedForRole.getCaseStatusFilter() != null ? globalFiltersAssignedForRole.getCaseStatusFilter() : null);
					}
					if(selectedGlobalFilters.getNearmeFilters() != null){
						globalFilters.setNearmeFilters(selectedGlobalFilters.getNearmeFilters());				
					}
					else if(Objects.isNull(selectedGlobalFilters.getNearmeFilters())) {
						globalFilters.setNearmeFilters(globalFiltersAssignedForRole.getNearmeFilters() != null ? globalFiltersAssignedForRole.getNearmeFilters() : null);
					}
					if(selectedGlobalFilters.getLocationFilters() != null){
						globalFilters.setLocationFilters(selectedGlobalFilters.getLocationFilters());			
					}
					else if(Objects.isNull(selectedGlobalFilters.getLocationFilters())) {
						globalFilters.setLocationFilters(globalFiltersAssignedForRole.getLocationFilters() != null ? globalFiltersAssignedForRole.getLocationFilters() : null);
					}
					
				}
			} catch (Exception e) {
				e.printStackTrace();		
			}
			return globalFilters;
		}
		
		private List<RegistrationInfoFilter> getFilterRegistrationList(GlobalFilters globalFiltersAssignedForRole,
				List<RegistrationInfoFilter> selectedRegistrationInfoFilter) {
			List<RegistrationInfoFilter> mainRegistrationInfoList = new ArrayList<>();
			Set<String> globalFiltersAssignedForRoleQuestionIdsData = new HashSet<>();
			Set<String> selectedRegistrationInfoFilterForRoleQuestionIdsData = new HashSet<>();
			Set<Long> globalFiltersAssignedForRoleQuestionIds = new HashSet<>();
			Set<Long> selectedRegistrationInfoFilterForRoleQuestionIds = new HashSet<>();
			try {
				if (globalFiltersAssignedForRole != null && globalFiltersAssignedForRole.getRegistrationInfoFilter() != null && selectedRegistrationInfoFilter != null) {
					
					for(RegistrationInfoFilter registrationData : globalFiltersAssignedForRole.getRegistrationInfoFilter()) {
						globalFiltersAssignedForRoleQuestionIds.add(Long.valueOf(Integer.valueOf(registrationData.getQuestionId())));	
						globalFiltersAssignedForRoleQuestionIdsData.add(String.valueOf(Integer.valueOf(registrationData.getQuestionId())+"@#%"+registrationData.getOption()));		
					}
					for(RegistrationInfoFilter selectedRegistrationInfoFilterData : selectedRegistrationInfoFilter) {
						selectedRegistrationInfoFilterForRoleQuestionIds.add(Long.valueOf(Integer.valueOf(selectedRegistrationInfoFilterData.getQuestionId())));	
						selectedRegistrationInfoFilterForRoleQuestionIdsData.add(String.valueOf(Integer.valueOf(selectedRegistrationInfoFilterData.getQuestionId())+"@#%"+selectedRegistrationInfoFilterData.getOption()));		
					}
					
					if(globalFiltersAssignedForRoleQuestionIds.containsAll(selectedRegistrationInfoFilterForRoleQuestionIds)) {
						Set<String> getCommonData = getCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData,selectedRegistrationInfoFilterForRoleQuestionIdsData);
						Set<String> getUnCommonData = getUnCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData,selectedRegistrationInfoFilterForRoleQuestionIdsData);
						for (String commonElement : getCommonData) {
							RegistrationInfoFilter registrationInfoFilterData = new RegistrationInfoFilter();
							String[] elementArray = commonElement.split("@#%");			            
							registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
							registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
							mainRegistrationInfoList.add(registrationInfoFilterData);		        
						}
						for (String unCommonElement : getUnCommonData) {
							RegistrationInfoFilter registrationInfoFilterData = new RegistrationInfoFilter();
							String[] elementArray = unCommonElement.split("@#%");
							Boolean flagDataContains = checkData(selectedRegistrationInfoFilterForRoleQuestionIds,Integer.valueOf(String.valueOf(elementArray[0])));
							if(!flagDataContains) {
								registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
								registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
								mainRegistrationInfoList.add(registrationInfoFilterData);
							}
							if(selectedRegistrationInfoFilterForRoleQuestionIdsData.contains(unCommonElement)){
								registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
								registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
								mainRegistrationInfoList.add(registrationInfoFilterData);
							}
									        
						}
					}
					else{
						Set<String> getCommonData = getCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData,selectedRegistrationInfoFilterForRoleQuestionIdsData);
						Set<String> getUnCommonData = getUnCommonDataSet(globalFiltersAssignedForRoleQuestionIdsData,selectedRegistrationInfoFilterForRoleQuestionIdsData);
						for (String commonElement : getCommonData) {
							RegistrationInfoFilter registrationInfoFilterData = new RegistrationInfoFilter();
							String[] elementArray = commonElement.split("@#%");			            
							registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
							registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
							mainRegistrationInfoList.add(registrationInfoFilterData);		        
						}
						for (String unCommonElement : getUnCommonData) {
							RegistrationInfoFilter registrationInfoFilterData = new RegistrationInfoFilter();
							String[] elementArray = unCommonElement.split("@#%");			            
							registrationInfoFilterData.setQuestionId(Integer.valueOf(String.valueOf(elementArray[0])));
							registrationInfoFilterData.setOption(String.valueOf(elementArray[1]));
							mainRegistrationInfoList.add(registrationInfoFilterData);		        
						}
					}
				}
				//////System.out.println(mainRegistrationInfoList);
			} catch (Exception e) {
				e.printStackTrace();		
			}
			return mainRegistrationInfoList;
		}
		
		private Set<String> getUnCommonDataSet(Set<String> globalFiltersAssignedForRoleQuestionIdsData,
				Set<String> selectedRegistrationInfoFilterForRoleQuestionIdsData) {
			Set<String> unCommonDataSet = new HashSet<>();
			try {
				 for (String el: globalFiltersAssignedForRoleQuestionIdsData) {
				      if (!selectedRegistrationInfoFilterForRoleQuestionIdsData.contains(el)) {
				    	  unCommonDataSet.add(el);
				      }
				    }
				    for (String el: selectedRegistrationInfoFilterForRoleQuestionIdsData) {
				      if (!globalFiltersAssignedForRoleQuestionIdsData.contains(el)) {
				    	  unCommonDataSet.add(el);
				      }
				    }
			} catch (Exception e) {
				e.printStackTrace();;
			}
			return unCommonDataSet;
		}

		private Set<String> getCommonDataSet(Set<String> globalFiltersAssignedForRoleQuestionIdsData,
				Set<String> selectedRegistrationInfoFilterForRoleQuestionIdsData) {
			Set<String> commonDataSet = new HashSet<>();
			try {
				
				for (String el: globalFiltersAssignedForRoleQuestionIdsData) {
					      if (selectedRegistrationInfoFilterForRoleQuestionIdsData.contains(el)) {
					    	  commonDataSet.add(el);
					      }
					    }
					    for (String el: selectedRegistrationInfoFilterForRoleQuestionIdsData) {
					      if (globalFiltersAssignedForRoleQuestionIdsData.contains(el)) {
					    	  commonDataSet.add(el);
					      }
					    }
				} catch (Exception e) {
					e.printStackTrace();
				}
				return commonDataSet;
			
		}
		
		private Boolean checkData(Set<Long> selectedRegistrationInfoFilterForRoleQuestionIds, Integer questionId) {
			Boolean flag = Boolean.FALSE;		
			try {
				for(Long selectedQuestionId : selectedRegistrationInfoFilterForRoleQuestionIds) {
					if(Long.valueOf(String.valueOf(questionId)).equals(selectedQuestionId)){
						flag = Boolean.TRUE;				
					}
				}
			} catch (Exception e) {
				e.printStackTrace();;
			}
			return flag;
		}
		
		public List<CaseSetSurvey> getCaseSurveyListAfterRegistrationGlobalFilter(List<CaseSetSurvey> caseList,String communityId,Map.Entry<Long,List<String>> currentFilter){
			 List<CaseSetSurvey> casesAfterFilters = new ArrayList<>();
				for(CaseSetSurvey currentUser : caseList) {
					//////System.out.println(currentUser.getId());
					UserRegistrationInfo info = userRegistrationInfoRepository.findByUserIdAndCommunityId(currentUser.getUserId() , communityId);
					if(info !=null && info.getRegistrationInfoList() != null && info.getRegistrationInfoList().getRegistrationInfo() != null) {
						for(RegistrationInfo currentInfo : info.getRegistrationInfoList().getRegistrationInfo() ) {
								//////System.out.println(info.getId());
								
								for(String currentOption : currentFilter.getValue()) {
									
							if((long)currentInfo.getQuestionId() == (long)currentFilter.getKey() ){
								if((!currentInfo.getOptionMap().isEmpty() && currentInfo.getResponse()!=null && !currentInfo.getResponse().isEmpty() && currentInfo.getResponse().get(0)!=null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0)))!=null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0))).equalsIgnoreCase(currentOption)) 
									 || (currentInfo.getDependentQuestionsList()!=null && !currentInfo.getDependentQuestionsList().isEmpty() && caseSetServiceImpl.containsDependentResponse(currentInfo.getDependentQuestionsList(),currentOption))){
									if(!casesAfterFilters.contains(currentUser)) {
										casesAfterFilters.add(currentUser);
									}}
							
							}}
							
							
						}
					
					}
					}
				caseList = casesAfterFilters;
				
				 return caseList;
		}

		@Override
		public GetUNAIDSFacilityScoreDataResponse getUNAIDSFacilityScoreData(
				GetUNAIDSFacilityScoreDataRequest getUNAIDSFacilityScoreDataRequest, UserDTO userDTO) {
			try {
			GetUNAIDSFacilityScoreDataResponse response= new GetUNAIDSFacilityScoreDataResponse();
			Query query = new Query();
            Criteria criteria = new Criteria();
            List<Criteria> allCriteria = new ArrayList<>();
            allCriteria.add(Criteria.where("communityId").is(getUNAIDSFacilityScoreDataRequest.getCommunityId()));
            allCriteria.add(Criteria.where("isactive").is(1));
            if (null!=getUNAIDSFacilityScoreDataRequest.getState()) {
                allCriteria.add(Criteria.where("state").in(getUNAIDSFacilityScoreDataRequest.getState()));
            }
            if (null!=getUNAIDSFacilityScoreDataRequest.getDistrict()) {
                allCriteria.add(Criteria.where("district").in(getUNAIDSFacilityScoreDataRequest.getDistrict()));
            }
            criteria.andOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
            query.addCriteria(criteria);
            List<Nearme> nearmeList= mongoTemplate.find(query,Nearme.class);
            Map<String,Nearme> nearmeMap=new HashMap<String, Nearme>();
            for(Nearme nearme:nearmeList) {
            	nearmeMap.put(nearme.getName(), nearme);
            }
            List<MasterFacilitySurveyLinking> masterList=masterFacilitySurveyLinkingRepository.findAll();
            
          
            Map<String, Map<String,Integer>> indicatorCountDistrictWise=new HashMap<String, Map<String,Integer>>();
            List<NearmeWiseIndicator> nearmeWiseIndicatorList=new ArrayList<NearmeWiseIndicator>();
            for(MasterFacilitySurveyLinking master:masterList) {
            	nearmeWiseIndicatorList.addAll(master.getNearmeCaseCount());
            }
            
           if(getUNAIDSFacilityScoreDataRequest.getDistrict()==null) {   // to view state  wise(stateList response)
        	   List<StateWiseScoreCard> stateList=new ArrayList<StateWiseScoreCard>();
        		   for(NearmeWiseIndicator nearmeWiseIndicator:nearmeWiseIndicatorList) {
        			   Boolean check=Boolean.TRUE;
        			   if(nearmeMap.containsKey(nearmeWiseIndicator.getNearmeName()) && !stateList.isEmpty()){
        				 for(StateWiseScoreCard stateWise:stateList) {
        					   if(stateWise.getDistrict().equalsIgnoreCase(nearmeMap.get(nearmeWiseIndicator.getNearmeName()).getDistrict())){
        						   check=Boolean.FALSE;
        						   indicatorCountDistrictWise=stateWise.getIndicatorCountDistrictWise();
        						   for(String key : indicatorCountDistrictWise.keySet()) {
        								if(indicatorCountDistrictWise.containsKey(key) ){
        									Map<String ,Integer> finalTemp = new HashMap<>();
        									Map<String ,Integer> oldTemp = indicatorCountDistrictWise.get(key);	
        									Map<String ,Integer> newTemp = nearmeWiseIndicator.getIndicatorCountFacilityWise().get(key);	
        									
        									
        										for(String numOld : oldTemp.keySet()) {
        											for(String numNew : newTemp.keySet()) {
        												finalTemp.put(String.valueOf(Integer.valueOf(numOld)+Integer.valueOf(numNew)),
        														oldTemp.get(numOld) + newTemp.get(numNew));
        												}
        										}
        									
        									
        									
        										indicatorCountDistrictWise.put(key, finalTemp);	
        									
        								}
        											
        									}
        						   
        						   }        				
        					  
        				   }
        				 if(check) {
        					 StateWiseScoreCard stateWiseScore= new StateWiseScoreCard();
        					 stateWiseScore.setDistrict(nearmeMap.get(nearmeWiseIndicator.getNearmeName()).getDistrict());
        					 stateWiseScore.setIndicatorCountDistrictWise(nearmeWiseIndicator.getIndicatorCountFacilityWise());
        					 stateList.add(stateWiseScore);       					 
        				 }
        				
        			   }
        			   else if(nearmeMap.containsKey(nearmeWiseIndicator.getNearmeName())) {
        				   StateWiseScoreCard stateWiseScore= new StateWiseScoreCard();
      					 stateWiseScore.setDistrict(nearmeMap.get(nearmeWiseIndicator.getNearmeName()).getDistrict());
      					 stateWiseScore.setIndicatorCountDistrictWise(nearmeWiseIndicator.getIndicatorCountFacilityWise());
      					 stateList.add(stateWiseScore);       
        			   }
        		   } 
        		   response.setStateList(stateList);
           }
           else {
        	   // to view district score facilityTypewise
        	   List<DistrictWiseScoreCard> districtList=new ArrayList<DistrictWiseScoreCard>();
        	   for(NearmeWiseIndicator nearmeWiseIndicator:nearmeWiseIndicatorList) {
    			   Boolean check=Boolean.TRUE;
    			   if(nearmeMap.containsKey(nearmeWiseIndicator.getNearmeName()) && !districtList.isEmpty()){
    				 for(DistrictWiseScoreCard districtWise:districtList) {
    					   if(districtWise.getFacilityType().equalsIgnoreCase(nearmeMap.get(nearmeWiseIndicator.getNearmeName()).getType())){
    						   check=Boolean.FALSE;
    						   indicatorCountDistrictWise=districtWise.getIndicatorCountFacilityTypeWise();
    						   for(String key : indicatorCountDistrictWise.keySet()) {
    								if(indicatorCountDistrictWise.containsKey(key) ){
    									Map<String ,Integer> finalTemp = new HashMap<>();
    									Map<String ,Integer> oldTemp = indicatorCountDistrictWise.get(key);	
    									Map<String ,Integer> newTemp = nearmeWiseIndicator.getIndicatorCountFacilityWise().get(key);	
    									
    									
    										for(String numOld : oldTemp.keySet()) {
    											for(String numNew : newTemp.keySet()) {
    												finalTemp.put(String.valueOf(Integer.valueOf(numOld)+Integer.valueOf(numNew)),
    														oldTemp.get(numOld) + newTemp.get(numNew));
    												}
    										}
    									
    									
    									
    										indicatorCountDistrictWise.put(key, finalTemp);	
    									
    								}
    											
    									}
    						   
    						   }        				
    					  
    				   }
    				 if(check) {
    					 DistrictWiseScoreCard districtWiseScore= new DistrictWiseScoreCard();
    					 districtWiseScore.setFacilityType(nearmeMap.get(nearmeWiseIndicator.getNearmeName()).getType());
    					 districtWiseScore.setIndicatorCountFacilityTypeWise(nearmeWiseIndicator.getIndicatorCountFacilityWise());
    					 districtList.add(districtWiseScore);       					 
    				 }
    				
    			   }
    			   else if(nearmeMap.containsKey(nearmeWiseIndicator.getNearmeName())) {
    				   DistrictWiseScoreCard districtWiseScore= new DistrictWiseScoreCard();
    				   districtWiseScore.setFacilityType(nearmeMap.get(nearmeWiseIndicator.getNearmeName()).getType());;
    				   districtWiseScore.setIndicatorCountFacilityTypeWise(nearmeWiseIndicator.getIndicatorCountFacilityWise());
  					districtList.add(districtWiseScore);       
    			   }
    		   } 
        	   
        	   response.setDistrictList(districtList);
           }
			
			
			
			return response;
			
			
			}catch (BaseException e) {
				logger.error(e);
				throw e;

			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
		}

		@Override
		public String dataAggerationForSurveys(DataAggregationForSurveysRequest dataAggregationForSurveysRequest,
				UserDTO userDTO) {
			try {
				if(Objects.nonNull(dataAggregationForSurveysRequest.getCommunityId())) {
					
					caseSurveyAggeratedAsyncImpl.asyncDumpSurveyAggregated(dataAggregationForSurveysRequest);
					return "Data Migrated";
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
		public Map<String, String> surveyUploadExcel(String communityId, Long languageId,
				MultipartFile bulkUploadExcelFile, UserDTO userDTO) {
			logger.info("CaseSetServiceImpl - Inside bulkUploadUserServiceDataByExcel method");
			Map<String, String> responseJSON = new HashMap<String, String>();
			try {
				if(communityId != null && languageId != null && bulkUploadExcelFile.getOriginalFilename() != null && !bulkUploadExcelFile.isEmpty()) {
					String fileUploadPath = downloadBulkSurveysUploadPath;

					bulkUploadExcelFile.transferTo(new File(fileUploadPath + bulkUploadExcelFile.getOriginalFilename()));

					File uploadfileObj = new File(fileUploadPath + bulkUploadExcelFile.getOriginalFilename());

					logger.info(uploadfileObj.getPath());

					new PermissionConfig(uploadfileObj.getPath());

					FileInputStream fis = new FileInputStream(uploadfileObj);
					XSSFWorkbook workbook = null;
					if (bulkUploadExcelFile.getOriginalFilename().contains("xlsx") || bulkUploadExcelFile.getOriginalFilename().contains("xls"))
						workbook = new XSSFWorkbook(fis);

					Sheet sheet = workbook.getSheetAt(0);
					Iterator<Row> rowIterator = sheet.iterator();
					
					
					User user = new User();
					CaseSetSurvey caseSetSurvey = new CaseSetSurvey();
					QuestionResponse questionResponse= new QuestionResponse();
					LinkedList<QuestionResponse> questionResponseList = new LinkedList<>();
					Cell cell = null;
					Row row = null;
					
					MasterCommunityRole masterCommunityRole = communityRoleRepository
							.findByCommunityIdAndRoleNameAndMasterRoleType_RoleType(
									communityId, "GuestUser",
									"GuestUser");
					
					List<MasterSurvey> masterSurveyList = masterSurveyRepository.findByCommunityIdAndNameAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(communityId,"LaporTB",languageId);				
					
					Long surveyId = null;
					
					for(MasterSurvey masterSurveyData : masterSurveyList)
						surveyId = masterSurveyData.getSurveyId();
					
					List<SurveySection> surveySectionsList = surveySectionRepository.findByCommunityIdAndSurveyIdAndLanguageIdAndIsActiveIsTrue(communityId,surveyId, languageId);
					
					Long sectionId = null;
					
					for(SurveySection surveySection : surveySectionsList) {
						sectionId = surveySection.getSectionId();
					}
					
					if(surveyId != null && sectionId != null) {
						List<SurveySectionQuestions> surveySectionQuestionsList = surveySectionQuestionsRepository.findByCommunityIdAndLanguageIdAndSurveyIdAndSectionIdAndIsActiveTrue(communityId, languageId,surveyId,sectionId);
						Map<String,SurveySectionQuestions> surveySectionQuesData = new HashMap<>();
						Map<String,SurveyDependentQuestions> surveyDependentQuesData = new HashMap<>();
						
						for(SurveySectionQuestions surveySectionQues : surveySectionQuestionsList) {
							surveySectionQuesData.put(surveySectionQues.getQuestion(),surveySectionQues);
							if(surveySectionQues.getQuestion().equalsIgnoreCase("What you want to report")) {
								List<String> optionDetails = new LinkedList<>();
								for (Map.Entry<String,String> entry : surveySectionQues.getOptionMap().entrySet())
									optionDetails.add(entry.getKey());
								
								List<String> questionType = new LinkedList<>(); 
								questionType.add("checkbox");questionType.add("radio");	
								
								
								List<SurveyDependentQuestions> surveyDependentQuestionsList = surveyDependentQuestionsRepository.findByQuestionIdAndLanguageIdAndSelectedOptionInAndDependentSubQuestionIdAndTypeInAndIsActiveTrue(surveySectionQues.getSurveySectionQuestionId(), languageId,optionDetails,0L,questionType);
								for(SurveyDependentQuestions surveyDependentQuestions : surveyDependentQuestionsList) {
									surveyDependentQuesData.put(surveyDependentQuestions.getQuestion(), surveyDependentQuestions);
								}
							}
						}
						
						SurveyQuestionOptionResponseData surveyQuestionOptionResponseData = new SurveyQuestionOptionResponseData();
						List<SurveyQuestionOptionResponseData> surveyQuestionOptionResponseDataList = new LinkedList<>();
						while (rowIterator.hasNext()) {
							row = rowIterator.next();
							if (row.getRowNum() != 0) {
								user = new User();
								caseSetSurvey = new CaseSetSurvey();
								surveyQuestionOptionResponseDataList = new LinkedList<>();
								questionResponseList = new LinkedList<>();
								try {
									for (int cn = 0; cn < row.getLastCellNum(); cn++) {
										surveyQuestionOptionResponseData = new SurveyQuestionOptionResponseData();
										cell = row.getCell(cn, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
										cell.setCellType(CellType.STRING);
										switch (cn) {
										case 0:
											if (cell.toString().equalsIgnoreCase("")) {
												DeviceDetails deviceDetails = new DeviceDetails();
												deviceDetails.setSerialNumber(String.valueOf(UUID.randomUUID()));
												user.setId(SequenceGenerator.generateSequence(User.SEQUENCE_NAME));
												user.setDeviceDetails(deviceDetails);
												user.setCreatedDate(new Date());
												user.setLastModifiedDate(new Date());
												user.setCommunityId(communityId);
												user.setRoleId(masterCommunityRole.getId());
												user.setRoleType(masterCommunityRole.getMasterRoleType().getRoleType());
												user.setUserType(user.getRoleType());
												userServiceImpl.save(user);
												continue;
											} 
											break;
										case 1:
											break;
										case 2:
											break;
										case 3:
											break;
										case 4:
											break;
										case 5:
											break;
										case 6:
											break;
										case 7:
											break;
										case 8:
											break;
										case 9:
											break;
										case 10:
											break;
										case 11:
											break;
										case 12:
											break;
										case 13:
											if(!cell.toString().equalsIgnoreCase("")) {
												questionResponse = new QuestionResponse();
												if(surveySectionQuesData.containsKey("Gender")) {
													SurveySectionQuestions surveySectionQuestions = surveySectionQuesData.get("Gender");
													questionResponse.setId(surveySectionQuestions.getSurveySectionQuestionId());
													questionResponse.setTitle(surveySectionQuestions.getTitle() != null ? surveySectionQuestions.getTitle() : null);
													questionResponse.setQuestion(surveySectionQuestions.getQuestion() != null ? surveySectionQuestions.getQuestion() : null);
													questionResponse.setType(surveySectionQuestions.getType() != null ? surveySectionQuestions.getType() : null);
													questionResponse.setOptionMap(surveySectionQuestions.getOptionMap());
													questionResponse.setSurveySectionQuestionId(questionResponse.getId());
													String indexOfOptionMap = getSurveyQuestionIndex(questionResponse.getOptionMap(),cell.toString());
													Response response = new Response();
													JSONArray responseValue = new JSONArray();
													responseValue.add(indexOfOptionMap);
													response.setValue(responseValue);
													questionResponse.setResponse(response);											
												}
												questionResponseList.add(questionResponse);
											}
											break;
										case 14:
											break;
										case 15:
											break;
										case 16:
											break;
										case 17:
											break;
										case 18:
											if(!cell.toString().equalsIgnoreCase("")) {
												questionResponse = new QuestionResponse();
												if(surveySectionQuesData.containsKey("What you want to report")) {
													SurveySectionQuestions surveySectionQuestions = surveySectionQuesData.get("What you want to report");
													questionResponse.setId(surveySectionQuestions.getSurveySectionQuestionId());
													questionResponse.setTitle(surveySectionQuestions.getTitle() != null ? surveySectionQuestions.getTitle() : null);
													questionResponse.setQuestion(surveySectionQuestions.getQuestion() != null ? surveySectionQuestions.getQuestion() : null);
													questionResponse.setType(surveySectionQuestions.getType() != null ? surveySectionQuestions.getType() : null);
													questionResponse.setOptionMap(surveySectionQuestions.getOptionMap());
													questionResponse.setSurveySectionQuestionId(questionResponse.getId());
													String indexOfOptionMap = getSurveyQuestionIndex(questionResponse.getOptionMap(),cell.toString());
													Response response = new Response();
													JSONArray responseValue = new JSONArray();
													responseValue.add(indexOfOptionMap);
													response.setValue(responseValue);
													questionResponse.setResponse(response);											
												}
												questionResponseList.add(questionResponse);
																					
											}
											break;
										case 19:
											if(!cell.toString().equalsIgnoreCase("")) {
												questionResponse = new QuestionResponse();
												if(surveyDependentQuesData.containsKey("Your complaint")) {
													SurveyDependentQuestions surveyDependentQuestions = surveyDependentQuesData.get("Your complaint");
													questionResponse.setId(surveyDependentQuestions.getId());
													questionResponse.setTitle(surveyDependentQuestions.getTitle() != null ? surveyDependentQuestions.getTitle() : null);
													questionResponse.setQuestion(surveyDependentQuestions.getQuestion() != null ? surveyDependentQuestions.getQuestion() : null);
													questionResponse.setType(surveyDependentQuestions.getType() != null ? surveyDependentQuestions.getType() : null);
													questionResponse.setOptionMap(surveyDependentQuestions.getOptionMap());
													questionResponse.setSurveySectionQuestionId(surveyDependentQuestions.getQuestionId() != null ? surveyDependentQuestions.getQuestionId() : null);
													questionResponse.setReferenceSurveySectionQuestionId(surveyDependentQuestions.getQuestionId() != null ? surveyDependentQuestions.getQuestionId() : null);
													questionResponse.setReferenceSurveySectionSubQuestionId(surveyDependentQuestions.getSubQuestionId() != null ? surveyDependentQuestions.getSubQuestionId() : null);
													questionResponse.setReferenceSurveySectionDependentSubQuestionId(surveyDependentQuestions.getDependentSubQuestionId() != null ? surveyDependentQuestions.getDependentSubQuestionId() : null);
													String indexOfOptionMap = getSurveyQuestionIndex(questionResponse.getOptionMap(),cell.toString());
													Response response = new Response();
													JSONArray responseValue = new JSONArray();
													responseValue.add(indexOfOptionMap);
													response.setValue(responseValue);
													questionResponse.setResponse(response);											
												}
												questionResponseList.add(questionResponse);
																				
											}
											break;
										case 20:
											break;
										case 21:
											if(!cell.toString().equalsIgnoreCase("")) {
												questionResponse = new QuestionResponse();
												if(surveyDependentQuesData.containsKey("Where have you been stigmatized or discriminated")) {
													SurveyDependentQuestions surveyDependentQuestions = surveyDependentQuesData.get("Where have you been stigmatized or discriminated");
													questionResponse.setId(surveyDependentQuestions.getId());
													questionResponse.setTitle(surveyDependentQuestions.getTitle() != null ? surveyDependentQuestions.getTitle() : null);
													questionResponse.setQuestion(surveyDependentQuestions.getQuestion() != null ? surveyDependentQuestions.getQuestion() : null);
													questionResponse.setType(surveyDependentQuestions.getType() != null ? surveyDependentQuestions.getType() : null);
													questionResponse.setOptionMap(surveyDependentQuestions.getOptionMap());
													questionResponse.setSurveySectionQuestionId(surveyDependentQuestions.getQuestionId() != null ? surveyDependentQuestions.getQuestionId() : null);
													questionResponse.setReferenceSurveySectionQuestionId(surveyDependentQuestions.getQuestionId() != null ? surveyDependentQuestions.getQuestionId() : null);
													questionResponse.setReferenceSurveySectionSubQuestionId(surveyDependentQuestions.getSubQuestionId() != null ? surveyDependentQuestions.getSubQuestionId() : null);
													questionResponse.setReferenceSurveySectionDependentSubQuestionId(surveyDependentQuestions.getDependentSubQuestionId() != null ? surveyDependentQuestions.getDependentSubQuestionId() : null);
													String indexOfOptionMap = getSurveyQuestionIndex(questionResponse.getOptionMap(),cell.toString());
													Response response = new Response();
													JSONArray responseValue = new JSONArray();
													responseValue.add(indexOfOptionMap);
													response.setValue(responseValue);
													questionResponse.setResponse(response);											
												}
												questionResponseList.add(questionResponse);
											}
											break;
										
										}
										
									}
								} catch (Exception ex) {
									continue;
								}
								surveyQuestionOptionResponseData.setSurveyId(surveyId);	
								surveyQuestionOptionResponseData.setSectionId(sectionId);
								surveyQuestionOptionResponseData.setSurveyName(masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(communityId, surveyId, languageId).getName());
								surveyQuestionOptionResponseData.setQuestionResponseList(questionResponseList);
								surveyQuestionOptionResponseDataList.add(surveyQuestionOptionResponseData);
								
								for(SurveyQuestionOptionResponseData surveyQuestOptResData : surveyQuestionOptionResponseDataList) {
									caseSetSurvey.setId(SequenceGenerator.generateSequence(CaseSetSurvey.SEQUENCE_NAME));
									caseSetSurvey.setCommunityId(communityId);
									caseSetSurvey.setLanguageId(languageId);
									caseSetSurvey.setUserId(user.getId());
									caseSetSurvey.setSurveyId(surveyQuestOptResData.getSurveyId());
									caseSetSurvey.setSurveyName(surveyQuestOptResData.getSurveyName());
									caseSetSurvey.setSectionId(surveyQuestOptResData.getSectionId());
									caseSetSurvey.setSubmissionTypeId(1L);
									UserDetails userDetails = new UserDetails();
									userDetails.setSerialNumber(user.getDeviceDetails().getSerialNumber());
									caseSetSurvey.setUserDetails(userDetails);
									LinkedList<QuestionResponse> rearrangeQuestionResponsesList = rearrangeSurveyData(surveyQuestOptResData.getQuestionResponseList());
									caseSetSurvey.setQuestionResponse(rearrangeQuestionResponsesList);
									caseSetSurvey.setIsActive(true);
									caseSetSurvey.setCreatedDate(new Date());
									caseSetSurvey.setLastModifiedDate(new Date());
									caseSetSurveyRepository.save(caseSetSurvey);
								}
								
							}
												
						}
						responseJSON.put("success", "File Has Been Uploaded Successfully");
					}
					else {
						responseJSON.put("failure", "Survey Section Id Not Found");
					}
					
					}
				else {
					responseJSON.put("failure", ErrorMessages.INCORRECT_INPUT_PARAMETERS);
				}
			} catch (BaseException e) {
				logger.error(e);
				throw e;

			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
			return responseJSON;
		}
		
		
		private String getSurveyQuestionIndex(Map<String, String> optionMap, String responseData) {
			String responseIndex= null;
			try {
				for(Entry<String, String> entry: optionMap.entrySet()) {
					if(entry.getValue().equalsIgnoreCase(responseData)) {
						responseIndex = String.valueOf(entry.getKey());
				        break;
				      }
				    }
			} catch (Exception e) {
				e.printStackTrace();			
			}
			return responseIndex;
		}
		
		private LinkedList<QuestionResponse> rearrangeSurveyData(LinkedList<QuestionResponse> questionResponseList) {
			LinkedList<QuestionResponse> responseList = new LinkedList<>();
			try {
				for (QuestionResponse question : questionResponseList) {

					if (!responseList.isEmpty()) {

						if (question.getReferenceSurveySectionQuestionId() != null) {

							int index = 0;

							for (QuestionResponse questionRes : responseList) {

								if (questionRes.getId().equals(question.getReferenceSurveySectionQuestionId())) {

									if (question.getReferenceSurveySectionDependentSubQuestionId() != null && question.getReferenceSurveySectionDependentSubQuestionId() != 0L) {

										questionRes = rearrangeData(questionRes, question);

									} else {
										List<QuestionResponse> getdepQ = new ArrayList<>();
										if (questionRes.getDependentQuestionResponse() != null) {
											getdepQ = questionRes.getDependentQuestionResponse();
										}
										getdepQ.add(question);
										questionRes.setDependentQuestionResponse(getdepQ);
									}

									responseList.set(index, questionRes);

								}
								index++;
							}

						} else {
							responseList.add(question);
						}

					} else {
						responseList.add(question);
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			return responseList;
		}

		
		QuestionResponse rearrangeData(QuestionResponse questionRes, QuestionResponse question) {
			List<QuestionResponse> depQList = questionRes.getDependentQuestionResponse();
			int i = 0;
			for (QuestionResponse depQ : depQList) {
				if (depQ.getReferenceSurveySectionSubQuestionId().equals(question.getReferenceSurveySectionDependentSubQuestionId())) {
					List<QuestionResponse> getdepQ = new ArrayList<>();
					if (depQ.getDependentQuestionResponse() != null) {
						getdepQ = depQ.getDependentQuestionResponse();
					}
					getdepQ.add(question);
					depQ.setDependentQuestionResponse(getdepQ);
				} else {
					depQ = rearrangeData(depQ, question);
				}
				depQList.set(i, depQ);
				i++;
			}
			questionRes.setDependentQuestionResponse(depQList);
			return questionRes;
		}

		@Override
		public GetSurveyQuestionsDataGenderWiseResponse getSurveyQuestionsDataGenderWise(
				GetSurveyQuestionsDataGenderWiseRequest getSurveyQuestionsDataGenderWiseRequest, UserDTO userDTO) {

              try {
            	  if(getSurveyQuestionsDataGenderWiseRequest.getCommunityId()!=null && getSurveyQuestionsDataGenderWiseRequest.getLanguageId()!=null) {
            		  
            		  List<SurveySection> survey = surveySectionRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(getSurveyQuestionsDataGenderWiseRequest.getCommunityId(),  getSurveyQuestionsDataGenderWiseRequest.getLanguageId());
            		  
            		  if(survey.size()>1) {
            			  throw new Exception(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
            		  }
            		  
            		  Long surveyId = survey.get(0).getSurveyId();
            		  Long sectionId = survey.get(0).getSectionId();
            		  
            		  GetSurveyQuestionsDataGenderWiseResponse response = new GetSurveyQuestionsDataGenderWiseResponse();
            		  HashMap<String,HashMap<String,Integer>> responseMap = new HashMap<String,HashMap<String,Integer>> ();
            		  HashMap<String,Integer> genderMap = new HashMap<String,Integer>();
            		  
            		  List<SurveySectionQuestions> questionsList = surveySectionQuestionsRepository.findByCommunityIdAndSurveyIdAndSectionIdAndLanguageIdAndIsActiveTrue(getSurveyQuestionsDataGenderWiseRequest.getCommunityId(), surveyId, sectionId, getSurveyQuestionsDataGenderWiseRequest.getLanguageId()) ;
            		  Long GenderquestionId =0l;
            		  Long surveyQuestionId =0l;
            		  for(SurveySectionQuestions question : questionsList) {
            			  
            			  if(question.getTitle().equalsIgnoreCase("Gender")){
            				  GenderquestionId = question.getSurveySectionQuestionId();
            			  };
            			  
            			  if(question.getTitle().equalsIgnoreCase("What you want to report")){
            				  surveyQuestionId = question.getSurveySectionQuestionId();
            			  }
            		  }
            		  
            		  SurveySectionQuestions GenderQuestion = surveySectionQuestionsRepository.findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdAndLanguageIdAndIsActiveTrue(getSurveyQuestionsDataGenderWiseRequest.getCommunityId(), surveyId, sectionId,GenderquestionId, getSurveyQuestionsDataGenderWiseRequest.getLanguageId());
            		  Map<String,String> genderOptionMap = GenderQuestion.getOptionMap();
            		  
            		  for(String value : genderOptionMap.values()) {
            			  genderMap.put(value, 0);
            		  }
            		  
            		  SurveySectionQuestions SurveyQuestion = surveySectionQuestionsRepository.findByCommunityIdAndSurveyIdAndSectionIdAndSurveySectionQuestionIdAndLanguageIdAndIsActiveTrue(getSurveyQuestionsDataGenderWiseRequest.getCommunityId(), surveyId, sectionId,surveyQuestionId, getSurveyQuestionsDataGenderWiseRequest.getLanguageId());
            		  Map<String,String> surveyOptionMap = SurveyQuestion.getOptionMap();
            		  
            		  for(String value : surveyOptionMap.values()) {
            			  responseMap.put(value, genderMap);
            		  }
            		  
            		  List<CaseSetSurvey> surveyList = caseSetSurveyRepository.findByCommunityIdAndSurveyIdAndSectionIdAndIsActiveTrue(getSurveyQuestionsDataGenderWiseRequest.getCommunityId(), surveyId, sectionId);
            		  
            		  for(CaseSetSurvey caseSurvey : surveyList) {
            			  String genderResponse = "";
            			  String surveyResponse = "";
            			  List<Long> questionIds = new ArrayList();
            			  for(QuestionResponse currentQuestion : caseSurvey.getQuestionResponse()) {
            				  if(currentQuestion.getId()!=null && (long)currentQuestion.getId() == (long) GenderquestionId) {
            					  genderResponse = currentQuestion.getResponse().getValue().get(0).toString();
            					  }
            				  
            				  if(currentQuestion.getId()!=null && (long)currentQuestion.getId() ==(long)  surveyQuestionId) {
            					  surveyResponse = currentQuestion.getResponse().getValue().get(0).toString();
            					  }
            		  }
            			  if(responseMap.containsKey(surveyOptionMap.get(surveyResponse)) && surveyResponse!="" && genderResponse!="" ) {
            				  HashMap<String,Integer> internalGenderMap = new HashMap<>();
            				  internalGenderMap = responseMap.get(surveyOptionMap.get(surveyResponse));
            				  HashMap<String,Integer> temp = new HashMap<>();
            				  temp.putAll(internalGenderMap);
            				  temp.put(genderOptionMap.get(genderResponse),internalGenderMap.get(genderOptionMap.get(genderResponse))+1);
            				  responseMap.put(surveyOptionMap.get(surveyResponse),temp);
            			  }
            			  
            			  }
            		  
            		  response.setData(responseMap);
            		  
            		  return response;
            	  }
            	  else{
            		  throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
            	  }
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
			
		}

		@Override
		public GetSurveyIndicatorDataWithGlobalFiltersResponse getSurveyIndicatorDataWithGlobalFilters(
				GetSurveyIndicatorDataWithGlobalFiltersRequest getSurveyIndicatorDataWithGlobalFiltersRequest,
				UserDTO userDTO) {
			try {
				if(getSurveyIndicatorDataWithGlobalFiltersRequest.getCommunityId() != null && 
						getSurveyIndicatorDataWithGlobalFiltersRequest.getSurveyId() !=null && getSurveyIndicatorDataWithGlobalFiltersRequest.getQuestionIdOptionMapSurveyWiseList() != null && 
								getSurveyIndicatorDataWithGlobalFiltersRequest.getQuestionIdOptionMapSurveyWiseList().size()>0) {
					GetSurveyIndicatorDataWithGlobalFiltersResponse getSurveyIndicatorDataWithGlobalFiltersResponse = new GetSurveyIndicatorDataWithGlobalFiltersResponse();
					List<QuestionIdOptionMapSurveyWise> questionIdOptionMapSurveyWiseList = new ArrayList<>();
					QuestionIdOptionMapSurveyWise questionIdOptionMapSurveyWiseData = new QuestionIdOptionMapSurveyWise(); 
					for(QuestionIdOptionMapSurveyWise questionIdOptionMapSurveyWise : getSurveyIndicatorDataWithGlobalFiltersRequest.getQuestionIdOptionMapSurveyWiseList()) {
						if(questionIdOptionMapSurveyWise.getQuestionIds() != null && questionIdOptionMapSurveyWise.getQuestionIds().size()>0
								&& questionIdOptionMapSurveyWise.getOptionMap() != null && questionIdOptionMapSurveyWise.getOptionMap().size()>0) {
							questionIdOptionMapSurveyWiseData = new QuestionIdOptionMapSurveyWise();
							List<String> optionWiseData = new LinkedList<>();
							List<Integer> optionWiseCountData = new LinkedList<>();
							for(String selectedOption:questionIdOptionMapSurveyWise.getOptionMap()) {
								optionWiseData.add(selectedOption);
								Query query = new Query(Criteria.where("communityId").is(getSurveyIndicatorDataWithGlobalFiltersRequest.getCommunityId()))
				                        .addCriteria(Criteria.where("isActive").is(true))
				                        .addCriteria(Criteria.where("surveyId").is(getSurveyIndicatorDataWithGlobalFiltersRequest.getSurveyId()))
				                        .addCriteria(Criteria.where("surveyQuestionsList").elemMatch(Criteria.where("questionId").in(questionIdOptionMapSurveyWise.getQuestionIds())
				                        		.and("response").in(selectedOption)));
								query.fields().exclude("surveyQuestionsList").exclude("userAggregatedData");
								optionWiseCountData.add( (int) mongoTemplate.count(query, SurveyAggregatedData.class));
							}
							questionIdOptionMapSurveyWiseData.setOptionMap(optionWiseData);
							questionIdOptionMapSurveyWiseData.setQuestionIds(questionIdOptionMapSurveyWise.getQuestionIds());
							questionIdOptionMapSurveyWiseData.setSelectedOptionCount(optionWiseCountData);
							questionIdOptionMapSurveyWiseList.add(questionIdOptionMapSurveyWiseData);
						}
					}
					getSurveyIndicatorDataWithGlobalFiltersResponse.setQuestionIdOptionMapSurveyWiseList(questionIdOptionMapSurveyWiseList);
					getSurveyIndicatorDataWithGlobalFiltersResponse.setCommunityId(getSurveyIndicatorDataWithGlobalFiltersRequest.getCommunityId());				
					getSurveyIndicatorDataWithGlobalFiltersResponse.setSurveyId(getSurveyIndicatorDataWithGlobalFiltersRequest.getSurveyId());
					return getSurveyIndicatorDataWithGlobalFiltersResponse;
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
		public List<GetTreatmentAdherenceSurveyDataResponse> getTreatmentAdherenceSurveyData(
				GetTreatmentAdherenceSurveyDataResponseRequest getTreatmentAdherenceSurveyDataResponseRequest,
				UserDTO userDTO) {
			
			try {
				if(getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId()!=null && getTreatmentAdherenceSurveyDataResponseRequest.getLanguageId()!=null
						&& getTreatmentAdherenceSurveyDataResponseRequest.getSurveyId()!=null) {
					
					//Role based access
					if(getTreatmentAdherenceSurveyDataResponseRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId(),getTreatmentAdherenceSurveyDataResponseRequest.getRoleId()) && getTreatmentAdherenceSurveyDataResponseRequest.getIsDefaultFilters()){
						GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getTreatmentAdherenceSurveyDataResponseRequest.getRoleId(),getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId());
						FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
						if(globalFilters.getGeoLocationFilter() != null) {
							JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
							if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
								filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId());
								if(filterCriteriaBasedOnLocations != null) {
									globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);				
								}
								else {
									globalFilters.setLocationFilters(null);
								}
							}
						}
						getTreatmentAdherenceSurveyDataResponseRequest.setGlobalFilters(globalFilters);   
					}
					if(getTreatmentAdherenceSurveyDataResponseRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId(),getTreatmentAdherenceSurveyDataResponseRequest.getRoleId()) && !getTreatmentAdherenceSurveyDataResponseRequest.getIsDefaultFilters()) {
						GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(getTreatmentAdherenceSurveyDataResponseRequest.getRoleId(),getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId());
						GlobalFilters aggregatedGlobalFilter = globalFiltersAggregation(globalFilters,getTreatmentAdherenceSurveyDataResponseRequest.getGlobalFilters());
						

						getTreatmentAdherenceSurveyDataResponseRequest.setGlobalFilters(aggregatedGlobalFilter);   
					}
					
					List<GetTreatmentAdherenceSurveyDataResponse> finalresponse = new ArrayList<>();
					List<CaseSetSurvey> surveyList = new ArrayList<>();
					
					Date today = new Date();
					
					 Calendar cal = Calendar.getInstance();
				        cal.add(Calendar.DATE, -15);
				        Date beforeDate = cal.getTime();  
				        
				        ////System.out.println(today);
				        ////System.out.println(today.getDate());	
				        ////System.out.println(beforeDate);	
				        
					if(getTreatmentAdherenceSurveyDataResponseRequest.getIs15days()){
						
						surveyList = caseSetSurveyRepository.findByCommunityIdAndSurveyIdAndIsActiveTrueAndCreatedDateBetween(getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId(), getTreatmentAdherenceSurveyDataResponseRequest.getSurveyId(),
							                                                                                               beforeDate,today);
					}
					else {
					surveyList = caseSetSurveyRepository.findByCommunityIdAndSurveyIdAndIsActiveTrue(getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId(), getTreatmentAdherenceSurveyDataResponseRequest.getSurveyId());
						
					}
					
					if(getTreatmentAdherenceSurveyDataResponseRequest.getGlobalFilters() != null) {
						surveyList = getCaseSetSurveyListAfterGlobalFilters(surveyList,getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId(),getTreatmentAdherenceSurveyDataResponseRequest.getGlobalFilters());}
					
					
					HashSet<Long> userIds = new HashSet<>();
					
					for(CaseSetSurvey survey: surveyList) {
						userIds.add(survey.getUserId());
						}
					
					Query  query = new Query(Criteria.where("communityId").is(getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId()))
							.addCriteria(Criteria.where("isActive").is(true))
							.addCriteria(Criteria.where("_id").nin(userIds))
					        .addCriteria(Criteria.where("roleType").in(Constants.APPLICANT_GUESTUSER_TYPE));
				//	query.fields().include("_id");
					List<User> allUsersList = mongoTemplate.find(query,User.class);
					Map<Long,String> userCommunicationDetailsMapping=new HashMap<>();
					
					Map<Long,List<String>> options  = new HashMap<>();
					if(getTreatmentAdherenceSurveyDataResponseRequest.getGlobalFilters()!=null && getTreatmentAdherenceSurveyDataResponseRequest.getGlobalFilters().getRegistrationInfoFilter() != null) {
						for(RegistrationInfoFilter currentFilter : getTreatmentAdherenceSurveyDataResponseRequest.getGlobalFilters().getRegistrationInfoFilter()) {
							if(options.containsKey((long)currentFilter.getQuestionId())){
								List<String> optionMap = options.get((long)currentFilter.getQuestionId());
								optionMap.add(currentFilter.getOption());
								options.put((long)currentFilter.getQuestionId(), optionMap);
								}
							
							else {
								List<String> optionMap = new ArrayList<>();
								optionMap.add(currentFilter.getOption());
								options.put((long)currentFilter.getQuestionId(), optionMap);
							}
									}
						
						for(Map.Entry<Long, List<String>> currentFilter : options.entrySet()) {
							List<User> usersAfterRegistrationFilters = new ArrayList<User>();
							usersAfterRegistrationFilters = userServiecImplHelper.getUserListAfterRegistrationGlobalFilter(allUsersList,getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId(),currentFilter);
							allUsersList = usersAfterRegistrationFilters;
							
						}
					}
					
					for(User userId:allUsersList)
					{
						userIds.add(userId.getId());
						if(userId.getCommunicationDetails()!=null && userId.getCommunicationDetails().getFcmId()!=null) {
							userCommunicationDetailsMapping.put(userId.getId(), userId.getCommunicationDetails().getFcmId());	}
					}
					RegistrationQuestions question=new RegistrationQuestions();
					if(getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId().equalsIgnoreCase("0af5b9b6bd80899082419998cb3bf18b")) {
					 question=registrationQuestionsRepository.findByCommunityIdAndQuestionIdAndLanguageId(getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId(), 323L,(long) getTreatmentAdherenceSurveyDataResponseRequest.getLanguageId());
					
					
					}
							for(Long userId : userIds) {
						GetTreatmentAdherenceSurveyDataResponse response = new GetTreatmentAdherenceSurveyDataResponse();
						response.setUserId(userId);
						if(getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId().equalsIgnoreCase("0af5b9b6bd80899082419998cb3bf18b")) {
							
							Map<Integer,String> optionMap = question.getOptionMap();	
						UserRegistrationInfo info = userRegistrationInfoRepository.findByCommunityIdAndUserId(getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId(),userId);
						if(info!=null && info.getRegistrationInfoList()!=null && info.getRegistrationInfoList().getRegistrationInfo()!=null) {
							for(RegistrationInfo currentInfo : info.getRegistrationInfoList().getRegistrationInfo()) {
								if(currentInfo!=null && currentInfo.getResponse()!=null && !currentInfo.getResponse().isEmpty() && currentInfo.getQuestionId() == 323L && currentInfo.getResponse().get(0)!=null) {
									response.setDistrict(optionMap.get(Integer.parseInt(currentInfo.getResponse().get(0))));
									
									if(currentInfo.getDependentQuestionsList()!=null && !currentInfo.getDependentQuestionsList().isEmpty() && currentInfo.getDependentQuestionsList().get(0)!=null && currentInfo.getDependentQuestionsList().get(0)!=null && currentInfo.getDependentQuestionsList().get(0).getOptionMap()!=null){
										RegistrationDependentQuestions 	dependantQuestion = registrationDependentQuestionsRepository.findByQuestionIdAndSubQuestionIdAndLanguageId(323L, (long)currentInfo.getDependentQuestionsList().get(0).getQuestionId(), (long) getTreatmentAdherenceSurveyDataResponseRequest.getLanguageId());
										response.setRHC(dependantQuestion.getOptionMap().get(Integer.parseInt(currentInfo.getDependentQuestionsList().get(0).getResponse().get(0))));	
										
									}
								}
						}
					}
				}
						if(getTreatmentAdherenceSurveyDataResponseRequest.getIs15days()){
							
							surveyList = caseSetSurveyRepository.findByCommunityIdAndSurveyIdAndUserIdAndIsActiveTrueAndCreatedDateBetween(getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId(), getTreatmentAdherenceSurveyDataResponseRequest.getSurveyId(),userId,
								                                                                                               beforeDate,today);
						}
						else {
						surveyList = caseSetSurveyRepository.findByCommunityIdAndSurveyIdAndUserIdAndIsActiveTrue(getTreatmentAdherenceSurveyDataResponseRequest.getCommunityId(), getTreatmentAdherenceSurveyDataResponseRequest.getSurveyId(),userId);
							
						}
						
						
						HashMap<Date,String> currentmap = new HashMap<>();
						for(CaseSetSurvey currentSurvey : surveyList) {
							if(currentSurvey.getQuestionResponse()!=null && currentSurvey.getQuestionResponse().get(0)!=null && currentSurvey.getQuestionResponse().get(0).getId()!=null){
								SurveySectionQuestions surveyQuestion = surveySectionQuestionsRepository.findBySurveySectionQuestionIdAndLanguageId(currentSurvey.getQuestionResponse().get(0).getId(), (long) getTreatmentAdherenceSurveyDataResponseRequest.getLanguageId());	
								
								currentmap.put(currentSurvey.getCreatedDate(),surveyQuestion.getOptionMap().get(currentSurvey.getQuestionResponse().get(0).getResponse().getValue().get(0)));				}
						}
						response.setFcmId(userCommunicationDetailsMapping.get(userId));
						response.setDatewiseData(currentmap);
						finalresponse.add(response)	;
						
							} return finalresponse;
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
		public GetTreatmentAdherenceTrendChartDataResponse getTreatmentAdherenceTrendChartData(
				GetTreatmentAdherenceTrendChartDataRequest getTreatmentAdherenceTrendChartDataRequest,
				UserDTO userDTO) {
			
			try {
				
				if(getTreatmentAdherenceTrendChartDataRequest.getCommunityId()!=null && getTreatmentAdherenceTrendChartDataRequest.getSurveyId()!=null && getTreatmentAdherenceTrendChartDataRequest.getStartDate()!=null 
						&& getTreatmentAdherenceTrendChartDataRequest.getEndDate()!=null) {
					
					GetTreatmentAdherenceTrendChartDataResponse dataResponse = new GetTreatmentAdherenceTrendChartDataResponse();
					
					SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
					Date startDate = formatter.parse(formatter.format(getTreatmentAdherenceTrendChartDataRequest.getStartDate()));
					Date endDate = formatter.parse(formatter.format(getTreatmentAdherenceTrendChartDataRequest.getEndDate()));
					
					Calendar calendarDate = new GregorianCalendar();
					calendarDate.setTime(endDate);
					calendarDate.add(Calendar.DATE, 1);
				    Date endDateToGetSurveyList = calendarDate.getTime();
					
					List<CaseSetSurvey> surveyList = caseSetSurveyRepository.findByCommunityIdAndSurveyIdAndIsActiveTrueAndCreatedDateBetweenOrderByCreatedDate(getTreatmentAdherenceTrendChartDataRequest.getCommunityId(), getTreatmentAdherenceTrendChartDataRequest.getSurveyId(),
							getTreatmentAdherenceTrendChartDataRequest.getStartDate(),endDateToGetSurveyList);
					
					LinkedHashMap<String,Map<String,Integer>> finalresponse = new LinkedHashMap<>();
					
					Map<String,Integer> response = new HashMap<>();
					
					Map<String,Integer> usersNotAnswered= new HashMap<>();
					
					response.put("Yes", 0);
					response.put("No", 0);
					
					List<Date> listOfDates = getDaysBetweenDates(startDate,endDate);
					
					for(Date date : listOfDates ){
						finalresponse.put(date.toString(),response);
					//	////System.out.println(date.toString());
						Date upperlimit = new Date();
						Calendar calendar = new GregorianCalendar();
					    calendar.setTime(date);
					    calendar.add(Calendar.DATE, 1);
					    upperlimit = calendar.getTime();
					    
					    List<User> userList = userRepository.findByCommunityIdAndIsActiveIsTrueAndCreatedDateLessThanAndRoleTypeIn(getTreatmentAdherenceTrendChartDataRequest.getCommunityId(), upperlimit,Constants.APPLICANT_ROLE_LIST);
					    usersNotAnswered.put(date.toString(),userList.size());
					    response.put("Not Answered", userList.size());

					    
					}
					
					for(CaseSetSurvey survey : surveyList) {
						
						Date surveyDate = formatter.parse(formatter.format(survey.getCreatedDate()));
						
						Map<String,Integer> temp = new HashMap<>();
						
					//	////System.out.println(surveyDate.toString() + " " + survey.getId());
						temp = finalresponse.get(surveyDate.toString());
						
						Map<String,Integer> temp1 = new HashMap<>();
						
						if(survey.getQuestionResponse()!=null && survey.getQuestionResponse().get(0)!=null && survey.getQuestionResponse().get(0).getResponse()!=null
								&& 	survey.getQuestionResponse().get(0).getResponse().getValue().get(0)	!=null) {
							String ans = (String) survey.getQuestionResponse().get(0).getResponse().getValue().get(0);
							
							if(ans.equalsIgnoreCase("option_1")){
								
								int count = temp.get("Yes") +1;
								
								temp1.put("Yes", count);
								temp1.put("No", temp.get("No"));		
								temp1.put("Not Answered",usersNotAnswered.get(surveyDate.toString())-(temp.get("Yes") + temp1.get("No")+1));
								finalresponse.put(surveyDate.toString(),temp1);
								
							}
							
							else {
                                int count = temp.get("No") +1;
								
								temp1.put("No", count);
								temp1.put("Yes", temp.get("Yes"));	
								temp1.put("Not Answered",usersNotAnswered.get(surveyDate.toString())-(temp.get("Yes") + temp1.get("No")+1));							
								finalresponse.put(surveyDate.toString(),temp1);
							}
						}
					
				}
					dataResponse.setResponse(finalresponse)	;
					return dataResponse;
				}
				throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
				
				}catch (BaseException e) {
				
				logger.error(e);
				throw e;

			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
			
			
		}
		
		
		public List<Date> getDaysBetweenDates(Date startdate, Date enddate)
		{
		    List<Date> dates = new ArrayList<>();
		    Calendar calendar = new GregorianCalendar();
		    calendar.setTime(startdate);

		    while (calendar.getTime().before(enddate))
		    {
		        Date result = calendar.getTime();
		        dates.add(result);
		        calendar.add(Calendar.DATE, 1);
		    }
		    
		    Date last = calendar.getTime();
		    dates.add(last);
		    return dates;
		}
		
		private List<Long> getCasesSurveyIds(List<CaseSetSurvey> userCasesList) {
			return userCasesList.stream().map(surveyIds->surveyIds.getId()).collect(Collectors.toList());
		}


		@Override
		public GetParentChildQuestionIdsResponse getParentChildQuestionIds(
				GetParentChildQuestionIdsRequest getParentChildQuestionIdsRequest, UserDTO userDTO) {

			try {
				GetParentChildQuestionIdsResponse parentChildQuestionIdsResponse = new GetParentChildQuestionIdsResponse();
				
				if (getParentChildQuestionIdsRequest.getCommunityId() != null
						&& getParentChildQuestionIdsRequest.getSurveyId() != null) {

					Map<String,Map<Long,LinkedList<SurveyParentChildQuestionData>>> sectionWiseQuestionIds = new HashMap<>();
					Query getSections = new Query(Criteria.where("communityId").is(getParentChildQuestionIdsRequest.getCommunityId()))
							.addCriteria(Criteria.where("isActive").is(true))
							.addCriteria(Criteria.where("surveyId").is(getParentChildQuestionIdsRequest.getSurveyId()))
							.addCriteria(Criteria.where("languageId").is(getParentChildQuestionIdsRequest.getSectionLanguageId()!=null?getParentChildQuestionIdsRequest.getSectionLanguageId():1))
							;
					getSections.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
					Map<Long,String> sectionIds = mongoTemplate.find(getSections,SurveySection.class).stream()
					        .collect(Collectors.toMap(SurveySection::getSectionId, SurveySection::getName));
					Map<Long, LinkedList<SurveyParentChildQuestionData>> getParentChildQuestionIds = getParentChildQuestionIdsByCommunityId(
							getParentChildQuestionIdsRequest.getCommunityId(),getParentChildQuestionIdsRequest.getSurveyId(),getParentChildQuestionIdsRequest.getSectionId(),getParentChildQuestionIdsRequest.getAllTypeDataFlag(),sectionIds);

					if (getParentChildQuestionIds.size() > 0)
						parentChildQuestionIdsResponse.setQuestionIds(getParentChildQuestionIds);
					
					return parentChildQuestionIdsResponse;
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
		public GetParentChildQuestionIdsResponse getParentChildQuestionIdsSectionWise(
				GetParentChildQuestionIdsRequest getParentChildQuestionIdsRequest, UserDTO userDTO) {

			try {
				GetParentChildQuestionIdsResponse parentChildQuestionIdsResponse = new GetParentChildQuestionIdsResponse();
				
				
				//List<SurveySection> surveySectionList = new ArrayList<SurveySection>();
				Map<String,Map<Long,LinkedList<SurveyParentChildQuestionData>>> sectionWiseQuestionIds = new LinkedHashMap<>();
				Query getSections = new Query(Criteria.where("communityId").is(getParentChildQuestionIdsRequest.getCommunityId()))
						.addCriteria(Criteria.where("isActive").is(true))
						.addCriteria(Criteria.where("surveyId").is(getParentChildQuestionIdsRequest.getSurveyId()))
						.addCriteria(Criteria.where("languageId").is(getParentChildQuestionIdsRequest.getSectionLanguageId()))
						;

				getSections.with(Sort.by(Sort.Direction.ASC, "sequenceId"));
				Map<Long,String> sectionIds = new LinkedHashMap<>();
				List<SurveySection> surveys =  mongoTemplate.find(getSections,SurveySection.class);
				
				for(SurveySection survey: surveys)
				{
					sectionIds.put(survey.getSectionId(),survey.getName());
				}
				
				logger.info("Ordered Section {}",sectionIds);
				if (getParentChildQuestionIdsRequest.getCommunityId() != null
						&& getParentChildQuestionIdsRequest.getSurveyId() != null) {
					for(Long sectionId:sectionIds.keySet())
					{
					Map<Long, LinkedList<SurveyParentChildQuestionData>> getParentChildQuestionIds = getParentChildQuestionIdsByCommunityId(
							getParentChildQuestionIdsRequest.getCommunityId(),getParentChildQuestionIdsRequest.getSurveyId(),sectionId,getParentChildQuestionIdsRequest.getAllTypeDataFlag(),sectionIds);

					if (getParentChildQuestionIds.size() > 0) {

						if(!getParentChildQuestionIdsRequest.getSectionIdWiseName())
							sectionWiseQuestionIds.put(sectionIds.get(sectionId),getParentChildQuestionIds);
						else
							sectionWiseQuestionIds.put(sectionIds.get(sectionId)+"_"+sectionId,getParentChildQuestionIds);
						
						parentChildQuestionIdsResponse.setSectionWiseQuestionIds(sectionWiseQuestionIds);
					}
				}
					//logger.info("Returned {}",parentChildQuestionIdsResponse);
					return parentChildQuestionIdsResponse;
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
		
		@Scheduled(cron = "0 0/45 * * * *")
	    // @CacheEvict(value = { "getSurveyAnalyticsData"},allEntries = true)
		public void removeSurveyAnalyticsDataCache() {
			if(isScheduled)
			{
			logger.error("cache evict for removePDFFromCache api call");
			cacheManager.getCache("getSurveyAnalyticsData").clear();
			}
		}


		@Override
		public String dumpATMKneyaNearmeIdDetails(DumpATMKneyaNearmeIdDetailsRequest dumpATMKneyaNearmeIdDetailsRequest,
				UserDTO userDTO) {
			try {
				
				
				List<CaseSetSurvey> surveyList=caseSetSurveyRepository.findByCommunityIdAndSurveyIdAndIsActiveIsTrueAndUserIdNotNull(dumpATMKneyaNearmeIdDetailsRequest.getCommunityId(),238l);
				List<Nearme> nearmeList=nearmeRepository.findByCommunityIdAndIsactive(dumpATMKneyaNearmeIdDetailsRequest.getCommunityId(), 1);
				Map<String,Long> nearmeMap=new HashMap<>();
				for(Nearme nearme :nearmeList) {
					nearmeMap.put(nearme.getName(), nearme.getId());
					}
				for(CaseSetSurvey survey:surveyList) {
					CaseSetSurvey entry=new CaseSetSurvey();

					for(QuestionResponse qr:survey.getQuestionResponse()) {
						if(qr.getType().equalsIgnoreCase("nearme") && qr.getResponse().getValue().get(0)!=null
								&& nearmeMap.containsKey(String.valueOf(qr.getResponse().getValue().get(0)))) {
							entry=survey;
							NearmeCaseIdDetails nearmeDetails= new NearmeCaseIdDetails();
							nearmeDetails.setName(String.valueOf(qr.getResponse().getValue().get(0)));
							nearmeDetails.setId(nearmeMap.get(String.valueOf(qr.getResponse().getValue().get(0))));					;
							entry.setNearmeCaseIdDetails(nearmeDetails);
							caseSetSurveyRepository.save(entry);
							break;
							}
						
						
						
					}	
					}
				
				return "records updated";
				
			}
			 catch (BaseException e) {
					logger.error(e);
					throw e;

				} catch (Exception e) {
					logger.error(e);
					throw new InternalServerException();
				}
			// TODO Auto-generated method stub	return null;
		}
		
		@Override
		public List<AssistedUserSurveyCountResponse> assistedUserRaisedSurveyCount(
				@Valid AssistedUserSurveyCountRequest assistedUserSurveyCountRequest, UserDTO userDTO) {

			try {

				Query query = new Query();

				query.addCriteria(Criteria.where("communityId").is(assistedUserSurveyCountRequest.getCommunityId())
						.and("roleType").in(assistedUserSurveyCountRequest.getRoleType()).and("isActive").is(true));

				if (assistedUserSurveyCountRequest.getLimitFrom() != null
						&& assistedUserSurveyCountRequest.getLimitTo() != null) {
					query.skip(assistedUserSurveyCountRequest.getLimitFrom());
					query.limit(assistedUserSurveyCountRequest.getLimitTo());
				}
				query.fields().include("_id").include("userName");
				List<User> users = mongoTemplate.find(query, User.class);
				Map<Long, AssistedUserSurveyCountResponse> responseMap = new TreeMap();
				Set<Long> userIds = new HashSet<Long>();

				for (User user : users) {
					AssistedUserSurveyCountResponse assistedUserSurveyCountResponse = new AssistedUserSurveyCountResponse(
							user.getId(), user.getUserName(), 0L);
					userIds.add(user.getId());
					responseMap.put(user.getId(), assistedUserSurveyCountResponse);
				}
				List<CaseSetSurvey> surveyList;
				if (assistedUserSurveyCountRequest.getGlobalFilters() != null
						&& assistedUserSurveyCountRequest.getGlobalFilters().getDateFilter() != null
						&& assistedUserSurveyCountRequest.getGlobalFilters().getDateFilter().getFrom() != null
						&& assistedUserSurveyCountRequest.getGlobalFilters().getDateFilter().getTo() != null
						&&assistedUserSurveyCountRequest.getLimitFrom() != null
						&& assistedUserSurveyCountRequest.getLimitTo() != null) {

					Query surveyQuery = new Query(
							Criteria.where("communityId").is(assistedUserSurveyCountRequest.getCommunityId())
									.and("userId").in(userIds).and("createdDate")
									.gte(assistedUserSurveyCountRequest.getGlobalFilters().getDateFilter().getFrom())
									.lte(assistedUserSurveyCountRequest.getGlobalFilters().getDateFilter().getTo()));
					surveyList = mongoTemplate.find(surveyQuery, CaseSetSurvey.class);

				} else {
					Query surveyQuery = new Query(Criteria.where("communityId")
							.is(assistedUserSurveyCountRequest.getCommunityId()).and("userId").in(userIds));
					surveyList = mongoTemplate.find(surveyQuery, CaseSetSurvey.class);
				}

				for (CaseSetSurvey doc : surveyList) {
					Long userId = doc.getUserId();

					if (responseMap.containsKey(userId)) {
						responseMap.get(userId)
								.setNoOfReportsRaised(responseMap.get(userId).getNoOfReportsRaised() + 1);
					}
				}

				return new ArrayList<>(responseMap.values());

			} catch (BaseException e) {
				logger.error(e);
				throw e;

			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
		}

		@Override
		public AssistedExcelGenerationResponse assistedUserSurveyExcelGeneration(
				AssistedExcelGenerationRequest assistedExcelGenerationRequest, UserDTO userDTO) {

			logger.info("CaseSetSurveyServiceImpl - Inside assistedUserSurveyExcelGeneration method");
			AssistedExcelGenerationResponse assistedExcelGenerationResponse = new AssistedExcelGenerationResponse();

			try {

				if (!assistedExcelGenerationRequest.getScheduledFlag()) {
					AssistedUserSurveyCountRequest request = new AssistedUserSurveyCountRequest();

					request.setCommunityId(assistedExcelGenerationRequest.getCommunityId());
					request.setRoleType(assistedExcelGenerationRequest.getRoleType());
					List<AssistedUserSurveyCountResponse> list = assistedUserRaisedSurveyCount(request, userDTO);

					String filePath = AssistedUserSurveyExcelGeneration(list,
							assistedExcelGenerationRequest.getCommunityId());

					new PermissionConfig(filePath);

					assistedExcelGenerationResponse.setFilePath(filePath);
					assistedExcelGenerationResponse
							.setFileData(filePath != null ? fileToByteArray.encoder(filePath) : null);

					return assistedExcelGenerationResponse;
				} else {
					String fileData = null;

					String filePath = assistedUserFilePath + "/" + "AssistedUserSurveyCountReport.xlsx";
					if (filePath != null) {
						fileData = fileToByteArray.encoder(filePath);
					}

					assistedExcelGenerationResponse.setFilePath(filePath);

					if (fileData != null && !fileData.isEmpty()) {
						assistedExcelGenerationResponse.setFileData(filePath != null ? fileData : null);
					} else {
						throw new NotFoundException(ErrorMessages.NO_DATA_FOUND);
					}

					return assistedExcelGenerationResponse;
				}
			} catch (BaseException e) {
				logger.error(e);
				throw e;

			} catch (Exception e) {
				logger.error(e);
				throw new InternalServerException();
			}
		}

		private String AssistedUserSurveyExcelGeneration(List<AssistedUserSurveyCountResponse> assistedUserslist,
				String communityId) throws IOException {

			if (assistedUserslist == null || assistedUserslist.isEmpty()) {
				return ""; 
			}

			SXSSFWorkbook workbook = new SXSSFWorkbook();
			SXSSFSheet sheet = workbook.createSheet("AssistedUserSurveyCountReport");

			SXSSFRow rowhead = sheet.createRow(0);
			rowhead.createCell(0).setCellValue("User Id");
			rowhead.createCell(1).setCellValue("User Name");
			rowhead.createCell(2).setCellValue("No Of Reports Raised");

			////System.out.println("Size of assistedUserslist: " + assistedUserslist.size());

			for (int i = 0; i < assistedUserslist.size(); i++) {
				AssistedUserSurveyCountResponse assistedUserSurveyCountResponse = assistedUserslist.get(i);

				SXSSFRow rows = sheet.createRow(i + 1);
				rows.createCell(0)
						.setCellValue(assistedUserSurveyCountResponse.getUserId() != null
								? assistedUserSurveyCountResponse.getUserId()
								: 0L);
				rows.createCell(1)
						.setCellValue(assistedUserSurveyCountResponse.getUserName() != null
								? assistedUserSurveyCountResponse.getUserName()
								: "");
				rows.createCell(2)
						.setCellValue(assistedUserSurveyCountResponse.getNoOfReportsRaised() != null
								? assistedUserSurveyCountResponse.getNoOfReportsRaised()
								: 0L);
			}

			String fileName = "/AssistedUserSurveyCountReport.xlsx";
			String filePath = assistedUserFilePath.concat(fileName);

			try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
				workbook.write(fileOut);
			} finally {
				workbook.dispose();
				workbook.close();
			}

			return filePath;
		}

		
		
		@Scheduled(cron = "0 55 23 * * *")
		public void scheduledAssistedUserExcelGeneration() {
		    if (isScheduled) {
		        UserDTO userDTO = new UserDTO();
		        AssistedUserSurveyCountRequest request = new AssistedUserSurveyCountRequest();
		        request.setCommunityId(communityId);

		        List<AssistedUserSurveyCountResponse> list = assistedUserRaisedSurveyCount(request, userDTO);

		        if (list == null || list.isEmpty()) {
		            return;  
		        }

		        try {
		            AssistedUserSurveyExcelGeneration(list, communityId);
		        } catch (IOException e) {
		            throw new InternalServerException("Error generating Assisted User Excel for Community ID: " + communityId);
		        }
		    }
		}





		@Override
		public String updateSurveyFromDashboard(UpdateSurveyFromDashboardRequest updateSurveyFromDashboardRequest,
				UserDTO userDTO) {
			try {
				if (!updateSurveyFromDashboardRequest.getNewCode()) {
					Boolean flag = false;
					Boolean saveDataFlag = false;
					if (updateSurveyFromDashboardRequest.getCommunityId() != null
							&& updateSurveyFromDashboardRequest.getLanguageId() != null
							&& updateSurveyFromDashboardRequest.getSurveyId() != null
							&& updateSurveyFromDashboardRequest.getSectionWiseQuestions() != null
							&& updateSurveyFromDashboardRequest.getSectionWiseQuestions().size() > 0) {
						for (SectionWiseQuestions sectionWiseQuestion : updateSurveyFromDashboardRequest
								.getSectionWiseQuestions()) {
							if (sectionWiseQuestion.getId() != null && sectionWiseQuestion.getSectionId() != null
									&& sectionWiseQuestion.getQuestionResponse() != null
									&& sectionWiseQuestion.getQuestionResponse().size() > 0) {
								CaseSetSurvey casesetSurvey = caseSetSurveyRepository
										.findById(sectionWiseQuestion.getId()).get();
								LinkedList<QuestionResponse> questionModifiedResponses = new LinkedList<>();
								if (casesetSurvey != null) {
									for (QuestionResponse questionResponse : casesetSurvey.getQuestionResponse()) {
										flag = false;
										if (questionResponse.getId() != null) {
											for (QuestionResponse questionSubmittedResponse : sectionWiseQuestion.getQuestionResponse()) {
												if (questionResponse.getId().equals(questionSubmittedResponse.getId())) {
													questionResponse.setResponse(questionSubmittedResponse.getResponse());
													if (questionSubmittedResponse.getDependentQuestionResponse() != null
															&& questionSubmittedResponse.getDependentQuestionResponse().size() > 0
															&& questionResponse.getDependentQuestionResponse().size() > 0
															&& questionResponse.getDependentQuestionResponse() != null) {
														List<QuestionResponse> dependentLevelQuestionList = rearrangeQuestionData(
																questionSubmittedResponse.getDependentQuestionResponse(),
																questionResponse.getDependentQuestionResponse());
														questionResponse.setDependentQuestionResponse(dependentLevelQuestionList);
													}
													questionModifiedResponses.add(questionResponse);
													flag = true;
													saveDataFlag = true;
												}
											}
										}
										if (!flag)
											questionModifiedResponses.add(questionResponse);
									}
									if (saveDataFlag)
										casesetSurvey.setQuestionResponse(questionModifiedResponses);
								}
								if (saveDataFlag)
									caseSetSurveyRepository.save(casesetSurvey);
							}
						}
						return "Data Uploaded";
					}
				} else {
					try {
						if (updateSurveyFromDashboardRequest.getCommunityId() != null
						        && updateSurveyFromDashboardRequest.getLanguageId() != null
						        && updateSurveyFromDashboardRequest.getSurveyId() != null
						        && updateSurveyFromDashboardRequest.getSectionWiseQuestions() != null
						        && updateSurveyFromDashboardRequest.getSectionWiseQuestions().size() > 0) {

						    List<SectionWiseQuestions> sectionWiseQuestionsList = updateSurveyFromDashboardRequest.getSectionWiseQuestions();

						    for (SectionWiseQuestions sectionWiseQuestion : sectionWiseQuestionsList) {
						        if (sectionWiseQuestion.getId() != null
						                && sectionWiseQuestion.getSectionId() != null
						                && sectionWiseQuestion.getQuestionResponse() != null
						                && sectionWiseQuestion.getQuestionResponse().size() > 0) {

						            CaseSetSurvey casesetSurvey = caseSetSurveyRepository.findById(sectionWiseQuestion.getId()).orElse(null);

						            if (casesetSurvey != null) {
						                LinkedList<QuestionResponse> questionResponses = new LinkedList<>(sectionWiseQuestion.getQuestionResponse());
						                
						                casesetSurvey.setQuestionResponse(questionResponses);

						                caseSetSurveyRepository.save(casesetSurvey);
						            }
						        }
						    }

						    return "Data Uploaded";
						}

				} catch (BaseException e) {
					logger.error(e);
					throw e;

				} catch (Exception e) {
					logger.error(e);
					throw new InternalServerException();
				}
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

		private List<QuestionResponse> rearrangeQuestionData(List<QuestionResponse> editedSurveyDependentQuestions,
				List<QuestionResponse> surveyDependentQuestions) {
			LinkedList<QuestionResponse> finalQuestionResponseData = new LinkedList<>();
			LinkedList<QuestionResponse> finalDependentQuestionResponseData = new LinkedList<>();
			try {
				if(editedSurveyDependentQuestions != null && surveyDependentQuestions != null 
						&& editedSurveyDependentQuestions.size()>0 && surveyDependentQuestions.size()>0) {
					for(QuestionResponse editedQuestionResponse : editedSurveyDependentQuestions) {
						for(QuestionResponse existingQuestionResponse : surveyDependentQuestions) {
							if(editedQuestionResponse.getId().equals(existingQuestionResponse.getId())) {
								existingQuestionResponse.setResponse(editedQuestionResponse.getResponse());
								if(existingQuestionResponse.getDependentQuestionResponse() != null && editedQuestionResponse.getDependentQuestionResponse() != null
										&& existingQuestionResponse.getDependentQuestionResponse().size()>0 
										&& editedQuestionResponse.getDependentQuestionResponse().size()>0) {
									for(QuestionResponse editedDepqQuestionResponse : editedQuestionResponse.getDependentQuestionResponse()) {
										for(QuestionResponse existingDepqQuestionResponse : existingQuestionResponse.getDependentQuestionResponse()) {
											if(editedQuestionResponse.getId().equals(existingQuestionResponse.getId())) {
												finalDependentQuestionResponseData = new LinkedList<>();
												existingDepqQuestionResponse.setResponse(editedDepqQuestionResponse.getResponse());
												finalDependentQuestionResponseData.add(existingDepqQuestionResponse);
												existingQuestionResponse.setDependentQuestionResponse(finalDependentQuestionResponseData);
											}
										}
									}
								}
								finalQuestionResponseData.add(existingQuestionResponse);
								
							}
						}
						
					}
				}
			} catch (Exception e) {
			}
			return finalQuestionResponseData;
		}


		@Override
		public CountOfHealthWorkerIdsBySurveyIdResponse countOfHealthWorkerIdsBySurveyId(
				CountOfHealthWorkerIdsBySurveyIdRequest countOfHealthWorkerIdsBySurveyIdRequest, UserDTO userDTO) {
			try {
				Query query = null;
				CountOfHealthWorkerIdsBySurveyIdResponse countOfHealthWorkerIdsBySurveyIdResponse = new CountOfHealthWorkerIdsBySurveyIdResponse();
				List<CountOfHealthWorkerIdsBySurveyIdData> countOfHealthWorkerIdsBySurveyIdDataList = new LinkedList<>();
				List<MasterSurvey> getUniqueSurveyIds = masterSurveyRepository.findByCommunityIdAndIsActiveTrue(countOfHealthWorkerIdsBySurveyIdRequest.getCommunityId());
				Set<Long> uniqueSurveyIds = new HashSet<>();
				for(MasterSurvey masterSurvey : getUniqueSurveyIds) {
					uniqueSurveyIds.add(masterSurvey.getSurveyId());
				}
				if(countOfHealthWorkerIdsBySurveyIdRequest.getCommunityId() != null) {
					List<BasicDBObject> getUniqueHealthWorkerCount = caseSetSurveyRepository.getUniqueHealthWorkerCount(countOfHealthWorkerIdsBySurveyIdRequest.getCommunityId());
					if (Objects.nonNull(getUniqueHealthWorkerCount) && countOfHealthWorkerIdsBySurveyIdRequest.getLimitToApply()) {
						if (countOfHealthWorkerIdsBySurveyIdRequest.getLimitTo() > getUniqueHealthWorkerCount.size() || countOfHealthWorkerIdsBySurveyIdRequest.getLimitTo() == getUniqueHealthWorkerCount.size())
							getUniqueHealthWorkerCount = getUniqueHealthWorkerCount.subList(countOfHealthWorkerIdsBySurveyIdRequest.getLimitFrom(), getUniqueHealthWorkerCount.size());
						else
							getUniqueHealthWorkerCount = getUniqueHealthWorkerCount.subList(countOfHealthWorkerIdsBySurveyIdRequest.getLimitFrom(),countOfHealthWorkerIdsBySurveyIdRequest.getLimitTo());
					}
					try {
						List<Long> heathWorkerIds = (List<Long>) getUniqueHealthWorkerCount.get(0).get("healthWorkerIds");
						for(Long heathWorkerId : heathWorkerIds) {
							CountOfHealthWorkerIdsBySurveyIdData countOfHealthWorkerIdsBySurveyIdData = new CountOfHealthWorkerIdsBySurveyIdData();
							List<CountOfHealthWorkerIdsBySurveyId> countOfHealthWorkerIdsBySurveyIdList = new LinkedList<>();
							if(uniqueSurveyIds != null && uniqueSurveyIds.size()>0) {
								for(Long surveyId : uniqueSurveyIds) {
									CountOfHealthWorkerIdsBySurveyId countOfHealthWorkerIdsBySurveyId = new CountOfHealthWorkerIdsBySurveyId();
									countOfHealthWorkerIdsBySurveyId.setSurveyId(surveyId);
									
									
									//Long count = caseSetSurveyRepository.countByCommunityIdAndSurveyIdAndHealthWorkerIdAndIsActiveTrue(countOfHealthWorkerIdsBySurveyIdRequest.getCommunityId(), surveyId, heathWorkerId);
									Query counterSectionWiseSurvey = new Query(Criteria.where("communityId").is(countOfHealthWorkerIdsBySurveyIdRequest.getCommunityId()))
											.addCriteria(Criteria.where("surveyId").is(surveyId))
											.addCriteria(Criteria.where("healthWorkerId").is(heathWorkerId)).addCriteria(Criteria.where("isActive").is(true));

									Long count = (long) new HashSet<>(
											mongoTemplate.findDistinct(counterSectionWiseSurvey, "sectionRefId", "caseset_survey", Long.class)).size();
									countOfHealthWorkerIdsBySurveyId.setSurveyWiseCount(count);
									countOfHealthWorkerIdsBySurveyIdList.add(countOfHealthWorkerIdsBySurveyId);
								}
								countOfHealthWorkerIdsBySurveyIdData.setCountOfHealthWorkerIdsBySurveyId(countOfHealthWorkerIdsBySurveyIdList);
								countOfHealthWorkerIdsBySurveyIdData.setHealthWorkerId(heathWorkerId);
								query = new Query(Criteria.where("communityId").is(countOfHealthWorkerIdsBySurveyIdRequest.getCommunityId()))
										.addCriteria(Criteria.where("_id").is(heathWorkerId)).addCriteria(Criteria.where("isActive").is(true));
								query.fields().include("userName");
								query.fields().include("profile");
								User userData = mongoTemplate.findOne(query, User.class);
								countOfHealthWorkerIdsBySurveyIdData.setHealthWorkerEmail(userData.getUserName() != null ? userData.getUserName() : null);
								countOfHealthWorkerIdsBySurveyIdData.setHealthWorkerName(userData.getProfile() != null ? userData.getProfile().getNickName() != null ? userData.getProfile().getNickName() : null : null);
								countOfHealthWorkerIdsBySurveyIdData.setLastSubmittedSurveyId(getLastSubmittedSurveyId(heathWorkerId));
							}
							countOfHealthWorkerIdsBySurveyIdDataList.add(countOfHealthWorkerIdsBySurveyIdData);
						}
						countOfHealthWorkerIdsBySurveyIdResponse.setCountOfHealthWorkerIdsBySurveyIdData(countOfHealthWorkerIdsBySurveyIdDataList);
						List<MasterSurvey> getLanguageWiseSurveyIds = masterSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySurveyIdAsc(countOfHealthWorkerIdsBySurveyIdRequest.getCommunityId(),countOfHealthWorkerIdsBySurveyIdRequest.getLanguageId());
						countOfHealthWorkerIdsBySurveyIdResponse.setSurveyList(getLanguageWiseSurveyIds);
					} catch (Exception e) {
						return countOfHealthWorkerIdsBySurveyIdResponse;
					}
					return countOfHealthWorkerIdsBySurveyIdResponse;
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


		private Long getLastSubmittedSurveyId(Long heathWorkerId) {
			Long returnData = null;
			try {
				CaseSetSurvey caseSetSurveyTopData = caseSetSurveyRepository.findTopByHealthWorkerIdAndIsActiveTrueOrderByIdDesc(heathWorkerId);
				returnData = caseSetSurveyTopData.getSurveyId();
			} catch (Exception e) {
				e.printStackTrace();
			}
			return returnData;
		}
			
		@Override
		public String syncSurveyExcelGeneration(String communityId,Boolean hardReload,Long roleId,Long surveyId) throws JsonProcessingException {
			Map<String,List<Long>> communityWiseLang=new HashMap<String,List<Long>>();
			Community community = mongoTemplate.findById(communityId,Community.class);
			caseSetServiceImpl.communityWiseLangugaeId(communityWiseLang,community);
			if("6b35af9c8d47f9beebc5d0535dc09cd5".equalsIgnoreCase(communityId))
			{
				updateDistrictandFaciltyDataAMR(false);
				updateDistrictandFaciltyDataAMR(true);
			}
			 for (Map.Entry<String, List<Long>> commWiseMap : communityWiseLang.entrySet()) {
	            	for (Long langId : commWiseMap.getValue()) {
					SurveyExcelGenerationRequest surveyExcelGenerationRequest = new SurveyExcelGenerationRequest();
					surveyExcelGenerationRequest.setCommunityId(commWiseMap.getKey());
					surveyExcelGenerationRequest.setLanguageId(langId);
					surveyExcelGenerationRequest.setRoleId((roleId!=null && masterCommunityRoleRepo.existsByCommunityIdAndId(communityId,roleId))?roleId:null);
					surveyExcelGenerationRequest.setSurveyId(surveyId);
					try {
						
					updateSurveyExcelGeneration(surveyExcelGenerationRequest,null) ;
					}
					catch(Exception ex)
					{
						logger.error(ex);
					}
	            	}
			 }
			
			//asyncServiceImpl.syncSurveyExcelGeneration(communityId,communityWiseLang);		
			
		return "Survey Excel Sync Done";
}


		public SurveyExcelGenerationResponse updateSurveyExcelGeneration(
				SurveyExcelGenerationRequest surveyExcelGenerationRequest, UserDTO userDTO) {
			SurveyExcelGenerationResponse response  = new SurveyExcelGenerationResponse();
			 Map<Long, String> masterSurveyMap = new HashMap<>();
			 JSONObject responseObj = new JSONObject();
			 List<CaseSetSurvey> surveyList = new ArrayList<>();
			 Map<Long, Map<Long, List<Long>>> questionIterator = new LinkedHashMap<>();
			    Map<Long, Map<Long, Map<String, Map<String, String>>>> surveyLanguageQuestionOptionMap = new LinkedHashMap<>();
			    SXSSFWorkbook workbook = new SXSSFWorkbook();
				Map<String, Object[]> data = new LinkedHashMap<String, Object[]>();
			 
			try {
				
				//new code for role Based excel generation 
				if(surveyExcelGenerationRequest.getGlobalFilters()==null) {
					surveyExcelGenerationRequest.setGlobalFilters(new GlobalFilters());	
				}
				
				if(surveyExcelGenerationRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(surveyExcelGenerationRequest.getCommunityId(),surveyExcelGenerationRequest.getRoleId())) {
					//New Code for Role based filter 
					GlobalFilters filters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(surveyExcelGenerationRequest.getRoleId(), surveyExcelGenerationRequest.getCommunityId());
					FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
					JSONArray geoLocationFilterData = filters.getGeoLocationFilter();
						if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
							filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,surveyExcelGenerationRequest.getCommunityId());
							if(filterCriteriaBasedOnLocations != null) {
								surveyExcelGenerationRequest.getGlobalFilters().setLocationFilters(filterCriteriaBasedOnLocations);
							} else {
								surveyExcelGenerationRequest.getGlobalFilters().setLocationFilters(null);
							}
						}
						if(filters != null && Objects.nonNull(filters) && Objects.nonNull(filters.getDateFilter())){
							surveyExcelGenerationRequest.getGlobalFilters().setDateFilter(filters.getDateFilter());
						}
						if(filters != null && Objects.nonNull(filters) && Objects.nonNull(filters.getUserRegistrationFilterData())){
							surveyExcelGenerationRequest.getGlobalFilters().setUserRegistrationFilterData(filters.getUserRegistrationFilterData());
						}
						if(filters != null &&(filters.getDistrictValue()!=null ||
								filters.getHealthFacilityValue()!=null)){
							surveyExcelGenerationRequest.getGlobalFilters().setDistrictValue(filters.getDistrictValue());
							surveyExcelGenerationRequest.getGlobalFilters().setHealthFacilityValue(filters.getHealthFacilityValue());
						}
				}
				//getting filter userID by role based filter
				Query filteredQuery= new Query();
				Set<Long> filteredUsers = new HashSet<>();
				if(surveyExcelGenerationRequest.getGlobalFilters() != null && (surveyExcelGenerationRequest.getGlobalFilters().getDistrictValue()!=null ||
						surveyExcelGenerationRequest.getGlobalFilters().getHealthFacilityValue()!=null))
					
				{
					filteredUsers = resolveFilteredUserIds(surveyExcelGenerationRequest.getCommunityId(),surveyExcelGenerationRequest.getGlobalFilters().getDistrictValue(),
							surveyExcelGenerationRequest.getGlobalFilters().getHealthFacilityValue());
				}
				else if (surveyExcelGenerationRequest.getGlobalFilters() != null && communityServiceImpl.nullCheckUserRegQuestions(surveyExcelGenerationRequest.getGlobalFilters().getUserRegistrationFilterData())) {
					createCriteria(surveyExcelGenerationRequest.getGlobalFilters().getUserRegistrationFilterData().getUserRegQuestionOptionData(),filteredQuery);
					
					filteredQuery.addCriteria(Criteria.where("communityId").is(surveyExcelGenerationRequest.getCommunityId()));
					filteredQuery.fields().include("userId");
					filteredUsers = new HashSet<>(mongoTemplate.findDistinct(filteredQuery, "userId", "userAggregatedData", Long.class));
				}

				Query queryForTranslation = new Query(Criteria.where("communityId").is(surveyExcelGenerationRequest.getCommunityId()))
						.addCriteria(Criteria.where("languageId").is(surveyExcelGenerationRequest.getLanguageId()))
						.addCriteria(Criteria.where("labelType").is("Dashboard"))
						.addCriteria(Criteria.where("isactive").is(true));
				queryForTranslation.fields().include("label");
				
				Map<String, String> translations = mongoTemplate.findOne(queryForTranslation, Translations.class).getLabel();
				
				
				
				//getting Master Survey
//				List<MasterSurvey> masterSurveys = masterSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveTrue(surveyExcelGenerationRequest.getCommunityId(),surveyExcelGenerationRequest.getLanguageId());
				List<MasterSurvey> masterSurveys;

				if (surveyExcelGenerationRequest.getSurveyId() != null) {
				    masterSurveys = masterSurveyRepository.findBySurveyIdAndLanguageIdAndCommunityIdAndIsActiveTrue(
				            surveyExcelGenerationRequest.getSurveyId(), surveyExcelGenerationRequest.getLanguageId(),
				            surveyExcelGenerationRequest.getCommunityId()
				    );
				} else {
				    // existing logic
				    masterSurveys = masterSurveyRepository.findByCommunityIdAndLanguageIdAndIsActiveTrue(
				            surveyExcelGenerationRequest.getCommunityId(),
				            surveyExcelGenerationRequest.getLanguageId()
				    );
				}
				//				Query test = new Query(Criteria.where("surveyId").is(378));
//				List<MasterSurvey> masterSurveys = mongoTemplate.find(test,MasterSurvey.class);
				//Map<Long,String> masterSurveyMap = new HashMap<>();
//				for(MasterSurvey survey : masterSurveys) {
//					masterSurveyMap.put(survey.getSurveyId(), survey.getName());
//					//getParentChildQuestionIdsByCommunityId(String communityId, Long surveyId, Long sectionId, Boolean allTypeDataFlag, Map<Long, String> sectionIds)
//					
//				}
				
				//JSONObject responseObj = new JSONObject();
				File file = new File("");
				String fileData = "";
				String filePathForStore = surveyAnalyticsExcelPath;
				String filePathForDisplay = surveyAnalyticsExcelPath;
				Long l1 = System.currentTimeMillis();
				
				
				
				
				Sheet sheet=null;
				for (MasterSurvey masterSurvey : masterSurveys) {
					if(masterSurvey.getName()!=null){
						surveyLanguageQuestionOptionMap = new LinkedHashMap<>();
						data = new LinkedHashMap<String, Object[]>();
					sheet = workbook.createSheet(masterSurvey.getSurveyId()+"_"+masterSurvey.getName().replace(":","").replace("/", " "));

					//surveyId wise questions across Language
					Map<Long,Map<Long,LinkedList<SurveyParentChildQuestionData>>> questionIds = new LinkedHashMap<>();
					
					questionIds.put(masterSurvey.getSurveyId(),getParentChildQuestionIdsByCommunityId(surveyExcelGenerationRequest.getCommunityId(),masterSurvey.getSurveyId(),
							null,true,masterSurveyMap));
				

			    GetRegistrationQuestionsRequest getRegistrationQuestionsRequest = new GetRegistrationQuestionsRequest();
			    getRegistrationQuestionsRequest.setCommunityId(surveyExcelGenerationRequest.getCommunityId());
			    getRegistrationQuestionsRequest.setLanguageId(surveyExcelGenerationRequest.getLanguageId() != null ? surveyExcelGenerationRequest.getLanguageId() : 1L);
			    List<GetRegistrationQuestionsResponse> getRegistrationQuestionsList = new ArrayList<>();
			    if("6b35af9c8d47f9beebc5d0535dc09cd5".equals(surveyExcelGenerationRequest.getCommunityId())) {
			    	getRegistrationQuestionsList=null;
			    }
			    else {
			    	getRegistrationQuestionsList=registrationServiceImpl.getRegistrationQuestionsForDashboard(getRegistrationQuestionsRequest, userDTO);
			    }


				//New Code for survey section Question 
				Map<String,String> surveySectionsQuestionMap = new LinkedHashMap<>();
				int rowcnt = ("6b35af9c8d47f9beebc5d0535dc09cd5".equals(surveyExcelGenerationRequest.getCommunityId()))?14:10;
				for (int h = 1; h < rowcnt; h++) {
				
					surveySectionsQuestionMap.put(String.valueOf(h), "");
				}
				
				Long countyQuestionId = null; // track county question ID //new 
				String countyQuestionKey = null; // track county question key
				
				for(Long serviceId:questionIds.keySet())
				{
					
					Map<Long,List<Long>> languageIdWiseQuestionIds = new LinkedHashMap<>();
					Map<Long,Map<String,Map<String,String>>> languageIdWiseQuestionsOptions = new LinkedHashMap<>();
					for(Long languageId : questionIds.get(serviceId).keySet())
					{
						
						List<Long> surveyQuestionIds = new LinkedList<>();
						Map<String,Map<String,String>> questionOptionMap= new LinkedHashMap<>();
					
						for(SurveyParentChildQuestionData questions :questionIds.get(serviceId).get(languageId))
						{
					
							//check countyQuestion - note countyId ( 1st check ( parentQuestionId= countyId) add as it is , next skip)
							
							surveyQuestionIds.add(questions.getQuestionId());
							questionOptionMap.put(questions.getQuestionId()+"_"+questions.getIdentifier(),questions.getOptionMap());
							
							if(languageId==surveyExcelGenerationRequest.getLanguageId())
							{
								 String uniqueIdentifier = questions.getSurveyId() + "_" + questions.getQuestionId().toString();
								 
								 //new code start
								 // Detect county question by commonIdentifier
								    if ("County".equalsIgnoreCase(questions.getCommonIdentifier())) {
								        countyQuestionId = questions.getQuestionId(); // note the county question ID
								    }

								    // Skip if this is a dependent of the county question (i.e. a subcounty question)
								    boolean isSubCountyQuestion = countyQuestionId != null
								        && countyQuestionId.equals(questions.getParentQuestionId())
								        && "Dependent".equals(questions.getIdentifier());
								    if(!isSubCountyQuestion) { // only put if NOT a subcounty question  //new
								surveySectionsQuestionMap.put(uniqueIdentifier, questions.getQuestionName());   //old
								    }//new brace
								    else {
								        // 3rd iteration - first subcounty question detected and added
								    	// Add "Sub County" ONCE into the map right after County
					                    if (!surveySectionsQuestionMap.containsValue("Sub County")) {
					                        surveySectionsQuestionMap.put("SubCounty_merged", "Sub County");
					                        countyQuestionKey = questions.getSurveyId() + "_" + countyQuestionId; // = "405_4847"
					                    }
								        // skip - don't add individual subcounty questions
								    }
								  
							}
							 
						}
						languageIdWiseQuestionIds.put(languageId,surveyQuestionIds);
						languageIdWiseQuestionsOptions.put(languageId,questionOptionMap);
					}
					questionIterator.put(serviceId,languageIdWiseQuestionIds);
					surveyLanguageQuestionOptionMap.put(serviceId,languageIdWiseQuestionsOptions);
				}
				
				List<Long> caseIds = new LinkedList<>();
				List<SurveySection> surveySectionList = null;
				
				Map<String,Map<Integer,String>> registrationQuestionMap = new LinkedHashMap<>();
				   
				    if (getRegistrationQuestionsList != null && !getRegistrationQuestionsList.isEmpty()) {
				        for (GetRegistrationQuestionsResponse getRegistrationQuestionsResponse : getRegistrationQuestionsList) {
				            for (RegistrationQuestionResponse registrationQuestionResponse : getRegistrationQuestionsResponse.getQuestionList()) {
				                if (registrationQuestionResponse.getIsActive() != null && registrationQuestionResponse.getIsActive()) {
				                    // Create a unique key by combining "Registration" and question ID
				                    String uniqueIdentifier = "Registration_Parent_" + registrationQuestionResponse.getQuestionId().toString();
				                    
				                    registrationQuestionMap.put("Parent" + registrationQuestionResponse.getQuestionId(), registrationQuestionResponse.getOptionMap());				                   
				                    surveySectionsQuestionMap.put(uniqueIdentifier, registrationQuestionResponse.getQuestion());
				                    			                 
				                    if (registrationQuestionResponse.getDependentQuestionsList() != null && !registrationQuestionResponse.getDependentQuestionsList().isEmpty()) {
				                        registrationQuestionMap = addRegistrationDependentQuestions(registrationQuestionResponse.getDependentQuestionsList(), registrationQuestionMap, surveySectionsQuestionMap, "Registration");

				                        logger.info("registrationQuestionMap {}", new Gson().toJson(registrationQuestionMap));
				                    }
				                }
				            }
				        }
				    }
				
					
			
	
				
					GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
							getIndicatorCountQuestionWiseRequest.setCommunityId(surveyExcelGenerationRequest.getCommunityId());
							getIndicatorCountQuestionWiseRequest.setDateFilter(surveyExcelGenerationRequest.getGlobalFilters()!=null && surveyExcelGenerationRequest.getGlobalFilters().getDateFilter()!=null?surveyExcelGenerationRequest.getGlobalFilters().getDateFilter():null);
							getIndicatorCountQuestionWiseRequest.setLocationFilters(surveyExcelGenerationRequest.getGlobalFilters()!=null && surveyExcelGenerationRequest.getGlobalFilters().getLocationFilters()!=null?surveyExcelGenerationRequest.getGlobalFilters().getLocationFilters():null);
							if(surveyExcelGenerationRequest.getGlobalFilters()!=null && surveyExcelGenerationRequest.getGlobalFilters().getDataSourceFilter() != null && surveyExcelGenerationRequest.getGlobalFilters().getDataSourceFilter().getService() != null && !surveyExcelGenerationRequest.getGlobalFilters().getDataSourceFilter().getService().isEmpty())
								getIndicatorCountQuestionWiseRequest.setDataSourceFilter(surveyExcelGenerationRequest.getGlobalFilters().getDataSourceFilter());
							if(surveyExcelGenerationRequest.getGlobalFilters()!=null && surveyExcelGenerationRequest.getGlobalFilters().getServiceIds() != null && !surveyExcelGenerationRequest.getGlobalFilters().getServiceIds().isEmpty())
								getIndicatorCountQuestionWiseRequest.setServiceIds(surveyExcelGenerationRequest.getGlobalFilters().getServiceIds());
	
					Query query1 = new Query();
					query1 = communityServiceImpl.guerywithFiltersforCase(getIndicatorCountQuestionWiseRequest, filteredUsers, query1);
					
					if(filteredUsers==null || filteredUsers.isEmpty())
						query1.addCriteria(Criteria.where("userId").ne(null))
					.addCriteria(Criteria.where("surveyStatus").ne("Draft")).with(Sort.by(Sort.Direction.DESC, "_id"))
					.addCriteria(Criteria.where("surveyId").is(masterSurvey.getSurveyId()));
					
					Long surveyListSize = mongoTemplate.count(query1,CaseSetSurvey.class);
					List<String> columnNames = new LinkedList<>();
					
					List keysIndex = new ArrayList(surveySectionsQuestionMap.keySet());
					
					List<Object> rowData = new LinkedList<>();
					Object[] objColumnNamesArray = {};
					
					columnNames.add(translations.containsKey("Survey ID")?translations.get("Survey ID"):"Survey ID");
					columnNames.add(translations.containsKey("UserId")?translations.get("UserId"):"UserId");
					columnNames.add(translations.containsKey("UserName")?translations.get("UserName"):"UserName");
					columnNames.add(translations.containsKey("healthWorkerUsername")?translations.get("healthWorkerUsername"):"healthWorkerUsername");
					columnNames.add(translations.containsKey("healthWorkerId")?translations.get("healthWorkerId"):"healthWorkerId");
					columnNames.add(translations.containsKey("Created Date")?translations.get("Created Date"):"Created Date");
					if("6b35af9c8d47f9beebc5d0535dc09cd5".equals(surveyExcelGenerationRequest.getCommunityId())) {
						columnNames.add(translations.containsKey("Phone Number")?translations.get("Phone Number"):"Phone Number");
						columnNames.add(translations.containsKey("Last Updated")?translations.get("Last Updated"):"Last Updated");
						columnNames.add(translations.containsKey("District")?translations.get("District"):"District");
						columnNames.add(translations.containsKey("Facility")?translations.get("Facility"):"Facility");
					}
					columnNames.add(translations.containsKey("Survey Name")?translations.get("Survey Name"):"Survey Name");
					columnNames.add(translations.containsKey("Channel Type")?translations.get("Channel Type"):"Channel Type");
					columnNames.add("Onboarding Date");
					
					for (Map.Entry<String,String> entry : surveySectionsQuestionMap.entrySet()) 
						if(entry.getValue() != null && !entry.getValue().isEmpty()) 
							columnNames.add(entry.getValue()); 
					
					if (columnNames.size() > 0) {
						objColumnNamesArray = columnNames.toArray();
					}
					
					
					data.put("1", objColumnNamesArray);
					
					//List<CaseSetSurvey>surveyList = new ArrayList<>();
					
					Integer count = 0;
					Integer limit=10000;
					Integer skip =0 ;
					
					Integer counter=0;
					
					if(surveyListSize<10000)
					{
						limit = (int) (long) surveyListSize;
					}
					Map<Long,User> userMap = new HashMap<>();
					
					for(int i=limit;limit<=surveyListSize;) {
						if(skip>surveyListSize||surveyListSize<=0)
							break;
						surveyList = new LinkedList<>();
						// Query query = new Query(Criteria.where("communityId").is(surveyExcelGenerationRequest.getCommunityId())).addCriteria(Criteria.where("isActive").is(Boolean.TRUE)).addCriteria(Criteria.where("userId").ne(null))
						// 		.addCriteria(Criteria.where("surveyId").in(masterSurveyMap.keySet())).addCriteria(Criteria.where("surveyStatus").ne("Draft")).with(Sort.by(Sort.Direction.DESC, "_id"));
						
						
						//Query query = new Query(Criteria.where("sectionRefId").in(ids));
						query1.skip(skip).limit(limit);
						surveyList=mongoTemplate.find(query1,CaseSetSurvey.class);
					
						Map<Long,List<RegistrationInfo>> userRegistration =  new HashMap<>();
						Set<Long> userIds = surveyList.stream().map(user->user.getUserId()).collect(Collectors.toSet());
						if(!"6b35af9c8d47f9beebc5d0535dc09cd5".equals(surveyExcelGenerationRequest.getCommunityId())) {
							Query userQuery = new Query();
							userQuery.addCriteria(Criteria.where("userId").in(userIds));
							
							mongoTemplate.find(userQuery, UserRegistrationInfo.class)
									.stream().forEach(user -> { if(user.getRegistrationInfoList()!= null && 
											user.getRegistrationInfoList().getRegistrationInfo()!= null ) {
									userRegistration.put(user.getUserId(),user.getRegistrationInfoList().getRegistrationInfo());
									}}
									);
						}
						
						
						
						Query usersQuery = new Query(Criteria.where("communityId").is(surveyExcelGenerationRequest.getCommunityId()))
								.addCriteria(Criteria.where("_id").in(userIds))
								.addCriteria(Criteria.where("isActive").is(true));
						//List<User> userList = userRepository.findByCommunityIdAndIsActiveTrue(surveyExcelGenerationRequest.getCommunityId());
						List<User> userList = mongoTemplate.find(usersQuery,User.class);
					//	Map<Long,User> userMap = new HashMap<>();
						for(User user : userList) {
							userMap.put(user.getId(), user);
						}
						
						for(CaseSetSurvey surveyData : surveyList) {

							
							if(surveyData.getSectionRefId() == null || (surveyData.getSectionRefId()!=null && !caseIds.contains(surveyData.getSectionRefId()))) 
							{
								
							rowData = new LinkedList<>();
							for (Map.Entry<String,String> entry : surveySectionsQuestionMap.entrySet()) 
						    rowData.add("");
							
							int rowCounter=0;
							rowData.set(rowCounter, (surveyData.getSectionRefId()!=null) ? String.valueOf(surveyData.getSectionRefId()) : String.valueOf(surveyData.getId()));
							rowData.set(++rowCounter, String.valueOf(surveyData.getUserId()));
							rowData.set(++rowCounter, userMap.get(surveyData.getUserId()) != null ? userMap.get(surveyData.getUserId()).getUserName() != null ? userMap.get(surveyData.getUserId()).getUserName() : "" : "");
							if (surveyData.getHealthWorkerId() != null && surveyData.getHealthWorkerUserName() != null) {
					            rowData.set(++rowCounter, surveyData.getHealthWorkerUserName());
					        } else {
					            // If healthWorkerUserName is not present, fetch it from the User using healthWorkerId
//					            if (surveyData.getHealthWorkerId() != null) {
//					                User healthWorker = userMap.get(surveyData.getHealthWorkerId());
//					                if (healthWorker != null) {
//					                    rowData.set(3, healthWorker.getUserName());
//					                } else {
//					                	User healthWorkername = mongoTemplate.findById(surveyData.getHealthWorkerId(), User.class);
//					                     rowData.set(3, healthWorkername != null ? healthWorkername.getUserName() : "");
//					                }
//					            } else {
//					                rowData.set(3, ""); 
//					            }
					        	 rowData.set(++rowCounter, "");
					        }
							//rowData.set(3, String.valueOf(surveyData.getHealthWorkerUserName() != null ? surveyData.getHealthWorkerUserName() : ""));
							rowData.set(++rowCounter, String.valueOf(surveyData.getHealthWorkerId() != null ? surveyData.getHealthWorkerId() : ""));
							rowData.set(++rowCounter, surveyData.getCreatedDate());
							if("6b35af9c8d47f9beebc5d0535dc09cd5".equals(surveyExcelGenerationRequest.getCommunityId())) {
								rowData.set(++rowCounter, surveyData.getSocialUID().replace("whatsapp_",""));
								rowData.set(++rowCounter,surveyData.getLastModifiedDate());
								rowData.set(++rowCounter,
										 userMap.get(surveyData.getUserId()) != null ? userMap.get(surveyData.getUserId()).getSurveyDistrict() != null ? userMap.get(surveyData.getUserId()).getSurveyDistrict() : "" : "");
								rowData.set(++rowCounter,
										 userMap.get(surveyData.getUserId()) != null ? userMap.get(surveyData.getUserId()).getSurveyFacility() != null ? userMap.get(surveyData.getUserId()).getSurveyFacility() : "" : "");
							}
							

							
							rowData.set(++rowCounter, String.valueOf(masterSurvey.getName()));
							rowData.set(++rowCounter, "Mobile App");
							rowData.set(++rowCounter, userMap.get(surveyData.getUserId()) != null ? userMap.get(surveyData.getUserId()).getCreatedDate() != null ? userMap.get(surveyData.getUserId()).getCreatedDate() : "" : "");
							
							//boolean checkOptionMap = surveyData.getLanguageId()==null && (surveyExcelGenerationRequest.getLanguageId() == surveyData.getLanguageId());
							boolean checkOptionMap = surveyData.getLanguageId() == null || 
								    (surveyData.getLanguageId() != null && 
								    (surveyExcelGenerationRequest.getLanguageId() == surveyData.getLanguageId()));

							if (surveyData.getQuestionResponse() != null && !surveyData.getQuestionResponse().isEmpty()) {
							    for (QuestionResponse quesResponse : surveyData.getQuestionResponse()) {
							        String questionIdWithPrefix = surveyData.getSurveyId() + "_" + quesResponse.getId().toString();
							       
							      if (surveySectionsQuestionMap.containsKey(questionIdWithPrefix)) { 
							            if (quesResponse.getResponse() != null && quesResponse.getResponse().getValue() != null) {
							                try {
							                    List<Long> caseLangQuestions = questionIterator.get(surveyData.getSurveyId()).get(surveyData.getLanguageId());
							                    List<Long> reqLangQuestions = questionIterator.get(surveyData.getSurveyId()).get(surveyExcelGenerationRequest.getLanguageId());

							                    int index = caseLangQuestions.indexOf(quesResponse.getId());
							                    if (index >= 0 && index < reqLangQuestions.size()) {
							                        Long requestLangQuestionId = reqLangQuestions.get(index);
							                        String questionKey = requestLangQuestionId + "_Parent";

							                        Map<String, String> translatedOptionMap = surveyLanguageQuestionOptionMap
							                                .get(surveyData.getSurveyId())
							                                .get(surveyExcelGenerationRequest.getLanguageId())
							                                .get(questionKey);

							                        JSONArray responseValuesArray = quesResponse.getResponse().getValue();
							                        StringBuilder valueBuilder = new StringBuilder();

							                        for (int j = 0; j < responseValuesArray.size(); j++) {
							                            if (j > 0) valueBuilder.append(", ");

							                            String responseKey = responseValuesArray.getString(j);
							                            String mappedValue = (translatedOptionMap != null && translatedOptionMap.containsKey(responseKey))
							                                    ? translatedOptionMap.get(responseKey)
							                                    : responseKey;

							                            valueBuilder.append(mappedValue);
							                        }

							                       rowData.set(keysIndex.indexOf(questionIdWithPrefix), valueBuilder.toString());  
							                     
							                       //new code starts
							                       if (countyQuestionId != null && countyQuestionId.equals(quesResponse.getId())) {
							                    	    String mergedSubCounty = "";
							                    	    if (quesResponse.getDependentQuestionResponse() != null) {
							                    	        for (QuestionResponse depResp : quesResponse.getDependentQuestionResponse()) {
							                    	            if (depResp.getResponse() != null &&
							                    	                depResp.getResponse().getValue() != null &&
							                    	                depResp.getResponse().getValue().size() > 0) {

							                    	                String depKey = depResp.getId() + "_Dependent";
							                    	                Map<String, String> optMap = surveyLanguageQuestionOptionMap
							                    	                    .get(surveyData.getSurveyId())
							                    	                    .get(surveyExcelGenerationRequest.getLanguageId())
							                    	                    .get(depKey);

							                    	                String optionKey = depResp.getResponse().getValue().getString(0);
							                    	                mergedSubCounty = (optMap != null && optMap.containsKey(optionKey))
							                    	                    ? optMap.get(optionKey)
							                    	                    : optionKey;
							                    	                break;
							                    	            }
							                    	        }
							                    	    }
							                    	    int subCountyColIdx = keysIndex.indexOf("SubCounty_merged");
							                    	    if (subCountyColIdx >= 0) {
							                    	        rowData.set(subCountyColIdx, mergedSubCounty);
							                    	    }
							                    	}//new code ends
							                    }
							                } catch (Exception ex) {
							                    logger.error("Exception while mapping main question ID {}: {}", quesResponse.getId(), ex.getMessage());
							                }

							                // Handle dependent questions
							                if (quesResponse.getDependentQuestionResponse() != null &&
							                    !quesResponse.getDependentQuestionResponse().isEmpty()) {

							                    rowData = addDependentLevelResponse(
							                            quesResponse.getDependentQuestionResponse(), rowData,
							                            keysIndex, surveySectionsQuestionMap,
							                            surveyData.getSurveyId(), surveyData.getLanguageId(),
							                            surveyExcelGenerationRequest.getLanguageId(),
							                            questionIterator, surveyLanguageQuestionOptionMap);
							                }
							            }
							        }
							    }
							}

							
							if(userRegistration.get(surveyData.getUserId())!=null) {
							    for (RegistrationInfo registrationInfo : userRegistration.get(surveyData.getUserId())) {
							        List<String> responseList = registrationInfo.getResponse();
							        if (registrationInfo != null) {
							            String questionName = registrationInfo.getName().trim();
							            String responseValue = String.join(", ", responseList);
							            if (questionName != null && registrationInfo.getResponse()!=null ) {
							            	try {
							                if(registrationQuestionMap.get("Parent"+registrationInfo.getQuestionId().longValue()) != null && !registrationQuestionMap.get("Parent"+registrationInfo.getQuestionId().longValue()).isEmpty()) {
												rowData.set(keysIndex.indexOf("Registration_Parent_" + registrationInfo.getQuestionId().toString()),registrationQuestionMap.get("Parent"+registrationInfo.getQuestionId().longValue()).get(Integer.parseInt(registrationInfo.getResponse().get(0))));
											}else {
												rowData.set(keysIndex.indexOf("Registration_Parent_" + registrationInfo.getQuestionId().toString()),registrationInfo.getResponse().get(0));
											}
							              /// dependent level question data
											if(registrationInfo.getDependentQuestionsList() != null &&registrationInfo.getDependentQuestionsList().size()>0) {
												rowData = addDependentLevelRegistrationResponse(registrationInfo.getDependentQuestionsList(),rowData,keysIndex,surveySectionsQuestionMap,registrationQuestionMap);
											}}
							            	catch(Exception ex)
							            	{
							            		logger.error("Exception for {} , ex {}",registrationInfo.getQuestionId(), ex);
							            	}
							            }
							        }
							    }
							 }			
							//rowEntries.add(rowData);
							
							count=2+counter;
							
							if(rowData != null && rowData.size()>0) {
								//List<Object> surveyQuestionResponse = new LinkedList<Object>();
								Object getData[] = new Object[] {};
								//surveyQuestionResponse.add(rowData);
								getData = rowData.toArray();
								data.put(count.toString(), (Object[]) getData);
								count++;
							}else {
								Object getData[] = {};
								data.put(count.toString(), (Object[]) getData);
								count++;
								
							}
							counter++;
							if(surveyData.getSectionRefId()!=null)
								caseIds.add(surveyData.getSectionRefId());
							else
								caseIds.add(surveyData.getId());
							
						//	logger.info("count {} rowData {} ",count, rowData);
						}
							else {
								rowData = Arrays.asList(data.get(String.valueOf(caseIds.indexOf(surveyData.getSectionRefId())+2)));
								//rowData.set(0, String.valueOf(surveyData.getSectionRefId()));
								boolean checkOptionMap = surveyData.getLanguageId() == null ||(surveyData.getLanguageId()!=null &&(surveyExcelGenerationRequest.getLanguageId() == surveyData.getLanguageId()) );
								if(surveyData.getQuestionResponse() != null && surveyData.getQuestionResponse().size()>0) {
									for(QuestionResponse quesResponse : surveyData.getQuestionResponse()) {
											if(surveySectionsQuestionMap.containsKey(surveyData.getSurveyId() + "_" + quesResponse.getId().toString())) {


												if(quesResponse.getOptionMap() != null && !quesResponse.getOptionMap().isEmpty()) {
												//	Map<String, String> optionMap = questionIds.get(surveyData.getSurveyId()).get(surveyData.getLanguageId()).;
													try {
													if(checkOptionMap)
													{
													rowData.set(keysIndex.indexOf(surveyData.getSurveyId() + "_" + quesResponse.getId().toString()),quesResponse.getOptionMap().get(quesResponse.getResponse().getValue().getString(0)));	
													}
													else
													{
														Map<String,String> optionMap =
																surveyLanguageQuestionOptionMap.get(surveyData.getSurveyId()).get(surveyExcelGenerationRequest.getLanguageId()).get(
																questionIterator.get(surveyData.getSurveyId()).get(surveyExcelGenerationRequest.getLanguageId()).get(questionIterator.get(surveyData.getSurveyId()).get(surveyData.getLanguageId()).indexOf(quesResponse.getId()))+"_"
																+"Parent");
														rowData.set(keysIndex.indexOf(surveyData.getSurveyId() + "_" + quesResponse.getId().toString()),optionMap.get(quesResponse.getResponse().getValue().getString(0)));	
														
													}
													}
													catch(Exception ex)
									            	{
									            		logger.error("Exception for {} , ex {}",quesResponse.getId().toString(), ex);
									            	}
													//rowData.set(keysIndex.indexOf(quesResponse.getId().toString()),quesResponse.getOptionMap().get(quesResponse.getResponse().getValue().getString(0)));
												}else {
													if(quesResponse.getResponse()!=null)
														rowData.set(keysIndex.indexOf(surveyData.getSurveyId() + "_" + quesResponse.getId().toString()),quesResponse.getResponse().getValue().getString(0));
													else
														rowData.set(keysIndex.indexOf(surveyData.getSurveyId() + "_" + quesResponse.getId().toString()),"");
												}
												/// dependent level question data
												if(quesResponse.getDependentQuestionResponse() != null && quesResponse.getDependentQuestionResponse().size()>0) {
													rowData = addDependentLevelResponse(quesResponse.getDependentQuestionResponse(),rowData,keysIndex,surveySectionsQuestionMap,
															surveyData.getSurveyId(),surveyData.getLanguageId(),surveyExcelGenerationRequest.getLanguageId(),questionIterator,surveyLanguageQuestionOptionMap);
												}
											
											}
										}
									}
								if(rowData != null && rowData.size()>0) {
									
									Object getData[] = new Object[] {};
									getData = rowData.toArray();
									data.put(String.valueOf(caseIds.indexOf(surveyData.getSectionRefId())+2), (Object[]) getData);
									
								}else {
									Object getData[] = {};
									data.put(String.valueOf(caseIds.indexOf(surveyData.getSectionRefId())+2), (Object[]) getData);
									
									
								}
												
							}
							//logger.info("count {} rowData {} ",count, rowData);
							}
						surveyList.clear();
						skip+=limit;
						
					}
					//////System.out.println(new Gson().toJson(data));

					CellStyle cellStyle = workbook.createCellStyle();
					CreationHelper createHelper = workbook.getCreationHelper();
					cellStyle.setDataFormat(
					    createHelper.createDataFormat().getFormat("dd-MMM-yy"));
					//Set<String> keyset = data.keySet();
					
					List<String> keyset = new ArrayList<>(data.keySet());
					int counterData = 0;
					int rownum = 0;

					while (counterData < keyset.size()) {
					    int limitTo = Math.min(counterData + 10000, keyset.size());
					    List<String> subList = keyset.subList(counterData, limitTo);

					    for (String key : subList) {
					        Row row = sheet.createRow(rownum++);
					        Object[] objArr = data.get(key);
					        int cellnum = 0;
					        for (Object obj : objArr) {
					            org.apache.poi.ss.usermodel.Cell cell = row.createCell(cellnum++);
					            if (obj instanceof Date) {
					                cell.setCellStyle(cellStyle);
					                cell.setCellValue((Date) obj);
					            } else if (obj instanceof String) {
					                cell.setCellValue((String) obj);
					            } else if (obj instanceof Integer) {
					                cell.setCellValue((Integer) obj);
					            } else if (obj instanceof Long) {
					                cell.setCellValue((Long) obj);
					            }
					        }
					    }

					    counterData = limitTo; // ✅ move to next batch
					}
					
					//				}
				}
			}
					
					try {
						//New Code 
//						String fileName = (surveyExcelGenerationRequest.getRoleId()!=null)?"/survey-" + surveyExcelGenerationRequest.getCommunityId() + "-" + surveyExcelGenerationRequest.getLanguageId() +"-"+surveyExcelGenerationRequest.getRoleId() + ".xlsx":"/survey-" + surveyExcelGenerationRequest.getCommunityId() + "-" + surveyExcelGenerationRequest.getLanguageId() +".xlsx";
//						file = new File(filePathForStore.concat(fileName));
//						File directory = new File(filePathForStore);
//						if (!directory.exists())
//							directory.mkdir();
//
//						FileOutputStream out = new FileOutputStream(filePathForStore.concat(fileName));
//						workbook.write(out);						
//						out.close();
//						new PermissionConfig(file.getPath());
						//old code 
						//FileOutputStream out = new FileOutputStream(filePathForStore + "/survey-" + surveyExcelGenerationRequest.getCommunityId() + "-" + surveyExcelGenerationRequest.getLanguageId() + ".xlsx");						
						//file = new File(filePathForStore + "surveyExcel" + surveyExcelGenerationRequest.getLanguageId() + ".xlsx");
						//file.getParentFile().mkdir();
						
						//Lates with Survey Id 
						StringBuilder fileNameBuilder = new StringBuilder("/survey-")
						        .append(surveyExcelGenerationRequest.getCommunityId())
						        .append("-")
						        .append(surveyExcelGenerationRequest.getLanguageId());

						if (surveyExcelGenerationRequest.getRoleId() != null) {
						    fileNameBuilder.append("-").append(surveyExcelGenerationRequest.getRoleId());
						}

						if (surveyExcelGenerationRequest.getSurveyId() != null) {
						    fileNameBuilder.append("_").append(surveyExcelGenerationRequest.getSurveyId());
						}

						fileNameBuilder.append(".xlsx");

						String fileName = fileNameBuilder.toString();

						file = new File(filePathForStore.concat(fileName));
						File directory = new File(filePathForStore);
						if (!directory.exists()) {
						    directory.mkdir();
						}

						try (FileOutputStream out = new FileOutputStream(filePathForStore.concat(fileName))) {
						    workbook.write(out);
						}
						new PermissionConfig(file.getPath());
						
					} catch (Exception e) {
						e.printStackTrace();
						workbook.dispose();
						workbook.close();
					}
					responseObj.put("success", filePathForDisplay + ((surveyExcelGenerationRequest.getRoleId()!=null)?"/survey-" + surveyExcelGenerationRequest.getCommunityId() + "-" + surveyExcelGenerationRequest.getLanguageId() +"-"+surveyExcelGenerationRequest.getRoleId() + ".xlsx":"/survey-" + surveyExcelGenerationRequest.getCommunityId() + "-" + surveyExcelGenerationRequest.getLanguageId() +".xlsx"));
					
					responseObj.put("fileData", responseObj.getString("success") != null ? fileToByteArray.encoder(responseObj.getString("success")) : null);
					
					
					if(responseObj.getString("success") != null){
						fileData = fileToByteArray.encoder(responseObj.getString("success"));	
					}
					
					response.setPath(responseObj.getString("success"));
					
					response.setFileData(responseObj.getString("success") != null ? fileData : null);
					workbook.dispose();
					workbook.close();
				
			} catch (Exception e) {
				e.printStackTrace();
			}finally {
				try {
					masterSurveyMap = null;
					responseObj = null;
					 surveyList = null;
					 questionIterator = null ;
					 surveyLanguageQuestionOptionMap= null;

					 workbook.dispose();
					    workbook.close();
					    data = null;

					
				}catch(Exception e) {
					
				}
				
			}
			return response;
		}
		
		
		//new code for AMR Filter
		private Set<Long> resolveFilteredUserIds(String communityId,String districtValue,String facilityValue) {
		   
		    if (facilityValue == null && districtValue == null) return Collections.emptySet();

		    Criteria c = Criteria.where("communityId").is(communityId)
		            .and("isActive").is(true)
		            .and("socialUID").regex("^whatsapp_");
		    if (facilityValue != null)
		    	{c.and("surveyFacility").is(facilityValue);
		    	}
		    if (districtValue != null)
		    	{c.and("surveyDistrict").regex(districtValue);
		    	}

		    Query q = new Query(c);
		    q.fields().include("_id"); // ⚡ only fetch ids
		    return mongoTemplate.find(q, User.class)
		            .stream().map(User::getId).collect(Collectors.toSet());
		}

//		quesResponse.getDependentQuestionResponse(),rowData,keysIndex,surveySectionsQuestionMap,checkOptionMap,
//		surveyData.getSurveyId(),surveyData.getLanguageId(),surveyExcelGenerationRequest.getLanguageId(),questionIterator,surveyLanguageQuestionOptionMap
		private List<Object> addDependentLevelResponse(List<QuestionResponse> dependentQuestionResponse,
		        List<Object> rowData, List keysIndex, Map<String, String> surveySectionsQuestionMap,
		        Long surveyId, Long caseLanguageId, Long requestLanguageId,
		        Map<Long, Map<Long, List<Long>>> questionIterator,
		        Map<Long, Map<Long, Map<String, Map<String, String>>>> surveyLanguageQuestionOptionMap) {

		    for (QuestionResponse dependentQuestionsResponse : dependentQuestionResponse) {
		        try {
		            if (dependentQuestionsResponse.getResponse() == null ||
		                dependentQuestionsResponse.getResponse().getValue() == null) {
		                continue;
		            }

		            List<Long> caseLangQuestions = questionIterator.get(surveyId).get(caseLanguageId);
		            List<Long> reqLangQuestions = questionIterator.get(surveyId).get(requestLanguageId);
		            int questionIndex = caseLangQuestions.indexOf(dependentQuestionsResponse.getId());

		            if (questionIndex < 0 || questionIndex >= reqLangQuestions.size()) {
		                continue; // Skip if mapping not found
		            }

		            Long reqLangQuestionId = reqLangQuestions.get(questionIndex);
		            String questionIdWithPrefix = surveyId + "_" + reqLangQuestionId;

		            if (surveySectionsQuestionMap.containsKey(questionIdWithPrefix)) {
		                String questionKey = reqLangQuestionId + "_Dependent";

		                Map<String, String> translatedOptionMap = surveyLanguageQuestionOptionMap
		                        .get(surveyId)
		                        .get(requestLanguageId)
		                        .get(questionKey);

		                JSONArray responseValuesArray = dependentQuestionsResponse.getResponse().getValue();
		                StringBuilder valueBuilder = new StringBuilder();

		                for (int i = 0; i < responseValuesArray.size(); i++) {
		                    if (i > 0) {
		                        valueBuilder.append(", ");
		                    }

		                    String responseKey = responseValuesArray.getString(i);
		                    String mappedValue = (translatedOptionMap != null && translatedOptionMap.containsKey(responseKey))
		                            ? translatedOptionMap.get(responseKey)
		                            : responseKey;

		                    valueBuilder.append(mappedValue);
		                }

		                rowData.set(keysIndex.indexOf(questionIdWithPrefix), valueBuilder.toString());
		            }

		            // Recursively handle further nested dependent questions
		            if (dependentQuestionsResponse.getDependentQuestionResponse() != null &&
		                !dependentQuestionsResponse.getDependentQuestionResponse().isEmpty()) {

		                rowData = addDependentLevelResponse(
		                        dependentQuestionsResponse.getDependentQuestionResponse(),
		                        rowData, keysIndex, surveySectionsQuestionMap,
		                        surveyId, caseLanguageId, requestLanguageId,
		                        questionIterator, surveyLanguageQuestionOptionMap);
		            }

		        } catch (Exception e) {
		            logger.error("Exception while processing dependent question ID {}: {}", 
		                         dependentQuestionsResponse.getId(), e.getMessage());
		        }
		    }

		    return rowData;
		}

		
		
		private List<Object> addDependentLevelRegistrationResponse(List<RegistrationInfo> dependentQuestionResponse,
				List<Object> rowData, List keysIndex, Map<String, String> surveySectionsQuestionMap,
				Map<String, Map<Integer, String>> registrationQuestionMap) {

			for (RegistrationInfo dependentQuestionsResponse : dependentQuestionResponse) {
				try {
					if (dependentQuestionsResponse.getResponse() == null
							|| dependentQuestionsResponse.getResponse().isEmpty()) {
						continue;
					}

					String questionIdPrefix = "Registration_" + dependentQuestionsResponse.getQuestionId();
					
					
					 //  new detecting sub-county by commonIdentifier
		            boolean isSubCounty = "Sub-County Reg"
		                    .equalsIgnoreCase(dependentQuestionsResponse.getCommonIdentifier());

		            if (isSubCounty) {
		                // taking index value form keyIndex to put value in "Registration SubCounty" column
		                int index = keysIndex.indexOf("Registration SubCounty");
		                if (index >= 0) {
		                	// here i am getting user selected response value[10] -> 10
		                    String responseValue = dependentQuestionsResponse.getResponse().get(0);
		                    //based on the dependentQuestionsID -> taking the option map from the registrationQuestionMap 
		                    Map<Integer, String> options = registrationQuestionMap
		                            .get(dependentQuestionsResponse.getQuestionId().toString()); // "317"
		                    if (options != null) {
		                    	//based on the response value
		                        String mappedValue = options.get(Integer.parseInt(responseValue));
		                        rowData.set(index, mappedValue); //  'value inserted
		                    }
		                }
					
		            } else if (surveySectionsQuestionMap.containsKey(questionIdPrefix)) {
                          int index = keysIndex.indexOf(questionIdPrefix);
				                
						if (dependentQuestionsResponse.getOptionMap() != null
								&& !dependentQuestionsResponse.getOptionMap().isEmpty()) {				
							String responseValue = dependentQuestionsResponse.getResponse().get(0);
							
							Map<Integer,String> options = registrationQuestionMap
									.get(dependentQuestionsResponse.getQuestionId().toString());
							
//							String mappedValue = registrationQuestionMap
//									.get(dependentQuestionsResponse.getQuestionId().longValue())
							if(options != null) {
								String mappedValue = options.get(Integer.parseInt(responseValue));
								rowData.set(index, mappedValue);
							}
									//.get(Integer.parseInt(responseValue));
						//	rowData.set(index, mappedValue);
						} 
						else {
							rowData.set(index, dependentQuestionsResponse.getResponse().get(0));
						}
					}

					if (dependentQuestionsResponse.getDependentQuestionsList() != null
							&& !dependentQuestionsResponse.getDependentQuestionsList().isEmpty()) {
						rowData = addDependentLevelRegistrationResponse(
								dependentQuestionsResponse.getDependentQuestionsList(), rowData, keysIndex,
								surveySectionsQuestionMap, registrationQuestionMap);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			return rowData;
		}

		
		private Map<String, String> addDependentQuestions(List<DependentQuestionsResponse> dependentQuestionsList,
				Map<String, String> surveySectionsQuestionMap, Long surveyId) {

			for (DependentQuestionsResponse dependentQuestionsResponse : dependentQuestionsList) {
				try {
					if (dependentQuestionsResponse.getIsActive() == null || !dependentQuestionsResponse.getIsActive()) {
						continue;
					}

					String uniqueIdentifier = surveyId + "_" + dependentQuestionsResponse.getId();
					
					surveySectionsQuestionMap.put(uniqueIdentifier, dependentQuestionsResponse.getQuestion());

					List<DependentQuestionsResponse> nestedQuestions = dependentQuestionsResponse
							.getDependentQuestionsList();
					if (nestedQuestions != null && !nestedQuestions.isEmpty()) {
						surveySectionsQuestionMap = addDependentQuestions(nestedQuestions, surveySectionsQuestionMap,
								surveyId);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			return surveySectionsQuestionMap;
		}


		
		private Map<String, Map<Integer, String>> addRegistrationDependentQuestions(
				List<RegistrationDependentQuestionsResponse> dependentQuestionsList,
				Map<String, Map<Integer, String>> registrationQuestionMap, Map<String, String> surveySectionsQuestionMap,
				String prefixKey) {
		
			
			for (RegistrationDependentQuestionsResponse dependentQuestionsResponse : dependentQuestionsList) {
				try {
					if (dependentQuestionsResponse.getIsActive() == null || !dependentQuestionsResponse.getIsActive()) {
						continue;
					}
					

					String uniqueIdentifier = prefixKey + "_" + dependentQuestionsResponse.getSubQuestionId();
					
					//new
				
  				if ( !"Sub-County Reg".equalsIgnoreCase(dependentQuestionsResponse.getCommonIdentifier())) {
				      //  && !"Facility Reg".equalsIgnoreCase(dependentQuestionsResponse.getCommonIdentifier())) {

					    surveySectionsQuestionMap.put(uniqueIdentifier, dependentQuestionsResponse.getQuestion());
					}else {
					
						if(!surveySectionsQuestionMap.containsValue("Reg Sub-County")) {
						surveySectionsQuestionMap.put("Registration SubCounty" , "Reg Sub-County");
						
						}
					}
					//end new
				//	surveySectionsQuestionMap.put(uniqueIdentifier, dependentQuestionsResponse.getQuestion());
					
					

					Map<Integer, String> optionMap = dependentQuestionsResponse.getOptionMap();
					registrationQuestionMap.put(dependentQuestionsResponse.getSubQuestionId().toString(), optionMap);

					List<RegistrationDependentQuestionsResponse> nestedQuestions = dependentQuestionsResponse
							.getDependentQuestionsList();
					if (nestedQuestions != null && !nestedQuestions.isEmpty()) {
						registrationQuestionMap = addRegistrationDependentQuestions(nestedQuestions,
								registrationQuestionMap, surveySectionsQuestionMap, prefixKey);
					}
				} catch (Exception e) {
					e.printStackTrace();				}
			}
			return registrationQuestionMap;
		}

		
		@Override
		public Map<String,Long> globalSurveyCounters(
				CountOfHealthWorkerIdsBySurveyIdRequest countOfHealthWorkerIdsBySurveyIdRequest, UserDTO userDTO)
		{

			Map<String, Long> response = new HashMap<>();

			// Total Enagaged - Applicant+ Guestuser // Total CLM Interviews conducted -
//			  Unique Section Wise Surveys raised // Total Number of data collectors -
//			  Unique healthworkers raised Cases
			
			
			

			// userQuery also used to Find Active Surveys for  Total Enagaged 
			Query userQuery = new Query(
					Criteria.where("communityId").is(countOfHealthWorkerIdsBySurveyIdRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true))
					.addCriteria(new Criteria().orOperator(Criteria.where("specialSurvey").is(null),
							Criteria.where("specialSurvey").is(false)));
			
			Set<Long> activeSurveyIds = mongoTemplate.find(userQuery,MasterSurvey.class).stream().map(MasterSurvey::getSurveyId).collect(Collectors.toSet());
			List<String> roleType = new ArrayList<String>() {
				{
					add("Applicant");
					add("GuestUser");
					add("Patient");
					add("MDR-TB");
					add("DS-TB");
				}
			};
			userQuery.addCriteria(Criteria.where("roleType").in(roleType));
			
			
			// countQuery For Unique Section Wise Surveys raised  Unique healthworkers raised Cases
			Query countQuery = new Query(
					Criteria.where("communityId").is(countOfHealthWorkerIdsBySurveyIdRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true));

			
			if(null != countOfHealthWorkerIdsBySurveyIdRequest.getLocationFilters())
			{
				Criteria criteria=new Criteria();
				if(null != countOfHealthWorkerIdsBySurveyIdRequest.getLocationFilters().getDistrict() && !countOfHealthWorkerIdsBySurveyIdRequest.getLocationFilters().getDistrict().isEmpty())
				{
					criteria.and("locationDetails.district").in(countOfHealthWorkerIdsBySurveyIdRequest.getLocationFilters().getDistrict());
					userQuery.addCriteria(criteria);
					countQuery.addCriteria(criteria);
				}
				else if(null != countOfHealthWorkerIdsBySurveyIdRequest.getLocationFilters().getProvince() && !countOfHealthWorkerIdsBySurveyIdRequest.getLocationFilters().getProvince().isEmpty())
				{
					criteria.and("locationDetails.province").in(countOfHealthWorkerIdsBySurveyIdRequest.getLocationFilters().getProvince());
					userQuery.addCriteria(criteria);
					countQuery.addCriteria(criteria);
				}
				else if(null != countOfHealthWorkerIdsBySurveyIdRequest.getLocationFilters().getCountry() && !countOfHealthWorkerIdsBySurveyIdRequest.getLocationFilters().getCountry().isEmpty())
				{
					criteria.and("locationDetails.country").in(countOfHealthWorkerIdsBySurveyIdRequest.getLocationFilters().getCountry());
					userQuery.addCriteria(criteria);
					countQuery.addCriteria(criteria);
				}
				}
			
			
			if (countOfHealthWorkerIdsBySurveyIdRequest.getDateFilter() != null
					&& countOfHealthWorkerIdsBySurveyIdRequest.getDateFilter().getFrom() != null
					&& countOfHealthWorkerIdsBySurveyIdRequest.getDateFilter().getTo() != null) {
				countQuery.addCriteria(Criteria.where("createdDate")
						.gte(countOfHealthWorkerIdsBySurveyIdRequest.getDateFilter().getFrom())
						.lte(countOfHealthWorkerIdsBySurveyIdRequest.getDateFilter().getTo()));
				userQuery.addCriteria(Criteria.where("createdDate")
						.gte(countOfHealthWorkerIdsBySurveyIdRequest.getDateFilter().getFrom())
						.lte(countOfHealthWorkerIdsBySurveyIdRequest.getDateFilter().getTo()));
			}
			
			response.put("OverAllUserCount",mongoTemplate.count(userQuery,User.class));
			
			
			//Add for geting Raised Survey with active Master Survey 
			countQuery.addCriteria(Criteria.where("surveyId").in(activeSurveyIds));
			
			//Criteria for Unique Section Wise OverAll
			Long sectionWiseUniqueCount = (long) new HashSet<>(
					mongoTemplate.findDistinct(countQuery, "sectionRefId", "caseset_survey", Long.class)).size();
			
			//count for Unique HealthWorker
			Long sectionWiseUniqueHealthWorker = (long) new HashSet<>(
					mongoTemplate.findDistinct(countQuery, "healthWorkerId", "caseset_survey", Long.class)).size();
			
			
			//Criteria for No Section Available 
			countQuery.addCriteria(Criteria.where("sectionRefId").is(null));
			Long nonSectionOverAll = mongoTemplate.count(countQuery, CaseSetSurvey.class);
			
			//Total for Both 
			response.put("SurveyCount",sectionWiseUniqueCount+nonSectionOverAll);
			
			response.put("UniqueHealthworkerSurveyRaised",sectionWiseUniqueHealthWorker);

			return response;
			}

	@Override
	public GetAvailabilityofTBDrugsResponse getAvailabilityofTBDrugs(GetAvailabilityofTBDrugsRequest getAvailabilityofTBDrugsRequest, UserDTO userDTO) {
		GetAvailabilityofTBDrugsResponse getAvailabilityofTBDrugsResponse = new GetAvailabilityofTBDrugsResponse();

		try {
			// List to hold SurveyAggregatedData 
			List<SurveyAggregatedData> casesList = new LinkedList<>();

			// Query to fetch active SurveyAggregatedData based on communityId
			Query query = new Query(Criteria.where("communityId").is(getAvailabilityofTBDrugsRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true));
			query.with(Sort.by(Sort.Direction.DESC, "_id"));
			query.addCriteria(Criteria.where("surveyStatus").ne("Draft"));
			query.addCriteria(Criteria.where("surveyId").is(298L));
			
			if(null != getAvailabilityofTBDrugsRequest.getDateFilter()
					&& null != getAvailabilityofTBDrugsRequest.getDateFilter().getFrom() 
					&& null != getAvailabilityofTBDrugsRequest.getDateFilter().getTo())
			{
				query.addCriteria(Criteria.where("caseRaisedDate").gte(getAvailabilityofTBDrugsRequest.getDateFilter().getFrom()).lte(getAvailabilityofTBDrugsRequest.getDateFilter().getTo()));
				
			}
			casesList = mongoTemplate.find(query, SurveyAggregatedData.class);

			// Add condition to check userAggregatedData is not null and get distinct userIds
			
			
			query.addCriteria(Criteria.where("userAggregatedData").ne(null));
			query.fields().include("userAggregatedData.userId");

			// Fetch distinct userIds
			long distinctUserCount = mongoTemplate.getCollection("surveyAggregatedData")
					.distinct("userAggregatedData.userId", query.getQueryObject(), Long.class)
					.into(new ArrayList<>()).size();
			long surveyCount = casesList.size();
			// Map to count province and district occurrences
			Map<String, Long> provinceCountMap = new HashMap<>();
			Map<String, Long> districtCountMap = new HashMap<>();
			Map<String, Long> healthFacilityCountMap = new HashMap<>();

			// Map to hold commonIdentifiers and expected response for simple cases
			Map<String, String> commonIdentifier = new HashMap<>();
			commonIdentifier.put("Drug StockOut", "option_1");
			commonIdentifier.put("Accessibility to TB drug", "option_2");
			commonIdentifier.put("Types of TB", "Types of TB");
			commonIdentifier.put("Types of Test", "Types of Test");

			// Initialize maps to hold question mappings and counts
			Map<String, List<SurveyDependentQuestions>> identifiersQuestionMapping = new HashMap<>();
			Map<String, List<SurveySectionQuestions>> identifiersQuestionMappingforSurveySection = new HashMap<>();
			Map<String, Map<String, Long>> identifierCountMap = new HashMap<>();

			// Process identifiers for counting specific options
			for (String identifier : commonIdentifier.keySet()) {
			    List<SurveyDependentQuestions> surveyDependentQuestions = surveyDependentQuestionsRepository.findByCommonIdentifierAndIsActiveIsTrue(identifier);
			    List<SurveySectionQuestions> surveySectionQuestions = surveySectionQuestionsRepository.findByCommonIdentifierAndIsActiveIsTrue(identifier);
			    
			    // Initialize option count map for each identifier
			    Map<String, Long> optionCountMap = new HashMap<>();

			    // For surveyDependentQuestions
			    if (!surveyDependentQuestions.isEmpty()) {
			        identifiersQuestionMapping.put(identifier, surveyDependentQuestions);
			        for (SurveyDependentQuestions surveyDependentQuestion : surveyDependentQuestions) {
			            if (surveyDependentQuestion.getLanguageId() == getAvailabilityofTBDrugsRequest.getLanguageId()) {
			                for (String optionKey : surveyDependentQuestion.getOptionMap().keySet()) {
			                    String humanReadableOption = surveyDependentQuestion.getOptionMap().get(optionKey);
			                    optionCountMap.put(humanReadableOption, 0L); 
			                }
			            }
			        }
			    }

			    // For surveySectionQuestions
			    if (!surveySectionQuestions.isEmpty()) {
			        identifiersQuestionMappingforSurveySection.put(identifier, surveySectionQuestions);
			        for (SurveySectionQuestions surveySectionQuestion : surveySectionQuestions) {
			            if (surveySectionQuestion.getLanguageId() == getAvailabilityofTBDrugsRequest.getLanguageId()) {
			                for (String optionKey : surveySectionQuestion.getOptionMap().keySet()) {
			                    String humanReadableOption = surveySectionQuestion.getOptionMap().get(optionKey);
			                    optionCountMap.put(humanReadableOption, 0L); 
			                }
			            }
			        }
			    }
			    
			    // Store the option count map for the current identifier
			    identifierCountMap.put(identifier, optionCountMap);
			}
			
			
			// Iterate over the survey list
			for (SurveyAggregatedData survey : casesList) {
				
				// Process identifiers and count responses
			    List<SurveyQuestions> surveyQuestions = survey.getSurveyQuestionsList();
			    
			    // Iterate over each identifier and its questions
			    for (String identifier : identifiersQuestionMapping.keySet()) {
			        List<SurveyDependentQuestions> dependentQuestions = identifiersQuestionMapping.get(identifier);
			        
			        // Get the question with the default language for this identifier
			        SurveyDependentQuestions questionWithDefaultLang = dependentQuestions.stream().filter(question -> question.getLanguageId() == getAvailabilityofTBDrugsRequest.getLanguageId()).findFirst().orElse(null);
			        Map<String, Long> currentCountMap = identifierCountMap.get(identifier); // Fetch the count map for the current identifier
			        // Reset the question count map for the current identifier
			        for (SurveyDependentQuestions questionWithOtherLang : dependentQuestions) {
			            for (SurveyQuestions surveyQuestion : surveyQuestions) {
			                if (surveyQuestion.getQuestionId().equals(questionWithOtherLang.getId())){
			                    List<String> responses = (surveyQuestion.getResponse()!=null&& !surveyQuestion.getResponse().isEmpty())?surveyQuestion.getResponse():null;
			                    if (responses != null && !responses.isEmpty() && responses.size()>0) {	
			                        String responseOption = responses.get(0).trim();
			                        if (responseOption != null && !responseOption.trim().isEmpty()) {
			                            String selectedResponse = questionWithDefaultLang.getOptionMap().get(responseOption);
			                            if (currentCountMap.containsKey(selectedResponse)) {
			                                currentCountMap.put(selectedResponse, currentCountMap.getOrDefault(selectedResponse, 0L) + 1);
			                            }
			                        }
			                       
			                    }
			                }
			            }
			        }
			        // Store the updated counts back in identifierCountMap
			        identifierCountMap.put(identifier, currentCountMap);
			    }
			 
			    
			    for (String identifier : identifiersQuestionMappingforSurveySection.keySet()) {
			    	List<SurveySectionQuestions> dependentQuestions = identifiersQuestionMappingforSurveySection.get(identifier);
			        // Get the question with the default language for this identifier
			        SurveySectionQuestions questionWithDefaultLang = dependentQuestions.stream().filter(question -> question.getLanguageId() == getAvailabilityofTBDrugsRequest.getLanguageId()).findFirst().orElse(null);
			        Map<String, Long> currentCountMap = identifierCountMap.get(commonIdentifier.get(identifier)); // Fetch the count map for the current identifier
			        // Reset the question count map for the current identifier
			        
		            for (SurveyQuestions surveyQuestion : surveyQuestions) {
		                if (surveyQuestion.getQuestionId().equals(questionWithDefaultLang.getSurveySectionQuestionId())) {
		                    List<String> responses = surveyQuestion.getResponse();
		                    if (!responses.isEmpty()) {
		                        String responseOption = responses.get(0).trim();
		                        if (responseOption != null && !responseOption.trim().isEmpty()) {
			                        String selectedResponse = questionWithDefaultLang.getOptionMap().get(responseOption);
			                        if (currentCountMap.containsKey(selectedResponse)) {
			                            currentCountMap.put(selectedResponse, currentCountMap.getOrDefault(selectedResponse, 0L) + 1);
			                        }
		                        }
		                    }
		                }
			        }
			        // Store the updated counts back in identifierCountMap
			        identifierCountMap.put(identifier, currentCountMap); 
			    }
			}

			  
			// Map to count district occurrences within each province
			Map<String, Map<String, Long>> provinceDistrictCountMap = new HashMap<>();
			
			// Iterate over each survey case to check the questionId and responses
			for (SurveyAggregatedData survey : casesList) {
				List<SurveyQuestions> questions = survey.getSurveyQuestionsList();
				String selectedProvince = null;

				for (SurveyQuestions question : questions) {
					// Look for province question (ID: 3040) and get the province name from optionMap
					if (question.getQuestionId().equals(3040L)) {
						List<String> provinceResponses = question.getResponse();
						if (!provinceResponses.isEmpty()) {
							String provinceOption = provinceResponses.get(0);
							selectedProvince = question.getOptionMap().get(provinceOption);
						}
					}
				}

				// Step 2: If a province was found, look for the corresponding sub-question (e.g., "Kinshasa")
				if (selectedProvince != null) {
					for (SurveyQuestions question : questions) {
						// Check if the questionName matches the selectedProvince (e.g., "Kinshasa")
						if (question.getQuestionName().equals(selectedProvince)) {
							List<String> subResponses = question.getResponse();

							// Initialize the district map for the selected province if it doesn't exist
							provinceDistrictCountMap.putIfAbsent(selectedProvince, new HashMap<>());
							districtCountMap = provinceDistrictCountMap.get(selectedProvince);

							// Step 3: Count sub-responses
							for (String subResponse : subResponses) {
								String subLocation = question.getOptionMap().get(subResponse); // Map sub-option to district (e.g., Kasa-Vubu)
								if (subLocation != null) {
									// Increment the count for the sub-location (district)
									districtCountMap.put(subLocation, districtCountMap.getOrDefault(subLocation, 0L) + 1);
								}
							}

						}
					}
				}

			            List<SurveyQuestions> surveyQuestions = survey.getSurveyQuestionsList();
			            String selectedHealthFacility = null;

			            for (SurveyQuestions question : surveyQuestions) {
			                if (question.getQuestionId().equals(6739L)) {
			                    List<String> facilityResponses = question.getResponse();
			                    if (!facilityResponses.isEmpty()) {
			                        selectedHealthFacility = question.getOptionMap().get(facilityResponses.get(0));
			                        if (selectedHealthFacility != null) {
			                        	healthFacilityCountMap.put(
			                                selectedHealthFacility,
			                                healthFacilityCountMap.getOrDefault(selectedHealthFacility, 0L) + 1
			                            );
			                        }
			                    }
			                }
			            }
			        
				
				
				
		// If a province was found, update the province count map
				if (selectedProvince != null) {
					provinceCountMap.put(selectedProvince, provinceCountMap.getOrDefault(selectedProvince, 0L) + 1);
				}
			}
			
			Map<String, Long> responseMap = new HashMap<>();
			responseMap.put("Accessibility to TB drug",identifierCountMap.get("Accessibility to TB drug").get("No"));
			responseMap.put("Drug StockOut",identifierCountMap.get("Drug StockOut").get("Yes"));
			
			Map<String, Map<String, Long>> responseMapcomplex = identifierCountMap.entrySet().stream()
				    .filter(entry -> entry.getKey().equals("Types of Test") || entry.getKey().equals("Types of TB"))
				    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

			
			

			// Get top 3 provinces and districts excluding null values
			provinceCountMap = provinceCountMap.entrySet().stream()
					.filter(entry -> entry.getKey() != null)
					.sorted((entry1, entry2) -> Long.compare(entry2.getValue(), entry1.getValue()))
					.limit(3)
					.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (oldValue, newValue) -> oldValue, LinkedHashMap::new));

			districtCountMap = districtCountMap.entrySet().stream()
					.filter(entry -> entry.getKey() != null)
					.sorted((entry1, entry2) -> Long.compare(entry2.getValue(), entry1.getValue()))
					.limit(3)
					.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (oldValue, newValue) -> oldValue, LinkedHashMap::new));

			   healthFacilityCountMap = healthFacilityCountMap.entrySet().stream()
			            .sorted((entry1, entry2) -> Long.compare(entry2.getValue(), entry1.getValue()))
			            .limit(3)
			            .collect(Collectors.toMap(
			                Map.Entry::getKey,
			                Map.Entry::getValue,
			                (oldValue, newValue) -> oldValue,
			                LinkedHashMap::new
			            ));
			
			
			// Prepare the final response
			getAvailabilityofTBDrugsResponse.setProvinceCount(provinceCountMap);
			getAvailabilityofTBDrugsResponse.setDistrictCount(districtCountMap);
			getAvailabilityofTBDrugsResponse.setDistinctUserCount(distinctUserCount);
	        getAvailabilityofTBDrugsResponse.setHealthFacilityCount(healthFacilityCountMap);
			getAvailabilityofTBDrugsResponse.setIdentifierCount(responseMap);
			getAvailabilityofTBDrugsResponse.setComplexIdentifierCounts(responseMapcomplex);
			getAvailabilityofTBDrugsResponse.setSurveyCount(surveyCount);
			
		} catch (Exception e) {
			e.printStackTrace();
		}

		return getAvailabilityofTBDrugsResponse;
	}
	
	@Override
	public GetNewIndicatorsForStigmaSurveyResponse getNewIndicatorsForStigmaSurvey(
			GetNewIndicatorsForStigmaSurveyRequest getNewIndicatorsForStigmaSurveyRequest, UserDTO userDTO) {
		
		GetNewIndicatorsForStigmaSurveyResponse getNewIndicatorsForStigmaSurveyResponse = new GetNewIndicatorsForStigmaSurveyResponse();
		try {
			

			Query query1 = new Query(Criteria.where("communityId").is(getNewIndicatorsForStigmaSurveyRequest.getCommunityId()));
				//query1.addCriteria(Criteria.where("userAggregatedData.userId").ne(null))
				//.addCriteria(Criteria.where("surveyStatus").ne("Draft")).with(Sort.by(Sort.Direction.DESC, "_id"))
			query1.addCriteria(Criteria.where("surveyId").is(getNewIndicatorsForStigmaSurveyRequest.getSurveyId()));					
			List<SurveyAggregatedData>surveyList = new ArrayList<>();
			surveyList=mongoTemplate.find(query1,SurveyAggregatedData.class);
			
			//User Count who take survey
			long distinctUserCount = mongoTemplate.getCollection("surveyAggregatedData")
	                .distinct("userAggregatedData.userId", query1.getQueryObject(), Long.class)
	                .into(new ArrayList<>()).size();
			////System.out.println(surveyList.size());

			// Map to count province and district occurrences
			Map<String, List<SurveyDependentQuestions>> identifiersQuestionMapping = new HashMap<>();
			Map<String, Map<String, Long>> identifierCountMap = new HashMap<>();
			Map<String, List<SurveySectionQuestions>> identifiersQuestionMappingforSurveySection = new HashMap<>();
			Map<String, List<RegistrationQuestions>> identifiersQuestionMappingforRegistration = new HashMap<>();
			Map<String, List<RegistrationDependentQuestions>> identifiersQuestionMappingforRegistrationDependent = new HashMap<>();

			// Process identifiers for counting specific options
			Map<String, String> identifiers = new HashMap<>();
			
			identifiers.put("Can you share when was the very first time you felt stigmatized?","Top_three_places_felt_stigmatized");			
			identifiers.put("Does any of the below situation correspond with you when you felt stigmatised? You may select more than 1.","Top_three_situation_user_stigmatized");
			identifiers.put("Have you ever felt stigmatized because you have/had TB?","No_of_people_feeling_stigmatized");
			identifiers.put("How do you think TB stigma can be reduced? Select the options which corresponds most with you. ","Top_three_suggestions_combat_Stigma");
			identifiers.put("Key Population","Disaggregation_of_KVPs");
			
			Map<String, Long> provinceCounts = new HashMap<>();
	        Map<String, Long> districtCounts = new HashMap<>();
			
			List<SurveyDependentQuestions> surveyDependentQuestions = null;
			List<SurveySectionQuestions> surveySectionQuestions = null;
			List<RegistrationQuestions> registrationQuestions = null;
			List<RegistrationDependentQuestions> registrationDependentQuestions = null;
			// Fetch SurveyDependentQuestions once per identifier
			for (String identifier : identifiers.keySet()) {
			    surveyDependentQuestions = surveyDependentQuestionsRepository.findByCommonIdentifierAndIsActiveIsTrue(identifier);
			    surveySectionQuestions = surveySectionQuestionsRepository.findByCommonIdentifierAndIsActiveIsTrue(identifier);
			    registrationQuestions = registrationQuestionsRepository.findByCommunityIdAndCommonIdentifierAndAndIsActiveTrue(getNewIndicatorsForStigmaSurveyRequest.getCommunityId(),identifier);
			    registrationDependentQuestions = registrationDependentQuestionsRepository.findByCommunityIdAndCommonIdentifierAndAndIsActiveTrue(getNewIndicatorsForStigmaSurveyRequest.getCommunityId(),identifier);
			    // Initialize option count map for each identifier
			    //for surveyDependentQuestions
			    Map<String, Long> optionCountMap = new HashMap<>();
			    if(!surveyDependentQuestions.isEmpty()) {
			    	identifiersQuestionMapping.put(identifier, surveyDependentQuestions);
			    	for(SurveyDependentQuestions surveyDependentQuestion:surveyDependentQuestions) {
			    		if(surveyDependentQuestion.getLanguageId()== getNewIndicatorsForStigmaSurveyRequest.getLanguageId()) {
			    			for (String optionKey : surveyDependentQuestion.getOptionMap().keySet()) {
						        String humanReadableOption = surveyDependentQuestion.getOptionMap().get(optionKey);
						        optionCountMap.put(humanReadableOption, 0L);
						    }
			    		}
			    	}
			    }
			  //for surveySectionQuestions
			    if(!surveySectionQuestions.isEmpty()) {
			    	identifiersQuestionMappingforSurveySection.put(identifier, surveySectionQuestions);
			    	for(SurveySectionQuestions surveySectionQuestion: surveySectionQuestions) {
			    		if(surveySectionQuestion.getLanguageId()==getNewIndicatorsForStigmaSurveyRequest.getLanguageId()) {
			    			for (String optionKey : surveySectionQuestion.getOptionMap().keySet()) {
						        String humanReadableOption = surveySectionQuestion.getOptionMap().get(optionKey);
						        optionCountMap.put(humanReadableOption, 0L);
						    }
			    		}
			    	}
				    	
			    }
			  //for registrationQuestions
			    if(!registrationQuestions.isEmpty()) {
			    	identifiersQuestionMappingforRegistration.put(identifier, registrationQuestions);
			    	for(RegistrationQuestions registrationQuestion:registrationQuestions) {
			    		if(registrationQuestion.getLanguageId()==getNewIndicatorsForStigmaSurveyRequest.getLanguageId()) {
			    			for (Integer optionKey : registrationQuestion.getOptionMap().keySet()) {
						        String humanReadableOption = registrationQuestion.getOptionMap().get(optionKey);
						        optionCountMap.put(humanReadableOption, 0L);
						    }
			    		}
			    	}	
			    }
			    
			  //for registrationDependaentQuestions
			    if(!registrationDependentQuestions.isEmpty()) {
			    	identifiersQuestionMappingforRegistrationDependent.put(identifier, registrationDependentQuestions);
			    	for(RegistrationDependentQuestions registrationDependentQuestion:registrationDependentQuestions) {
			    		if(registrationDependentQuestion.getLanguageId()==getNewIndicatorsForStigmaSurveyRequest.getLanguageId()) {
			    			for (Integer optionKey : registrationDependentQuestion.getOptionMap().keySet()) {
						        String humanReadableOption = registrationDependentQuestion.getOptionMap().get(optionKey);
						        optionCountMap.put(humanReadableOption, 0L);
						    }
			    		}
			    	} 	
			    }
			    identifierCountMap.put(identifiers.get(identifier), optionCountMap);
			}
			
			
			// Iterate over the survey list
			for (SurveyAggregatedData survey : surveyList) {
			    if(survey.getUserAggregatedData()!=null &&survey.getUserAggregatedData().getUserRegistrationQuestionList()!=null) {
				    List<UserRegistrationQuestion> questions = survey.getUserAggregatedData().getUserRegistrationQuestionList();
				    			    
				    if (survey != null && survey.getUserAggregatedData() != null) {
		                if (survey.getUserAggregatedData().getLocationDetails() != null) {
		                    String province = survey.getUserAggregatedData().getLocationDetails().getProvince();
		                    String district = survey.getUserAggregatedData().getLocationDetails().getDistrict();
		                    if (province != null) provinceCounts.put(province, provinceCounts.getOrDefault(province, 0L) + 1);
		                    if (district != null) districtCounts.put(district, districtCounts.getOrDefault(district, 0L) + 1);
		                }
		            }
				    
				    //dependent question 
				    for (String identifier : identifiersQuestionMappingforRegistrationDependent.keySet()) {
				    	List<RegistrationDependentQuestions> dependentQuestions = identifiersQuestionMappingforRegistrationDependent.get(identifier);
				        // Get the question with the default language for this identifier
				    	RegistrationDependentQuestions questionWithDefaultLang = dependentQuestions.stream().filter(question -> question.getLanguageId() == getNewIndicatorsForStigmaSurveyRequest.getLanguageId()).findFirst().orElse(null);
				        Map<String, Long> currentCountMap = identifierCountMap.get(identifiers.get(identifier));
				        // Reset the question count map for the current identifier
				        
			            for (UserRegistrationQuestion surveyQuestion : questions) {
			                if (surveyQuestion.getQuestionId().equals(questionWithDefaultLang.getSubQuestionId().intValue())) {
			                    List<String> responses = surveyQuestion.getResponse();
			                    if (!responses.isEmpty()) {
			                        int responseOption = Integer.parseInt(responses.get(0));
			                        String selectedResponse = questionWithDefaultLang.getOptionMap().get(responseOption);
			                        if (currentCountMap.containsKey(selectedResponse)) {
			                            currentCountMap.put(selectedResponse, currentCountMap.getOrDefault(selectedResponse, 0L) + 1);
			                        }
			                    }
			                }   
				        }
			            identifierCountMap.put(identifiers.get(identifier), currentCountMap);
				    }
			    }
			    // Process identifiers and count responses
			    List<SurveyQuestions> surveyQuestions = survey.getSurveyQuestionsList();
			    
			    // Iterate over each identifier and its questions
			    for (String identifier : identifiersQuestionMapping.keySet()) {
			        List<SurveyDependentQuestions> dependentQuestions = identifiersQuestionMapping.get(identifier);
			        
			        // Get the question with the default language for this identifier
			        SurveyDependentQuestions questionWithDefaultLang = dependentQuestions.stream().filter(question -> question.getLanguageId() == getNewIndicatorsForStigmaSurveyRequest.getLanguageId()).findFirst().orElse(null);
			        Map<String, Long> currentCountMap = identifierCountMap.get(identifiers.get(identifier));

			        // Reset the question count map for the current identifier
			        for (SurveyDependentQuestions questionWithOtherLang : dependentQuestions) {
			            for (SurveyQuestions surveyQuestion : surveyQuestions) {
			                if (surveyQuestion.getQuestionId().equals(questionWithOtherLang.getId())) {
			                    List<String> responses = surveyQuestion.getResponse();
			                    if (!responses.isEmpty()) {
			                        String responseOption = responses.get(0);
			                        String selectedResponse = questionWithDefaultLang.getOptionMap().get(responseOption);
			                        if (currentCountMap.containsKey(selectedResponse)) {
			                            currentCountMap.put(selectedResponse, currentCountMap.getOrDefault(selectedResponse, 0L) + 1);
			                        }
			                    }
			                }
			            }
			        }
			        identifierCountMap.put(identifiers.get(identifier), currentCountMap);
			    }
			 
			    
			    for (String identifier : identifiersQuestionMappingforSurveySection.keySet()) {
			    	List<SurveySectionQuestions> dependentQuestions = identifiersQuestionMappingforSurveySection.get(identifier);
			        // Get the question with the default language for this identifier
			        SurveySectionQuestions questionWithDefaultLang = dependentQuestions.stream().filter(question -> question.getLanguageId() == getNewIndicatorsForStigmaSurveyRequest.getLanguageId()).findFirst().orElse(null);
			        Map<String, Long> currentCountMap = identifierCountMap.get(identifiers.get(identifier));
			        // Reset the question count map for the current identifier
			        
		            for (SurveyQuestions surveyQuestion : surveyQuestions) {
		                if (surveyQuestion.getQuestionId().equals(questionWithDefaultLang.getSurveySectionQuestionId())) {
		                    List<String> responses = surveyQuestion.getResponse();
		                    if (!responses.isEmpty()) {
		                        String responseOption = responses.get(0);
		                        String selectedResponse = questionWithDefaultLang.getOptionMap().get(responseOption);
		                        if (currentCountMap.containsKey(selectedResponse)) {
		                            currentCountMap.put(selectedResponse, currentCountMap.getOrDefault(selectedResponse, 0L) + 1);
		                        }
		                    }
		                }   
			        }
		            identifierCountMap.put(identifiers.get(identifier), currentCountMap);
			    }
			    
			    
			}
			
			
			identifierCountMap.put("Province", provinceCounts);
		    identifierCountMap.put("District", districtCounts);
			Map<String, Map<String, Long>> top3OptionsMap = new HashMap<>();

			for (String identifier : identifierCountMap.keySet()) {
			    Map<String, Long> optionCountMap = identifierCountMap.get(identifier);
			    Map<String, Long> sortedTop3 = optionCountMap.entrySet().stream().sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
			        .limit(3)
			        .collect(Collectors.toMap(Map.Entry::getKey,Map.Entry::getValue,(oldValue, newValue) -> oldValue,LinkedHashMap::new));
			    top3OptionsMap.put(identifier, sortedTop3);
			}

			getNewIndicatorsForStigmaSurveyResponse.setDistinctUserCount(distinctUserCount);
			getNewIndicatorsForStigmaSurveyResponse.setIdentifierOptionCount(top3OptionsMap);   		   
		}catch (Exception e) {
			e.printStackTrace();
		}
		return getNewIndicatorsForStigmaSurveyResponse;
}



	@Override
	public GetNewIndicatorsForStigmaSurveyResponse getIndicatorsCountForChildHoodTBSurvey(
			GetNewIndicatorsForStigmaSurveyRequest getNewIndicatorsForStigmaSurveyRequest, UserDTO userDTO) {
		
		GetNewIndicatorsForStigmaSurveyResponse getNewIndicatorsForStigmaSurveyResponse = new GetNewIndicatorsForStigmaSurveyResponse();
		Query query1 = new Query(Criteria.where("communityId").is(getNewIndicatorsForStigmaSurveyRequest.getCommunityId()));
			query1.addCriteria(Criteria.where("surveyStatus").ne("Draft"));
			query1.addCriteria(Criteria.where("surveyId").is(getNewIndicatorsForStigmaSurveyRequest.getSurveyId()));
			
			List<SurveyAggregatedData>surveyList = new ArrayList<>();
			surveyList=mongoTemplate.find(query1,SurveyAggregatedData.class);
			
		//User Count who take survey
		long distinctUserCount = mongoTemplate.getCollection("surveyAggregatedData")
	            .distinct("userAggregatedData.userId", query1.getQueryObject(), Long.class)
	            .into(new ArrayList<>()).size();
		
		// Map to count province and district occurrences
		Map<String, List<SurveyDependentQuestions>> identifiersQuestionMapping = new HashMap<>();
		Map<String, Map<String, Long>> identifierCountMap = new HashMap<>();
		
		// Process identifiers for counting specific options
		Map<String, String> identifiers = new HashMap<>();
		
		identifiers.put("How many of them are children less than 5 years of age","childrenLessThanFiveYear");			
		identifiers.put("How many children are between age 6 to 15 years","children_six_to_fifteen");
		identifiers.put("how many of these children are not screened for active TB or TB symptoms","childrenNotScreenedForTB");
		identifiers.put("How many children who were screened did not show any TB symptoms were put on TPT","childrenNotShowSymptomsTPT");
		identifiers.put("How Many children who tested negative for TB were put on TPT","negative_children_put_on_TPT");
		identifiers.put("How many children who tested positive for TB were put on Treatment","positive_children_put_on_Treatment");
		identifiers.put("HOW MANY OF THE CHILDREN TESTED POSITIVE FOR TB","tb_children");
		identifiers.put("HOW MANY OF THE CHILDREN TESTED NEGATIVE FOR TB","negative_children_tb");
		identifiers.put("Why are the children not put on TPT","Why_children_not_on_TPT");
		identifiers.put("What are the reasons for the children not put on treatment","reasons_for_children_not_on_treatment");
		identifiers.put("How many people live with you currently","people_live_with_you_currently");
		
		List<SurveyDependentQuestions> surveyDependentQuestions = null;
		
		// Fetch SurveyDependentQuestions once per identifier
		for (String identifier : identifiers.keySet()) {
		    surveyDependentQuestions = surveyDependentQuestionsRepository.findByCommonIdentifierAndIsActiveIsTrue(identifier);
		    // Initialize option count map for each identifier
		    //for surveyDependentQuestions
		    Map<String, Long> optionCountMap = new HashMap<>();
		    if(!surveyDependentQuestions.isEmpty()) {
		    	identifiersQuestionMapping.put(identifier, surveyDependentQuestions);
		    	for(SurveyDependentQuestions surveyDependentQuestion:surveyDependentQuestions) {
		    		if(surveyDependentQuestion.getLanguageId()== getNewIndicatorsForStigmaSurveyRequest.getLanguageId()) {
		    			for (String optionKey : surveyDependentQuestion.getOptionMap().keySet()) {
					        String humanReadableOption = surveyDependentQuestion.getOptionMap().get(optionKey);
					        optionCountMap.put(humanReadableOption, 0L); // Initialize counts to 0
					    }
		    		}
		    	}
		    }
		    identifierCountMap.put(identifiers.get(identifier), optionCountMap);
		}
		
	
		// Iterate over the survey list
		for (SurveyAggregatedData survey : surveyList) {

		    // Process identifiers and count responses
		    List<SurveyQuestions> surveyQuestions = survey.getSurveyQuestionsList();
		     
		    // Iterate over each identifier and its questions
		    for (String identifier : identifiersQuestionMapping.keySet()) {
		        List<SurveyDependentQuestions> dependentQuestions = identifiersQuestionMapping.get(identifier);
		        
		        // Get the question with the default language for this identifier
		        SurveyDependentQuestions questionWithDefaultLang = dependentQuestions.stream().filter(question -> question.getLanguageId() == getNewIndicatorsForStigmaSurveyRequest.getLanguageId()).findFirst().orElse(null);
		        Map<String, Long> currentCountMap = identifierCountMap.get(identifiers.get(identifier)); // Fetch the count map for the current identifier
 
		        // Reset the question count map for the current identifier
		        for (SurveyDependentQuestions questionWithOtherLang : dependentQuestions) {
		        	
		            for (SurveyQuestions surveyQuestion : surveyQuestions) {
		            	//////System.out.println("surveyQuestion.getQuestionId() "+surveyQuestion.getQuestionId()+"\t"+questionWithOtherLang.getId()+"\n"+surveyQuestion);
		                if (surveyQuestion.getQuestionId().equals(questionWithOtherLang.getId())) {
		                    List<String> responses = surveyQuestion.getResponse();
		                    if (!responses.isEmpty()) {
		                        String responseOption = responses.get(0);
		                        String selectedResponse = questionWithDefaultLang.getOptionMap().get(responseOption);
		                        if (currentCountMap.containsKey(selectedResponse)) {
		                            currentCountMap.put(selectedResponse, currentCountMap.getOrDefault(selectedResponse, 0L) + 1);
		                        }
		                    }
		                }
		            }
		        }
		        // Store the updated counts back in identifierCountMap
		        identifierCountMap.put(identifiers.get(identifier), currentCountMap);
		    }
		}
		
		
		
	    Map<String, Long> totalIdentifiers = new HashMap<>();
	    totalIdentifiers.put("How many of them are children less than 5 years of age", 0L);
	    totalIdentifiers.put("How many children are between age 6 to 15 years", 0L);
	    totalIdentifiers.put("how many of these children are not screened for active TB or TB symptoms", 0L);
	    totalIdentifiers.put("How many children who were screened did not show any TB symptoms were put on TPT", 0L);
	    totalIdentifiers.put("How Many children who tested negative for TB were put on TPT", 0L);
	    totalIdentifiers.put("How many children who tested positive for TB were put on Treatment", 0L);
	    totalIdentifiers.put("HOW MANY OF THE CHILDREN TESTED POSITIVE FOR TB", 0L);
	    totalIdentifiers.put("HOW MANY OF THE CHILDREN TESTED NEGATIVE FOR TB", 0L);
	    totalIdentifiers.put("How many people live with you currently",0L);
	    Map<String, Long> totalIdentifiersCount = new HashMap<>();
	    for (String identifier : totalIdentifiers.keySet()) {
	        Map<String, Long> countMap = identifierCountMap.get(identifiers.get(identifier));
	        long total = countMap.values().stream().mapToLong(Long::longValue).sum();
	        totalIdentifiersCount.put(identifiers.get(identifier), total);
	    }

	    Map<String, Map<String, Long>> topThreeReasonsMap = new HashMap<>();
	    List<String> reasonIdentifiers = Arrays.asList(
	        "Why are the children not put on TPT", 
	        "What are the reasons for the children not put on treatment"
	    );
	    
	    for (String identifier : reasonIdentifiers) {
	        Map<String, Long> reasonMap = identifierCountMap.get(identifiers.get(identifier));
	        List<Map.Entry<String, Long>> topThreeReasons = reasonMap.entrySet().stream()
	            .sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(3).collect(Collectors.toList());

	        Map<String, Long> topThreeReasonsForIdentifier = new HashMap<>();
	        for (Map.Entry<String, Long> entry : topThreeReasons) {
	            topThreeReasonsForIdentifier.put(entry.getKey(), entry.getValue());
	        }
	        topThreeReasonsMap.put(identifiers.get(identifier), topThreeReasonsForIdentifier);
	    }

	    getNewIndicatorsForStigmaSurveyResponse.setDistinctUserCount(distinctUserCount);
	    getNewIndicatorsForStigmaSurveyResponse.setIdentifierOptionCount(topThreeReasonsMap);
	    getNewIndicatorsForStigmaSurveyResponse.setIdentifierResponseCount(totalIdentifiersCount);
		return getNewIndicatorsForStigmaSurveyResponse;
	}
	

	@Override
	public List<SurveyBasicDetailsResponseDTO> getSurveyBasicDetails(SurveyBasicDetailsRequest surveyBasicDetailsRequest) {
	    List<CaseSetSurvey> surveys = caseSetSurveyRepository
	        .findByCommunityIdAndSurveyIdAndIsActiveTrueOrderByCreatedDateDesc(
	            surveyBasicDetailsRequest.getCommunityId(), 
	            surveyBasicDetailsRequest.getSurveyId()
	        );

	    if (Boolean.TRUE.equals(surveyBasicDetailsRequest.getLimitToApply()) &&
	        surveyBasicDetailsRequest.getLimitFrom() != null &&
	        surveyBasicDetailsRequest.getLimitTo() != null &&
	        surveyBasicDetailsRequest.getLimitFrom() >= 0 &&
	        surveyBasicDetailsRequest.getLimitTo() > surveyBasicDetailsRequest.getLimitFrom()) {

	        int from = surveyBasicDetailsRequest.getLimitFrom();
	        int to = Math.min(surveyBasicDetailsRequest.getLimitTo(), surveys.size());

	        if (from < surveys.size()) {
	            surveys = surveys.subList(from, to);
	        } else {
	            surveys = Collections.emptyList(); 
	        }
	    }

	    List<org.bson.Document> countries = mongoTemplate.getCollection("mapped_community_country").find().into(new ArrayList<>());

	    Map<String, String> countryIsoCodeMap = new HashMap<>();
	    for (org.bson.Document doc : countries) {
	        String country = doc.getString("countryName") != null ? doc.getString("countryName").trim().toLowerCase() : null;
	        String isoCode = doc.getString("isocode");
	        if (country != null) {
	            countryIsoCodeMap.put(country, isoCode);
	        }
	    }

	    List<SurveyBasicDetailsResponseDTO> responseList = new ArrayList<>();

	    for (CaseSetSurvey survey : surveys) {
	        String surveyCountry = survey.getCountryfromSurvey() != null ? survey.getCountryfromSurvey().trim().toLowerCase() : "";
	        String isoCode = countryIsoCodeMap.getOrDefault(surveyCountry, null);

	        SurveyBasicDetailsResponseDTO response = new SurveyBasicDetailsResponseDTO(
	            survey.getCountryfromSurvey(),
	            survey.getName(),
	            survey.getOrganizationName(),
	            isoCode
	        );
	        responseList.add(response);
	    }

	    return responseList;
	}


	@Override
	public List<String> getHospitalSelected(SurveyAnalyticsDataRequest getHospitalSelected, UserDTO userDTO) {
		
		Query queryForHospital = new Query(Criteria.where("communityId").is(getHospitalSelected.getCommunityId())
				.and("isActive").is(true));
				
		return  mongoTemplate.find(queryForHospital, CaseSetSurvey.class)
			    .stream()
			    .map(CaseSetSurvey::getHospital)
			    .collect(Collectors.toList());
	}

	
	//@Override
	public void updateDistrictandFaciltyDataAMR(Boolean isDependent) {
		
		List<Long> serviceQuestion = new LinkedList<>();
		if(!isDependent) {
		Query queryForDistrict = new Query(Criteria.where("communityId").is("6b35af9c8d47f9beebc5d0535dc09cd5")
				.and("commonIdentifier").regex("District")
				.and("isActive").is(true)
				.and("languageId").is(1L)
				);
		
				
		serviceQuestion = mongoTemplate.find(queryForDistrict,SurveySectionQuestions.class).stream().map(SurveySectionQuestions:: getSurveySectionQuestionId).collect(Collectors.toList());
		}
		else
		{
			Query queryForDistrict = new Query(Criteria.where("communityId").is("6b35af9c8d47f9beebc5d0535dc09cd5")
					.and("commonIdentifier").in(new ArrayList<>(Arrays.asList("Sargodha", "Muzaffargarh", "Jhang")))
					.and("isActive").is(true)
					.and("languageId").is(1L)
					);
			
					
			serviceQuestion = mongoTemplate.find(queryForDistrict,SurveyDependentQuestions.class).stream().map(SurveyDependentQuestions:: getId).collect(Collectors.toList());
			
		}
		Aggregation aggregation = Aggregation.newAggregation(

			    // Stage 1: $match
			    Aggregation.match(
			        Criteria.where("communityId").is("6b35af9c8d47f9beebc5d0535dc09cd5")
			                .and("isActive").is(true)
			    ),

			    // Stage 2: $unwind
			    Aggregation.unwind("surveyQuestionsList"),

			    // Stage 3: $match on questionId
			    Aggregation.match(
			        Criteria.where("surveyQuestionsList.questionId").in(serviceQuestion)
			    ),

			    // Stage 4: $project required fields
			    Aggregation.project()
			        .and("userId").as("userId")
			        .and("surveyQuestionsList.questionId").as("questionId")
			        .and("surveyQuestionsList.questionName").as("questionName")
			        .and("surveyQuestionsList.optionMap").as("optionMap")
			        .and("surveyQuestionsList.response").as("ResponseValue")
			        .and("socialUID").as("socialUID"),

			    // Stage 5: Convert optionMap to array + extract responseKey
			    context -> new org.bson.Document("$project", new org.bson.Document()
			        .append("userId", 1)
			        .append("questionId", 1)
			        .append("questionName", 1)
			        .append("optionMap", 1)
			        .append("socialUID",1)
			        .append("responseKey", new org.bson.Document("$arrayElemAt", Arrays.asList("$ResponseValue", 0)))
			        .append("optionMapArray", new org.bson.Document("$objectToArray", "$optionMap"))
			        
			    ),

			    // Stage 6: Filter optionMapArray for matching key, return value
			    context -> new org.bson.Document("$project", new org.bson.Document()
			        .append("userId", 1)
			        .append("questionId", 1)
			        .append("questionName", 1)
			        .append("responseKey", 1)
			        .append("socialUID",1)
			        .append("responseValue", new org.bson.Document("$arrayElemAt", Arrays.asList(
			            new org.bson.Document("$map", new org.bson.Document()
			                .append("input", new org.bson.Document("$filter", new org.bson.Document()
			                    .append("input", "$optionMapArray")
			                    .append("as", "opt")
			                    .append("cond", new org.bson.Document("$eq", Arrays.asList("$$opt.k", "$responseKey")))
			                ))
			                .append("as", "matched")
			                .append("in", "$$matched.v")
			            ),
			            0
			        )))
			    )
			);
		
		AggregationResults<org.bson.Document> results = mongoTemplate.aggregate(
			    aggregation, "surveyAggregatedData", org.bson.Document.class
			);

		for (org.bson.Document doc : results) {
		    String socialUID = doc.getString("socialUID");
		    String responseValue = doc.getString("responseValue");

		    if (socialUID != null && responseValue != null) {
		        Query updateQuery = new Query(Criteria.where("socialUID").is(socialUID));
		        Update update = new Update();
		        if(!isDependent) {
		        	update.set("surveyDistrict", responseValue);
		        	 System.out.println("SocialUID " + socialUID + " with district: " + responseValue);
		        }
		        else
		        {
		        	update.set("surveyFacility", responseValue);
		        	
		        }
		       

		        mongoTemplate.updateFirst(updateQuery, update, User.class);

		       
		    }
		}
	}
	
	
	@Override
	public SurveyGroupedResponse getGroupedSurveyDataWithStatus(SurveyAnalyticsDataRequest surveyAnalyticsDataRequest	) {

		String communityId= surveyAnalyticsDataRequest.getCommunityId();
        List<String> statusList = surveyAnalyticsDataRequest.getCaseStatusList();
        String getStatus= surveyAnalyticsDataRequest.getCaseStatus();
        int from= surveyAnalyticsDataRequest.getLimitFrom();
        int to = surveyAnalyticsDataRequest.getLimitTo();
	    long skip = from;
	    long limit = to - from;
		if(surveyAnalyticsDataRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getRoleId()) && surveyAnalyticsDataRequest.getIsDefaultFilters()) {
			GlobalFilters existingGlobalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(surveyAnalyticsDataRequest.getRoleId(),surveyAnalyticsDataRequest.getCommunityId());
			GlobalFilters globalFilters = new GlobalFilters();
			if(existingGlobalFilters != null && Objects.nonNull(existingGlobalFilters) && Objects.nonNull(existingGlobalFilters.getSurveyFilterforFacility()))
			{
				globalFilters.setSurveyFilterforFacility(existingGlobalFilters.getSurveyFilterforFacility());
			}
			
			surveyAnalyticsDataRequest.setGlobalFilters(globalFilters);
			//logger.info("Location Filter {} ",globalFilters.getLocationFilters());
			surveyAnalyticsDataRequest.setGlobalFilters(globalFilters);

		}


		if(surveyAnalyticsDataRequest.getRoleId()!=null &&  roleSpecificContentRepository.existsByCommunityIdAndRoleId(surveyAnalyticsDataRequest.getCommunityId(),surveyAnalyticsDataRequest.getRoleId()) && !surveyAnalyticsDataRequest.getIsDefaultFilters()) {
			GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(surveyAnalyticsDataRequest.getRoleId(),surveyAnalyticsDataRequest.getCommunityId());
			
			GlobalFilters aggregatedGlobalFilter = globalFiltersAggregation(globalFilters,surveyAnalyticsDataRequest.getGlobalFilters());
	
			if(surveyAnalyticsDataRequest.getGlobalFilters() != null && Objects.nonNull(surveyAnalyticsDataRequest.getGlobalFilters()) && Objects.nonNull(surveyAnalyticsDataRequest.getGlobalFilters().getSurveyFilterforFacility()))
			{
				aggregatedGlobalFilter.setSurveyFilterforFacility(surveyAnalyticsDataRequest.getGlobalFilters().getSurveyFilterforFacility());
			}
			
			
			surveyAnalyticsDataRequest.setGlobalFilters(aggregatedGlobalFilter);

		}

	    Criteria overAllCriteria = new Criteria();
	    List<Criteria> criteriaList = new ArrayList<>();
	    // Fetch master survey list
	    Query query = new Query(Criteria.where("communityId").is(communityId))
	            .addCriteria(Criteria.where("enableSRVerification").is(true))
	            .addCriteria(Criteria.where("isActive").is(true));

	    Set<Long> masterSurveyList = mongoTemplate.find(query, MasterSurvey.class)
	            .stream()
	            .map(MasterSurvey::getSurveyId)
	            .collect(Collectors.toSet());

	    // Base criteria
	    Criteria baseCriteria = Criteria.where("communityId").is(communityId)
	            .and("isActive").is(true)
	            .and("surveyId").in(masterSurveyList)
	            .and("surveyStatus").ne("Draft");

	    criteriaList.add(baseCriteria);
	    
	    if(null != surveyAnalyticsDataRequest.getGlobalFilters() && !ObjectUtils.isEmpty(surveyAnalyticsDataRequest.getGlobalFilters()))
		{
	    	caseSetServiceImpl.applyServiceFilterForFacility(surveyAnalyticsDataRequest.getGlobalFilters(), criteriaList,false);
		}
	    // Match stage
	    if (!criteriaList.isEmpty()) {
	    	overAllCriteria.andOperator(criteriaList.toArray(new Criteria[criteriaList.size()]));
		}
	    MatchOperation matchStage = Aggregation.match(overAllCriteria);

	    // Project fields with defaults
	    ProjectionOperation projectStage = Aggregation.project()
	            .and(ConditionalOperators.ifNull("caseStatus.status").then("Submitted")).as("effectiveStatus")
	            .and(ConditionalOperators.ifNull("sectionRefId").thenValueOf("$_id")).as("groupId")
	            .andInclude("surveyId", "sectionId", "userId", "_id", "communityId", "caseStatus", "createdDate", "surveyName");

	    // Filter by allowed statuses
	    MatchOperation statusFilterStage = Aggregation.match(Criteria.where("effectiveStatus").in(statusList));

	    // Filter only by selected status for paginated list
	    MatchOperation getStatusFilter = Aggregation.match(Criteria.where("effectiveStatus").is(getStatus));

	    // Group by groupId (outer id)
	    GroupOperation groupStage = Aggregation.group("groupId")
	            .push("$$ROOT").as("documents")
	            .first("createdDate").as("createdDate");

	    // Sort and paginate groups
	    SortOperation sortGroupStage = Aggregation.sort(Sort.Direction.DESC, "createdDate");
	    SkipOperation skipStage = Aggregation.skip(skip);
	    LimitOperation limitStage = Aggregation.limit(limit);

	    // Keep only documents
	    ProjectionOperation finalProject = Aggregation.project("documents");

	    // Main aggregation pipeline
	    Aggregation mainAgg = Aggregation.newAggregation(
	            matchStage,
	            projectStage,
	            statusFilterStage,
	            getStatusFilter,
	            groupStage,
	            sortGroupStage,
	            skipStage,
	            limitStage,
	            finalProject
	    );

	    // Execute main aggregation
	    AggregationResults<Document> mainResults = mongoTemplate.aggregate(mainAgg, "caseset_survey", Document.class);

	    // Convert to DTO map
	    LinkedHashMap<String, List<CaseSetSurveyDTO>> groupedCases = new LinkedHashMap<>();
	    for (Document resultDoc : mainResults.getMappedResults()) {
	        List<Document> documents = (List<Document>) resultDoc.get("documents");
	        if (documents != null && !documents.isEmpty()) {
	            //Long groupId = ((Number) documents.get(0).get("groupId")).longValue();
	            String groupId = String.valueOf(((Number) documents.get(0).get("groupId")).longValue())+"_";
	            List<CaseSetSurveyDTO> dtoList = documents.stream()
	                    .map(this::mapToDTO)
	                    .collect(Collectors.toList());
	            groupedCases.put(groupId, dtoList);
	        }
	    }

	    // -------- FIXED COUNT LOGIC --------
	    // Step 1: Group by status + groupId to get unique groups
	    GroupOperation groupByStatusAndGroupId = Aggregation.group("effectiveStatus", "groupId")
	            .first("groupId").as("groupId");

	    // Step 2: Count unique groups per status
	    GroupOperation countDistinctGroups = Aggregation.group("_id.effectiveStatus")
	            .count().as("count");

	    // Count aggregation
	    Aggregation countAgg = Aggregation.newAggregation(
	            matchStage,
	            projectStage,
	            statusFilterStage,
	            groupByStatusAndGroupId,
	            countDistinctGroups
	    );

	    // Execute count aggregation
	    AggregationResults<Document> countResults = mongoTemplate.aggregate(countAgg, "caseset_survey", Document.class);

	    // Prepare counts map
	    Map<String, Long> statusCounts = new HashMap<>();
	    for (String status : statusList) {
	        statusCounts.put(status, 0L); // default
	    }
	    for (Document doc : countResults) {
	        String status = doc.getString("_id");
	        Long count = ((Number) doc.get("count")).longValue();
	        statusCounts.put(status, count);
	    }

	    // Build final response
	    SurveyGroupedResponse response = new SurveyGroupedResponse();
	    response.setGroupedCases(groupedCases);
	    response.setOtherStatusCounts(statusCounts);
	    return response;
	}

	
	
	private CaseSetSurveyDTO mapToDTO(Document doc) {
	    CaseSetSurveyDTO dto = new CaseSetSurveyDTO();

	    dto.setId(getLong(doc, "_id"));
	    dto.setCommunityId(doc.getString("communityId"));
	    dto.setUserId(doc.get("userId") != null ? doc.get("userId").toString() : null);
	    dto.setSurveyId(doc.get("surveyId") != null ? doc.get("surveyId").toString() : null);
	    dto.setSectionId(doc.get("sectionId") != null ? doc.get("sectionId").toString() : null);
	    dto.setSurveyName(doc.get("surveyName") != null ? doc.get("surveyName").toString() : null);
	    
	    dto.setStatus(doc.getString("effectiveStatus"));
	    
	    dto.setCreatedDate(doc.getDate("createdDate"));
	    return dto;
	}
	 
	
	private Long getLong(Document doc, String key) {
	    Object val = doc.get(key);
	    return val instanceof Number ? ((Number) val).longValue() : null;
	}
	
	@Override
	public String changeCaseStatusForService(ChangeCaseStatusForServiceRequest changeCaseStatusForServiceRequest,
			UserDTO userDTO) {
		
	    Long caseSetId = changeCaseStatusForServiceRequest.getCaseSetId();
	    CaseStatus newStatus = changeCaseStatusForServiceRequest.getCaseStatus();

	    // Build query
	    Criteria criteria = new Criteria().orOperator(
	            Criteria.where("_id").is(caseSetId),
	            Criteria.where("sectionRefId").is(caseSetId)
	    );

	    if (changeCaseStatusForServiceRequest.getCommunityId() != null) {
	        criteria = criteria.and("communityId").is(changeCaseStatusForServiceRequest.getCommunityId());
	    }

	    Query query = new Query(criteria);

	    // Fetch one document to check current caseStatus
	    List<Document> docs = mongoTemplate.find(query.limit(1), Document.class, "caseset_survey");
	    if (docs.isEmpty()) return "Case not found";

	    Document firstDoc = docs.get(0);
	    Document currentStatus = firstDoc.get("caseStatus", Document.class);

	    List<Document> caseHistory = new ArrayList<>();

	    if (currentStatus == null) {
	        Document submitted = new Document();
	        submitted.put("id", 1);
	        submitted.put("status", "Submitted");
	        submitted.put("createdDate", firstDoc.get("createdDate"));
	        submitted.put("lastModifiedDate", firstDoc.get("lastModifiedDate"));
	        submitted.put("caseResponderId", newStatus.getCaseResponderId());
	        submitted.put("caseResponderEmail", newStatus.getCaseResponderEmail());
	        submitted.put("caseResponderRoleType", newStatus.getCaseResponderRoleType());
	        caseHistory.add(submitted);
	    } else {
	        caseHistory.add(currentStatus);
	    }

	    // Build new caseStatus document
	    Document newStatusDoc = new Document();
	    newStatusDoc.put("id", newStatus.getId());
	    newStatusDoc.put("status", newStatus.getStatus());
	    newStatusDoc.put("createdDate", new Date());
	    newStatusDoc.put("lastModifiedDate", new Date());
	    newStatusDoc.put("caseResponderId", newStatus.getCaseResponderId());
	    newStatusDoc.put("caseResponderEmail", newStatus.getCaseResponderEmail());
	    newStatusDoc.put("caseResponderRoleType", newStatus.getCaseResponderRoleType());

	    caseHistory.add(newStatusDoc);

	    Update update = new Update()
	        .set("caseStatus", newStatusDoc)
	        .set("caseHistory", caseHistory);

	    UpdateResult result = mongoTemplate.updateMulti(query, update, "caseset_survey");

	    return result.getModifiedCount() > 0?"Status Updated Successfully":"Not Updated";
	}
	 
}