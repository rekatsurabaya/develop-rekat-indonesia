package com.dure.imonitor.async.service.impl;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.CountOperation;
import org.springframework.data.mongodb.core.aggregation.FacetOperation;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StopWatch;
import org.springframework.web.client.RestTemplate;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.IndicatorQuestionLinking;
import com.dure.imonitor.cases.model.MasterIndicatorMapping;
import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cases.request.GetIndicatorQuestionMappingRequest;
import com.dure.imonitor.cases.request.GetReportLineListDataRequest;
import com.dure.imonitor.cases.response.GetIndicatorQuestionMappingResponse;
import com.dure.imonitor.cases.response.GetReportLineListDataResponse;
import com.dure.imonitor.cases.service.impl.CaseSetServiceImpl;
import com.dure.imonitor.cases.service.impl.CaseSetSurveyServiceImpl;
import com.dure.imonitor.cms.model.ContentData;
import com.dure.imonitor.community.dto.CacheDTO;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.model.UserLoggedActivity;
import com.dure.imonitor.community.pojo.DateFilter;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.UserLoggedActivityRepo;
import com.dure.imonitor.community.request.GetDistrictWiseIndicatorRequest;
import com.dure.imonitor.community.request.GetFacilityWiseCounterRequest;
import com.dure.imonitor.community.request.GetGlobalFiltersForCommunityRequest;
import com.dure.imonitor.community.request.GetIndicatorCountQuestionWiseRequest;
import com.dure.imonitor.community.request.GetOverviewContentWithGlobalFiltersRequest;
import com.dure.imonitor.community.request.GetPDFDataByCommunityIdRequest;
import com.dure.imonitor.community.response.GetCommunityChannelConfigurationResponse;
import com.dure.imonitor.community.response.GetDashboardConfigurationByCommunityIdResponse;
import com.dure.imonitor.community.response.GetGlobalFiltersForCommunityResponse;
import com.dure.imonitor.community.response.GetPDFDataByCommunityIdResponse;
import com.dure.imonitor.community.response.GetTranslationsByCommunityIdResponse;
import com.dure.imonitor.community.response.OverviewResponseWithGlobalFilters;
import com.dure.imonitor.community.service.impl.CacheServiceImpl;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.MongoDBUtils;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.security.jwt.FCMCredentials;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.response.GetServiceByCommunityIdResponse;
import com.dure.imonitor.getinvolved.response.GetSurveyByCommunityIdResponse;
import com.dure.imonitor.master.model.MasterCountryCommunitywise;
import com.dure.imonitor.master.request.GetProgarmFirebaseCounterRequest;
import com.dure.imonitor.master.request.MasterCountryCommunitywiseRequest;
import com.dure.imonitor.master.request.MasterProvinceCommunitywiseRequest;
import com.dure.imonitor.master.service.MasterDataService;
import com.dure.imonitor.nearme.model.Nearme;
import com.dure.imonitor.nearme.request.GetNearmeWiseIndicatorCasesCountRequest;
import com.dure.imonitor.nearme.response.GetNearmeWiseCasesCountResponse;
import com.dure.imonitor.nearme.service.NearMeService;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.social.response.GetTriggerWordsForVoiceBotResponse;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.repos.RoleSpecificContentRepository;
import com.dure.imonitor.user.request.GetApplicantByFilterRequest;
import com.dure.imonitor.user.request.GetRoleDetailsRequest;
import com.dure.imonitor.user.response.GetApplicantByFilterResponse;
import com.dure.imonitor.user.response.GetRoleDetailsResponse;
import com.dure.imonitor.user.service.RoleAuthorityService;
import com.dure.imonitor.user.service.impl.UserServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.auth.oauth2.GoogleCredentials;
import com.mongodb.BasicDBObject;

@Service
public class PDFAsyncServiceImpl {

	private static final Logger logger = LogManager.getLogger(CacheServiceImpl.class);

	@Lazy
	@Autowired
	CaseSetServiceImpl caseSetServiceImpl;

	@Autowired
	MongoTemplate mongoTemplate;

	@Lazy
	@Autowired
	CommunityServiceImpl communityServiceImpl;

	@Autowired
	MasterDataService masterDataService;

	@Autowired
	CacheManager cacheManager;

	@Autowired
	CommunityCacheDataRepository communityCacheDataRepository;

	@Lazy
	@Autowired
	UserServiceImpl userServiceImpl;

	@Autowired
	UserLoggedActivityRepo userLoggedActivityRepo;

	@Autowired
	RoleAuthorityService roleAuthorityService;

	@Autowired
	private NearMeService nearmeService;

	@Autowired
	private RedisKeyUtils redisKeyUtils;

	@Autowired
	MasterCommunityRoleRepository masterCommunityRoleRepo;
	
	private static final ConcurrentHashMap<String, Boolean> runningTasks = new ConcurrentHashMap<>();

	@Lazy
	@Autowired
	CaseSetSurveyServiceImpl caseSetSurveyImpl;

	@Value("${spring.data.mongodb.authentication-database}")
	String dbIdentifier;

	@Value("${server.name}")
	String serverName;
	
	@Autowired
	RoleSpecificContentRepository roleSpecificContent;
	
	private final RestTemplate restTemplate;
	
	public PDFAsyncServiceImpl(RestTemplateBuilder restTemplateBuilder) {
		this.restTemplate = restTemplateBuilder.build();
	}
	
	private static final List<String> SCOPES = Arrays.asList("https://www.googleapis.com/auth/cloud-platform","https://www.googleapis.com/auth/firebase.messaging");
	
	@Async
	public void asyncNearMeDetails(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
			Map<Long, String> nearMeDetails) {
		Query query1 = new Query(Criteria.where("communityId").is(getPDFDataByCommunityIdRequest.getCommunityId()))
				.addCriteria(Criteria.where("isactive").is(1));
		query1.fields().include("_id").include("name");
		List<Nearme> nearMeList = mongoTemplate.find(query1, Nearme.class);
		for (Nearme nearMe : nearMeList) {
			nearMeDetails.put(nearMe.getId(), nearMe.getName());
		}
		//logger.info("Map for NearMe {}", nearMeDetails);
	}

	@Async
	public void asyncTranslation(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
			Map<Long, Map<String, String>> translationDetails) {
		Query query1 = new Query(Criteria.where("communityId").is(getPDFDataByCommunityIdRequest.getCommunityId()))
				.addCriteria(Criteria.where("languageId").is(getPDFDataByCommunityIdRequest.getLanguageId()))
				.addCriteria(Criteria.where("labelType").is("Dashboard"))
				.addCriteria(Criteria.where("isactive").is(true));
		query1.fields().include("label");
		Translations translations = mongoTemplate.findOne(query1, Translations.class);
		translationDetails.put((long) getPDFDataByCommunityIdRequest.getLanguageId(), translations.getLabel());
		//logger.info("Map for translationDetails {}", translationDetails);
	}

//	// @Async
//	public void cumulativeChartandMonthWise(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
//			GetPDFDataByCommunityIdResponse response, GlobalFilters filters, Set<Long> userIds, Boolean byDeafaultDate)
//			throws ParseException {
//		GetOverviewContentWithGlobalFiltersRequest overviewStatsRequest = new GetOverviewContentWithGlobalFiltersRequest();
//		GetIndicatorCountQuestionWiseRequest getUsertypeRequest = new GetIndicatorCountQuestionWiseRequest();
//		getUsertypeRequest = new GetIndicatorCountQuestionWiseRequest();
//		getUsertypeRequest.setCommunityId(getPDFDataByCommunityIdRequest.getCommunityId());
//		getUsertypeRequest.setAssistedModelFlag(getPDFDataByCommunityIdRequest.getAssistedModelFlag());
//		getUsertypeRequest.setIsIndexUser(getPDFDataByCommunityIdRequest.getIsIndexUser());
//		if (filters.getLocationFilters() != null) {
//			getUsertypeRequest.setLocationFilters(filters.getLocationFilters());
//		}
//
//		if (filters.getDateFilter() != null) {
//			getUsertypeRequest.setDateFilter(filters.getDateFilter());
//		}
//		overviewStatsRequest.setCommunityId(getPDFDataByCommunityIdRequest.getCommunityId());
//		overviewStatsRequest.setLanguageId((int) (long) getPDFDataByCommunityIdRequest.getLanguageId());
//		overviewStatsRequest.setGlobalFilters(filters);
//		overviewStatsRequest.setIsDefaultFilters(getPDFDataByCommunityIdRequest.getIsDefaultFilters());
//		overviewStatsRequest.setRoleId(getPDFDataByCommunityIdRequest.getRoleId());
//		overviewStatsRequest.setForNewDesignMonthWise(byDeafaultDate);
//		OverviewResponseWithGlobalFilters overviewData = new OverviewResponseWithGlobalFilters();
//		Query query = new Query();
//
//		if (filters != null && filters.getAssistedModelFlag() != null) {
//			if (filters.getAssistedModelFlag()) {
//				query.addCriteria(Criteria.where("healthWorkerId").ne(null));
//			} else {
//				query.addCriteria(Criteria.where("healthWorkerId").is(null));
//			}
//		}
//
//		List<String> roleType = new ArrayList<String>() {
//			{
//				add("Applicant");
//				add("GuestUser");
//				add("Patient");
//				add("MDR-TB");
//				add("DS-TB");
//			}
//		};
//		query.addCriteria(Criteria.where("roleType").in(roleType));
//
//		getUsertypeRequest.setUserCollectionCheck(true);
//		getUsertypeRequest.setNearmeFilters(getPDFDataByCommunityIdRequest.getNearmeFilters());
//		query = communityServiceImpl.guerywithFiltersforUsers(getUsertypeRequest, userIds, query);
//
//		Criteria criteria = communityServiceImpl.guerywithFiltersforUsers2(getUsertypeRequest, userIds, query);
//		// criteria.and("roleType").in(roleType);
//		// Query querynew = new Query(criteria);
//		// MatchOperation match1=Aggregation.match(criteria);
//		// CountOperation count1=
//		// Aggregation.count().as("NumberOfApplicantAndGuestUsers");
//
//		overviewData.setNumberOfApplicantAndGuestUsers(mongoTemplate.count(query, User.class));
//		Query indexUserQuery = new Query();
//		indexUserQuery.addCriteria(Criteria.where("isIndexUser").is(true));
//		criteria = communityServiceImpl.guerywithFiltersforUsers2(getUsertypeRequest, userIds, indexUserQuery);
//		indexUserQuery.addCriteria(criteria);
//		overviewData.setNumberOfIndexUsers(mongoTemplate.count(indexUserQuery, User.class));
//		indexUserQuery = new Query();
//		indexUserQuery.addCriteria(Criteria.where("indexUserId").ne(null));
//		criteria = communityServiceImpl.guerywithFiltersforUsers2(getUsertypeRequest, userIds, indexUserQuery);
//		indexUserQuery.addCriteria(criteria);
//		overviewData.setNumberOfHCCUsers(mongoTemplate.count(indexUserQuery, User.class));
//
////		query = new Query();
////		query.addCriteria(Criteria.where("roleType").is("Applicant"));
//		getUsertypeRequest.setUserCollectionCheck(true);
////		query = communityServiceImpl.guerywithFiltersforUsers(getUsertypeRequest, userIds, query);
//		criteria = new Criteria();
//		criteria = communityServiceImpl.guerywithFiltersforUsers2(getUsertypeRequest, userIds, query);
//		criteria.and("roleType").is("Applicant");
//
//		if (getPDFDataByCommunityIdRequest.getAssistedModelFlag() != null) {
//			if (getPDFDataByCommunityIdRequest.getAssistedModelFlag()) {
//				criteria.and("healthWorkerId").ne(null);
//			} else {
//				criteria.and("healthWorkerId").is(null);
//			}
//		}
//
//		if (getPDFDataByCommunityIdRequest.getIsIndexUser() != null) {
//			if (getPDFDataByCommunityIdRequest.getIsIndexUser()) {
//				criteria.and("isIndexUser").is(true);
//			} else {
//				criteria.and("isIndexUser").is(false);
//			}
//		}
//
//		Query queryObject = new Query(criteria);
//
//		//logger.info("Generated Query: " + queryObject.toString());
//		
//		MatchOperation match2 = Aggregation.match(criteria);
//		CountOperation count2 = Aggregation.count().as("NumberOfApplicants");
//
//		// overviewData.setNumberOfApplicants(mongoTemplate.count(query, User.class));
//		// System.out.println(mongoTemplate.count(query, User.class));
//		query = new Query();
//		criteria = new Criteria();
//		if (null != getPDFDataByCommunityIdRequest.getLocationFilters()) {
//			if (null != getPDFDataByCommunityIdRequest.getLocationFilters().getDistrict()) {
//				query.addCriteria(Criteria.where("locationDetails.district")
//						.in(getPDFDataByCommunityIdRequest.getLocationFilters().getDistrict()));
//				criteria.and("locationDetails.district")
//						.in(getPDFDataByCommunityIdRequest.getLocationFilters().getDistrict());
//
//			} else if (null != getPDFDataByCommunityIdRequest.getLocationFilters().getProvince()) {
//				query.addCriteria(Criteria.where("locationDetails.province")
//						.in(getPDFDataByCommunityIdRequest.getLocationFilters().getProvince()));
//				criteria.and("locationDetails.province")
//						.in(getPDFDataByCommunityIdRequest.getLocationFilters().getProvince());
//
//			} else if (null != getPDFDataByCommunityIdRequest.getLocationFilters().getCountry()) {
//				query.addCriteria(Criteria.where("locationDetails.country")
//						.in(getPDFDataByCommunityIdRequest.getLocationFilters().getCountry()));
//				criteria.and("locationDetails.country")
//						.in(getPDFDataByCommunityIdRequest.getLocationFilters().getCountry());
//
//			}
//			indicatorWiseCaseData2(getPDFDataByCommunityIdRequest, overviewData, false, filters, userIds);
//		}
//		if (null != filters.getDateFilter() && null != filters.getDateFilter().getFrom()
//				&& null != filters.getDateFilter().getTo()) {
//			query.addCriteria(Criteria.where("createdDate").gte(filters.getDateFilter().getFrom())
//					.lte(filters.getDateFilter().getTo()));
//			criteria.and("createdDate").gte(filters.getDateFilter().getFrom()).lte(filters.getDateFilter().getTo());
//			
//			// exclude Draft cases
//			criteria.andOperator(
//			        Criteria.where("caseStatus.status").exists(true),
//			        Criteria.where("caseStatus.status").ne("Draft")
//			);
//			
//			if (getPDFDataByCommunityIdRequest.getAssistedModelFlag() != null) {
//				if (getPDFDataByCommunityIdRequest.getAssistedModelFlag()) {
//					criteria.and("healthWorkerId").ne(null);
//				} else {
//					criteria.and("healthWorkerId").is(null);
//				}
//			}
//
//			if (getPDFDataByCommunityIdRequest.getIsIndexUser() != null) {
//				if (getPDFDataByCommunityIdRequest.getIsIndexUser()) {
//					criteria.and("isIndexUser").is(true);
//				} else {
//					criteria.and("isIndexUser").is(true);
//				}
//			}
//
//			MatchOperation caseMatch = Aggregation.match(criteria);
//			CountOperation countMatch = Aggregation.count().as("TotalCaseRaised");
//
//			FacetOperation faceMatch = Aggregation.facet(caseMatch, countMatch).as("TotalCaseRaised")
//					.and(Aggregation.match(Criteria.where("caseStatus.status").is("Resolved")),
//							Aggregation.count().as("TotalCaseResolved"))
//					.as("TotalCaseResolved");
//			Document countResult = mongoTemplate
//					.aggregate(Aggregation.newAggregation(caseMatch, faceMatch), "caseset_service", Document.class)
//					.getUniqueMappedResult();
//			List<Document> facetres2 = (List<Document>) countResult.get("TotalCaseRaised");
//			Integer totalCaseRaised = 0;
//			if (facetres2.size() > 0) {
//				totalCaseRaised = facetres2.get(0).getInteger("TotalCaseRaised");
//			}
//			facetres2 = (List<Document>) countResult.get("TotalCaseResolved");
//			Integer totalCaseResolved = 0;
//			if (facetres2.size() > 0) {
//				totalCaseResolved = facetres2.get(0).getInteger("TotalCaseResolved");
//			}
//			overviewData.setTotalCaseRaised(totalCaseRaised);
//			// query.addCriteria(Criteria.where("caseStatus.status").is("Resolved"));
//			overviewData.setTotalCaseResolved(totalCaseResolved);
//
//			// response.setOverviewStatsForCurrentMonth(overviewData);
//			getPDFDataByCommunityIdRequest.setDateFilter(filters.getDateFilter());
//			indicatorWiseCaseData2(getPDFDataByCommunityIdRequest, overviewData, false, filters, userIds);
//			response.setOverviewStatsForCurrentMonth(overviewData);
//			Long difference_date = filters.getDateFilter().getTo().getTime()
//					- filters.getDateFilter().getFrom().getTime();
//			Long difference_days = TimeUnit.MILLISECONDS.toDays(difference_date) % 365;
//			DateFilter dateFilter = new DateFilter();
//			Date from = CommonUtils.getStartDateForLastGivenMonth(difference_days.intValue() + 1,
//					filters.getDateFilter().getFrom());
//			dateFilter.setFrom(from);
//			filters.getDateFilter().getFrom().setHours(23);
//			filters.getDateFilter().getFrom().setMinutes(59);
//			filters.getDateFilter().getFrom().setSeconds(59);
//			dateFilter.setTo(filters.getDateFilter().getFrom());
//			filters.setDateFilter(dateFilter);
//			getUsertypeRequest.setDateFilter(dateFilter);
//			getPDFDataByCommunityIdRequest.setDateFilter(dateFilter);
////			query = new Query();
//			List<String> roleTypeFilter = new ArrayList<String>() {
//				{
//					add("Applicant");
//					add("GuestUser");
//					add("Patient");
//				}
//			};
////			query.addCriteria(Criteria.where("roleType").in(roleTypeFilter));
////			query = communityServiceImpl.guerywithFiltersforUsers(getUsertypeRequest, userIds, query);
//
//			criteria = new Criteria();
//			criteria = communityServiceImpl.guerywithFiltersforUsers2(getUsertypeRequest, userIds, query);
//			criteria.and("roleType").in(roleTypeFilter);
//
//			MatchOperation match3 = Aggregation.match(criteria);
//			CountOperation count3 = Aggregation.count().as("NumberOfApplicantAndGuestUsersDateWise");
//
//			// overviewData.setNumberOfApplicantAndGuestUsersDateWise(mongoTemplate.count(query,
//			// User.class));
////			FacetOperation facets = Aggregation.facet(match1,count1).as("NumberOfApplicantAndGuestUsers")
////					.and(match2,count2)
////					.as("NumberOfApplicants").and(match3,count3).as("NumberOfApplicantAndGuestUsersDateWise");
////
////
////
////
////			Document result = mongoTemplate
////					.aggregate(Aggregation.newAggregation(facets), "user", Document.class)
////					.getUniqueMappedResult();
////			System.out.println(result);
////
//
////			query = new Query();
////			query.addCriteria(Criteria.where("roleType").is("Applicant"));
////			query = communityServiceImpl.guerywithFiltersforUsers(getUsertypeRequest, userIds, query);
////			overviewData.setNumberOfApplicantsDateWise(mongoTemplate.count(query, User.class));
////
//			criteria = new Criteria();
//			criteria = communityServiceImpl.guerywithFiltersforUsers2(getUsertypeRequest, userIds, query);
//			criteria.and("roleType").is("Applicant");
//			if (getPDFDataByCommunityIdRequest.getAssistedModelFlag() != null) {
//				if (getPDFDataByCommunityIdRequest.getAssistedModelFlag()) {
//					criteria.and("healthWorkerId").ne(null);
//				} else {
//					criteria.and("healthWorkerId").is(null);
//				}
//			}
//
//			if (getPDFDataByCommunityIdRequest.getIsIndexUser() != null) {
//				if (getPDFDataByCommunityIdRequest.getIsIndexUser()) {
//					criteria.and("isIndexUser").is(true);
//				} else {
//					criteria.and("isIndexUser").is(false);
//				}
//			}
//
//			MatchOperation match4 = Aggregation.match(criteria);
//			CountOperation count4 = Aggregation.count().as("NumberOfApplicantsDateWise");
//
////			List<Long> distinctUserIds = mongoTemplate.findDistinct(query, "userid", "user", Long.class);
////			int numberOfUsers = distinctUserIds.size();
////			overviewData.setNumberOfUsersWhoRaiseCase(numberOfUsers);
//			StopWatch s1 = new StopWatch();
//			s1.start();
//			logger.info(s1.getTotalTimeSeconds());
//			// indicatorWiseCaseData(getPDFDataByCommunityIdRequest,
//			// overviewData,true,filters,userIds);
//			s1.stop();
//			logger.info(s1.getTotalTimeSeconds());
//
//			StopWatch s2 = new StopWatch();
//			s2.start();
//			logger.info(s2.getTotalTimeSeconds());
//			indicatorWiseCaseData2(getPDFDataByCommunityIdRequest, overviewData, true, filters, userIds);
//			s2.stop();
//			logger.info(s2.getTotalTimeSeconds());
//
//			response.setOverviewStatsForCurrentMonth(overviewData);
//
//			// FacetOperation facetsusers =
//			// Aggregation.facet(match1,count1).as("NumberOfApplicantAndGuestUsers");
//
//			FacetOperation facets = Aggregation.facet(match2, count2).as("NumberOfApplicants")
//
//					.and(match3, count3).as("NumberOfApplicantAndGuestUsersDateWise").and(match4, count4)
//					.as("NumberOfApplicantsDateWise");
//
////			Document result2 = mongoTemplate
////					.aggregate(Aggregation.newAggregation(facetsusers), "user", Document.class)
////					.getUniqueMappedResult();
//
//			Document result1 = mongoTemplate.aggregate(Aggregation.newAggregation(facets), "user", Document.class)
//					.getUniqueMappedResult();
//
//			List<Document> facetres = (List<Document>) result1.get("NumberOfApplicants");
//			Integer total = 0;
//			if (facetres.size() > 0) {
//				total = facetres.get(0).getInteger("NumberOfApplicants");
//			}
//			overviewData.setNumberOfApplicants(total);
//
////			facetres = (List<Document>) result2.get("NumberOfApplicantAndGuestUsers");
////			Integer numberOfApplicantAndGuestUsers = 0;
////			if (facetres.size() > 0) {
////				numberOfApplicantAndGuestUsers = facetres.get(0).getInteger("NumberOfApplicantAndGuestUsers");
////			}
////			overviewData.setNumberOfApplicantAndGuestUsers(numberOfApplicantAndGuestUsers);
//
//			facetres = (List<Document>) result1.get("NumberOfApplicantAndGuestUsersDateWise");
//			Integer numberOfApplicantAndGuestUsersDateWise = 0;
//			if (facetres.size() > 0) {
//				numberOfApplicantAndGuestUsersDateWise = facetres.get(0)
//						.getInteger("NumberOfApplicantAndGuestUsersDateWise");
//			}
//			overviewData.setNumberOfApplicantAndGuestUsersDateWise(numberOfApplicantAndGuestUsersDateWise);
//			facetres = (List<Document>) result1.get("NumberOfApplicantsDateWise");
//			Integer numberOfApplicantsDateWise = 0;
//			if (facetres.size() > 0) {
//				numberOfApplicantsDateWise = facetres.get(0).getInteger("NumberOfApplicantsDateWise");
//			}
//			overviewData.setNumberOfApplicantsDateWise(numberOfApplicantsDateWise);
//
//		} else {
//			FacetOperation facets = Aggregation.facet(match2, count2).as("NumberOfApplicants");
//
//			Document result1 = mongoTemplate.aggregate(Aggregation.newAggregation(facets), "user", Document.class)
//					.getUniqueMappedResult();
//			// System.out.println(result1.get(count2));
//			List<Document> facetres = (List<Document>) result1.get("NumberOfApplicants");
//			Integer total = 0;
//			if (facetres.size() > 0) {
//				total = facetres.get(0).getInteger("NumberOfApplicants");
//			}
//			overviewData.setNumberOfApplicants(total);
//
////			facetres = (List<Document>) result1.get("NumberOfApplicantAndGuestUsers");
////			Integer numberOfApplicantAndGuestUsers = 0;
////			if (facetres.size() > 0) {
////				numberOfApplicantAndGuestUsers = facetres.get(0).getInteger("NumberOfApplicantAndGuestUsers");
////			}
////			overviewData.setNumberOfApplicantAndGuestUsers(numberOfApplicantAndGuestUsers);
//
//			// case count aggregation
//
//			MatchOperation caseMatch = Aggregation.match(criteria);
//			CountOperation countMatch = Aggregation.count().as("TotalCaseRaised");
//
//			// newCriteria.and("caseStatus.status").is("Resolved");
//
//			// overviewData.setTotalCaseRaised(mongoTemplate.count(query,
//			// CaseSetForService.class));
//			// query.addCriteria(Criteria.where("caseStatus.status").is("Resolved"));
//			// overviewData.setTotalCaseResolved(mongoTemplate.count(query,
//			// CaseSetForService.class));
//
//			FacetOperation faceMatch = Aggregation.facet(caseMatch, countMatch).as("TotalCaseRaised")
//					.and(Aggregation.match(Criteria.where("caseStatus.status").is("Resolved")),
//							Aggregation.count().as("TotalCaseResolved"))
//					.as("TotalCaseResolved");
//			Document countResult = mongoTemplate
//					.aggregate(Aggregation.newAggregation(caseMatch, faceMatch), "caseset_service", Document.class)
//					.getUniqueMappedResult();
//
//			List<Document> facetres2 = (List<Document>) countResult.get("TotalCaseRaised");
//			Integer totalCaseRaised = 0;
//			if (facetres2.size() > 0) {
//				totalCaseRaised = facetres2.get(0).getInteger("TotalCaseRaised");
//			}
//			facetres2 = (List<Document>) countResult.get("TotalCaseResolved");
//			Integer totalCaseResolved = 0;
//			if (facetres2.size() > 0) {
//				totalCaseResolved = facetres2.get(0).getInteger("TotalCaseResolved");
//			}
//
//			// System.out.println(mongoTemplate.count(query, CaseSetForService.class));
//			// System.out.println(totalCaseResolved+totalCaseRaised);
//
//			overviewData.setTotalCaseRaised(totalCaseRaised);
//			// query.addCriteria(Criteria.where("caseStatus.status").is("Resolved"));
//			overviewData.setTotalCaseResolved(totalCaseResolved);
//
//			indicatorWiseCaseData2(getPDFDataByCommunityIdRequest, overviewData, false, filters, userIds);
//			response.setOverviewStats(overviewData);
//
//		}
//
//	}
	
	public void cumulativeChartandMonthWise(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
	        GetPDFDataByCommunityIdResponse response, GlobalFilters filters, Set<Long> userIds, Boolean byDeafaultDate)
	        throws ParseException {

	    GetOverviewContentWithGlobalFiltersRequest overviewStatsRequest = new GetOverviewContentWithGlobalFiltersRequest();
	    GetIndicatorCountQuestionWiseRequest getUsertypeRequest = new GetIndicatorCountQuestionWiseRequest();
	    getUsertypeRequest = new GetIndicatorCountQuestionWiseRequest();
	    getUsertypeRequest.setCommunityId(getPDFDataByCommunityIdRequest.getCommunityId());
	    getUsertypeRequest.setAssistedModelFlag(getPDFDataByCommunityIdRequest.getAssistedModelFlag());
	    getUsertypeRequest.setIsIndexUser(getPDFDataByCommunityIdRequest.getIsIndexUser());

	    if (filters.getLocationFilters() != null) {
	        getUsertypeRequest.setLocationFilters(filters.getLocationFilters());
	    }
	    if (filters.getDateFilter() != null) {
	        getUsertypeRequest.setDateFilter(filters.getDateFilter());
	    }

	    overviewStatsRequest.setCommunityId(getPDFDataByCommunityIdRequest.getCommunityId());
	    overviewStatsRequest.setLanguageId((int) (long) getPDFDataByCommunityIdRequest.getLanguageId());
	    overviewStatsRequest.setGlobalFilters(filters);
	    overviewStatsRequest.setIsDefaultFilters(getPDFDataByCommunityIdRequest.getIsDefaultFilters());
	    overviewStatsRequest.setRoleId(getPDFDataByCommunityIdRequest.getRoleId());
	    overviewStatsRequest.setForNewDesignMonthWise(byDeafaultDate);

	    OverviewResponseWithGlobalFilters overviewData = new OverviewResponseWithGlobalFilters();
	    Query query = new Query();

	    if (filters != null && filters.getAssistedModelFlag() != null) {
	        if (filters.getAssistedModelFlag()) {
	            query.addCriteria(Criteria.where("healthWorkerId").ne(null));
	        } else {
	            query.addCriteria(Criteria.where("healthWorkerId").is(null));
	        }
	    }

	    List<String> roleType = new ArrayList<String>() {{
	        add("Applicant");
	        add("GuestUser");
	        add("Patient");
	        add("MDR-TB");
	        add("DS-TB");
	    }};
	    query.addCriteria(Criteria.where("roleType").in(roleType));

	    getUsertypeRequest.setUserCollectionCheck(true);
	    getUsertypeRequest.setNearmeFilters(getPDFDataByCommunityIdRequest.getNearmeFilters());
	    query = communityServiceImpl.guerywithFiltersforUsers(getUsertypeRequest, userIds, query);

	    Criteria criteria = communityServiceImpl.guerywithFiltersforUsers2(getUsertypeRequest, userIds, query);

	    overviewData.setNumberOfApplicantAndGuestUsers(mongoTemplate.count(query, User.class));

	    Query indexUserQuery = new Query();
	    indexUserQuery.addCriteria(Criteria.where("isIndexUser").is(true));
	    criteria = communityServiceImpl.guerywithFiltersforUsers2(getUsertypeRequest, userIds, indexUserQuery);
	    indexUserQuery.addCriteria(criteria);
	    overviewData.setNumberOfIndexUsers(mongoTemplate.count(indexUserQuery, User.class));

	    indexUserQuery = new Query();
	    indexUserQuery.addCriteria(Criteria.where("indexUserId").ne(null));
	    criteria = communityServiceImpl.guerywithFiltersforUsers2(getUsertypeRequest, userIds, indexUserQuery);
	    indexUserQuery.addCriteria(criteria);
	    overviewData.setNumberOfHCCUsers(mongoTemplate.count(indexUserQuery, User.class));

	    getUsertypeRequest.setUserCollectionCheck(true);
	    criteria = new Criteria();
	    criteria = communityServiceImpl.guerywithFiltersforUsers2(getUsertypeRequest, userIds, query);
	    criteria.and("roleType").is("Applicant");

	    if (getPDFDataByCommunityIdRequest.getAssistedModelFlag() != null) {
	        if (getPDFDataByCommunityIdRequest.getAssistedModelFlag()) {
	            criteria.and("healthWorkerId").ne(null);
	        } else {
	            criteria.and("healthWorkerId").is(null);
	        }
	    }
	    if (getPDFDataByCommunityIdRequest.getIsIndexUser() != null) {
	        if (getPDFDataByCommunityIdRequest.getIsIndexUser()) {
	            criteria.and("isIndexUser").is(true);
	        } else {
	            criteria.and("isIndexUser").is(false);
	        }
	    }

	    MatchOperation match2 = Aggregation.match(criteria);
	    CountOperation count2 = Aggregation.count().as("NumberOfApplicants");

	    query = new Query();
	    criteria = new Criteria();

	    if (null != getPDFDataByCommunityIdRequest.getLocationFilters()) {
	        if (null != getPDFDataByCommunityIdRequest.getLocationFilters().getDistrict()) {
	            query.addCriteria(Criteria.where("locationDetails.district")
	                    .in(getPDFDataByCommunityIdRequest.getLocationFilters().getDistrict()));
	            criteria.and("locationDetails.district")
	                    .in(getPDFDataByCommunityIdRequest.getLocationFilters().getDistrict());
	        } else if (null != getPDFDataByCommunityIdRequest.getLocationFilters().getProvince()) {
	            query.addCriteria(Criteria.where("locationDetails.province")
	                    .in(getPDFDataByCommunityIdRequest.getLocationFilters().getProvince()));
	            criteria.and("locationDetails.province")
	                    .in(getPDFDataByCommunityIdRequest.getLocationFilters().getProvince());
	        } else if (null != getPDFDataByCommunityIdRequest.getLocationFilters().getCountry()) {
	            query.addCriteria(Criteria.where("locationDetails.country")
	                    .in(getPDFDataByCommunityIdRequest.getLocationFilters().getCountry()));
	            criteria.and("locationDetails.country")
	                    .in(getPDFDataByCommunityIdRequest.getLocationFilters().getCountry());
	        }
	    }

	    applyProjectIdsCriteria(filters, getPDFDataByCommunityIdRequest, query, criteria);

	    if (null != filters.getDateFilter() && null != filters.getDateFilter().getFrom()
	            && null != filters.getDateFilter().getTo()) {

	        query.addCriteria(Criteria.where("createdDate")
	                .gte(filters.getDateFilter().getFrom())
	                .lte(filters.getDateFilter().getTo()));
	        criteria.and("createdDate")
	                .gte(filters.getDateFilter().getFrom())
	                .lte(filters.getDateFilter().getTo());

	        // exclude Draft cases
	        criteria.andOperator(
	                Criteria.where("caseStatus.status").exists(true),
	                Criteria.where("caseStatus.status").ne("Draft")
	        );
	        logger.info("cumulativeChartandMonthWise - date filter from: {} to: {} | Draft exclusion applied",
	                filters.getDateFilter().getFrom(), filters.getDateFilter().getTo());

	        if (getPDFDataByCommunityIdRequest.getAssistedModelFlag() != null) {
	            if (getPDFDataByCommunityIdRequest.getAssistedModelFlag()) {
	                criteria.and("healthWorkerId").ne(null);
	            } else {
	                criteria.and("healthWorkerId").is(null);
	            }
	        }
	        if (getPDFDataByCommunityIdRequest.getIsIndexUser() != null) {
	            if (getPDFDataByCommunityIdRequest.getIsIndexUser()) {
	                criteria.and("isIndexUser").is(true);
	            } else {
	                criteria.and("isIndexUser").is(false);
	            }
	        }

	        MatchOperation caseMatch = Aggregation.match(criteria);
	        CountOperation countMatch = Aggregation.count().as("TotalCaseRaised");

	        FacetOperation faceMatch = Aggregation.facet(caseMatch, countMatch).as("TotalCaseRaised")
	                .and(Aggregation.match(Criteria.where("caseStatus.status").is("Resolved")),
	                        Aggregation.count().as("TotalCaseResolved"))
	                .as("TotalCaseResolved");

	        Document countResult = mongoTemplate
	                .aggregate(Aggregation.newAggregation(caseMatch, faceMatch), "caseset_service", Document.class)
	                .getUniqueMappedResult();

	        List<Document> facetres2 = (List<Document>) countResult.get("TotalCaseRaised");
	        Integer totalCaseRaised = 0;
	        if (facetres2.size() > 0) {
	            totalCaseRaised = facetres2.get(0).getInteger("TotalCaseRaised");
	        }
	        facetres2 = (List<Document>) countResult.get("TotalCaseResolved");
	        Integer totalCaseResolved = 0;
	        if (facetres2.size() > 0) {
	            totalCaseResolved = facetres2.get(0).getInteger("TotalCaseResolved");
	        }
	        overviewData.setTotalCaseResolved(totalCaseResolved);
	        logger.info("cumulativeChartandMonthWise - TotalCaseRaised: {} | TotalCaseResolved: {}",
	                totalCaseRaised, totalCaseResolved);

	        // CALL 1 - current period
	        indicatorWiseCaseData2(getPDFDataByCommunityIdRequest, overviewData, false, filters, userIds);
	        response.setOverviewStatsForCurrentMonth(overviewData);
	        logger.info("cumulativeChartandMonthWise - after CALL1 current period | totalCaseRaised: {} | totalCaseResolved: {}",
	                overviewData.getTotalCaseRaised(), overviewData.getTotalCaseResolved());

	        // date mutation for previous period
	        DateFilter currentPeriodDateFilter = filters.getDateFilter();
	        Long difference_date = currentPeriodDateFilter.getTo().getTime()
	                - currentPeriodDateFilter.getFrom().getTime();
	        Long difference_days = TimeUnit.MILLISECONDS.toDays(difference_date) % 365;
	        DateFilter dateFilter = new DateFilter();
	        Date from = CommonUtils.getStartDateForLastGivenMonth(
	                difference_days.intValue() + 1,
	                currentPeriodDateFilter.getFrom());
	        dateFilter.setFrom(from);
	        Calendar previousPeriodEnd = Calendar.getInstance();
	        previousPeriodEnd.setTime(currentPeriodDateFilter.getFrom());
	        previousPeriodEnd.set(Calendar.HOUR_OF_DAY, 23);
	        previousPeriodEnd.set(Calendar.MINUTE, 59);
	        previousPeriodEnd.set(Calendar.SECOND, 59);
	        previousPeriodEnd.set(Calendar.MILLISECOND, 999);
	        dateFilter.setTo(previousPeriodEnd.getTime());
	        filters.setDateFilter(dateFilter);
	        getUsertypeRequest.setDateFilter(dateFilter);

	        // user date wise criteria
	        List<String> roleTypeFilter = new ArrayList<String>() {{
	            add("Applicant");
	            add("GuestUser");
	            add("Patient");
	        }};
	        criteria = new Criteria();
	        criteria = communityServiceImpl.guerywithFiltersforUsers2(getUsertypeRequest, userIds, query);
	        criteria.and("roleType").in(roleTypeFilter);
	        MatchOperation match3 = Aggregation.match(criteria);
	        CountOperation count3 = Aggregation.count().as("NumberOfApplicantAndGuestUsersDateWise");

	        criteria = new Criteria();
	        criteria = communityServiceImpl.guerywithFiltersforUsers2(getUsertypeRequest, userIds, query);
	        criteria.and("roleType").is("Applicant");
	        if (getPDFDataByCommunityIdRequest.getAssistedModelFlag() != null) {
	            if (getPDFDataByCommunityIdRequest.getAssistedModelFlag()) {
	                criteria.and("healthWorkerId").ne(null);
	            } else {
	                criteria.and("healthWorkerId").is(null);
	            }
	        }
	        if (getPDFDataByCommunityIdRequest.getIsIndexUser() != null) {
	            if (getPDFDataByCommunityIdRequest.getIsIndexUser()) {
	                criteria.and("isIndexUser").is(true);
	            } else {
	                criteria.and("isIndexUser").is(false);
	            }
	        }
	        MatchOperation match4 = Aggregation.match(criteria);
	        CountOperation count4 = Aggregation.count().as("NumberOfApplicantsDateWise");

	        // CALL 2 - previous period
	        indicatorWiseCaseData2(getPDFDataByCommunityIdRequest, overviewData, true, filters, userIds);
	        response.setOverviewStatsForCurrentMonth(overviewData);
	        logger.info("cumulativeChartandMonthWise - after CALL2 previous period done");

	        FacetOperation facets = Aggregation.facet(match2, count2).as("NumberOfApplicants")
	                .and(match3, count3).as("NumberOfApplicantAndGuestUsersDateWise")
	                .and(match4, count4).as("NumberOfApplicantsDateWise");

	        Document result1 = mongoTemplate
	                .aggregate(Aggregation.newAggregation(facets), "user", Document.class)
	                .getUniqueMappedResult();

	        List<Document> facetres = (List<Document>) result1.get("NumberOfApplicants");
	        Integer total = 0;
	        if (facetres.size() > 0) {
	            total = facetres.get(0).getInteger("NumberOfApplicants");
	        }
	        overviewData.setNumberOfApplicants(total);

	        facetres = (List<Document>) result1.get("NumberOfApplicantAndGuestUsersDateWise");
	        Integer numberOfApplicantAndGuestUsersDateWise = 0;
	        if (facetres.size() > 0) {
	            numberOfApplicantAndGuestUsersDateWise = facetres.get(0)
	                    .getInteger("NumberOfApplicantAndGuestUsersDateWise");
	        }
	        overviewData.setNumberOfApplicantAndGuestUsersDateWise(numberOfApplicantAndGuestUsersDateWise);

	        facetres = (List<Document>) result1.get("NumberOfApplicantsDateWise");
	        Integer numberOfApplicantsDateWise = 0;
	        if (facetres.size() > 0) {
	            numberOfApplicantsDateWise = facetres.get(0).getInteger("NumberOfApplicantsDateWise");
	        }
	        overviewData.setNumberOfApplicantsDateWise(numberOfApplicantsDateWise);
	        filters.setDateFilter(currentPeriodDateFilter);

	        int indicatorSum = overviewData.getTotalCaseRaisedIndicatorWise() != null
	                ? overviewData.getTotalCaseRaisedIndicatorWise().values().stream()
	                        .mapToInt(Integer::intValue).sum()
	                : 0;


	    } else {

	        logger.info("cumulativeChartandMonthWise - no date filter path entered");

	        FacetOperation facets = Aggregation.facet(match2, count2).as("NumberOfApplicants");

	        Document result1 = mongoTemplate
	                .aggregate(Aggregation.newAggregation(facets), "user", Document.class)
	                .getUniqueMappedResult();

	        List<Document> facetres = (List<Document>) result1.get("NumberOfApplicants");
	        Integer total = 0;
	        if (facetres.size() > 0) {
	            total = facetres.get(0).getInteger("NumberOfApplicants");
	        }
	        overviewData.setNumberOfApplicants(total);

	        MatchOperation caseMatch = Aggregation.match(criteria);
	        CountOperation countMatch = Aggregation.count().as("TotalCaseRaised");

	        FacetOperation faceMatch = Aggregation.facet(caseMatch, countMatch).as("TotalCaseRaised")
	                .and(Aggregation.match(Criteria.where("caseStatus.status").is("Resolved")),
	                        Aggregation.count().as("TotalCaseResolved"))
	                .as("TotalCaseResolved");

	        Document countResult = mongoTemplate
	                .aggregate(Aggregation.newAggregation(caseMatch, faceMatch), "caseset_service", Document.class)
	                .getUniqueMappedResult();

	        List<Document> facetres2 = (List<Document>) countResult.get("TotalCaseRaised");
	        Integer totalCaseRaised = 0;
	        if (facetres2.size() > 0) {
	            totalCaseRaised = facetres2.get(0).getInteger("TotalCaseRaised");
	        }
	        facetres2 = (List<Document>) countResult.get("TotalCaseResolved");
	        Integer totalCaseResolved = 0;
	        if (facetres2.size() > 0) {
	            totalCaseResolved = facetres2.get(0).getInteger("TotalCaseResolved");
	        }
	        overviewData.setTotalCaseResolved(totalCaseResolved);
	        overviewData.setTotalCaseRaised(totalCaseRaised);

	        // single call for no date filter path
	        indicatorWiseCaseData2(getPDFDataByCommunityIdRequest, overviewData, false, filters, userIds);
	        response.setOverviewStats(overviewData);
	        logger.info("cumulativeChartandMonthWise - no date filter | totalCaseRaised: {} | totalCaseResolved: {}",
	                overviewData.getTotalCaseRaised(), overviewData.getTotalCaseResolved());

	        int indicatorSum = overviewData.getTotalCaseRaisedIndicatorWise() != null
	                ? overviewData.getTotalCaseRaisedIndicatorWise().values().stream()
	                        .mapToInt(Integer::intValue).sum()
	                : 0;

	    }
	}

//	public void indicatorWiseCaseData(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
//	        OverviewResponseWithGlobalFilters overviewData, Boolean reverseDateFlag, GlobalFilters filters,
//	        Set<Long> userIds) {
//	    GetIndicatorCountQuestionWiseRequest getUsertypeRequest;
//	    Query query;
//	    Map<String,Integer> totalCaseRaisedIndicatorWise=new HashMap<>();
//	    Map<String,Integer> totalCaseResolvedIndicatorWise=new HashMap<>();
//	    query = new Query(Criteria.where("communityId").is(getPDFDataByCommunityIdRequest.getCommunityId()));
//	    IndicatorQuestionLinking indicatorQuestionLinking = mongoTemplate.findOne(query,
//	            IndicatorQuestionLinking.class);
//	    getUsertypeRequest = new GetIndicatorCountQuestionWiseRequest();
//	    getUsertypeRequest.setCommunityId(getPDFDataByCommunityIdRequest.getCommunityId());
//	    if(filters.getLocationFilters()!=null) {
//	        getUsertypeRequest.setLocationFilters(filters.getLocationFilters());
//	    }
//	   // getUsertypeRequest.setDateFilter(filters.getDateFilter());
//
//	    if(filters.getDateFilter()!=null && !reverseDateFlag) {
//	        getUsertypeRequest.setDateFilter(filters.getDateFilter());
//	    }
//	    else if(filters.getDateFilter()!=null && reverseDateFlag) {
//	        getUsertypeRequest.setDateFilter(filters.getDateFilter());
//	    }
//
//	   if(getPDFDataByCommunityIdRequest.getDataSourceFilter() != null && getPDFDataByCommunityIdRequest.getDataSourceFilter().getService() != null && !getPDFDataByCommunityIdRequest.getDataSourceFilter().getService().isEmpty()) {
//		   getUsertypeRequest.setDataSourceFilter(getPDFDataByCommunityIdRequest.getDataSourceFilter());
//	   }
//
//	   if(getPDFDataByCommunityIdRequest.getNearmeFilters() != null && !getPDFDataByCommunityIdRequest.getNearmeFilters().isEmpty()) {
//		   getUsertypeRequest.setNearmeFilters(getPDFDataByCommunityIdRequest.getNearmeFilters());
//	   }
//	   
//	   if(getPDFDataByCommunityIdRequest.getServiceIds() != null && !getPDFDataByCommunityIdRequest.getServiceIds().isEmpty())
//		   getUsertypeRequest.setServiceIds(getPDFDataByCommunityIdRequest.getServiceIds());
//
//	   // Set<Long> caseRaisedUsers = new HashSet<>();
//	    if(indicatorQuestionLinking!=null && indicatorQuestionLinking.getIndicatorQuestionMapping()!=null) {
//	    	Set<Long> caseRaisedUsers = new HashSet<>();
//	        for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
//
//		        //Long initialNumberOfUsersWhoRaiseCase = overviewData.getNumberOfUsersWhoRaiseCase();
//	            query = new Query();
//	            query.fields().include("_id").include("caseStatus");
//	            query = communityServiceImpl.guerywithFiltersforCase(getUsertypeRequest, userIds, query);
//	            totalCaseRaisedIndicatorWise.put(indicatorMap.getIndicatorName(),(int)(long)communityServiceImpl.getCasesCountByIndicators(getUsertypeRequest,
//	                    indicatorMap,query));
//	            query = new Query();
//	            query.addCriteria(Criteria.where("caseStatus.status").is("Resolved"));
//	            query.fields().include("_id").include("caseStatus");
//	            query = communityServiceImpl.guerywithFiltersforCase(getUsertypeRequest, userIds, query);
//	            totalCaseResolvedIndicatorWise.put(indicatorMap.getIndicatorName(),(int)(long)communityServiceImpl.getCasesCountByIndicators(getUsertypeRequest,
//	                    indicatorMap,query));
//	            query = new Query();
//	            query.fields().include("userId");
//	            query = communityServiceImpl.guerywithFiltersforCase(getUsertypeRequest, userIds, query);
//	            caseRaisedUsers.addAll(communityServiceImpl.getCaseListByIndicators(getUsertypeRequest,
//	                    indicatorMap,query).stream().map(cases->cases.getUserId()).collect(Collectors.toSet()));
//
//
//
//	    }
//	        if( !reverseDateFlag)
//		        overviewData.setNumberOfUsersWhoRaiseCase(caseRaisedUsers.size());
//	        	overviewData.setNumberOfUsersWhoRaiseCase(caseRaisedUsers.size());
//	    }
//	    if(!reverseDateFlag) {
//	        overviewData.setTotalCaseRaisedIndicatorWise(totalCaseRaisedIndicatorWise);
//	       // overviewData.setNumberOfUsersWhoRaiseCase(caseRaisedUsers.size());
//	        overviewData.setTotalCaseResolvedIndicatorWise(totalCaseResolvedIndicatorWise);
//	    }
//	    else {
//	        overviewData.setTotalCaseResolvedIndicatorDateWise(totalCaseResolvedIndicatorWise);
//	        overviewData.setTotalCaseRaisedIndicatorDateWise(totalCaseRaisedIndicatorWise);
//	    }
//	}

//	public void indicatorWiseCaseData2(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
//			OverviewResponseWithGlobalFilters overviewData, Boolean reverseDateFlag, GlobalFilters filters,
//			Set<Long> userIds) {
//		GetIndicatorCountQuestionWiseRequest getUsertypeRequest;
//		Query query;
//		Map<String, Integer> totalCaseRaisedIndicatorWise = new HashMap<>();
//		Map<String, Integer> totalCaseResolvedIndicatorWise = new HashMap<>();
//		query = new Query(Criteria.where("communityId").is(getPDFDataByCommunityIdRequest.getCommunityId()));
//		IndicatorQuestionLinking indicatorQuestionLinking = mongoTemplate.findOne(query,
//				IndicatorQuestionLinking.class);
//		getUsertypeRequest = new GetIndicatorCountQuestionWiseRequest();
//		getUsertypeRequest.setCommunityId(getPDFDataByCommunityIdRequest.getCommunityId());
//
//		if (filters.getLocationFilters() != null) {
//			getUsertypeRequest.setLocationFilters(filters.getLocationFilters());
//		}
//
//		if (getPDFDataByCommunityIdRequest.getNearmeFilters() != null) {
//			getUsertypeRequest.setNearmeFilters(getPDFDataByCommunityIdRequest.getNearmeFilters());
//		}
//		if (getPDFDataByCommunityIdRequest.getDataSourceFilter() != null
//				&& getPDFDataByCommunityIdRequest.getDataSourceFilter().getService() != null
//				&& !getPDFDataByCommunityIdRequest.getDataSourceFilter().getService().isEmpty()) {
//			getUsertypeRequest.setDataSourceFilter(getPDFDataByCommunityIdRequest.getDataSourceFilter());
//		}
//		if (getPDFDataByCommunityIdRequest.getCaseStatusFilter() != null) {
//			getUsertypeRequest.setCaseStatusFilter(getPDFDataByCommunityIdRequest.getCaseStatusFilter());
//		}
//
//		if (filters.getDateFilter() != null && !reverseDateFlag) {
//			getUsertypeRequest.setDateFilter(filters.getDateFilter());
//		} else if (filters.getDateFilter() != null && reverseDateFlag) {
//			getUsertypeRequest.setDateFilter(filters.getDateFilter());
//		}
//
//		if (filters != null && filters.getServiceIds() != null && !filters.getServiceIds().isEmpty()) {
//			getUsertypeRequest.setServiceIds(filters.getServiceIds());
//		}
//		Set<Long> caseRaisedUsers = new HashSet<>();
//
//		if (indicatorQuestionLinking != null && indicatorQuestionLinking.getIndicatorQuestionMapping() != null) {
//			for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
//
//				Criteria criteria = new Criteria();
//				List<Criteria> allCriteria = communityServiceImpl.criteriaswithFilters(getUsertypeRequest, userIds,
//						query);
//
//				Criteria dfgCriteria = communityServiceImpl.getCriteriaForCasesCountByIndicators(getUsertypeRequest,
//						indicatorMap, query);
//				Boolean test = isTrivial(dfgCriteria);
//
//				// if(true) {
////		               Criteria indCriteria = new Criteria();
////
////		               indCriteria.orOperator(dfgCriteria);
////		               allCriteria.add(indCriteria);
////		              }
////		              criteria.andOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
//
//				allCriteria.add(dfgCriteria);
//				Query q = new Query();
//				if (!allCriteria.isEmpty()) {
//					criteria.andOperator(allCriteria.toArray(new Criteria[allCriteria.size()]));
//				}
//				q.addCriteria(criteria);
//
//				if (getPDFDataByCommunityIdRequest.getAssistedModelFlag() != null) {
//					if (getPDFDataByCommunityIdRequest.getAssistedModelFlag()) {
//						q.addCriteria(Criteria.where("healthWorkerId").ne(null));
//					} else {
//						q.addCriteria(Criteria.where("healthWorkerId").is(null));
//					}
//				}
//
//				if (getPDFDataByCommunityIdRequest.getIsIndexUser() != null) {
//					if (getPDFDataByCommunityIdRequest.getIsIndexUser()) {
//						q.addCriteria(Criteria.where("isIndexUser").is(true));
//					} else {
//						q.addCriteria(Criteria.where("isIndexUser").is(false));
//					}
//				}
//
//				MatchOperation match = Aggregation.match(criteria);
//				GroupOperation project = Aggregation.group().addToSet("userId").as("userId");
//				FacetOperation facets = Aggregation.facet(Aggregation.count().as("total")).as("total")
//						.and(Aggregation.match(Criteria.where("caseStatus.status").is("Resolved")),
//								Aggregation.count().as("totalResolved"))
//						.as("totalResolved").and(project).as("userId");
//
//				if (getPDFDataByCommunityIdRequest.getAssistedModelFlag() != null) {
//					Criteria healthWorkerCriteria = getPDFDataByCommunityIdRequest.getAssistedModelFlag()
//							? Criteria.where("healthWorkerId").ne(null)
//							: Criteria.where("healthWorkerId").is(null);
//
//					facets = facets.and(Aggregation.match(healthWorkerCriteria), Aggregation.count().as("total"))
//							.as("total")
//							.and(Aggregation.match(healthWorkerCriteria.and("caseStatus.status").is("Resolved")),
//									Aggregation.count().as("totalResolved"))
//							.as("totalResolved").and(Aggregation.match(healthWorkerCriteria), project).as("userId");
//				}
//				if (getPDFDataByCommunityIdRequest.getIsIndexUser() != null) {
//					Criteria isIndexUserCriteria = Criteria.where("isIndexUser")
//							.is(getPDFDataByCommunityIdRequest.getIsIndexUser());
//
//					facets = facets.and(Aggregation.match(isIndexUserCriteria), Aggregation.count().as("total"))
//							.as("total")
//							.and(Aggregation.match(isIndexUserCriteria.and("caseStatus.status").is("Resolved")),
//									Aggregation.count().as("totalResolved"))
//							.as("totalResolved").and(Aggregation.match(isIndexUserCriteria), project).as("userId");
//				}
//
//				Document result = mongoTemplate
//						.aggregate(Aggregation.newAggregation(match, facets), "caseset_service", Document.class)
//						.getUniqueMappedResult();
//
////		        MatchOperation match = Aggregation.match(criteria);
////
////		        FacetOperation facets = Aggregation.facet(
////		            Aggregation.count().as("total"),
////		            Aggregation.match(Criteria.where("caseStatus.status").is("Resolved")),
////		            Aggregation.count().as("totalResolved")
////		        ).as("results");
////
////		        Aggregation aggregation = Aggregation.newAggregation(match, facets);
////
////		        Document result = mongoTemplate.aggregate(aggregation, "caseset_service", Document.class).getUniqueMappedResult();
//
//				// logger.info(result.toString()+"res");
//				// logger.info(((Document)((List<Document>)result.get("totalResolved")).get(0)).getInteger("totalResolved").toString()+"res");
//				List<Document> facetres = (List<Document>) result.get("total");
//				Integer total = 0;
//				if (facetres.size() > 0 && !test) {
//					total = facetres.get(0).getInteger("total");
//				}
//
//				totalCaseRaisedIndicatorWise.put(indicatorMap.getIndicatorName(), (int) total);
//				facetres = (List<Document>) result.get("totalResolved");
//				Integer totalResolved = 0;
//				if (facetres.size() > 0 && !test) {
//					totalResolved = facetres.get(0).getInteger("totalResolved");
//				}
//				totalCaseResolvedIndicatorWise.put(indicatorMap.getIndicatorName(), (int) totalResolved);
//
//				facetres = (List<Document>) result.get("userId");
//				if (facetres.size() > 0 && !test) {
//					// userCount.add(facetres.get(0).get("userId");
//					//
//					//userCount.addAll((Collection<? extends Long>) facetres.get(0).get("userId"));
//					// System.out.println(facetres.get(0).get("userId"));
//					List<Long> userCount = ((List<Object>) facetres.get(0).get("userId")).stream()
//							.map(user -> user instanceof Integer ? ((Integer) user).longValue() : (Long) user)
//							.collect(Collectors.toList());
//					caseRaisedUsers.addAll(userCount);
//					// System.out.println(userCount);
//				}
//
////		query = new Query();
////
////		           query.fields().include("userId");
////		           query = communityServiceImpl.guerywithFiltersforCase(getUsertypeRequest, userIds, query);
////		           caseRaisedUsers.addAll(communityServiceImpl.getCaseListByIndicators(getUsertypeRequest,
////		                   indicatorMap,query).stream().map(cases->cases.getUserId()).collect(Collectors.toSet()));
////
////
//
//			}
//		}
//		if (!reverseDateFlag) {
//			overviewData.setTotalCaseRaisedIndicatorWise(totalCaseRaisedIndicatorWise);
//			overviewData.setNumberOfUsersWhoRaiseCase(caseRaisedUsers.size());
//			overviewData.setTotalCaseResolvedIndicatorWise(totalCaseResolvedIndicatorWise);
//		} else {
//			overviewData.setTotalCaseResolvedIndicatorDateWise(totalCaseResolvedIndicatorWise);
//			overviewData.setTotalCaseRaisedIndicatorDateWise(totalCaseRaisedIndicatorWise);
//		}
//	}
	
	public void indicatorWiseCaseData2(
	        GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
	        OverviewResponseWithGlobalFilters overviewData,
	        Boolean reverseDateFlag,
	        GlobalFilters filters,
	        Set<Long> userIds) {

	    GetIndicatorCountQuestionWiseRequest getUsertypeRequest;

	    Map<String, Integer> totalCaseRaisedIndicatorWise = new HashMap<>();
	    Map<String, Integer> totalCaseResolvedIndicatorWise = new HashMap<>();

	    Query indicatorLinkQuery = new Query(Criteria.where("communityId")
	            .is(getPDFDataByCommunityIdRequest.getCommunityId()));
	    IndicatorQuestionLinking indicatorQuestionLinking = mongoTemplate.findOne(
	            indicatorLinkQuery, IndicatorQuestionLinking.class);

	    getUsertypeRequest = new GetIndicatorCountQuestionWiseRequest();
	    getUsertypeRequest.setCommunityId(getPDFDataByCommunityIdRequest.getCommunityId());

	    if (filters.getLocationFilters() != null) {
	        getUsertypeRequest.setLocationFilters(filters.getLocationFilters());
	    }
	    if (getPDFDataByCommunityIdRequest.getNearmeFilters() != null) {
	        getUsertypeRequest.setNearmeFilters(getPDFDataByCommunityIdRequest.getNearmeFilters());
	    }
	    if (getPDFDataByCommunityIdRequest.getDataSourceFilter() != null
	            && getPDFDataByCommunityIdRequest.getDataSourceFilter().getService() != null
	            && !getPDFDataByCommunityIdRequest.getDataSourceFilter().getService().isEmpty()) {
	        getUsertypeRequest.setDataSourceFilter(
	                getPDFDataByCommunityIdRequest.getDataSourceFilter());
	    }
	    if (getPDFDataByCommunityIdRequest.getCaseStatusFilter() != null) {
	        getUsertypeRequest.setCaseStatusFilter(
	                getPDFDataByCommunityIdRequest.getCaseStatusFilter());
	    }
	    if (filters.getDateFilter() != null) {
	        getUsertypeRequest.setDateFilter(filters.getDateFilter());
	    }
	    if (filters != null && filters.getServiceIds() != null
	            && !filters.getServiceIds().isEmpty()) {
	        getUsertypeRequest.setServiceIds(filters.getServiceIds());
	    }
	    // CLM Project filter: prefer GlobalFilters, fallback to request top-level projectIds
	    if (filters != null && filters.getProjectIds() != null && !filters.getProjectIds().isEmpty()) {
	        getUsertypeRequest.setProjectIds(filters.getProjectIds());
	    } else if (getPDFDataByCommunityIdRequest.getProjectIds() != null
	            && !getPDFDataByCommunityIdRequest.getProjectIds().isEmpty()) {
	        getUsertypeRequest.setProjectIds(getPDFDataByCommunityIdRequest.getProjectIds());
	    }

	    Set<Long> allUniqueCaseIds = new HashSet<>();
	    Set<Long> caseRaisedUsers = new HashSet<>();

	    Map<String, Set<Long>> indicatorWiseCaseIds = new HashMap<>();
	    Map<Long, CaseSetForService> caseIdToCaseMap = new HashMap<>();

	    if (indicatorQuestionLinking != null
	            && indicatorQuestionLinking.getIndicatorQuestionMapping() != null) {

	        // STEP 1 - Get ALL case IDs matching ANY indicator (same as Excel)
	        Query allCasesQuery = new Query();
	        allCasesQuery = communityServiceImpl.guerywithFiltersforCase(
	                getUsertypeRequest, userIds, allCasesQuery);

	        Criteria allIndicatorCriteria = communityServiceImpl
	                .criteriaGetAllCasesforIndicator(
	                        getUsertypeRequest,
	                        indicatorQuestionLinking);

	        allCasesQuery.addCriteria(allIndicatorCriteria);
	        allCasesQuery.fields().include("_id");

	        if (getPDFDataByCommunityIdRequest.getAssistedModelFlag() != null) {
	            if (getPDFDataByCommunityIdRequest.getAssistedModelFlag()) {
	                allCasesQuery.addCriteria(Criteria.where("healthWorkerId").ne(null));
	            } else {
	                allCasesQuery.addCriteria(Criteria.where("healthWorkerId").is(null));
	            }
	        }
	        if (getPDFDataByCommunityIdRequest.getIsIndexUser() != null) {
	            if (getPDFDataByCommunityIdRequest.getIsIndexUser()) {
	                allCasesQuery.addCriteria(Criteria.where("isIndexUser").is(true));
	            } else {
	                allCasesQuery.addCriteria(Criteria.where("isIndexUser").is(false));
	            }
	        }

	        Set<Long> caseSetIds = mongoTemplate.find(allCasesQuery, CaseSetForService.class)
	                .stream()
	                .map(c -> c.getId())
	                .collect(Collectors.toSet());

	      

	        // STEP 2 - For each indicator, filter within caseSetIds
	        for (IndicatorQuestionMapping indicatorMap :
	                indicatorQuestionLinking.getIndicatorQuestionMapping()) {

	            List<CaseSetForService> caseSetForServiceList = new LinkedList<>();

	            if (indicatorMap.getIndicatorQuestionList() != null
	                    && !indicatorMap.getIndicatorQuestionList().isEmpty()) {

	                Criteria individualIndicatorCriteria = communityServiceImpl
	                        .getCriteriaBasedonIndicatorForCaseIds(indicatorMap);

	                Query individualIndicatorQuery = new Query();
	                individualIndicatorQuery
	                        .addCriteria(Criteria.where("_id").in(caseSetIds))
	                        .addCriteria(individualIndicatorCriteria);

	                caseSetForServiceList = mongoTemplate.find(
	                        individualIndicatorQuery, CaseSetForService.class);
	            }

	          

	            // Merge duplicate indicator names
	            Set<Long> existingIds = indicatorWiseCaseIds.getOrDefault(
	                    indicatorMap.getIndicatorName(), new HashSet<>());

	            caseSetForServiceList.forEach(c -> {
	                existingIds.add(c.getId());
	                caseIdToCaseMap.put(c.getId(), c);
	                allUniqueCaseIds.add(c.getId());
	                caseRaisedUsers.add(c.getUserId());
	            });

	            indicatorWiseCaseIds.put(indicatorMap.getIndicatorName(), existingIds);
	        }

	        // STEP 3 - Build final counts from merged sets
	        for (Map.Entry<String, Set<Long>> entry : indicatorWiseCaseIds.entrySet()) {
	            int raisedCount = entry.getValue().size();
	            totalCaseRaisedIndicatorWise.put(entry.getKey(), raisedCount);

	            long resolvedCount = entry.getValue().stream()
	                    .map(id -> caseIdToCaseMap.get(id))
	                    .filter(c -> c != null
	                            && c.getCaseStatus() != null
	                            && "Resolved".equals(c.getCaseStatus().getStatus()))
	                    .count();

	            totalCaseResolvedIndicatorWise.put(entry.getKey(), (int) resolvedCount);

	        }
	    }

	 
	    if (!reverseDateFlag) {
	        overviewData.setTotalCaseRaisedIndicatorWise(totalCaseRaisedIndicatorWise);
	        overviewData.setTotalCaseResolvedIndicatorWise(totalCaseResolvedIndicatorWise);
	        overviewData.setNumberOfUsersWhoRaiseCase(caseRaisedUsers.size());
	        overviewData.setTotalCaseRaised(allUniqueCaseIds.size());
	    } else {
	        overviewData.setTotalCaseRaisedIndicatorDateWise(totalCaseRaisedIndicatorWise);
	        overviewData.setTotalCaseResolvedIndicatorDateWise(totalCaseResolvedIndicatorWise);
	    }
	}

	public static boolean isTrivial(Criteria criteria) {
		return criteria.equals(new Criteria());
	}

	/** Applies CLM Project filter to caseset aggregations when projectIds are present. */
	private void applyProjectIdsCriteria(GlobalFilters filters, GetPDFDataByCommunityIdRequest request,
			Query query, Criteria criteria) {
		List<Long> projectIds = null;
		if (filters != null && filters.getProjectIds() != null && !filters.getProjectIds().isEmpty()) {
			projectIds = filters.getProjectIds();
		} else if (request != null && request.getProjectIds() != null && !request.getProjectIds().isEmpty()) {
			projectIds = request.getProjectIds();
		}
		if (projectIds == null || projectIds.isEmpty()) {
			return;
		}
		query.addCriteria(Criteria.where("projectIds").in(projectIds));
		criteria.and("projectIds").in(projectIds);
		logger.info("cumulativeChartandMonthWise - projectIds filter applied: {}", projectIds);
	}

	// @Async
	public Map<String, Long> updatedContentAndTBFacility(String communityId, DateFilter dateFilter,
			FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations) {
		try {

			// caseNearmeWise
//					Set<Long> uniqueUser= new HashSet<>();
			Map<String, Long> reponseCount = new HashMap<>();
//					Query query = new Query(Criteria.where("communityId").is(communityId))
//							.addCriteria(Criteria.where("isActive").is(true))
//							.addCriteria(Criteria.where("caseStatus.status").is("Resolved"))
//							 .addCriteria(new Criteria().andOperator(Criteria.where("nearmeCaseIdDetails").ne(null),
//	                                 Criteria.where("nearmeCaseIdDetails").ne(new ArrayList<>())));
//					if(null != filterCriteriaBasedOnLocations)
//					{
//					if(null != filterCriteriaBasedOnLocations.getDistrict())
//					{
//						query.addCriteria(Criteria.where("locationDetails.district").in(filterCriteriaBasedOnLocations.getDistrict()));
//					}
//					else if(null != filterCriteriaBasedOnLocations.getProvince())
//					{
//						query.addCriteria(Criteria.where("locationDetails.province").in(filterCriteriaBasedOnLocations.getProvince()));
//					}
//					else if(null != filterCriteriaBasedOnLocations.getCountry())
//					{
//						query.addCriteria(Criteria.where("locationDetails.country").in(filterCriteriaBasedOnLocations.getCountry()));
//					}
//					}
//					if(null != dateFilter && null != dateFilter.getFrom() && null != dateFilter.getTo())
//					{
//						query.addCriteria(Criteria.where("createdDate").gte(dateFilter.getFrom()).lte(dateFilter.getTo()));
//						
//					}
//					List<CaseSetForService> caseList=	mongoTemplate.find(query, CaseSetForService.class);
//					for(CaseSetForService individualCaselist:caseList)
//					{
//						uniqueUser.add(individualCaselist.getUserId());
//					}
			// reponseCount.put("caseCountForNearme", (long)uniqueUser.size());

			// UpdatedContent

			Query query = new Query(Criteria.where("communityId").is(communityId))
					.addCriteria(Criteria.where("isactive").is(true));
			if (null != dateFilter && null != dateFilter.getFrom() && null != dateFilter.getTo()) {
				query.addCriteria(Criteria.where("lastModifiedDate").gte(dateFilter.getFrom()).lte(dateFilter.getTo()));

			}

			// List<CmsPinnedData> cmsupdatedData = mongoTemplate.find(query,
			// CmsPinnedData.class);
			List<ContentData> cmsupdatedData = mongoTemplate.find(query, ContentData.class);
			reponseCount.put("TBRelatedContentPublished", (long) cmsupdatedData.size());

			// Map<String, Long> progarmCounter(ProgarmCounterRequest progarmCounterRequest,
			// UserDTO userDTO);
			GetProgarmFirebaseCounterRequest progarmCounterRequest = new GetProgarmFirebaseCounterRequest();
			progarmCounterRequest.setCommunityId(communityId);
			progarmCounterRequest.setDateFilter(dateFilter);
			try {
				Map<String, Long> fireBaseCount = masterDataService.getProgarmFirebaseCounter(progarmCounterRequest,
						null);
				reponseCount.put("caseCountForNearme", fireBaseCount.get("uniqueNearMeCount"));
				reponseCount.put("InformationToTB", fireBaseCount.get("uniqueInfoCount"));
				reponseCount.put("PeopleInDiscussionForum", fireBaseCount.get("uniqueChatCount"));
			} catch (Exception e) {
				logger.error("Exception while FirebaseCounter {} ", e);
			}
			return reponseCount;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}

//	// @Async
//	public Map<String, Map<String, Integer>> indicatorWiseLineChart(
//			GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest, Set<Long> userIds) {
//		Map<String, Map<String, Integer>> serviceMonthlyCases = new HashMap<>();
//		try {
//			GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
//			// Master Indicator Check
//			Map<Long, String> indicatorIdName = new HashMap<>();
//			Map<Long, Boolean> checkActiveIndicator = new HashMap<>();
//			List<MasterIndicatorMapping> masterIndicators = mongoTemplate.findAll(MasterIndicatorMapping.class);
//			for (MasterIndicatorMapping masterIndicator : masterIndicators) {
//				indicatorIdName.put(masterIndicator.getId(), masterIndicator.getIndicatorLabel());
//				checkActiveIndicator.put(masterIndicator.getId(), masterIndicator.getIsActive());
//			}
//			Query query = new Query(Criteria.where("communityId").is(getPDFDataByCommunityIdRequest.getCommunityId()));
//			getIndicatorCountQuestionWiseRequest.setCommunityId(getPDFDataByCommunityIdRequest.getCommunityId());
//
////				serviceWiseCount.setGivenDays(365);
//			DateFilter dateFilter = new DateFilter();
//			if (null != getPDFDataByCommunityIdRequest.getDateFilter()
//					&& null != getPDFDataByCommunityIdRequest.getDateFilter().getTo()) {
//				dateFilter.setTo(getPDFDataByCommunityIdRequest.getDateFilter().getTo());
//				dateFilter.setFrom(CommonUtils.getStartDateForLastGivenMonth(365,
//						getPDFDataByCommunityIdRequest.getDateFilter().getTo()));
//				getIndicatorCountQuestionWiseRequest.setDateFilter(dateFilter);
//			} else {
//				dateFilter.setTo(new Date());
//				dateFilter.setFrom(CommonUtils.getStartDateForLastGivenMonth(365, dateFilter.getTo()));
//				getIndicatorCountQuestionWiseRequest.setDateFilter(dateFilter);
//
//			}
//
//			getIndicatorCountQuestionWiseRequest
//					.setLocationFilters(getPDFDataByCommunityIdRequest.getLocationFilters());
//
//			IndicatorQuestionLinking indicators = mongoTemplate.findOne(query, IndicatorQuestionLinking.class);
//
//			Map<String, Map<String, Integer>> filteredCountLanguageWiseTop3 = new LinkedHashMap<>();
//			if (null != indicators) {
//				List<IndicatorQuestionMapping> indicatorMappingList = indicators.getIndicatorQuestionMapping();
//
//				Map<String, Integer> indicatorTotalCount = new HashMap<>();
//				for (IndicatorQuestionMapping indicatorMap : indicatorMappingList) {
//					if (null == checkActiveIndicator.get(indicatorMap.getIndicatorId())
//							|| !checkActiveIndicator.get(indicatorMap.getIndicatorId())) {
//						continue;
//					}
//					query = new Query();
//					query.fields().include("_id").include("userId").include("createdDate");
//					getIndicatorCountQuestionWiseRequest
//							.setNearmeFilters(getIndicatorCountQuestionWiseRequest.getNearmeFilters());
//					if (getPDFDataByCommunityIdRequest.getDataSourceFilter() != null
//							&& getPDFDataByCommunityIdRequest.getDataSourceFilter().getService() != null
//							&& !getPDFDataByCommunityIdRequest.getDataSourceFilter().getService().isEmpty())
//						getIndicatorCountQuestionWiseRequest
//								.setDataSourceFilter(getPDFDataByCommunityIdRequest.getDataSourceFilter());
//					if (getPDFDataByCommunityIdRequest.getServiceIds() != null
//							&& !getPDFDataByCommunityIdRequest.getServiceIds().isEmpty())
//						getIndicatorCountQuestionWiseRequest
//								.setServiceIds(getPDFDataByCommunityIdRequest.getServiceIds());
//					getIndicatorCountQuestionWiseRequest
//							.setAssistedModelFlag(getPDFDataByCommunityIdRequest.getAssistedModelFlag());
//					getIndicatorCountQuestionWiseRequest
//							.setIsIndexUser(getPDFDataByCommunityIdRequest.getIsIndexUser());
//					query = communityServiceImpl.guerywithFiltersforCase(getIndicatorCountQuestionWiseRequest, userIds,
//							query);
//					List<CaseSetForService> cases = communityServiceImpl
//							.getCaseListByIndicators(getIndicatorCountQuestionWiseRequest, indicatorMap, query);
//					// logger.info("caselist size {} ",cases.size());
//					Map<String, Integer> monthWiseIndicator = communityServiceImpl.monthWiseIndicator(cases);
//					indicatorTotalCount.put(indicatorMap.getIndicatorName(), monthWiseIndicator.get("total"));
//					// logger.info("Indicator Year Total {} , count
//					// {}",indicatorMap.getIndicatorName(),monthWiseIndicator.get("total"));
//					monthWiseIndicator.remove("total");
//					serviceMonthlyCases.put(indicatorIdName.get(indicatorMap.getIndicatorId()), monthWiseIndicator);
//				}
//
//				Map<String, Integer> sortedServiceCountWise = sortByValue(indicatorTotalCount);
////				int count= 0;
//				for (Entry<String, Integer> serviceCount : sortedServiceCountWise.entrySet()) {
//					filteredCountLanguageWiseTop3.put(serviceCount.getKey(),
//							serviceMonthlyCases.get(serviceCount.getKey()));
////					count ++;
////					if(count==3)
////						break;
//				}
//			}
//			return filteredCountLanguageWiseTop3;
//		} catch (BaseException e) {
//			logger.error(e);
//			throw e;
//
//		} catch (Exception e) {
//			logger.error(e);
//			throw new InternalServerException();
//		}
//	}
	
	// @Async
	public Map<String, Map<String, Integer>> indicatorWiseLineChart(
	        GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest, Set<Long> userIds) {

	    Map<String, Map<String, Integer>> serviceMonthlyCases = new HashMap<>();

	    try {

	        GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest =
	                new GetIndicatorCountQuestionWiseRequest();

	        // Master Indicator Check
	        Map<Long, String> indicatorIdName = new HashMap<>();
	        Map<Long, Boolean> checkActiveIndicator = new HashMap<>();

	        List<MasterIndicatorMapping> masterIndicators =
	                mongoTemplate.findAll(MasterIndicatorMapping.class);

	        for (MasterIndicatorMapping masterIndicator : masterIndicators) {
	            indicatorIdName.put(masterIndicator.getId(),
	                    masterIndicator.getIndicatorLabel());

	            checkActiveIndicator.put(masterIndicator.getId(),
	                    masterIndicator.getIsActive());
	        }

	        Query query = new Query(
	                Criteria.where("communityId")
	                        .is(getPDFDataByCommunityIdRequest.getCommunityId())
	        );

	        getIndicatorCountQuestionWiseRequest
	                .setCommunityId(getPDFDataByCommunityIdRequest.getCommunityId());

	        DateFilter dateFilter = new DateFilter();

	        if (null != getPDFDataByCommunityIdRequest.getDateFilter()
	                && null != getPDFDataByCommunityIdRequest.getDateFilter().getTo()) {

	            dateFilter.setTo(
	                    getPDFDataByCommunityIdRequest.getDateFilter().getTo());

	            dateFilter.setFrom(
	                    CommonUtils.getStartDateForLastGivenMonth(
	                            365,
	                            getPDFDataByCommunityIdRequest.getDateFilter().getTo()
	                    )
	            );

	            getIndicatorCountQuestionWiseRequest.setDateFilter(dateFilter);

	        } else {

//	        	SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");
//
//	        	Date testDate = sdf.parse("01-Jul-2026 23:59:59");
//	        	dateFilter.setTo(testDate);
	            dateFilter.setTo(new Date());


//	            dateFilter.setFrom(
//	                    CommonUtils.getStartDateForLastGivenMonth(
//	                            365,
//	                            dateFilter.getTo()
//	                    )
//	            );
	            
	            dateFilter.setFrom(
	            	    CommonUtils.getRolling12MonthsStartDate(dateFilter.getTo())
	            	);

	            getIndicatorCountQuestionWiseRequest.setDateFilter(dateFilter);
	            
	            SimpleDateFormat sdf1 = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");

	            System.out.println("From = " + sdf1.format(dateFilter.getFrom()));
	            System.out.println("To   = " + sdf1.format(dateFilter.getTo()));
	        }

	        getIndicatorCountQuestionWiseRequest
	                .setLocationFilters(
	                        getPDFDataByCommunityIdRequest.getLocationFilters()
	                );

	        if (getPDFDataByCommunityIdRequest.getProjectIds() != null
	                && !getPDFDataByCommunityIdRequest.getProjectIds().isEmpty()) {
	            getIndicatorCountQuestionWiseRequest
	                    .setProjectIds(getPDFDataByCommunityIdRequest.getProjectIds());
	        }

	        IndicatorQuestionLinking indicators =
	                mongoTemplate.findOne(query, IndicatorQuestionLinking.class);

	        Map<String, Map<String, Integer>> filteredCountLanguageWiseTop3 =
	                new LinkedHashMap<>();

	        if (null != indicators) {

	            List<IndicatorQuestionMapping> indicatorMappingList =
	                    indicators.getIndicatorQuestionMapping();

	            Map<String, Integer> indicatorTotalCount = new HashMap<>();

	            for (IndicatorQuestionMapping indicatorMap : indicatorMappingList) {

	                if (null == checkActiveIndicator.get(indicatorMap.getIndicatorId())
	                        || !checkActiveIndicator.get(indicatorMap.getIndicatorId())) {
	                    continue;
	                }

	                query = new Query();

	                query.fields()
	                        .include("_id")
	                        .include("userId")
	                        .include("createdDate")
	                        .include("questionResponse");

	                getIndicatorCountQuestionWiseRequest
	                        .setNearmeFilters(
	                                getIndicatorCountQuestionWiseRequest.getNearmeFilters()
	                        );

	                if (getPDFDataByCommunityIdRequest.getDataSourceFilter() != null
	                        && getPDFDataByCommunityIdRequest.getDataSourceFilter().getService() != null
	                        && !getPDFDataByCommunityIdRequest.getDataSourceFilter()
	                        .getService().isEmpty()) {

	                    getIndicatorCountQuestionWiseRequest
	                            .setDataSourceFilter(
	                                    getPDFDataByCommunityIdRequest.getDataSourceFilter()
	                            );
	                }

	                if (getPDFDataByCommunityIdRequest.getServiceIds() != null
	                        && !getPDFDataByCommunityIdRequest.getServiceIds().isEmpty()) {

	                    getIndicatorCountQuestionWiseRequest
	                            .setServiceIds(
	                                    getPDFDataByCommunityIdRequest.getServiceIds()
	                            );
	                }

	                getIndicatorCountQuestionWiseRequest
	                        .setAssistedModelFlag(
	                                getPDFDataByCommunityIdRequest.getAssistedModelFlag()
	                        );

	                getIndicatorCountQuestionWiseRequest
	                        .setIsIndexUser(
	                                getPDFDataByCommunityIdRequest.getIsIndexUser()
	                        );

	                query = communityServiceImpl.guerywithFiltersforCase(
	                        getIndicatorCountQuestionWiseRequest,
	                        userIds,
	                        query
	                );

	                query.addCriteria(
	                        Criteria.where("questionResponse").exists(true)
	                );
	                

	                List<CaseSetForService> cases =
	                        communityServiceImpl.getCaseListByIndicators(
	                                getIndicatorCountQuestionWiseRequest,
	                                indicatorMap,
	                                query
	                        );

	                System.out.println("Indicator = " + indicatorMap.getIndicatorName());
	                System.out.println("Cases size = " + cases.size());
	                Map<String, Integer> monthWiseIndicator =
	                        communityServiceImpl.monthWiseIndicator(cases);

	                indicatorTotalCount.put(
	                        indicatorMap.getIndicatorName(),
	                        monthWiseIndicator.get("total")
	                );

	                monthWiseIndicator.remove("total");

	                serviceMonthlyCases.put(
	                        indicatorIdName.get(indicatorMap.getIndicatorId()),
	                        monthWiseIndicator
	                );
	            }

	            Map<String, Integer> sortedServiceCountWise =
	                    sortByValue(indicatorTotalCount);

	            for (Entry<String, Integer> serviceCount
	                    : sortedServiceCountWise.entrySet()) {

	                filteredCountLanguageWiseTop3.put(
	                        serviceCount.getKey(),
	                        serviceMonthlyCases.get(serviceCount.getKey())
	                );
	            }
	        }

	        return filteredCountLanguageWiseTop3;

	    } catch (BaseException e) {

	        logger.error(e);
	        throw e;

	    } catch (Exception e) {

	        logger.error(e);
	        throw new InternalServerException();
	    }
	}

	public static HashMap<String, Integer> sortByValue(Map<String, Integer> serviceTotalCount) {
		List<Map.Entry<String, Integer>> list = new LinkedList<Map.Entry<String, Integer>>(
				serviceTotalCount.entrySet());

		Collections.sort(list, new Comparator<Map.Entry<String, Integer>>() {
			@Override
			public int compare(Map.Entry<String, Integer> counter1, Map.Entry<String, Integer> counter2) {
				return (counter2.getValue()).compareTo(counter1.getValue());
			}
		});

		HashMap<String, Integer> temp = new LinkedHashMap<String, Integer>();
		for (Map.Entry<String, Integer> aa : list) {
			temp.put(aa.getKey(), aa.getValue());
		}
		return temp;
	}

	@Async
	public void asyncMonthWiseTPT(GetPDFDataByCommunityIdRequest getPDFDataByCommunityIdRequest,
			Map<String, String> registrationQuestionNameId, Map<String, List<String>> questionIdWithSelectedOption,
			GetPDFDataByCommunityIdResponse response, Map<String, Integer> tptIdentifiedForCurrentMonth,
			Set<Long> activeUserIds) throws ParseException {
		Query query;
		// Month Wise Chart

		if (null == getPDFDataByCommunityIdRequest.getDateFilter()) {
			DateFilter dateFilter = new DateFilter();
			Date date = new Date();
			LocalDate currentdate = LocalDate.now();
			int currentMonth = currentdate.getMonth().getValue();
			int currentYear = currentdate.getYear();
			String stringDate = currentYear + "-" + currentMonth + "-" + "01" + " 00:00:00";
			// "from": "2022-12-03T14:07:42.725Z",
			SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			Date fromDate = formatter.parse(stringDate);
			dateFilter.setFrom(fromDate);
			dateFilter.setTo(date);
			getPDFDataByCommunityIdRequest.setDateFilter(dateFilter);
		}
		activeUserIds = communityServiceImpl.getActiveUserIds(getPDFDataByCommunityIdRequest, activeUserIds);
		try {
			String tbQuestion = registrationQuestionNameId.get("Total No. Of TB Patients");
			String[] arrOfIndicatorQuestion = tbQuestion.split("_");
			query = communityServiceImpl.getTPTDataOverAllandMonthWise(getPDFDataByCommunityIdRequest,
					registrationQuestionNameId, questionIdWithSelectedOption, activeUserIds, arrOfIndicatorQuestion,
					true);

			List<UserRegistrationInfo> userRegistrationInfo = mongoTemplate.find(query, UserRegistrationInfo.class);
			tptIdentifiedForCurrentMonth.put("TBPatients", userRegistrationInfo.size());
		} catch (Exception ex) {
			tptIdentifiedForCurrentMonth.put("TBPatients", null);
		}
		try {
			String tbQuestion = registrationQuestionNameId.get("Household Members");

			String[] arrOfIndicatorQuestion = tbQuestion.split("_");
			// New Logic
			query = communityServiceImpl.getTPTDataOverAllandMonthWise(getPDFDataByCommunityIdRequest,
					registrationQuestionNameId, questionIdWithSelectedOption, activeUserIds, arrOfIndicatorQuestion,
					false);

			List<UserRegistrationInfo> userRegistrationInfoForHousehold = mongoTemplate.find(query,
					UserRegistrationInfo.class);
			Integer totalCount = 0;
			totalCount = communityServiceImpl.getTotalCount(arrOfIndicatorQuestion, userRegistrationInfoForHousehold,
					totalCount);
			tptIdentifiedForCurrentMonth.put("HouseHoldContacts", totalCount);
		} catch (Exception ex) {
			tptIdentifiedForCurrentMonth.put("HouseHoldContacts", null);
		}

		try {
			String tbQuestion = registrationQuestionNameId.get("Child 0-5");
			String[] arrOfIndicatorQuestion = tbQuestion.split("_");
			// new Logic
			query = communityServiceImpl.getTPTDataOverAllandMonthWise(getPDFDataByCommunityIdRequest,
					registrationQuestionNameId, questionIdWithSelectedOption, activeUserIds, arrOfIndicatorQuestion,
					false);
			List<UserRegistrationInfo> userRegistrationInfoForChild = mongoTemplate.find(query,
					UserRegistrationInfo.class);
			Integer totalCount = 0;
			totalCount = communityServiceImpl.getTotalCount(arrOfIndicatorQuestion, userRegistrationInfoForChild,
					totalCount);
			tptIdentifiedForCurrentMonth.put("ChildCount", totalCount);
		} catch (Exception ex) {
			tptIdentifiedForCurrentMonth.put("ChildCount", null);
		}

		try {
			String tbQuestion = registrationQuestionNameId.get("TPT Screening");
			String[] arrOfIndicatorQuestion = tbQuestion.split("_");
			query = communityServiceImpl.getTPTDataOverAllandMonthWise(getPDFDataByCommunityIdRequest,
					registrationQuestionNameId, questionIdWithSelectedOption, activeUserIds, arrOfIndicatorQuestion,
					true);
			List<UserRegistrationInfo> userRegistrationInfoForNotScreened = mongoTemplate.find(query,
					UserRegistrationInfo.class);

			tptIdentifiedForCurrentMonth.put("NotScreened", userRegistrationInfoForNotScreened.size());
		} catch (Exception ex) {
			tptIdentifiedForCurrentMonth.put("NotScreened", null);
		}
		response.setTptIdentifiedForMonth(tptIdentifiedForCurrentMonth);
	}

	@Async
	public void updatePDFCachedData() {
		List<GetPDFDataByCommunityIdRequest> cachedKeysForPDFCachedData = new LinkedList<>();

		ConcurrentHashMap<Object, Object> cacheMapPDF = (ConcurrentHashMap<Object, Object>) cacheManager
				.getCache("clearPDFCachedData").getNativeCache();
		for (Object requestKeys : cacheMapPDF.keySet()) {
			ObjectMapper objectMapper = new ObjectMapper();
			try {
				String jsonString = objectMapper.writeValueAsString(requestKeys);
				GetPDFDataByCommunityIdRequest key = objectMapper.readValue(jsonString,
						GetPDFDataByCommunityIdRequest.class);
				cachedKeysForPDFCachedData.add(key);
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}

		}
		cacheManager.getCache("clearPDFCachedData").clear();
		for (GetPDFDataByCommunityIdRequest request : cachedKeysForPDFCachedData) {
			cacheManager.getCache("clearPDFCachedData").putIfAbsent(request,
					communityServiceImpl.getPDFDataByCommunityId(request));
			saveDataInCommunityCachingData(String.valueOf(request),
					communityServiceImpl.getPDFDataByCommunityId(request), "clearPDFCachedData");

		}
	}

	@Async
	public void saveDataInCommunityCachingData(String request, Object data, String keyIdentifier) {
//		try {
//			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(request, keyIdentifier)) {
//				CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(request,
//						keyIdentifier);
//				communityCacheData.setResponseData(data);
//				communityCacheDataRepository.save(communityCacheData);
//			} else {
//				CommunityCacheData communityCacheData = new CommunityCacheData(
//						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), request, keyIdentifier,
//						data, null, null);
//				communityCacheDataRepository.save(communityCacheData);
//			}
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
		
		try {
		    Query query = new Query();
		    query.addCriteria(Criteria.where("key").is(request)
		            .and("keyIdentifier").is(keyIdentifier));

		    Update update = new Update();

		    // same behavior: always setting responseData
		    update.set("responseData", data);

		    Date now = new Date();
		    update.set("lastModifiedDate", now);

		    // insert-only fields (same as your constructor)
		    update.setOnInsert("_id",
		            SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME));

		    update.setOnInsert("key", request);
		    update.setOnInsert("keyIdentifier", keyIdentifier);
		    update.setOnInsert("createdDate", now);

		    mongoTemplate.upsert(query, update, CommunityCacheData.class);

		} catch (Exception ex) {
			logger.error("Error in saveDataInCommunityCachingData", ex);
		   // ex.printStackTrace();
		}

	}

	@Async
	public void saveDataInMobileCommunityChannelConfiguration(String request,
			GetCommunityChannelConfigurationResponse data, String keyIdentifier) {
//		try {
//			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(request, keyIdentifier)) {
//				CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(request,
//						keyIdentifier);
//				communityCacheData.setCommunityChannelConfigurationResponse(data);
//				communityCacheDataRepository.save(communityCacheData);
//			} else {
//				CommunityCacheData communityCacheData = new CommunityCacheData(
//						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), request, keyIdentifier,
//						data);
//				communityCacheDataRepository.save(communityCacheData);
//			}
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
		
		try {
	        Query query = new Query();
	        query.addCriteria(Criteria.where("key").is(request)
	                .and("keyIdentifier").is(keyIdentifier));

	        Update update = new Update();

	        // same behavior: update only this field
	        update.set("communityChannelConfigurationResponse", data);

	        Date now = new Date();
	        update.set("lastModifiedDate", now);

	        // insert-only fields (same as constructor)
	        update.setOnInsert("_id",
	                SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME));

	        update.setOnInsert("key", request);
	        update.setOnInsert("keyIdentifier", keyIdentifier);
	        update.setOnInsert("createdDate", now);

	        mongoTemplate.upsert(query, update, CommunityCacheData.class);

	    } catch (Exception ex) {
	        logger.error("Error in saveDataInMobileCommunityChannelConfiguration", ex);
	        //ex.printStackTrace();
	    }

	}

	@Async
	public void saveDataInMobileMasterSurvey(String request, List<GetSurveyByCommunityIdResponse> responseList,
			String keyIdentifier) {
//		try {
//			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(request, keyIdentifier)) {
//				CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(request,
//						keyIdentifier);
//				communityCacheData.setSurveyByCommunityIdResponse(responseList);
//				communityCacheDataRepository.save(communityCacheData);
//			} else {
//				CommunityCacheData communityCacheData = new CommunityCacheData(
//						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), request, responseList,
//						keyIdentifier);
//				communityCacheDataRepository.save(communityCacheData);
//			}
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
		
		 try {
		        Query query = new Query();
		        query.addCriteria(Criteria.where("key").is(request)
		                .and("keyIdentifier").is(keyIdentifier));

		        Update update = new Update();

		        // same behavior: update only this field
		        update.set("surveyByCommunityIdResponse", responseList);

		        Date now = new Date();
		        update.set("lastModifiedDate", now);

		        // insert-only fields (match constructor behavior)
		        update.setOnInsert("_id",
		                SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME));

		        update.setOnInsert("key", request);
		        update.setOnInsert("keyIdentifier", keyIdentifier);
		        update.setOnInsert("createdDate", now);

		        mongoTemplate.upsert(query, update, CommunityCacheData.class);

		    } catch (Exception ex) {
		        logger.error("Error in saveDataInMobileMasterSurvey", ex);
		    }
	}

	@Async
	public void saveDataInMobileGetInvolvedServiceByCommunityId(String request,
			List<GetServiceByCommunityIdResponse> data, String keyIdentifier) {
//		try {
//			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(request, keyIdentifier)) {
//				CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(request,
//						keyIdentifier);
//				communityCacheData.setServiceByCommunityIdResponse(data);
//				communityCacheDataRepository.save(communityCacheData);
//			} else {
//				CommunityCacheData communityCacheData = new CommunityCacheData(
//						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), request, keyIdentifier,
//						data);
//				communityCacheDataRepository.save(communityCacheData);
//			}
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
		
		try {
	        Query query = new Query();
	        query.addCriteria(Criteria.where("key").is(request)
	                .and("keyIdentifier").is(keyIdentifier));

	        Update update = new Update();

	        // same behavior: update only this field
	        update.set("serviceByCommunityIdResponse", data);

	        Date now = new Date();
	        update.set("lastModifiedDate", now);

	        // insert-only fields (same as constructor)
	        update.setOnInsert("_id",
	                SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME));

	        update.setOnInsert("key", request);
	        update.setOnInsert("keyIdentifier", keyIdentifier);
	        update.setOnInsert("createdDate", now);

	        mongoTemplate.upsert(query, update, CommunityCacheData.class);

	    } catch (Exception ex) {
	        logger.error("Error in saveDataInMobileGetInvolvedServiceByCommunityId", ex);
	    }
	}

	@Async
	public void saveIngetFacilityLineListData(String request, List<GetNearmeWiseCasesCountResponse> data,
			String keyIdentifier) {
//		try {
//			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(request, keyIdentifier)) {
//				CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(request,
//						keyIdentifier);
//				communityCacheData.setGetNearmeWiseCasesCountResponse(data);
//				communityCacheDataRepository.save(communityCacheData);
//			} else {
//				CommunityCacheData communityCacheData = new CommunityCacheData(
//						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), data, keyIdentifier,
//						request);
//				communityCacheDataRepository.save(communityCacheData);
//			}
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
		
		try {
	        Query query = new Query();
	        query.addCriteria(Criteria.where("key").is(request)
	                .and("keyIdentifier").is(keyIdentifier));

	        Update update = new Update();

	        // update field (same as setter)
	        update.set("getNearmeWiseCasesCountResponse", data);

	        Date now = new Date();
	        update.set("lastModifiedDate", now);

	        // insert-only fields (match constructor behavior)
	        update.setOnInsert("_id",
	                SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME));

	        update.setOnInsert("key", request);
	        update.setOnInsert("keyIdentifier", keyIdentifier);
	        update.setOnInsert("createdDate", now);

	        mongoTemplate.upsert(query, update, CommunityCacheData.class);

	    } catch (Exception ex) {
	        logger.error("Error in saveIngetFacilityLineListData", ex);
	    }
	}

	@Async
	public void saveDataInMobileCommunitySocialApi(String request, GetDashboardConfigurationByCommunityIdResponse data,
			String keyIdentifier) {
//		try {
//			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(request, keyIdentifier)) {
//				CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(request,
//						keyIdentifier);
//				communityCacheData.setDashboardConfigurationByCommunityIdResponse(data);
//				communityCacheDataRepository.save(communityCacheData);
//			} else {
//				CommunityCacheData communityCacheData = new CommunityCacheData(
//						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), request, keyIdentifier,
//						data);
//				communityCacheDataRepository.save(communityCacheData);
//			}
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
		
		try {
	        Query query = new Query();
	        query.addCriteria(Criteria.where("key").is(request)
	                .and("keyIdentifier").is(keyIdentifier));

	        Update update = new Update();

	        // update field (same as setter)
	        update.set("dashboardConfigurationByCommunityIdResponse", data);

	        Date now = new Date();
	        update.set("lastModifiedDate", now);

	        // insert-only fields (same as constructor)
	        update.setOnInsert("_id",
	                SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME));

	        update.setOnInsert("key", request);
	        update.setOnInsert("keyIdentifier", keyIdentifier);
	        update.setOnInsert("createdDate", now);

	        mongoTemplate.upsert(query, update, CommunityCacheData.class);

	    } catch (Exception ex) {
	        logger.error("Error in saveDataInMobileCommunitySocialApi", ex);
	    }
	}

	@Async
	public void saveDataInMobileTriggerWordsForVoiceBot(String request, GetTriggerWordsForVoiceBotResponse data,
			String keyIdentifier) {
//		try {
//			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(request, keyIdentifier)) {
//				CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(request,
//						keyIdentifier);
//				communityCacheData.setTriggerWordsForVoiceBotResponse(data);
//				communityCacheDataRepository.save(communityCacheData);
//			} else {
//				CommunityCacheData communityCacheData = new CommunityCacheData(
//						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), request, keyIdentifier,
//						data);
//				communityCacheDataRepository.save(communityCacheData);
//			}
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
		
		try {
	        Query query = new Query();
	        query.addCriteria(Criteria.where("key").is(request)
	                .and("keyIdentifier").is(keyIdentifier));

	        Update update = new Update();

	        // update field (same as setter)
	        update.set("triggerWordsForVoiceBotResponse", data);

	        Date now = new Date();
	        update.set("lastModifiedDate", now);

	        // insert-only fields
	        update.setOnInsert("_id",
	                SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME));

	        update.setOnInsert("key", request);
	        update.setOnInsert("keyIdentifier", keyIdentifier);
	        update.setOnInsert("createdDate", now);

	        mongoTemplate.upsert(query, update, CommunityCacheData.class);

	    } catch (Exception ex) {
	        logger.error("Error in saveDataInMobileTriggerWordsForVoiceBot", ex);
	    }
	}

	@Async
	public void saveDataInCommunityCachingData(String request, GetIndicatorQuestionMappingResponse data,
			String keyIdentifier) {
//		try {
//
//			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(request, keyIdentifier)) {
//				CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(request,
//						keyIdentifier);
//				communityCacheData.setIndicatorQuestionMappingResponse(data);
//				communityCacheDataRepository.save(communityCacheData);
//			} else {
//				CommunityCacheData communityCacheData = new CommunityCacheData(
//						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), request, keyIdentifier,
//						data);
//				communityCacheDataRepository.save(communityCacheData);
//			}
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
		
		try {
		    Query query = new Query();
		    query.addCriteria(Criteria.where("key").is(request)
		            .and("keyIdentifier").is(keyIdentifier));

		    Update update = new Update();

		    update.set("indicatorQuestionMappingResponse", data);

		    Date now = new Date();
		    update.set("lastModifiedDate", now);

		    update.setOnInsert("_id",
		            SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME));
		    update.setOnInsert("key", request);
		    update.setOnInsert("keyIdentifier", keyIdentifier);
		    update.setOnInsert("createdDate", now);

		    mongoTemplate.upsert(query, update, CommunityCacheData.class);

		} catch (Exception ex) {
		    logger.error("Error in saveDataInCommunityCachingData", ex);
		}
		
	}

	@Async
	public void saveDataInCommunityCachingData(String request, GetRoleDetailsResponse data, String keyIdentifier) {
//		try {
//			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(request, keyIdentifier)) {
//				CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(request,
//						keyIdentifier);
//				communityCacheData.setGetRoleDetailsResponse(data);
//				communityCacheDataRepository.save(communityCacheData);
//			} else {
//				CommunityCacheData communityCacheData = new CommunityCacheData(
//						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), request, keyIdentifier,
//						data);
//				communityCacheDataRepository.save(communityCacheData);
//			}
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
		
		try {
	        Query query = new Query();
	        query.addCriteria(Criteria.where("key").is(request)
	                .and("keyIdentifier").is(keyIdentifier));

	        Update update = new Update();

	        update.set("getRoleDetailsResponse", data);

	        Date now = new Date();
	        update.set("lastModifiedDate", now);

	        update.setOnInsert("_id",
	                SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME));
	        update.setOnInsert("key", request);
	        update.setOnInsert("keyIdentifier", keyIdentifier);
	        update.setOnInsert("createdDate", now);

	        mongoTemplate.upsert(query, update, CommunityCacheData.class);

	    } catch (Exception ex) {
	        logger.error("Error in saveDataInCommunityCachingData", ex);
	    }
	}

	@Async
	public void saveDataInCommunityCachingData(String request, List<MasterCountryCommunitywise> data,
			String keyIdentifier) {
//		try {
//			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(request, keyIdentifier)) {
//				CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(request,
//						keyIdentifier);
//				communityCacheData.setMasterCountryCommunitywise(data);
//				communityCacheDataRepository.save(communityCacheData);
//			} else {
//				CommunityCacheData communityCacheData = new CommunityCacheData(
//						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), request, keyIdentifier,
//						data, null);
//				communityCacheDataRepository.save(communityCacheData);
//			}
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
		
		try {
	        Query query = new Query();
	        query.addCriteria(Criteria.where("key").is(request)
	                .and("keyIdentifier").is(keyIdentifier));

	        Update update = new Update();

	        update.set("masterCountryCommunitywise", data);

	        Date now = new Date();
	        update.set("lastModifiedDate", now);

	        update.setOnInsert("_id",
	                SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME));
	        update.setOnInsert("key", request);
	        update.setOnInsert("keyIdentifier", keyIdentifier);
	        update.setOnInsert("createdDate", now);

	        mongoTemplate.upsert(query, update, CommunityCacheData.class);

	    } catch (Exception ex) {
	        logger.error("Error in saveDataInCommunityCachingData", ex);
	    }
	}

	@Async
	public void saveDataInnearCaseCount(String request, List<GetNearmeWiseCasesCountResponse> nearmedata,
			String keyIdentifier) {
//		try {
//			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(request, keyIdentifier)) {
//				CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(request,
//						keyIdentifier);
//				communityCacheData.setNearmeWiseCasesCountResponse(nearmedata);
//				communityCacheDataRepository.save(communityCacheData);
//			} else {
//				CommunityCacheData communityCacheData = new CommunityCacheData(
//						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), request, nearmedata,
//						keyIdentifier, null);
//				communityCacheDataRepository.save(communityCacheData);
//			}
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
		
		try {
	        Query query = new Query();
	        query.addCriteria(Criteria.where("key").is(request)
	                .and("keyIdentifier").is(keyIdentifier));

	        Update update = new Update();

	        update.set("nearmeWiseCasesCountResponse", nearmedata);

	        Date now = new Date();
	        update.set("lastModifiedDate", now);

	        update.setOnInsert("_id",
	                SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME));
	        update.setOnInsert("key", request);
	        update.setOnInsert("keyIdentifier", keyIdentifier);
	        update.setOnInsert("createdDate", now);

	        mongoTemplate.upsert(query, update, CommunityCacheData.class);

	    } catch (Exception ex) {
	        logger.error("Error in saveDataInnearCaseCount", ex);
	    }

	}

	@Async
	public void saveTranslationData(String request, GetTranslationsByCommunityIdResponse data, String keyIdentifier) {
//		try {
//			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(request, keyIdentifier)) {
//				CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(request,
//						keyIdentifier);
//				communityCacheData.setTranslationsByCommunityIdResponse(data);
//				communityCacheDataRepository.save(communityCacheData);
//			} else {
//				CommunityCacheData communityCacheData = new CommunityCacheData(
//						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), request, keyIdentifier,
//						data);
//				communityCacheDataRepository.save(communityCacheData);
//			}
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
		
		try {
	        Query query = new Query();
	        query.addCriteria(Criteria.where("key").is(request)
	                .and("keyIdentifier").is(keyIdentifier));

	        Update update = new Update();

	        update.set("translationsByCommunityIdResponse", data);

	        Date now = new Date();
	        update.set("lastModifiedDate", now);

	        update.setOnInsert("_id",
	                SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME));
	        update.setOnInsert("key", request);
	        update.setOnInsert("keyIdentifier", keyIdentifier);
	        update.setOnInsert("createdDate", now);

	        mongoTemplate.upsert(query, update, CommunityCacheData.class);

	    } catch (Exception ex) {
	        logger.error("Error in saveTranslationData", ex);
	    }
	}

	public void updateFacilityWiseCounterCached() {

		Query query = new Query(Criteria.where("keyIdentifier").is("cleargetFaciltyWiseCounter"));
//		List<CommunityCacheData> cachedData = mongoTemplate.find(query,CommunityCacheData.class);
//		List<GetFacilityWiseCounterRequest> cachedKeysForFacility = new LinkedList<>();
////		ConcurrentHashMap<Object, Object> cacheMapFacility = (ConcurrentHashMap<Object, Object>) cacheManager.getCache("cleargetFaciltyWiseCounter").getNativeCache();
//		for(CommunityCacheData requestKeys :cachedData)
//		{
//			ObjectMapper objectMapper = new ObjectMapper();
//			
//			try {
//				//String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
//				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//				GetFacilityWiseCounterRequest key = objectMapper.readValue(requestKeys.getKey(),GetFacilityWiseCounterRequest.class);
//				cachedKeysForFacility.add(key);
//			} catch (JsonProcessingException e) {
//				e.printStackTrace();
//			}
//			
//		}
		mongoTemplate.remove(query, CommunityCacheData.class);
		// cacheManager.getCache("cleargetFaciltyWiseCounter").clear();
//		for(GetFacilityWiseCounterRequest request :cachedKeysForFacility)
//		{
//			//cacheManager.getCache("cleargetFaciltyWiseCounter").putIfAbsent(request, communityServiceImpl.getFaciltyWiseCounter(request));
//			communityServiceImpl.getFaciltyWiseCounter(request);
//			//saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getFaciltyWiseCounter(request),"cleargetFaciltyWiseCounter");
//		}
	}

	@Async
	public void updateFacilityWiseCounterCachedByCommunityId(String communityId, Boolean hardReload) {
		if (hardReload == false) {

			Query query = new Query(Criteria.where("keyIdentifier").is("cleargetFaciltyWiseCounter"));
			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));

			List<CommunityCacheData> cachedData = mongoTemplate.find(query, CommunityCacheData.class);
			List<GetFacilityWiseCounterRequest> cachedKeysForFacility = new LinkedList<>();
//		ConcurrentHashMap<Object, Object> cacheMapFacility = (ConcurrentHashMap<Object, Object>) cacheManager.getCache("cleargetFaciltyWiseCounter").getNativeCache();
			for (CommunityCacheData requestKeys : cachedData) {
				ObjectMapper objectMapper = new ObjectMapper();

				try {
					// String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
					objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
					GetFacilityWiseCounterRequest key = objectMapper.readValue(requestKeys.getKey(),
							GetFacilityWiseCounterRequest.class);
					cachedKeysForFacility.add(key);
				} catch (JsonProcessingException e) {
					e.printStackTrace();
				}

			}
			mongoTemplate.remove(query, CommunityCacheData.class);
			// cacheManager.getCache("cleargetFaciltyWiseCounter").clear();
			for (GetFacilityWiseCounterRequest request : cachedKeysForFacility) {
				// cacheManager.getCache("cleargetFaciltyWiseCounter").putIfAbsent(request,
				// communityServiceImpl.getFaciltyWiseCounter(request));
				communityServiceImpl.getFaciltyWiseCounter(request);
				// saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getFaciltyWiseCounter(request),"cleargetFaciltyWiseCounter");
			}
		} else {
			Query query = new Query(Criteria.where("keyIdentifier").is("cleargetFaciltyWiseCounter"));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			mongoTemplate.remove(query, CommunityCacheData.class);

		}
	}

	public void updateSocialIndicatorCached() {
		Query query = new Query(Criteria.where("keyIdentifier").is(MongoDBUtils.CLEAR_GET_SOCIAL_INDICATOR));
//		List<CommunityCacheData> cachedData = mongoTemplate.find(query,CommunityCacheData.class);
//		List<GetPDFDataByCommunityIdRequest> cachedKeysForPDFCachedData = new LinkedList<>();
//		//ConcurrentHashMap<Object, Object> cacheMapSocialIndicator = (ConcurrentHashMap<Object, Object>) cacheManager.getCache("cleargetSocialIndicator").getNativeCache();
//		for(CommunityCacheData requestKeys :cachedData)
//		{
//			ObjectMapper objectMapper = new ObjectMapper();
//
//			try {
//				//String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
//				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//				GetPDFDataByCommunityIdRequest key = objectMapper.readValue(requestKeys.getKey(),GetPDFDataByCommunityIdRequest.class);
//				cachedKeysForPDFCachedData.add(key);
//			} catch (JsonProcessingException e) {
//				e.printStackTrace();
//			}
//
//		}
		mongoTemplate.remove(query, CommunityCacheData.class);
		// cacheManager.getCache("cleargetSocialIndicator").clear();

//		for(GetPDFDataByCommunityIdRequest request :cachedKeysForPDFCachedData)
//		{
//			communityServiceImpl.getSocialIndicator(request);
//			//cacheManager.getCache("cleargetSocialIndicator").putIfAbsent(request, communityServiceImpl.getSocialIndicator(request));
//			//saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getSocialIndicator(request),"cleargetSocialIndicator");
//		}
	}

	@Async
	public void updateSocialIndicatorCachedByCommunityId(String communityId, Boolean hardReload) {
		if (hardReload == false) {
			Query query = new Query(Criteria.where("keyIdentifier").is(MongoDBUtils.CLEAR_GET_SOCIAL_INDICATOR));
			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			List<CommunityCacheData> cachedData = mongoTemplate.find(query, CommunityCacheData.class);
			List<GetPDFDataByCommunityIdRequest> cachedKeysForPDFCachedData = new LinkedList<>();
			// ConcurrentHashMap<Object, Object> cacheMapSocialIndicator =
			// (ConcurrentHashMap<Object, Object>)
			// cacheManager.getCache("cleargetSocialIndicator").getNativeCache();
			for (CommunityCacheData requestKeys : cachedData) {
				ObjectMapper objectMapper = new ObjectMapper();

				try {
					// String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
					objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
					GetPDFDataByCommunityIdRequest key = objectMapper.readValue(requestKeys.getKey(),
							GetPDFDataByCommunityIdRequest.class);
					cachedKeysForPDFCachedData.add(key);
				} catch (JsonProcessingException e) {
					e.printStackTrace();
				}

			}
			mongoTemplate.remove(query, CommunityCacheData.class);
			// cacheManager.getCache("cleargetSocialIndicator").clear();

			for (GetPDFDataByCommunityIdRequest request : cachedKeysForPDFCachedData) {
				communityServiceImpl.getSocialIndicator(request);
				// cacheManager.getCache("cleargetSocialIndicator").putIfAbsent(request,
				// communityServiceImpl.getSocialIndicator(request));
				// saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getSocialIndicator(request),"cleargetSocialIndicator");
			}
		} else {
			Query query = new Query(Criteria.where("keyIdentifier").is(MongoDBUtils.CLEAR_GET_SOCIAL_INDICATOR));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			mongoTemplate.remove(query, CommunityCacheData.class);

		}
	}

	public void updateDistrictWiseIndicatorCached() {
		Query query = new Query(Criteria.where("keyIdentifier").is("cleargetDistrictWiseIndicator"));
//		List<CommunityCacheData> cachedData = mongoTemplate.find(query,CommunityCacheData.class);
//		List<GetDistrictWiseIndicatorRequest> cachedKeysForDisctrictCachedData = new LinkedList<>();
//		//ConcurrentHashMap<Object, Object> cacheMapDisctrictWiseIndicators = (ConcurrentHashMap<Object, Object>) cacheManager.getCache("cleargetDistrictWiseIndicator").getNativeCache();
//		for(CommunityCacheData requestKeys :cachedData)
//		{
//			ObjectMapper objectMapper = new ObjectMapper();
//
//			try {
//				//String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
//				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//				GetDistrictWiseIndicatorRequest key = objectMapper.readValue(requestKeys.getKey(),GetDistrictWiseIndicatorRequest.class);
//				cachedKeysForDisctrictCachedData.add(key);
//			} catch (JsonProcessingException e) {
//				e.printStackTrace();
//			}
//
//		}
		mongoTemplate.remove(query, CommunityCacheData.class);
		// cacheManager.getCache("cleargetDistrictWiseIndicator").clear();
//
//		for(GetDistrictWiseIndicatorRequest request :cachedKeysForDisctrictCachedData)
//		{
//			communityServiceImpl.getDistrictWiseIndicator(request);
//			//cacheManager.getCache("cleargetDistrictWiseIndicator").putIfAbsent(request, communityServiceImpl.getDistrictWiseIndicator(request));
//			//saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getDistrictWiseIndicator(request),"cleargetDistrictWiseIndicator");
//		}
	}

	@Async
	public void updateDistrictWiseIndicatorCachedByCommunityId(String communityId, Boolean hardReload) {
		if (hardReload == false) {
			Query query = new Query(Criteria.where("keyIdentifier").is("cleargetDistrictWiseIndicator"));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			List<CommunityCacheData> cachedData = mongoTemplate.find(query, CommunityCacheData.class);
			List<GetDistrictWiseIndicatorRequest> cachedKeysForDisctrictCachedData = new LinkedList<>();
			// ConcurrentHashMap<Object, Object> cacheMapDisctrictWiseIndicators =
			// (ConcurrentHashMap<Object, Object>)
			// cacheManager.getCache("cleargetDistrictWiseIndicator").getNativeCache();
			for (CommunityCacheData requestKeys : cachedData) {
				ObjectMapper objectMapper = new ObjectMapper();

				try {
					// String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
					objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
					GetDistrictWiseIndicatorRequest key = objectMapper.readValue(requestKeys.getKey(),
							GetDistrictWiseIndicatorRequest.class);
					cachedKeysForDisctrictCachedData.add(key);
				} catch (JsonProcessingException e) {
					e.printStackTrace();
				}

			}
			mongoTemplate.remove(query, CommunityCacheData.class);
			// cacheManager.getCache("cleargetDistrictWiseIndicator").clear();

			for (GetDistrictWiseIndicatorRequest request : cachedKeysForDisctrictCachedData) {
				communityServiceImpl.getDistrictWiseIndicator(request);
				// cacheManager.getCache("cleargetDistrictWiseIndicator").putIfAbsent(request,
				// communityServiceImpl.getDistrictWiseIndicator(request));
				// saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getDistrictWiseIndicator(request),"cleargetDistrictWiseIndicator");
			}
		} else {
			Query query = new Query(Criteria.where("keyIdentifier").is("cleargetDistrictWiseIndicator"));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			mongoTemplate.remove(query, CommunityCacheData.class);

		}
	}

	public void updateServiceIndicatorWiseLineChartCached() {
		Query query = new Query(Criteria.where("keyIdentifier").is("clearserviceIndicatorWiseLineChart"));
//		List<CommunityCacheData> cachedData = mongoTemplate.find(query,CommunityCacheData.class);
//		List<GetPDFDataByCommunityIdRequest> cachedKeysForPDFCachedData = new LinkedList<>();
//		//ConcurrentHashMap<Object, Object> cacheMapSocialIndicator = (ConcurrentHashMap<Object, Object>) cacheManager.getCache("clearserviceIndicatorWiseLineChart").getNativeCache();
//		for(CommunityCacheData requestKeys :cachedData)
//		{
//			ObjectMapper objectMapper = new ObjectMapper();
//
//			try {
//				//String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
//				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//				GetPDFDataByCommunityIdRequest key = objectMapper.readValue(requestKeys.getKey(),GetPDFDataByCommunityIdRequest.class);
//				cachedKeysForPDFCachedData.add(key);
//			} catch (JsonProcessingException e) {
//				e.printStackTrace();
//			}
//			
//		}
		mongoTemplate.remove(query, CommunityCacheData.class);
		// cacheManager.getCache("clearserviceIndicatorWiseLineChart").clear();
//		
//		for(GetPDFDataByCommunityIdRequest request :cachedKeysForPDFCachedData)
//		{
//			communityServiceImpl.serviceIndicatorWiseLineChart(request);
//			//cacheManager.getCache("clearserviceIndicatorWiseLineChart").putIfAbsent(request, communityServiceImpl.serviceIndicatorWiseLineChart(request));
//		//	saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.serviceIndicatorWiseLineChart(request),"clearserviceIndicatorWiseLineChart");
//		}
	}

	@Async
	public void updateServiceIndicatorWiseLineChartCachedByCommunityId(String communityId, Boolean hardReload) {
		if (hardReload == false) {
			Query query = new Query(Criteria.where("keyIdentifier").is("clearserviceIndicatorWiseLineChart"));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			List<CommunityCacheData> cachedData = mongoTemplate.find(query, CommunityCacheData.class);
			List<GetPDFDataByCommunityIdRequest> cachedKeysForPDFCachedData = new LinkedList<>();
			// ConcurrentHashMap<Object, Object> cacheMapSocialIndicator =
			// (ConcurrentHashMap<Object, Object>)
			// cacheManager.getCache("clearserviceIndicatorWiseLineChart").getNativeCache();
			for (CommunityCacheData requestKeys : cachedData) {
				ObjectMapper objectMapper = new ObjectMapper();

				try {
					// String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
					objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
					GetPDFDataByCommunityIdRequest key = objectMapper.readValue(requestKeys.getKey(),
							GetPDFDataByCommunityIdRequest.class);
					cachedKeysForPDFCachedData.add(key);
				} catch (JsonProcessingException e) {
					e.printStackTrace();
				}

			}
			mongoTemplate.remove(query, CommunityCacheData.class);
			// cacheManager.getCache("clearserviceIndicatorWiseLineChart").clear();

			for (GetPDFDataByCommunityIdRequest request : cachedKeysForPDFCachedData) {
				communityServiceImpl.serviceIndicatorWiseLineChart(request);
				// cacheManager.getCache("clearserviceIndicatorWiseLineChart").putIfAbsent(request,
				// communityServiceImpl.serviceIndicatorWiseLineChart(request));
				// saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.serviceIndicatorWiseLineChart(request),"clearserviceIndicatorWiseLineChart");
			}
		} else {
			Query query = new Query(Criteria.where("keyIdentifier").is("clearserviceIndicatorWiseLineChart"));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			mongoTemplate.remove(query, CommunityCacheData.class);

		}
	}

	public void updateCumulativeandMonthWiseCached() {
		Query query = new Query(Criteria.where("keyIdentifier").is("cleargetCumulativeAndMonthWise"));
//		List<CommunityCacheData> cachedData = mongoTemplate.find(query,CommunityCacheData.class);
//		List<GetPDFDataByCommunityIdRequest> cachedKeysForPDFCachedData = new LinkedList<>();
//		//ConcurrentHashMap<Object, Object> cacheMapCumulativeAndMonthWise = (ConcurrentHashMap<Object, Object>) cacheManager.getCache("cleargetCumulativeAndMonthWise").getNativeCache();
//		for(CommunityCacheData requestKeys :cachedData)
//		{
//			ObjectMapper objectMapper = new ObjectMapper();
//			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//			try {
//				//String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
//				GetPDFDataByCommunityIdRequest key = objectMapper.readValue(requestKeys.getKey(),GetPDFDataByCommunityIdRequest.class);
//				cachedKeysForPDFCachedData.add(key);
//			} catch (JsonProcessingException e) {
//				e.printStackTrace();
//			}
//			
//		}
		mongoTemplate.remove(query, CommunityCacheData.class);
		// cacheManager.getCache("cleargetCumulativeAndMonthWise").clear();
//		
//		for(GetPDFDataByCommunityIdRequest request :cachedKeysForPDFCachedData)
//		{
//			communityServiceImpl.getCumulativeAndMonthWise(request);
//			//cacheManager.getCache("cleargetCumulativeAndMonthWise").putIfAbsent(request, communityServiceImpl.getCumulativeAndMonthWise(request));
//			//saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getCumulativeAndMonthWise(request),"cleargetCumulativeAndMonthWise");
//		}
	}

	@Async
	public void updateCumulativeandMonthWiseCachedByCommunityId(String communityId, Boolean hardReload) {
		if (hardReload == false) {
			Query query = new Query(Criteria.where("keyIdentifier").is("cleargetCumulativeAndMonthWise"));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			List<CommunityCacheData> cachedData = mongoTemplate.find(query, CommunityCacheData.class);
			List<GetPDFDataByCommunityIdRequest> cachedKeysForPDFCachedData = new LinkedList<>();
			// ConcurrentHashMap<Object, Object> cacheMapCumulativeAndMonthWise =
			// (ConcurrentHashMap<Object, Object>)
			// cacheManager.getCache("cleargetCumulativeAndMonthWise").getNativeCache();
			for (CommunityCacheData requestKeys : cachedData) {
				ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				try {
					// String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
					GetPDFDataByCommunityIdRequest key = objectMapper.readValue(requestKeys.getKey(),
							GetPDFDataByCommunityIdRequest.class);
					cachedKeysForPDFCachedData.add(key);
				} catch (JsonProcessingException e) {
					e.printStackTrace();
				}

			}
			mongoTemplate.remove(query, CommunityCacheData.class);
			// cacheManager.getCache("cleargetCumulativeAndMonthWise").clear();

			for (GetPDFDataByCommunityIdRequest request : cachedKeysForPDFCachedData) {
				communityServiceImpl.getCumulativeAndMonthWise(request);
				// cacheManager.getCache("cleargetCumulativeAndMonthWise").putIfAbsent(request,
				// communityServiceImpl.getCumulativeAndMonthWise(request));
				// saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getCumulativeAndMonthWise(request),"cleargetCumulativeAndMonthWise");
			}
		} else {
			Query query = new Query(Criteria.where("keyIdentifier").is("cleargetCumulativeAndMonthWise"));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			mongoTemplate.remove(query, CommunityCacheData.class);

		}
	}

	public void updateIndicatorWiseAgeGenderByCommunityIdCached() {
		Query query = new Query(Criteria.where("keyIdentifier").is("cleargetIndicatorWiseAgeGenderByCommunityId"));
//		List<CommunityCacheData> cachedData = mongoTemplate.find(query,CommunityCacheData.class);
//		List<GetPDFDataByCommunityIdRequest> cachedKeysForPDFCachedData = new LinkedList<>();
//		//ConcurrentHashMap<Object, Object> cacheMapSocialIndicator = (ConcurrentHashMap<Object, Object>) cacheManager.getCache("cleargetIndicatorWiseAgeGenderByCommunityId").getNativeCache();
//		for(CommunityCacheData requestKeys :cachedData)
//		{
//			ObjectMapper objectMapper = new ObjectMapper();
//			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//
//			try {
//				//String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
//				GetPDFDataByCommunityIdRequest key = objectMapper.readValue(requestKeys.getKey(),GetPDFDataByCommunityIdRequest.class);
//				cachedKeysForPDFCachedData.add(key);
//			} catch (JsonProcessingException e) {
//				e.printStackTrace();
//			}
//
//		}
		mongoTemplate.remove(query, CommunityCacheData.class);
		// cacheManager.getCache("cleargetIndicatorWiseAgeGenderByCommunityId").clear();
		// logger.info("before {}",(ConcurrentHashMap<Object, Object>)
		// cacheManager.getCache("cleargetIndicatorWiseAgeGenderByCommunityId").getNativeCache());
//		for(GetPDFDataByCommunityIdRequest request :cachedKeysForPDFCachedData)
//		{
//			communityServiceImpl.getIndicatorWiseAgeGenderByCommunityId(request);
//			//cacheManager.getCache("cleargetIndicatorWiseAgeGenderByCommunityId").putIfAbsent(request, communityServiceImpl.getIndicatorWiseAgeGenderByCommunityId(request));
//			//saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getIndicatorWiseAgeGenderByCommunityId(request),"cleargetIndicatorWiseAgeGenderByCommunityId");
//		}
		// logger.info("after {}",(ConcurrentHashMap<Object, Object>)
		// cacheManager.getCache("cleargetIndicatorWiseAgeGenderByCommunityId").getNativeCache());
	}

	@Async
	public void updateIndicatorWiseAgeGenderCachedByCommunityId(String communityId, Boolean hardReload) {
		if (hardReload == false) {
			Query query = new Query(Criteria.where("keyIdentifier").is("cleargetIndicatorWiseAgeGenderByCommunityId"));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			List<CommunityCacheData> cachedData = mongoTemplate.find(query, CommunityCacheData.class);
			List<GetPDFDataByCommunityIdRequest> cachedKeysForPDFCachedData = new LinkedList<>();
			// ConcurrentHashMap<Object, Object> cacheMapSocialIndicator =
			// (ConcurrentHashMap<Object, Object>)
			// cacheManager.getCache("cleargetIndicatorWiseAgeGenderByCommunityId").getNativeCache();
			for (CommunityCacheData requestKeys : cachedData) {
				ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

				try {
					// String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
					GetPDFDataByCommunityIdRequest key = objectMapper.readValue(requestKeys.getKey(),
							GetPDFDataByCommunityIdRequest.class);
					cachedKeysForPDFCachedData.add(key);
				} catch (JsonProcessingException e) {
					e.printStackTrace();
				}

			}
			mongoTemplate.remove(query, CommunityCacheData.class);
			// cacheManager.getCache("cleargetIndicatorWiseAgeGenderByCommunityId").clear();
			// logger.info("before {}",(ConcurrentHashMap<Object, Object>)
			// cacheManager.getCache("cleargetIndicatorWiseAgeGenderByCommunityId").getNativeCache());
			for (GetPDFDataByCommunityIdRequest request : cachedKeysForPDFCachedData) {
				communityServiceImpl.getIndicatorWiseAgeGenderByCommunityId(request);
				// cacheManager.getCache("cleargetIndicatorWiseAgeGenderByCommunityId").putIfAbsent(request,
				// communityServiceImpl.getIndicatorWiseAgeGenderByCommunityId(request));
				// saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getIndicatorWiseAgeGenderByCommunityId(request),"cleargetIndicatorWiseAgeGenderByCommunityId");
			}
		} else {
			Query query = new Query(Criteria.where("keyIdentifier").is("cleargetIndicatorWiseAgeGenderByCommunityId"));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			mongoTemplate.remove(query, CommunityCacheData.class);

		}
		// logger.info("after {}",(ConcurrentHashMap<Object, Object>)
		// cacheManager.getCache("cleargetIndicatorWiseAgeGenderByCommunityId").getNativeCache());
	}

	public void updateAAAQIndicatorWiseByCommunityIdCached() {
		Query query = new Query(Criteria.where("keyIdentifier").is("clearaaaqIndicatorWise"));
//		List<CommunityCacheData> cachedData = mongoTemplate.find(query,CommunityCacheData.class);
//		List<GetPDFDataByCommunityIdRequest> cachedKeysForPDFCachedData = new LinkedList<>();
//
//		//ConcurrentHashMap<Object, Object> cacheMapSocialIndicator = (ConcurrentHashMap<Object, Object>) cacheManager.getCache("clearaaaqIndicatorWise").getNativeCache();
//		for(CommunityCacheData requestKeys :cachedData)
//		{
//			ObjectMapper objectMapper = new ObjectMapper();
//			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//			try {
//				//String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
//				GetPDFDataByCommunityIdRequest key = objectMapper.readValue(requestKeys.getKey(),GetPDFDataByCommunityIdRequest.class);
//				cachedKeysForPDFCachedData.add(key);
//			} catch (JsonProcessingException e) {
//				e.printStackTrace();
//			}
//			
//		}
		mongoTemplate.remove(query, CommunityCacheData.class);
		// cacheManager.getCache("clearaaaqIndicatorWise").clear();
//		
//		for(GetPDFDataByCommunityIdRequest request :cachedKeysForPDFCachedData)
//		{
//			communityServiceImpl.aaaqIndicatorWise(request);
//			//cacheManager.getCache("clearaaaqIndicatorWise").putIfAbsent(request, communityServiceImpl.aaaqIndicatorWise(request));
//			//saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.aaaqIndicatorWise(request),"clearaaaqIndicatorWise");
//		}
	}

	@Async
	public void updateAAAQIndicatorWiseCachedByCommunityId(String communityId, Boolean hardReload) {
		if (hardReload == false) {
			Query query = new Query(Criteria.where("keyIdentifier").is("clearaaaqIndicatorWise"));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			List<CommunityCacheData> cachedData = mongoTemplate.find(query, CommunityCacheData.class);
			List<GetPDFDataByCommunityIdRequest> cachedKeysForPDFCachedData = new LinkedList<>();

			// ConcurrentHashMap<Object, Object> cacheMapSocialIndicator =
			// (ConcurrentHashMap<Object, Object>)
			// cacheManager.getCache("clearaaaqIndicatorWise").getNativeCache();
			for (CommunityCacheData requestKeys : cachedData) {
				ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				try {
					// String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
					GetPDFDataByCommunityIdRequest key = objectMapper.readValue(requestKeys.getKey(),
							GetPDFDataByCommunityIdRequest.class);
					cachedKeysForPDFCachedData.add(key);
				} catch (JsonProcessingException e) {
					e.printStackTrace();
				}

			}
			mongoTemplate.remove(query, CommunityCacheData.class);
			// cacheManager.getCache("clearaaaqIndicatorWise").clear();

			for (GetPDFDataByCommunityIdRequest request : cachedKeysForPDFCachedData) {
				communityServiceImpl.aaaqIndicatorWise(request);
				// cacheManager.getCache("clearaaaqIndicatorWise").putIfAbsent(request,
				// communityServiceImpl.aaaqIndicatorWise(request));
				// saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.aaaqIndicatorWise(request),"clearaaaqIndicatorWise");
			}
		} else {
			Query query = new Query(Criteria.where("keyIdentifier").is("clearaaaqIndicatorWise"));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			mongoTemplate.remove(query, CommunityCacheData.class);

		}
	}

	public void updateUserLocationByServiceIndicatorCommunityIdCached() {
		Query query = new Query(Criteria.where("keyIdentifier").is("cleargetUserLocationByServiceIndicator"));
//		List<CommunityCacheData> cachedData = mongoTemplate.find(query,CommunityCacheData.class);
//		List<GetPDFDataByCommunityIdRequest> cachedKeysForPDFCachedData = new LinkedList<>();
//		//ConcurrentHashMap<Object, Object> cacheMapSocialIndicator = (ConcurrentHashMap<Object, Object>) cacheManager.getCache("cleargetUserLocationByServiceIndicator").getNativeCache();
//		for(CommunityCacheData requestKeys :cachedData)
//		{
//			ObjectMapper objectMapper = new ObjectMapper();
//			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//			try {
//			//	String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
//				GetPDFDataByCommunityIdRequest key = objectMapper.readValue(requestKeys.getKey(),GetPDFDataByCommunityIdRequest.class);
//				cachedKeysForPDFCachedData.add(key);
//			} catch (JsonProcessingException e) {
//				e.printStackTrace();
//			}
//
//		}
		mongoTemplate.remove(query, CommunityCacheData.class);
		// cacheManager.getCache("cleargetUserLocationByServiceIndicator").clear();
//
//		for(GetPDFDataByCommunityIdRequest request :cachedKeysForPDFCachedData)
//		{
//			communityServiceImpl.getUserLocationByServiceIndicator(request);
//			//cacheManager.getCache("cleargetUserLocationByServiceIndicator").putIfAbsent(request, communityServiceImpl.getUserLocationByServiceIndicator(request));
//			//saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getUserLocationByServiceIndicator(request),"cleargetUserLocationByServiceIndicator");
//
//		}
	}

	@Async
	public void updateUserLocationByServiceIndicatorCachedByCommunityId(String communityId, Boolean hardReload) {
		if (hardReload == false) {
			Query query = new Query(Criteria.where("keyIdentifier").is("cleargetUserLocationByServiceIndicator"));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			List<CommunityCacheData> cachedData = mongoTemplate.find(query, CommunityCacheData.class);
			List<GetPDFDataByCommunityIdRequest> cachedKeysForPDFCachedData = new LinkedList<>();
			// ConcurrentHashMap<Object, Object> cacheMapSocialIndicator =
			// (ConcurrentHashMap<Object, Object>)
			// cacheManager.getCache("cleargetUserLocationByServiceIndicator").getNativeCache();
			for (CommunityCacheData requestKeys : cachedData) {
				ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				try {
					// String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
					GetPDFDataByCommunityIdRequest key = objectMapper.readValue(requestKeys.getKey(),
							GetPDFDataByCommunityIdRequest.class);
					cachedKeysForPDFCachedData.add(key);
				} catch (JsonProcessingException e) {
					e.printStackTrace();
				}

			}
			mongoTemplate.remove(query, CommunityCacheData.class);
			// cacheManager.getCache("cleargetUserLocationByServiceIndicator").clear();

			for (GetPDFDataByCommunityIdRequest request : cachedKeysForPDFCachedData) {
				communityServiceImpl.getUserLocationByServiceIndicator(request);
				// cacheManager.getCache("cleargetUserLocationByServiceIndicator").putIfAbsent(request,
				// communityServiceImpl.getUserLocationByServiceIndicator(request));
				// saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getUserLocationByServiceIndicator(request),"cleargetUserLocationByServiceIndicator");

			}
		} else {
			Query query = new Query(Criteria.where("keyIdentifier").is("cleargetUserLocationByServiceIndicator"));

			query.addCriteria(Criteria.where("key").regex(communityId + ".*" + serverName + "$"));
			mongoTemplate.remove(query, CommunityCacheData.class);

		}
	}

//	@Async
//	public void syncExcelGeneration(String communityId, Boolean scheduledFlag,
//			Map<String, List<Long>> communityWiseLang, Long roleId, String selectedOption, boolean syncCommunityExcel,
//			boolean syncServiceExcel, boolean syncReportExcel) {
//
//		Query cacheQuery = new Query(Criteria.where("keyIdentifier").regex("getReportLineListDataRequest"));
//		mongoTemplate.remove(cacheQuery, CommunityCacheData.class);
//
//		UserDTO userDTO = new UserDTO();
//		if (roleId == null || !roleSpecificContent.existsByCommunityIdAndRoleId(communityId, roleId)) {
//			roleId = null;
//		}
//
//		logger.info("Starting syncExcelGeneration for community={} flags: community={}, service={}, report={}",
//				communityId, syncCommunityExcel, syncServiceExcel, syncReportExcel);
//
//		for (Map.Entry<String, List<Long>> commWiseMap : communityWiseLang.entrySet()) {
//
//			// REPORT Excel
//			if (syncReportExcel) {
//				try {
//					caseSetServiceImpl.communityWiseReportGeneration(userDTO, true, commWiseMap, roleId);
//				} catch (Exception e) {
//					logger.error("Error generating report Excel for community {}, lang {}: {}", communityId,
//							commWiseMap.getKey(), e.getMessage(), e);
//				}
//			} else {
//				logger.debug("Skipping report Excel for community {}, lang {}", communityId, commWiseMap.getKey());
//			}
//
//			// COMMUNITY Excel
//			if (syncCommunityExcel) {
//				try {
//					userServiceImpl.communityExcelGeneration(userDTO, true, Constants.APPLICANT_ROLE_TYPE, commWiseMap,
//							roleId);
//				} catch (Exception e) {
//					logger.error("Error generating community Excel for community {}, lang {}: {}", communityId,
//							commWiseMap.getKey(), e.getMessage(), e);
//				}
//			} else {
//				logger.debug("Skipping community Excel for community {}, lang {}", communityId, commWiseMap.getKey());
//			}
//
//			// SERVICE Excel
//			if (syncServiceExcel) {
//				try {
//					// pass selectedOption if your service method uses it; otherwise pass null
//					caseSetServiceImpl.casesetServiceExcelGeneration(userDTO, true, Constants.APPLICANT_ROLE_TYPE,
//							commWiseMap, roleId, selectedOption);
//				} catch (Exception e) {
//					logger.error("Error generating service Excel for community {}, lang {}: {}", communityId,
//							commWiseMap.getKey(), e.getMessage(), e);
//				}
//			} else {
//				logger.debug("Skipping service Excel for community {}, lang {}", communityId, commWiseMap.getKey());
//			}
//
//			// AMR special-case (keep regardless of flags or change if desired)
//			if ("6b35af9c8d47f9beebc5d0535dc09cd5".equals(communityId)) {
//				try {
//					caseSetServiceImpl.generateAMRServiceExcelScheduled(userDTO, scheduledFlag, communityId, roleId);
//				} catch (Exception e) {
//					logger.error("Error generating AMR excel for community {}: {}", communityId, e.getMessage(), e);
//				}
//			}
//		}
//
//		logger.info("Completed syncExcelGeneration for community={}", communityId);
//	}
	
	@Async
	public void syncExcelGeneration(String communityId, Boolean scheduledFlag,
			Map<String, List<Long>> communityWiseLang, Long roleId, String selectedOption, boolean syncCommunityExcel,
			boolean syncServiceExcel, boolean syncReportExcel) {

	    if (runningTasks.putIfAbsent(communityId, true) != null) {
	        logger.warn("Excel generation already running for community={}", communityId);
	        return;
	    }
		
	    try {
		
			Query cacheQuery = new Query(Criteria.where("keyIdentifier").regex("getReportLineListDataRequest"));
			mongoTemplate.remove(cacheQuery, CommunityCacheData.class);
	
			UserDTO userDTO = new UserDTO();
			if (roleId == null || !roleSpecificContent.existsByCommunityIdAndRoleId(communityId, roleId)) {
				roleId = null;
			}
	
			logger.info("Starting syncExcelGeneration for community={} flags: community={}, service={}, report={}",
					communityId, syncCommunityExcel, syncServiceExcel, syncReportExcel);
	
			for (Map.Entry<String, List<Long>> commWiseMap : communityWiseLang.entrySet()) {
	
				// REPORT Excel
				if (syncReportExcel) {
					try {
						caseSetServiceImpl.communityWiseReportGeneration(userDTO, true, commWiseMap, roleId);
					} catch (Exception e) {
						logger.error("Error generating report Excel for community {}, lang {}: {}", communityId,
								commWiseMap.getKey(), e.getMessage(), e);
					}
				} else {
					logger.debug("Skipping report Excel for community {}, lang {}", communityId, commWiseMap.getKey());
				}
	
				// COMMUNITY Excel
				if (syncCommunityExcel) {
					try {
						userServiceImpl.communityExcelGeneration(userDTO, true, Constants.APPLICANT_ROLE_TYPE, commWiseMap,
								roleId);
					} catch (Exception e) {
						logger.error("Error generating community Excel for community {}, lang {}: {}", communityId,
								commWiseMap.getKey(), e.getMessage(), e);
					}
				} else {
					logger.debug("Skipping community Excel for community {}, lang {}", communityId, commWiseMap.getKey());
				}
	
				// SERVICE Excel
				if (syncServiceExcel) {
					try {
						// pass selectedOption if your service method uses it; otherwise pass null
						caseSetServiceImpl.casesetServiceExcelGeneration(userDTO, true, Constants.APPLICANT_ROLE_TYPE,
								commWiseMap, roleId, selectedOption);
					} catch (Exception e) {
						logger.error("Error generating service Excel for community {}, lang {}: {}", communityId,
								commWiseMap.getKey(), e.getMessage(), e);
					}
				} else {
					logger.debug("Skipping service Excel for community {}, lang {}", communityId, commWiseMap.getKey());
				}
	
				// AMR special-case (keep regardless of flags or change if desired)
				if ("6b35af9c8d47f9beebc5d0535dc09cd5".equals(communityId)) {
					try {
						caseSetServiceImpl.generateAMRServiceExcelScheduled(userDTO, scheduledFlag, communityId, roleId);
					} catch (Exception e) {
						logger.error("Error generating AMR excel for community {}: {}", communityId, e.getMessage(), e);
					}
				}
			}
	
			logger.info("Completed syncExcelGeneration for community={}", communityId);
	    } catch (Exception e) {
	        logger.error("Error in syncExcelGeneration for community={}", communityId, e);
	    } finally {
	        runningTasks.remove(communityId);
	    }
	}

	@Async
	public void saveDataInCommunityCachingDistrictData(String jsonString,
			Map<String, List<Map<String, Long>>> districtMap, String keyIdentifier) {
		if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, keyIdentifier)) {
			CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(jsonString,
					keyIdentifier);
			communityCacheData.setDistrictMap(districtMap);
			communityCacheDataRepository.save(communityCacheData);
		} else {
			CommunityCacheData communityCacheData = new CommunityCacheData(
					SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), jsonString, keyIdentifier,
					null, districtMap, null, null, null);
			communityCacheDataRepository.save(communityCacheData);
		}
	}

	@Async
	public void saveDataInCommunityCachingApplicantByFilter(String jsonString,
			List<GetApplicantByFilterResponse> getApplicantByFilterResponse, String keyIdentifier2) {
		int totalRecords = getApplicantByFilterResponse.size(); // Retrieve the total number of records
		int totalChunks = 80;
		int recordsPerChunk = (int) Math.ceil((double) totalRecords / totalChunks);

		int startIndex = 0;
		int endIndex;

		for (int chunk = 0; chunk < totalChunks; chunk++) {
			endIndex = Math.min(startIndex + recordsPerChunk, totalRecords);

			List<GetApplicantByFilterResponse> sublist = getApplicantByFilterResponse.subList(startIndex, endIndex);

			String keyIdentifier = keyIdentifier2 + "_" + chunk;
			String cacheDataKey = jsonString;

			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(cacheDataKey, keyIdentifier)) {
				CommunityCacheData communityCacheData = communityCacheDataRepository
						.findByKeyAndKeyIdentifier(cacheDataKey, keyIdentifier);
				communityCacheData.setGetApplicantByFilterResponse(sublist);
				communityCacheDataRepository.save(communityCacheData);
			} else {
				CommunityCacheData communityCacheData = new CommunityCacheData(
						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), cacheDataKey,
						keyIdentifier, null, null, sublist, null, null);
				communityCacheDataRepository.save(communityCacheData);
			}

			startIndex = endIndex;
			if (endIndex == totalRecords) {
				break;
			}
		}
	}

	@Async
	public void updateApplicantByFilterResponseCached() {
		// Query query = new
		// Query(Criteria.where("keyIdentifier").is("getApplicantByFilter"));
		// List<CommunityCacheData> cachedData =
		// mongoTemplate.find(query,CommunityCacheData.class);
		List<GetApplicantByFilterRequest> cachedKeysForApplicantCachedData = new LinkedList<>();
		// ConcurrentHashMap<Object, Object> cacheMapDisctrictWiseIndicators =
		// (ConcurrentHashMap<Object, Object>)
		// cacheManager.getCache("cleargetDistrictWiseIndicator").getNativeCache();
		List<BasicDBObject> list = communityCacheDataRepository.updateApplicantFilterCached();

		for (BasicDBObject cacheData : list) {
			ObjectMapper objectMapper = new ObjectMapper();

			try {
				// String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				GetApplicantByFilterRequest key = objectMapper.readValue(cacheData.getString("key"),
						GetApplicantByFilterRequest.class);
				cachedKeysForApplicantCachedData.add(key);
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}

		}
		Query cacheQuery = new Query(Criteria.where("keyIdentifier").regex("getApplicantByFilter"));
		mongoTemplate.remove(cacheQuery, CommunityCacheData.class);
		// cacheManager.getCache("cleargetDistrictWiseIndicator").clear();

		for (GetApplicantByFilterRequest request : cachedKeysForApplicantCachedData) {
			userServiceImpl.getApplicantByFilter(request, null);
			// cacheManager.getCache("cleargetDistrictWiseIndicator").putIfAbsent(request,
			// communityServiceImpl.getDistrictWiseIndicator(request));
			// saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getDistrictWiseIndicator(request),"cleargetDistrictWiseIndicator");
		}
	}

	@Async
	public void saveDataInCommunityCachingReportLineList(String jsonString,
			List<GetReportLineListDataResponse> getReportLineListDataRes, String keyIdentifier2) {

		List<GetReportLineListDataResponse> threadSafeList = new CopyOnWriteArrayList<>(getReportLineListDataRes);

		int totalRecords = threadSafeList.size(); // Retrieve the total number of records
		int totalChunks = 20;
		int recordsPerChunk = (int) Math.ceil((double) totalRecords / totalChunks);

		int startIndex = 0;
		int endIndex;

		for (int chunk = 0; chunk < totalChunks; chunk++) {
			endIndex = Math.min(startIndex + recordsPerChunk, totalRecords);

			List<GetReportLineListDataResponse> sublist = threadSafeList.subList(startIndex, endIndex);

			String keyIdentifier = keyIdentifier2 + "_" + chunk;
			String cacheDataKey = jsonString;

			if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(cacheDataKey, keyIdentifier)) {
				CommunityCacheData communityCacheData = communityCacheDataRepository
						.findByKeyAndKeyIdentifier(cacheDataKey, keyIdentifier);
				communityCacheData.setGetReportLineListDataResponse(sublist);
				communityCacheDataRepository.save(communityCacheData);
			} else {
				CommunityCacheData communityCacheData = new CommunityCacheData(
						SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), cacheDataKey,
						keyIdentifier, null, null, null, sublist, null);
				communityCacheDataRepository.save(communityCacheData);
			}

			startIndex = endIndex;
			if (endIndex == totalRecords) {
				break;
			}
		}
	}

	@Async
	public void updateReportLineListResponseCached() {
		// Query query = new
		// Query(Criteria.where("keyIdentifier").regex("getReportLineListDataRequest"));
		// List<CommunityCacheData> cachedData =
		// mongoTemplate.find(query,CommunityCacheData.class);
		List<GetReportLineListDataRequest> cachedKeysForApplicantCachedData = new LinkedList<>();
		// ConcurrentHashMap<Object, Object> cacheMapDisctrictWiseIndicators =
		// (ConcurrentHashMap<Object, Object>)
		// cacheManager.getCache("cleargetDistrictWiseIndicator").getNativeCache();

		List<BasicDBObject> list = communityCacheDataRepository.updateReportLineListCached();
		for (BasicDBObject cachedata : list) {
			ObjectMapper objectMapper = new ObjectMapper();

			try {
				// String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				GetReportLineListDataRequest key = objectMapper.readValue(cachedata.getString("key"),
						GetReportLineListDataRequest.class);
				cachedKeysForApplicantCachedData.add(key);
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}

		}
		Query cacheQuery = new Query(Criteria.where("keyIdentifier").regex("getReportLineListDataRequest"));
		mongoTemplate.remove(cacheQuery, CommunityCacheData.class);
		// cacheManager.getCache("cleargetDistrictWiseIndicator").clear();

		for (GetReportLineListDataRequest request : cachedKeysForApplicantCachedData) {
			caseSetServiceImpl.getReportLineListData(request, null);
			// cacheManager.getCache("cleargetDistrictWiseIndicator").putIfAbsent(request,
			// communityServiceImpl.getDistrictWiseIndicator(request));
			// saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getDistrictWiseIndicator(request),"cleargetDistrictWiseIndicator");
		}
	}

	@Async
	public void saveDataInCommunityGlobalFiltersCachingData(String jsonString,
			GetGlobalFiltersForCommunityResponse getGlobalFiltersForCommunityResponse, String keyIdentifier) {
//		if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, keyIdentifier)) {
//			CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(jsonString,
//					keyIdentifier);
//			communityCacheData.setGetGlobalFiltersForCommunityResponse(getGlobalFiltersForCommunityResponse);
//			communityCacheDataRepository.save(communityCacheData);
//		} else {
//			CommunityCacheData communityCacheData = new CommunityCacheData(
//					SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME), jsonString, keyIdentifier,
//					null, null, null, null, getGlobalFiltersForCommunityResponse);
//			communityCacheDataRepository.save(communityCacheData);
//		}
		
		try {
	        Query query = new Query();
	        query.addCriteria(Criteria.where("key").is(jsonString)
	                .and("keyIdentifier").is(keyIdentifier));

	        Update update = new Update();

	        update.set("getGlobalFiltersForCommunityResponse", getGlobalFiltersForCommunityResponse);

	        Date now = new Date();
	        update.set("lastModifiedDate", now);

	        update.setOnInsert("_id",
	                SequenceGenerator.generateSequence(CommunityCacheData.SEQUENCE_NAME));
	        update.setOnInsert("key", jsonString);
	        update.setOnInsert("keyIdentifier", keyIdentifier);
	        update.setOnInsert("createdDate", now);

	        mongoTemplate.upsert(query, update, CommunityCacheData.class);

	    } catch (Exception ex) {
	        logger.error("Error in saveDataInCommunityGlobalFiltersCachingData", ex);
	    }
	}

	@Async
	public void updateGlobalFiltersForCommunityResponseCached() {
		Query query = new Query(Criteria.where("keyIdentifier").is("getGlobalFiltersForCommunity"));
		List<CommunityCacheData> cachedData = mongoTemplate.find(query, CommunityCacheData.class);
		List<GetGlobalFiltersForCommunityRequest> cachedKeysForgetGlobalFiltersForCommunity = new LinkedList<>();
		// ConcurrentHashMap<Object, Object> cacheMapDisctrictWiseIndicators =
		// (ConcurrentHashMap<Object, Object>)
		// cacheManager.getCache("cleargetDistrictWiseIndicator").getNativeCache();
		for (CommunityCacheData requestKeys : cachedData) {
			ObjectMapper objectMapper = new ObjectMapper();

			try {
				// String jsonString = objectMapper.writeValueAsString(requestKeys.getKey());
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				GetGlobalFiltersForCommunityRequest key = objectMapper.readValue(requestKeys.getKey(),
						GetGlobalFiltersForCommunityRequest.class);
				cachedKeysForgetGlobalFiltersForCommunity.add(key);
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}

		}
		mongoTemplate.remove(query, CommunityCacheData.class);
		// cacheManager.getCache("cleargetDistrictWiseIndicator").clear();

		for (GetGlobalFiltersForCommunityRequest request : cachedKeysForgetGlobalFiltersForCommunity) {
			communityServiceImpl.getGlobalFiltersForCommunity(request, null);
			// cacheManager.getCache("cleargetDistrictWiseIndicator").putIfAbsent(request,
			// communityServiceImpl.getDistrictWiseIndicator(request));
			// saveDataInCommunityCachingData(String.valueOf(request),communityServiceImpl.getDistrictWiseIndicator(request),"cleargetDistrictWiseIndicator");
		}
	}

	@Async
	public void scheduledCacheClear() throws JsonProcessingException {
		// For FacilityWise Counter
		updateFacilityWiseCounterCached();

		// For Social Indicator
		updateSocialIndicatorCached();

		// cleargetCumulativeAndMonthWise
		updateCumulativeandMonthWiseCached();

		// clearserviceIndicatorWiseLineChart
		updateServiceIndicatorWiseLineChartCached();

		// cleargetDistrictWiseIndicator
		updateDistrictWiseIndicatorCached();

		// cleargetIndicatorWiseAgeGenderByCommunityId
		updateIndicatorWiseAgeGenderByCommunityIdCached();

		// cleargetIndicatorWiseAgeGenderByCommunityId
		updateAAAQIndicatorWiseByCommunityIdCached();

		// cleargetUserLocationByServiceIndicator
		updateUserLocationByServiceIndicatorCommunityIdCached();
	}

	@Async
	public void asyncSetUserLoggedActivity(String communityId, Long userId, String userName, Date loggedIn,
			Date createdDate) {
		userLoggedActivityRepo.save(new UserLoggedActivity(communityId, userId, userName, loggedIn, createdDate));

	}

	@Async
	public void asyncSetUserLoggedOut(String communityId, Long userId, String userName, Date loggedOut,
			Date createdDate) {
		userLoggedActivityRepo.save(new UserLoggedActivity(communityId, userId, new Date(), userName, new Date()));

	}

	@Async
	public void updateDataFromRedis() {

		logger.debug("Calling updateDataFromRedis to update the data from the Redis");

		// For getMasterCountryByCommunityIDandLevelIdandIso
		//updateMasterCountryCommunityData(RedisKeyUtils.MASTER_COUNTRY_COMMUNITY_WISE_DATA_KEY);

		// For getIndicatorQuestionMapping API
		//updateIndicatorQuestionMappingData(RedisKeyUtils.INDICATOR_QUESTION_MAPPING_KEY);

		// For getMasterProvinceByCommunityIDandLevelIdandIso API
		//updateMasterProvinceCommunityData(RedisKeyUtils.MASTER_PROVINCE_COMMUNITY_WISE_DATA_KEY);

		// For getCumulativeAndMonthWise API
		//updateCumulativeAndMonthWise(RedisKeyUtils.CUMULATIVE_AND_MONTH_WISE_DATA_KEY);

		// For serviceIndicatorWiseLineChart API
		//updateServiceIndicatorWiseLineChart(RedisKeyUtils.SERVICE_INDICATOR_WISE_LINE_CHART_KEY);

		// For aaaqIndicatorWise API
		//updateAaaqIndicatorWise(RedisKeyUtils.INDICATOR_WISE_DATA_KEY);

		// For getIndicatorWiseDemographicsByCommunityId API
		//updateIndicatorWiseDemographics(RedisKeyUtils.INDICATOR_WISE_DEMO_GRAPHICS_KEY);

		// For getIndicatorsDistrictWise API
		//updateIndicatorsDistrictWise(RedisKeyUtils.INDICATORS_DISTRICT_WISE_KEY);

		// For getFaciltyWiseCounter API
		//updateFacilityWiseCounter(RedisKeyUtils.FACILITY_WISE_COUNTER_KEY);

		// For getSocialIndicator API
		//updateSocialIndicator(RedisKeyUtils.SOCIAL_INDICATOR_KEY);

		// For getUserLocationByServiceIndicators API
		//updateUserLocationByServiceIndicators(RedisKeyUtils.USER_LOCATION_BY_SERVICE_INDICATORS_KEY);

		// For getRoleDetails API
		//updateRoleDetails(RedisKeyUtils.ROLE_DETAILS_KEY);

		// For getNearMeWiseCasesCountForIndicators API
		//updateNearMeWiseCasesCountForIndicators(RedisKeyUtils.NEAR_ME_WISE_CASES_COUNT_FOR_INDICATORS_KEY);

	}

	@Async
	public void updateDataFromRedis(String communityId) {

		logger.debug("Calling updateDataFromRedis to update the data from the Redis");

		CacheDTO cache = communityServiceImpl.cacheValidate(communityId);
		if (!ObjectUtils.isEmpty(communityId) && cache.isFromCache()
				&& Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {

			// For getMasterCountryByCommunityIDandLevelIdandIso
			updateMasterCountryCommunityData(communityId);

			// For getIndicatorQuestionMapping API
			updateIndicatorQuestionMappingData(communityId);

			// For getMasterProvinceByCommunityIDandLevelIdandIso API
			updateMasterProvinceCommunityData(communityId);

			// For getCumulativeAndMonthWise API
			updateCumulativeAndMonthWise(communityId);

			// For serviceIndicatorWiseLineChart API
			updateServiceIndicatorWiseLineChart(communityId);

			// For aaaqIndicatorWise API
			updateAaaqIndicatorWise(communityId);

			// For getIndicatorWiseDemographicsByCommunityId API
			updateIndicatorWiseDemographics(communityId);

			// For getIndicatorsDistrictWise API
			updateIndicatorsDistrictWise(communityId);

			// For getFaciltyWiseCounter API
			updateFacilityWiseCounter(communityId);

			// For getSocialIndicator API
			updateSocialIndicator(communityId);

			// For getUserLocationByServiceIndicators API
			updateUserLocationByServiceIndicators(communityId);

			// For getRoleDetails API
			updateRoleDetails(communityId);

			// For getNearMeWiseCasesCountForIndicators API
			updateNearMeWiseCasesCountForIndicators(communityId);
		}
	}

	@Async
	public void updateMasterCountryCommunityData(String value) {
		logger.debug("Updating getMasterCountryByCommunityIDandLevelIdandIso API data");
		// Update Data from Redis Server for
		// getMasterCountryByCommunityIDandLevelIdandIso API
		List<String> redisKey = redisKeyUtils.getKeyByValue(value);

		if (!CollectionUtils.isEmpty(redisKey)) {
			List<MasterCountryCommunitywiseRequest> getMasterCountryCommunityList = new ArrayList<>();
			redisKey.forEach(key -> {
				try {
					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
					redisKeyUtils.delete(key);
					key = RedisKeyUtils.extractValue(key);
					MasterCountryCommunitywiseRequest data = objectMapper.readValue(key,
							MasterCountryCommunitywiseRequest.class);
					CacheDTO cache = communityServiceImpl.cacheValidate(data.getCommunityId());
					if (cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
						getMasterCountryCommunityList.add(data);
					}
				} catch (JsonProcessingException e) {
					e.printStackTrace();
				}
			});
			if (!CollectionUtils.isEmpty(getMasterCountryCommunityList)) {
				getMasterCountryCommunityList
						.forEach(request -> masterDataService.getMasterCountryCommunitywise(request, null));
			}
		}
	}

	@Async
	public void updateIndicatorQuestionMappingData(String value) {
		logger.debug("Updating getIndicatorQuestionMapping API data from Redis");
		// Update Data from Redis Server for getIndicatorQuestionMapping API
		List<String> redisKey = redisKeyUtils.getKeyByValue(value);

		if (!CollectionUtils.isEmpty(redisKey)) {
			List<GetIndicatorQuestionMappingRequest> getIndicatorQuestionMappingRequestList = new ArrayList<>();
			redisKey.forEach(key -> {
				try {
					ObjectMapper objectMapper = new ObjectMapper();
					objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
					redisKeyUtils.delete(key);
					key = RedisKeyUtils.extractValue(key);
					GetIndicatorQuestionMappingRequest data = objectMapper.readValue(key,
							GetIndicatorQuestionMappingRequest.class);
					CacheDTO cache = communityServiceImpl.cacheValidate(data.getCommunityId());
					if (cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
						getIndicatorQuestionMappingRequestList.add(data);
					}
				} catch (JsonProcessingException e) {
					e.printStackTrace();
				}
			});
			if (!CollectionUtils.isEmpty(getIndicatorQuestionMappingRequestList)) {
				getIndicatorQuestionMappingRequestList
						.forEach(request -> caseSetServiceImpl.getIndicatorQuestionMapping(request, null));
			}
		}
	}

	@Async
	public void updateMasterProvinceCommunityData(String value) {
		logger.debug("Updating getMasterProvinceByCommunityIDandLevelIdandIso API data from Redis");
		// Update Data from Redis Server for
		// getMasterProvinceByCommunityIDandLevelIdandIso API
		List<String> redisKey = redisKeyUtils.getKeyByValue(value);

		if (!CollectionUtils.isEmpty(redisKey)) {

			List<MasterProvinceCommunitywiseRequest> getIndicatorQuestionMappingRequestList = new ArrayList<>();

			redisKey.forEach(key -> {
				redisKeyUtils.delete(key);
				key = RedisKeyUtils.extractValue(key);
				MasterProvinceCommunitywiseRequest request = readValueFromKey(key,
						MasterProvinceCommunitywiseRequest.class);
				CacheDTO cache = communityServiceImpl.cacheValidate(request.getCommunityId());
				if (cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
					getIndicatorQuestionMappingRequestList.add(request);
				}
			});

			if (!CollectionUtils.isEmpty(getIndicatorQuestionMappingRequestList)) {
				getIndicatorQuestionMappingRequestList
						.forEach(request -> masterDataService.getMasterProvinceCommunitywise(request, null));
			}
		}
	}

	@Async
	public void updateCumulativeAndMonthWise(String value) {

		logger.debug("Updating getCumulativeAndMonthWise API data from Redis");

		List<String> redisKey = redisKeyUtils.getKeyByValue(value);

		if (!CollectionUtils.isEmpty(redisKey)) {

			List<GetPDFDataByCommunityIdRequest> requestList = new ArrayList<>();

			redisKey.forEach(key -> {
				redisKeyUtils.delete(key);
				key = RedisKeyUtils.extractValue(key);
				GetPDFDataByCommunityIdRequest request = readValueFromKey(key, GetPDFDataByCommunityIdRequest.class);
				CacheDTO cache = communityServiceImpl.cacheValidate(request.getCommunityId());
				if (cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
					requestList.add(request);
				}
			});

			if (!CollectionUtils.isEmpty(requestList)) {
				requestList.forEach(communityServiceImpl::getCumulativeAndMonthWise);
			}
		}
	}

	@Async
	public void updateServiceIndicatorWiseLineChart(String value) {

		logger.debug("Updating serviceIndicatorWiseLineChart API data from Redis");

		List<String> redisKey = redisKeyUtils.getKeyByValue(value);

		if (!CollectionUtils.isEmpty(redisKey)) {

			List<GetPDFDataByCommunityIdRequest> requestList = new ArrayList<>();

			redisKey.forEach(key -> {
				redisKeyUtils.delete(key);
				key = RedisKeyUtils.extractValue(key);
				GetPDFDataByCommunityIdRequest request = readValueFromKey(key, GetPDFDataByCommunityIdRequest.class);
				CacheDTO cache = communityServiceImpl.cacheValidate(request.getCommunityId());
				if (cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
					requestList.add(request);
				}
			});

			if (!CollectionUtils.isEmpty(requestList)) {
				requestList.forEach(communityServiceImpl::serviceIndicatorWiseLineChart);
			}
		}
	}

	@Async
	public void updateAaaqIndicatorWise(String value) {

		logger.debug("Updating aaaqIndicatorWise API data from Redis");

		List<String> redisKey = redisKeyUtils.getKeyByValue(value);

		if (!CollectionUtils.isEmpty(redisKey)) {

			List<GetPDFDataByCommunityIdRequest> requestList = new ArrayList<>();

			redisKey.forEach(key -> {
				redisKeyUtils.delete(key);
				key = RedisKeyUtils.extractValue(key);
				GetPDFDataByCommunityIdRequest request = readValueFromKey(key, GetPDFDataByCommunityIdRequest.class);
				CacheDTO cache = communityServiceImpl.cacheValidate(request.getCommunityId());
				if (cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
					requestList.add(request);
				}
			});

			if (!CollectionUtils.isEmpty(requestList)) {
				requestList.forEach(communityServiceImpl::aaaqIndicatorWise);
			}
		}

	}

	@Async
	public void updateIndicatorWiseDemographics(String value) {

		logger.debug("Updating getIndicatorWiseDemographicsByCommunityId API data from Redis");

		List<String> redisKey = redisKeyUtils.getKeyByValue(value);

		if (!CollectionUtils.isEmpty(redisKey)) {

			List<GetPDFDataByCommunityIdRequest> requestList = new ArrayList<>();

			redisKey.forEach(key -> {
				redisKeyUtils.delete(key);
				key = RedisKeyUtils.extractValue(key);
				GetPDFDataByCommunityIdRequest request = readValueFromKey(key, GetPDFDataByCommunityIdRequest.class);
				CacheDTO cache = communityServiceImpl.cacheValidate(request.getCommunityId());
				if (cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
					requestList.add(request);
				}
			});

			if (!CollectionUtils.isEmpty(requestList)) {
				requestList.forEach(communityServiceImpl::getIndicatorWiseAgeGenderByCommunityId);
			}
		}

	}

	@Async
	public void updateIndicatorsDistrictWise(String value) {

		logger.debug("Updating getIndicatorsDistrictWise API data from Redis");

		List<String> redisKey = redisKeyUtils.getKeyByValue(value);

		if (!CollectionUtils.isEmpty(redisKey)) {

			List<GetDistrictWiseIndicatorRequest> requestList = new ArrayList<>();

			redisKey.forEach(key -> {
				redisKeyUtils.delete(key);
				key = RedisKeyUtils.extractValue(key);
				GetDistrictWiseIndicatorRequest request = readValueFromKey(key, GetDistrictWiseIndicatorRequest.class);
				CacheDTO cache = communityServiceImpl.cacheValidate(request.getCommunityId());
				if (cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
					requestList.add(request);
				}
			});

			if (!CollectionUtils.isEmpty(requestList)) {
				requestList.forEach(communityServiceImpl::getDistrictWiseIndicator);
			}
		}

	}

	@Async
	public void updateFacilityWiseCounter(String value) {

		logger.debug("Updating getFacilityWiseCounter API data from Redis");

		List<String> redisKey = redisKeyUtils.getKeyByValue(value);

		if (!CollectionUtils.isEmpty(redisKey)) {

			List<GetFacilityWiseCounterRequest> requestList = new ArrayList<>();

			redisKey.forEach(key -> {
				redisKeyUtils.delete(key);
				key = RedisKeyUtils.extractValue(key);
				GetFacilityWiseCounterRequest request = readValueFromKey(key, GetFacilityWiseCounterRequest.class);
				CacheDTO cache = communityServiceImpl.cacheValidate(request.getCommunityId());
				if (cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
					requestList.add(request);
				}
			});

			if (!CollectionUtils.isEmpty(requestList)) {
				requestList.forEach(communityServiceImpl::getFaciltyWiseCounter);
			}
		}

	}

	@Async
	public void updateSocialIndicator(String value) {

		logger.debug("Updating getSocialIndicator API data from Redis");

		List<String> redisKey = redisKeyUtils.getKeyByValue(value);

		if (!CollectionUtils.isEmpty(redisKey)) {

			List<GetPDFDataByCommunityIdRequest> requestList = new ArrayList<>();

			redisKey.forEach(key -> {
				redisKeyUtils.delete(key);
				key = RedisKeyUtils.extractValue(key);
				GetPDFDataByCommunityIdRequest request = readValueFromKey(key, GetPDFDataByCommunityIdRequest.class);
				CacheDTO cache = communityServiceImpl.cacheValidate(request.getCommunityId());
				if (cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
					requestList.add(request);
				}
			});

			if (!CollectionUtils.isEmpty(requestList)) {
				requestList.forEach(communityServiceImpl::getSocialIndicator);
			}
		}

	}

	@Async
	public void updateUserLocationByServiceIndicators(String value) {

		logger.debug("Updating getUserLocationByServiceIndicators API data from Redis");

		List<String> redisKey = redisKeyUtils.getKeyByValue(value);

		if (!CollectionUtils.isEmpty(redisKey)) {

			List<GetPDFDataByCommunityIdRequest> requestList = new ArrayList<>();

			redisKey.forEach(key -> {
				redisKeyUtils.delete(key);
				key = RedisKeyUtils.extractValue(key);
				GetPDFDataByCommunityIdRequest request = readValueFromKey(key, GetPDFDataByCommunityIdRequest.class);
				CacheDTO cache = communityServiceImpl.cacheValidate(request.getCommunityId());
				if (cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
					requestList.add(request);
				}
			});

			if (!CollectionUtils.isEmpty(requestList)) {
				requestList.forEach(communityServiceImpl::getUserLocationByServiceIndicator);
			}
		}

	}

	@Async
	public void updateNearMeWiseCasesCountForIndicators(String value) {

		logger.debug("Updating getNearMeWiseCasesCountForIndicators API data from Redis");

		List<String> redisKey = redisKeyUtils.getKeyByValue(value);

		if (!CollectionUtils.isEmpty(redisKey)) {

			List<GetNearmeWiseIndicatorCasesCountRequest> requestList = new ArrayList<>();

			redisKey.forEach(key -> {
				redisKeyUtils.delete(key);
				key = RedisKeyUtils.extractValue(key);
				GetNearmeWiseIndicatorCasesCountRequest request = readValueFromKey(key,
						GetNearmeWiseIndicatorCasesCountRequest.class);
				CacheDTO cache = communityServiceImpl.cacheValidate(request.getCommunityId());
				if (cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
					requestList.add(request);
				}
			});

			if (!CollectionUtils.isEmpty(requestList)) {
				requestList.forEach(request -> nearmeService.getNearmeWiseCasesCountforIndicators(request, null));
			}
		}

	}

	@Async
	public void updateRoleDetails(String value) {

		logger.debug("Updating getRoleDetails API data from Redis");

		List<String> redisKey = redisKeyUtils.getKeyByValue(value);

		if (!CollectionUtils.isEmpty(redisKey)) {

			List<GetRoleDetailsRequest> requestList = new ArrayList<>();

			redisKey.forEach(key -> {
				redisKeyUtils.delete(key);
				key = RedisKeyUtils.extractValue(key);
				GetRoleDetailsRequest request = readValueFromKey(key, GetRoleDetailsRequest.class);
				CacheDTO cache = communityServiceImpl.cacheValidate(request.getCommunityId());
				if (cache.isFromCache() && Constants.REDIS.equalsIgnoreCase(cache.getCacheProvider())) {
					requestList.add(request);
				}
			});

			if (!CollectionUtils.isEmpty(requestList)) {
				requestList.forEach(request -> roleAuthorityService.getRoleDetails(request, null));
			}
		}
	}

	public <V> V readValueFromKey(String key, Class<V> tClass) {
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			return objectMapper.readValue(key, tClass);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		return null;
	}
	
		@Async
		public void sendNotificationWithAccessToken(List<FCMCredentials> fcmCredentialsList,String title ,String messageBody,
				String redirectURL,String notificationForeground,String additionalInfoId,String additionalInfoType) throws IOException {
			
	//		Query query = new Query();
	//		query.addCriteria(Criteria.where("communityId").is(communityId));
	//		query.fields().exclude("id").exclude("communityId").exclude("url");
	//		FCMCredentials fcmCredentials = mongoTemplate.findOne(query,FCMCredentials.class);
			for(FCMCredentials fcmCredentials:fcmCredentialsList)
			{
			
			String credentialsJson = convertFCMCredentialsToJson(fcmCredentials);    
			ByteArrayInputStream credentialsStream = new ByteArrayInputStream(credentialsJson.getBytes());
	
			try {
	            GoogleCredentials googleCredentials = GoogleCredentials
	                    .fromStream(credentialsStream)
	                    .createScoped(SCOPES);
	
	            googleCredentials.refresh();
	           
	            //String redirectURL,String notificationForeground,String additionalInfoId,String additionalInfoType
	            sendFcmMessage(googleCredentials.getAccessToken().getTokenValue(), title,messageBody,fcmCredentials.getProject_id(),fcmCredentials.getCommunityId(),
	            		redirectURL,notificationForeground,additionalInfoId,additionalInfoType);
	        } catch (IOException e) {
	            logger.error("Error retrieving access token from Google Credentials for {} ", fcmCredentials.getCommunityId());
	        }
		}
		       
		    }
		
		private String convertFCMCredentialsToJson(FCMCredentials fcm) {
	        
	        ObjectMapper objectMapper = new ObjectMapper();
	        try {
	            return objectMapper.writeValueAsString(fcm);
	        } catch (JsonProcessingException e) {
	            throw new RuntimeException("Error converting FCM object to JSON", e);
	        }
	    }
		
		public void sendFcmMessage(String accessToken, String title,String messageBody, String projectId,String communityId,String redirectURL,
				String notificationForeground,String additionalInfoId,String additionalInfoType) {
			String url = "https://fcm.googleapis.com/v1/projects/"+projectId+"/messages:send";
			
			Map<String, Object> requestBody = new HashMap<>();
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.setBearerAuth(accessToken);
			
	//		Map<String, Object> outerMessage = new HashMap<>();
			Map<String, Object> message = new HashMap<>();
		//	message.put("token", fcmToken);
			Map<String, Object> notification = new HashMap<>();
			
			notification.put("title", title);
			notification.put("body",messageBody);
			message.put("notification", notification);
			
			Map<String, Object> data = new HashMap<>();
			data.put("title", title);
			data.put("body",messageBody);
			data.put("page",redirectURL);
			data.put("notification_foreground","true");
			data.put("additionalInfo_id",additionalInfoId);
			data.put("additionalInfo_type",additionalInfoType);
			message.put("data", data);
			
			message.put("topic",communityId);
			
	//		outerMessage.put("message", message);
			requestBody.put("message",message);
	 
			HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
	 
			ResponseEntity<String> response = this.restTemplate.postForEntity(url, entity, String.class);
	 
			if (response.getStatusCode() == HttpStatus.OK) {
				logger.info("Message sent successfully: {}" , response.getBody());
			} else {
				logger.info("Failed to send message: {}" , response.getStatusCode() + " " + response.getBody());
			}
		}
	
		
	 

}