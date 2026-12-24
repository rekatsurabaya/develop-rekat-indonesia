package com.dure.imonitor.community.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;


import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;
import com.dure.imonitor.cases.pojo.IndicatorQuestions;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.service.impl.CaseSetServiceImpl;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.model.CommunityChannelLinking;
import com.dure.imonitor.community.model.CommunityDashboardMFA;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.CommunityDashboardMFARepository;
import com.dure.imonitor.community.request.CommunityUpdateRequest;
import com.dure.imonitor.community.request.GetOperationalOverviewContentWithGlobalFiltersRequest;
import com.dure.imonitor.community.request.GetPDFDataByCommunityIdRequest;
import com.dure.imonitor.community.request.GetTranslationsByCommunityIdRequest;
import com.dure.imonitor.community.request.LoginRequest;
import com.dure.imonitor.community.response.GetPDFDataByCommunityIdResponse;
import com.dure.imonitor.community.response.GetTranslationsByCommunityIdResponse;
import com.dure.imonitor.community.response.LoginResponse;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.constants.MongoDBUtils;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.MD5Utils;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.master.model.MasterCountryCommunitywise;
import com.dure.imonitor.master.model.MasterDistrictCommunitywise;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.master.repos.MasterCountryCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterDistrictCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterProvinceCommunitywiseRepository;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.user.model.MasterCommunityRole;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.repos.MasterCommunityRoleRepository;
import com.dure.imonitor.user.repos.RoleSpecificContentRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.service.impl.RoleAuthorityServiceImpl;
import com.dure.imonitor.user.service.impl.UserServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
public class CommunityServiceHelper {

	@Autowired
	private RedisKeyUtils redisKeyUtils;

	@Value("${server.name}")
	String serverName;

	@Autowired
	CommunityCacheDataRepository communityCacheDataRepository;

	@Autowired
	MasterCountryCommunitywiseRepository masterCountryCommunitywiseRepository;

	@Autowired
	MasterProvinceCommunitywiseRepository masterProvinceCommunitywiseRepository;

	@Autowired
	MasterDistrictCommunitywiseRepository masterDistrictCommunitywiseRepository;

	@Lazy
	@Autowired
	private PDFAsyncServiceImpl asyncServiceImpl;

	@Autowired
	MongoTemplate mongoTemplate;

	@Autowired
	private UserServiceImpl userServiceImpl;

	@Autowired
	private CaseSetServiceImpl caseSetServiceImpl;

	@Autowired
	private CommunityDashboardMFARepository communityDashboardMFARepository;

	@Autowired
	private MasterCommunityRoleRepository masterCommunityRoleRepository;

	@Autowired
	private CaseSetServiceRepository caseSetServiceRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserRegistrationInfoRepository userRegistrationInfoRepository;

	@Autowired
	private RoleAuthorityServiceImpl roleAuthorityServiceImpl;

	@Autowired
	private RoleSpecificContentRepository roleSpecificContentRepository;

	private static final Logger logger = LogManager.getLogger(CommunityServiceHelper.class);

	// ─────────────────────────────────────────────────────────────
	// Preloaded question caches — eliminates ~400k DB calls per request
	// ─────────────────────────────────────────────────────────────
	
	
	private final Map<Long, Map<String, String>> serviceQuestionsCache = new ConcurrentHashMap<>();
	private final Map<Long, Map<String, String>> serviceDependentQuestionsCache = new ConcurrentHashMap<>();

	@PostConstruct
	private void loadQuestionCaches() {

	    try {
	        Query q = new Query();
	        q.fields().include("serviceQuestionId").include("optionLabelMap");
	        List<ServiceQuestions> allServiceQuestions = mongoTemplate.find(q, ServiceQuestions.class);
	        for (ServiceQuestions sq : allServiceQuestions) {
	            if (sq.getServiceQuestionId() != null && sq.getOptionLabelMap() != null) {
	                serviceQuestionsCache.put(sq.getServiceQuestionId(), sq.getOptionLabelMap());
	            }
	            if (sq.getId() != null && sq.getOptionLabelMap() != null) {
	                serviceQuestionsCache.put(sq.getId(), sq.getOptionLabelMap());
	            }
	        }
	        logger.info("CommunityServiceHelper - Loaded {} service questions into cache",
	                serviceQuestionsCache.size());
	    } catch (Throwable e) {
	        logger.error("CommunityServiceHelper - Failed to load ServiceQuestions cache" +
	                     " — app will still start", e);
	    }

	    try {
	        Query q = new Query();
	        q.fields().include("optionLabelMap");
	        List<ServiceDependentQuestions> allDependentQuestions =
	                mongoTemplate.find(q, ServiceDependentQuestions.class);
	        for (ServiceDependentQuestions dq : allDependentQuestions) {
	            if (dq.getId() != null && dq.getOptionLabelMap() != null) {
	                serviceDependentQuestionsCache.put(dq.getId(), dq.getOptionLabelMap());
	            }
	        }
	        logger.info("CommunityServiceHelper - Loaded {} service dependent questions into cache",
	                serviceDependentQuestionsCache.size());
	    } catch (Throwable e) {
	        logger.error("CommunityServiceHelper - Failed to load ServiceDependentQuestions cache" +
	                     " — app will still start", e);
	    }
	}
	// ─────────────────────────────────────────────────────────────

	public void validateRequest(GetTranslationsByCommunityIdRequest request) {
		if (StringUtils.isEmpty(request.getCommunityId())) {
			throw new BadRequestException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		}
	}

	public void validateCommunity(Community community) {
		if (community == null) {
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		}
	}

	public String prepareJsonString(GetTranslationsByCommunityIdRequest request) throws JsonProcessingException {
		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		return objectMapper.writeValueAsString(request).concat(serverName);
	}

	public GetTranslationsByCommunityIdResponse getCachedResponse(Community community, String jsonString,
			String redisKey) {
		if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
			logger.info("CommunityServiceImpl - Get data from redis for getTranslationsByCommunityId()");
			return redisKeyUtils.getDataFromRedis(redisKey, GetTranslationsByCommunityIdResponse.class);
		}

		if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, RedisKeyUtils.TRANSLATIONS_KEY)
				&& !Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
			logger.info("Get data from MongoDB for getTranslationsByCommunityId()");
			Query cacheQuery = new Query(Criteria.where("keyIdentifier").regex(RedisKeyUtils.TRANSLATIONS_KEY))
					.addCriteria(Criteria.where("key").is(jsonString));
			logger.error("Fetching Cache data from database getTranslationsByCommunityId - CommunityCacheData ");
			CommunityCacheData retrievedData = mongoTemplate.findOne(cacheQuery, CommunityCacheData.class);
			if (Objects.nonNull(retrievedData)) {
				return retrievedData.getTranslationsByCommunityIdResponse();
			}
		}
		return null;
	}

	public GetTranslationsByCommunityIdResponse processTranslation(Community community, String jsonString,
			String redisKey, Translations translation) throws JsonProcessingException {
		if (translation != null) {
			GetTranslationsByCommunityIdResponse response = new GetTranslationsByCommunityIdResponse(
					translation.getId(), translation.getCommunityId(), translation.getDomain(), translation.getPage(),
					translation.getLabelType(), translation.getLabel(), translation.getLocale(),
					translation.getIsactive());
			cacheTranslationData(community, jsonString, redisKey, response);
			return response;
		}
		return null;
	}

	public void cacheTranslationData(Community community, String jsonString, String redisKey,
			GetTranslationsByCommunityIdResponse response) throws JsonProcessingException {
		if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
			String data = redisKeyUtils.objectToString(response);
			redisKeyUtils.save(redisKey, data);
			logger.info("CommunityServiceImpl - Save data to redis for getTranslationsByCommunityId()");
		} else {
			asyncServiceImpl.saveTranslationData(jsonString, response, RedisKeyUtils.TRANSLATIONS_KEY);
		}
	}

	public void handleTooManyAttempts(User user) {
		if (!user.getDashBoardLogin()) {
			user.setIsActive(false);
		}
		user.setDashBoardLogin(false);
		userServiceImpl.save(user);
		throw new NotFoundException(ErrorMessages.TOO_Many_Attempts);
	}

	public boolean isTwoFactorAuthEnabled(Community community) {
		CommunityDashboardMFA communityDashboardMFA = communityDashboardMFARepository
				.findByCommunityId(community.getId());
		return community.getEnableTwofactorAuthentcation() && communityDashboardMFA != null;
	}

	public LoginResponse handleTwoFactorAuth(LoginRequest loginRequest, User user, Community community,
			LocalDate date) {
		if (!user.getDashBoardLogin()) {
			if (user.getFirstMobileLogin()) {
				return handleFirstMobileLogin(loginRequest, user, community, date);
			} else if (loginRequest.getPin() != null && !loginRequest.getPin().isEmpty()) {
				return handlePinLogin(loginRequest, user, community, date);
			} else {
				throw new NotFoundException(ErrorMessages.EMPTY_PIN);
			}
		}
		return null;
	}

	public LoginResponse handleFirstMobileLogin(LoginRequest loginRequest, User user, Community community,
			LocalDate date) {
		user.setFirstPinLogin(true);
		if (user.getPassword().equalsIgnoreCase(MD5Utils.md5Hex(loginRequest.getPassword()))) {
			return processSuccessfulLogin(user, community, date);
		} else {
			incrementLoginCount(user);
			throw new NotFoundException(ErrorMessages.PASSWORD_INCORRECT);
		}
	}

	public LoginResponse handlePinLogin(LoginRequest loginRequest, User user, Community community, LocalDate date) {
		if (user.getPassword().equalsIgnoreCase(MD5Utils.md5Hex(loginRequest.getPassword()))) {
			if (MD5Utils.md5Hex(loginRequest.getPin()).equalsIgnoreCase(user.getMobilePin())) {
				return processSuccessfulLogin(user, community, date);
			} else {
				incrementLoginCount(user);
				throw new NotFoundException(ErrorMessages.Incorrect_Pin);
			}
		} else {
			incrementLoginCount(user);
			throw new NotFoundException(ErrorMessages.PASSWORD_INCORRECT);
		}
	}

	public LoginResponse handleRegularLogin(LoginRequest loginRequest, User user, Community community,
			LocalDate date) {
		if (MD5Utils.md5Hex(loginRequest.getPassword()).equalsIgnoreCase(user.getPassword())) {
			return processSuccessfulLogin(user, community, date);
		} else {
			incrementLoginCount(user);
			throw new NotFoundException(ErrorMessages.PASSWORD_INCORRECT);
		}
	}

	public LoginResponse processSuccessfulLogin(User user, Community community, LocalDate date) {
		MasterCommunityRole masterCommunityRole = masterCommunityRoleRepository.findById(user.getRoleId())
				.orElseThrow(() -> new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS));

		List<CommunityLanguageLinking> sortedCommunityLanguageLinking = community.getCommunityLanguageLinking()
				.stream().sorted(Comparator.comparing(CommunityLanguageLinking::getLanguageId))
				.collect(Collectors.toList());

		user.setLoginCount(0);
		userServiceImpl.save(user);
		return new LoginResponse(user.getCommunityId(), user.getId(), user.getUserName(),
				masterCommunityRole.getMasterRoleType(), masterCommunityRole.getId(),
				masterCommunityRole.getRoleName(), masterCommunityRole.getComponentList(),
				community.getName(), community.getEmail(), sortedCommunityLanguageLinking,
				community.getLogo(), user.getFirstTimeLogin(), community.getIsTemplateConfigured(),
				user.getNearmeDetails() != null ? user.getNearmeDetails() : null,
				community.getCommunityMobileUrl(), masterCommunityRole.getLevelBased(),
				community.getEnableEscalation());
	}

	public void incrementLoginCount(User user) {
		user.setLoginCount(user.getLoginCount() + 1);
		userServiceImpl.save(user);
	}

	public GetPDFDataByCommunityIdResponse getCacheData(Community community, String redisKey, String jsonString) {
		if (community.getCacheProvider().equalsIgnoreCase(Constants.REDIS) && community.getFromCache()) {
			GetPDFDataByCommunityIdResponse cacheData = redisKeyUtils.getDataFromRedis(redisKey,
					GetPDFDataByCommunityIdResponse.class);
			if (cacheData != null) {
				return cacheData;
			}
		}

		if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString,
				"clearserviceIndicatorWiseLineChart")
				&& !community.getCacheProvider().equalsIgnoreCase(Constants.REDIS) && community.getFromCache()) {
			logger.error("Fetching Cache data from database clearserviceIndicatorWiseLineChart");
			CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(
					jsonString, "clearserviceIndicatorWiseLineChart");
			GetPDFDataByCommunityIdResponse response = new GetPDFDataByCommunityIdResponse();
			response.setGetPDFDataByCommunityIdData(communityCacheData.getResponseData());
			return response;
		}

		return null;
	}

	public GlobalFilters getGlobalFilters(GetPDFDataByCommunityIdRequest request) {
		if (request.getRoleId() != null && roleSpecificContentRepository
				.existsByCommunityIdAndRoleId(request.getCommunityId(), request.getRoleId())) {
			return roleAuthorityServiceImpl.setRoleSpecificFiltersData(request.getRoleId(),
					request.getCommunityId());
		}
		return null;
	}

	public void saveCacheData(Community community, String redisKey, String jsonString,
			GetPDFDataByCommunityIdResponse response) throws JsonProcessingException {
		if (community.getFromCache()) {
			if (community.getCacheProvider().equalsIgnoreCase(Constants.REDIS)) {
				String data = redisKeyUtils.objectToString(response);
				redisKeyUtils.save(redisKey, data);
			} else {
				asyncServiceImpl.saveDataInCommunityCachingData(jsonString, response,
						"clearserviceIndicatorWiseLineChart");
			}
		}
	}

	public GetPDFDataByCommunityIdResponse getCachedResponse(Community community, String jsonString) {
		if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
			logger.info("CommunityServiceImpl - Get data from redis for getCumulativeAndMonthWise()");
			String redisKey = RedisKeyUtils.CUMULATIVE_AND_MONTH_WISE_DATA_KEY + jsonString;
			return redisKeyUtils.getDataFromRedis(redisKey, GetPDFDataByCommunityIdResponse.class);
		}

		if (communityCacheDataRepository.existsByKeyAndKeyIdentifier(jsonString, "cleargetCumulativeAndMonthWise")
				&& !Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
			logger.error("Fetching Cache data from database cleargetCumulativeAndMonthWise");
			CommunityCacheData communityCacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(
					jsonString, "cleargetCumulativeAndMonthWise");
			GetPDFDataByCommunityIdResponse response = new GetPDFDataByCommunityIdResponse();
			response.setGetPDFDataByCommunityIdData(communityCacheData.getResponseData());
			return response;
		}

		return null;
	}

	public GlobalFilters createGlobalFilters(GetPDFDataByCommunityIdRequest request) {
		GlobalFilters filters = new GlobalFilters();
		if (request.getDateFilter() != null) {
			filters.setDateFilter(request.getDateFilter());
		}
		if (request.getServiceIds() != null && !request.getServiceIds().isEmpty()) {
			filters.setServiceIds(request.getServiceIds());
		}
		if (request.getLocationFilters() != null) {
			filters.setLocationFilters(request.getLocationFilters());
		}
		if (request.getProjectIds() != null && !request.getProjectIds().isEmpty()) {
			filters.setProjectIds(request.getProjectIds());
		}
		return filters;
	}

	public void cacheResponse(Community community, String jsonString, GetPDFDataByCommunityIdResponse response)
			throws JsonProcessingException {
		if (community.getFromCache()) {
			if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider())) {
				String data = redisKeyUtils.objectToString(response);
				String redisKey = RedisKeyUtils.CUMULATIVE_AND_MONTH_WISE_DATA_KEY + jsonString;
				redisKeyUtils.save(redisKey, data);
				logger.info("CommunityServiceImpl - Save data to redis for getCumulativeAndMonthWise()");
			} else {
				asyncServiceImpl.saveDataInCommunityCachingData(jsonString, response,
						"cleargetCumulativeAndMonthWise");
			}
		}
	}

//	public Map<String, Long> aggregateProvinceCounts(List<CaseSetForService> cases,
//			Map<List<String>, String> isoCodeMapWithAlias) {
//		Map<String, Long> provinceCount = new HashMap<>();
//		long naCount = 0L;
//
//		for (CaseSetForService caseData : cases) {
//			String province = getProvinceFromCase(caseData);
//			if (province == null) {
//				naCount++;
//			} else {
//				boolean foundIsoCode = false;
//				for (Map.Entry<List<String>, String> entry : isoCodeMapWithAlias.entrySet()) {
//					if (entry.getKey().contains(province)) {
//						provinceCount.merge(entry.getValue(), 1L, Long::sum);
//						foundIsoCode = true;
//						break;
//					}
//				}
//				if (!foundIsoCode) {
//					naCount++;
//				}
//			}
//		}
//
//		if (naCount > 0) {
//			provinceCount.put("NA", naCount);
//		}
//		return provinceCount;
//	}
	
	public Map<String, Long> aggregateProvinceCounts(
	        List<CaseSetForService> cases,
	        Map<List<String>, String> isoCodeMapWithAlias) {

	    Map<String, Long> provinceCount = new HashMap<>();
	    long naCount = 0L;

	    
	    Map<String, String> provinceToIsoMap = new HashMap<>();
	    for (Map.Entry<List<String>, String> entry : isoCodeMapWithAlias.entrySet()) {
	        String isoCode = entry.getValue();
	        for (String alias : entry.getKey()) {
	            provinceToIsoMap.put(alias, isoCode);
	        }
	    }

	    
	    for (CaseSetForService caseData : cases) {
	        String province = getProvinceFromCase(caseData);

	        if (province == null) {
	            naCount++;
	            continue;
	        }

	        String isoCode = provinceToIsoMap.get(province);

	        if (isoCode != null) {
	            provinceCount.merge(isoCode, 1L, Long::sum);
	        } else {
	            naCount++;
	        }
	    }

	    if (naCount > 0) {
	        provinceCount.put("NA", naCount);
	    }

	    return provinceCount;
	}

	public String getProvinceFromCase(CaseSetForService caseData) {
		if (caseData.getUserRegLocationDetails() != null) {
			return caseData.getUserRegLocationDetails().getProvince();
		}
		if (caseData.getLocationDetails() != null) {
			return caseData.getLocationDetails().getProvince();
		}
		return null;
	}

	public List<CaseSetForService> fetchCaseSetForServices(
			GetOperationalOverviewContentWithGlobalFiltersRequest request) {
		if (request.getGlobalFilters() != null && request.getGlobalFilters().getDateFilter() != null) {
			return caseSetServiceRepository
					.findByCommunityIdAndIsActiveTrueAndCreatedDateBetweenOrderByServiceId(
							request.getCommunityId(),
							request.getGlobalFilters().getDateFilter().getFrom(),
							request.getGlobalFilters().getDateFilter().getTo());
		}
		return caseSetServiceRepository
				.findByCommunityIdAndIsActiveTrueOrderByServiceId(request.getCommunityId());
	}

	public List<User> fetchUsers(GetOperationalOverviewContentWithGlobalFiltersRequest request) {
		if (request.getGlobalFilters() != null && request.getGlobalFilters().getDateFilter() != null) {
			return userRepository.findByCommunityIdAndIsActiveTrueAndCreatedDateBetween(
					request.getCommunityId(),
					request.getGlobalFilters().getDateFilter().getFrom(),
					request.getGlobalFilters().getDateFilter().getTo());
		}
		return userRepository.findByCommunityIdAndIsActiveTrue(request.getCommunityId());
	}

	public List<User> filterUsersByRegistrationInfo(List<User> users,
			GetOperationalOverviewContentWithGlobalFiltersRequest request) {
		List<User> filteredUsers = new ArrayList<>();
		for (User user : users) {
			UserRegistrationInfo registrationInfo = userRegistrationInfoRepository
					.findByUserIdAndCommunityId(user.getId(), request.getCommunityId());
			if (registrationInfo != null && registrationInfo.getRegistrationInfoList() != null
					&& registrationInfo.getRegistrationInfoList().getRegistrationInfo() != null) {
				for (RegistrationInfo info : registrationInfo.getRegistrationInfoList()
						.getRegistrationInfo()) {
					for (RegistrationInfoFilter filter : request.getGlobalFilters()
							.getRegistrationInfoFilter()) {
						if (isMatchingFilter(info, filter) && !filteredUsers.contains(user)) {
							filteredUsers.add(user);
						}
					}
				}
			}
		}
		return filteredUsers;
	}

	public boolean isMatchingFilter(RegistrationInfo info, RegistrationInfoFilter filter) {
		return (int) info.getQuestionId() == (int) filter.getQuestionId()
				&& ((info.getOptionMap() != null && !info.getOptionMap().isEmpty()
						&& info.getResponse() != null && !info.getResponse().isEmpty()
						&& info.getOptionMap().get(Integer.parseInt(info.getResponse().get(0)))
								.equalsIgnoreCase(filter.getOption()))
						|| (info.getDependentQuestionsList() != null
								&& caseSetServiceImpl.containsDependentResponse(
										info.getDependentQuestionsList(), filter.getOption())));
	}

	public List<CommunityLanguageLinking> processVoiceBotLanguages(CommunityChannelLinking channelLinking,
			List<CommunityLanguageLinking> languageLinkingList) {
		if (channelLinking.getLanguagesForVoiceBot() == null
				|| channelLinking.getLanguagesForVoiceBot().isEmpty()) {
			return Collections.emptyList();
		}

		List<CommunityLanguageLinking> voicebotLanguageList = new ArrayList<>();
		for (int i = 0; i < languageLinkingList.size(); i++) {
			CommunityLanguageLinking languageLink = languageLinkingList.get(i);
			if (!channelLinking.getLanguagesForVoiceBot().contains(languageLink.getLanguageId())) {
				continue;
			}
			configureRasaBot(languageLink, channelLinking, i);
			configureWhatsAppBot(languageLink, channelLinking, i);
			if (Boolean.TRUE.equals(channelLinking.getIsVoiceBotEnabled())) {
				languageLink.setIsVoiceBotEnabled(true);
			}
			languageLink.setIsBotEnabled(Boolean.TRUE.equals(channelLinking.getIsBotEnabled()));
			voicebotLanguageList.add(languageLink);
		}
		return voicebotLanguageList;
	}

	public void configureRasaBot(CommunityLanguageLinking languageLink, CommunityChannelLinking channelLinking,
			int index) {
		if (!Boolean.TRUE.equals(channelLinking.getIsRasaBotEnabled())) {
			return;
		}
		languageLink.setIsRasaBotEnabled(true);
		languageLink.setRasaBotLanguageUrls(channelLinking.getLanguageUrlsForRasaBot().size() > index
				? channelLinking.getLanguageUrlsForRasaBot().get(index) : null);
		List<String> genderList = channelLinking.getGenderAsPerLanguageForRasaBot();
		if (genderList != null && genderList.size() > index) {
			String gender = genderList.get(index);
			languageLink.setGenderAsPerLanguageForRasaBot(gender);
			if ("Both".equalsIgnoreCase(gender)) {
				languageLink.setDefaultGenderForRasaBot("Female");
			}
		}
	}

	public void configureWhatsAppBot(CommunityLanguageLinking languageLink,
			CommunityChannelLinking channelLinking, int index) {
		if (!Boolean.TRUE.equals(channelLinking.getIsWhatsAppBotEnabled())) {
			return;
		}
		languageLink.setIsWhatsAppBotEnabled(true);
		languageLink.setWhatsAppBotUrls(channelLinking.getWhatsAppBotUrls().size() > index
				? channelLinking.getWhatsAppBotUrls().get(index) : null);
	}

	public void processCountryData(JSONObject countryObject, String communityId, List<String> countryData,
			List<String> provinceData, List<String> districtData) {
		for (Object key : countryObject.keySet()) {
			String countryKey = (String) key;
			List<String> countryAliasNames = fetchCountryAliasNames(communityId, countryKey);
			countryData.addAll(countryAliasNames);
			JSONObject provinceObject = countryObject.getJSONObject(countryKey);
			processProvinceData(provinceObject, communityId, provinceData, districtData);
		}
	}

	public void processProvinceData(JSONObject provinceObject, String communityId, List<String> provinceData,
			List<String> districtData) {
		for (Object key : provinceObject.keySet()) {
			String provinceKey = (String) key;
			List<String> provinceAliasNames = fetchProvinceAliasNames(communityId, provinceKey);
			provinceData.addAll(provinceAliasNames);
			JSONArray districtArray = provinceObject.getJSONArray(provinceKey);
			processDistrictData(districtArray, communityId, districtData);
		}
	}

	public void processDistrictData(JSONArray districtArray, String communityId, List<String> districtData) {
		for (int i = 0; i < districtArray.size(); i++) {
			String districtName = districtArray.getString(i);
			List<String> districtAliasNames = fetchDistrictAliasNames(communityId, districtName);
			districtData.addAll(districtAliasNames);
		}
	}

	public List<String> fetchCountryAliasNames(String communityId, String countryName) {
		MasterCountryCommunitywise country = masterCountryCommunitywiseRepository
				.findByCommunityIdAndCountryname(communityId, countryName);
		if (country != null && country.getCountryaliasname() != null
				&& !country.getCountryaliasname().isEmpty()) {
			return country.getCountryaliasname();
		}
		return Collections.singletonList(countryName);
	}

	public List<String> fetchProvinceAliasNames(String communityId, String provinceName) {
		MasterProvinceCommunitywise province = masterProvinceCommunitywiseRepository
				.findByCommunityIdAndProvincename(communityId, provinceName);
		if (province != null && province.getProvincealiasname() != null
				&& !province.getProvincealiasname().isEmpty()) {
			return (List<String>) province.getProvincealiasname().stream()
					.map(alias -> alias.toString().isEmpty() ? province.getProvincename() : alias.toString())
					.collect(Collectors.toList());
		}
		return Collections.singletonList(provinceName);
	}

	public List<String> fetchDistrictAliasNames(String communityId, String districtName) {
		MasterDistrictCommunitywise district = masterDistrictCommunitywiseRepository
				.findByCommunityIdAndDistrictname(communityId, districtName);
		if (district != null && district.getDistrictaliasname() != null
				&& !district.getDistrictaliasname().isEmpty()) {
			return (List<String>) district.getDistrictaliasname().stream()
					.map(alias -> alias.toString().isEmpty() ? district.getDistrictname() : alias.toString())
					.collect(Collectors.toList());
		}
		return Collections.singletonList(districtName);
	}

	public void updateBasicDetails(Community community, CommunityUpdateRequest request) {
		community.setName(request.getName());
		community.setEmail(request.getEmail());
		community.setProject(request.getProject());
		community.setCommunityType(request.getCommunityType());
		community.setSummary(request.getSummary());
		community.setDefaultMapView(request.getDefaultMapView());
		community.setHelpDeskNo(request.getHelpDeskNo());
		community.setLogo(request.getLogo());
		community.setCommunityMobileUrl(request.getCommunityMobileUrl());
		community.setCommunityLanguageLinking(
				request.getCommunityLanguageLinking() != null ? request.getCommunityLanguageLinking()
						: community.getCommunityLanguageLinking());
	}

	public void updateOptionalFields(Community community, CommunityUpdateRequest request) {
		if (request.getTimezone() != null) community.setTimezone(request.getTimezone());
		if (request.getTitle() != null) community.setTitle(request.getTitle());
		if (request.getDescription() != null) community.setDescription(request.getDescription());
		if (request.getImage() != null) community.setImage(request.getImage());
		if (request.getTags() != null) community.setTags(request.getTags());
		if (request.getAdditionalContent() != null)
			community.setAdditionalContent(request.getAdditionalContent());
		if (request.getContactNumber() != null) community.setContactNumber(request.getContactNumber());
		if (request.getDashboardURL() != null) community.setDashboardURL(request.getDashboardURL());
		if (request.getContactEmail() != null) community.setContactEmail(request.getContactEmail());
		if (request.getFacilityDataUserRegistrationWise() != null)
			community.setFacilityDataUserRegistrationWise(request.getFacilityDataUserRegistrationWise());
		community.setSchedulerFlag(
				request.getSchedulerFlag() != null ? request.getSchedulerFlag() : Boolean.FALSE);
		if (request.getEnableEscalation() != null)
			community.setEnableEscalation(request.getEnableEscalation());
	}

	public void updateCacheSettings(Community community, CommunityUpdateRequest request) {
		if (StringUtils.isEmpty(request.getCacheProvider())) {
			community.setCacheProvider("MongoDB");
		} else {
			community.setCacheProvider(request.getCacheProvider());
		}
		community.setFromCache(request.getEnableCache());
	}

	public void updateAuthSettings(Community community, CommunityUpdateRequest request) {
		if (request.getAuthFlag() != null) {
			community.setAuthFlag(request.getAuthFlag());
			if (request.getAuthFlag()) {
				community.setMultifactorAuthFlags(request.getMultifactorAuthFlag());
			} else {
				community.setMultifactorAuthFlags(null);
			}
		}
	}

	public void processCaseDetails(CaseSetForService individualCase, Map<Long, String> caseIdandDistrictMap,
			Map<Long, Long> caseIdandFacilityMap) {
		String district = (individualCase.getUserRegLocationDetails() != null
				&& individualCase.getUserRegLocationDetails().getDistrict() != null)
						? individualCase.getUserRegLocationDetails().getDistrict()
						: (individualCase.getLocationDetails() != null
								? individualCase.getLocationDetails().getDistrict() : null);

		if (district != null) {
			caseIdandDistrictMap.put(individualCase.getId(), district);
		}

		if (individualCase.getNearmeCaseIdDetails() != null
				&& individualCase.getNearmeCaseIdDetails().getId() != 0) {
			caseIdandFacilityMap.put(individualCase.getId(), individualCase.getNearmeCaseIdDetails().getId());
		}
	}

	public void processQuestionResponses(CaseSetForService individualCase,
			Map<String, Integer> socialIndicatorOrdered, Map<String, Boolean> uniqueUserSelectMap,
			Map<String, Map<String, Set<Long>>> indicatorUsers, Map<String, Set<Long>> socialIndicatorUsers,
			Set<Long> caseList, IndicatorQuestionMapping indicatorMap,
			Map<Long, Map<String, String>> translationDetails, Long languageId) {
		List<QuestionResponse> questionResponses = individualCase.getQuestionResponse();

		for (QuestionResponse questionResponse : questionResponses) {
			processQuestionResponse(questionResponse, socialIndicatorOrdered, uniqueUserSelectMap, individualCase,
					indicatorUsers, socialIndicatorUsers, caseList, individualCase.getId(), indicatorMap,
					translationDetails, languageId);

			if (questionResponse.getDependentQuestionResponse() != null) {
				processDependentQuestionResponse(questionResponse, socialIndicatorOrdered, uniqueUserSelectMap,
						individualCase, indicatorUsers, socialIndicatorUsers, caseList, individualCase.getId(),
						indicatorMap, translationDetails, languageId);
			}
		}
	}

	public void processQuestionResponse(QuestionResponse questionResponse,
	        Map<String, Integer> socialIndicatorOrdered, Map<String, Boolean> uniqueUserSelectMap,
	        CaseSetForService individualCase, Map<String, Map<String, Set<Long>>> indicatorUsers,
	        Map<String, Set<Long>> socialIndicatorUsers, Set<Long> caseList, Long caseId,
	        IndicatorQuestionMapping indicatorMap, Map<Long, Map<String, String>> translationDetails,
	        Long languageId) {

	    Map<String, String> optionLabelMap = serviceQuestionsCache.get(questionResponse.getId());
	    if (optionLabelMap == null) {
	        logger.warn("Cache miss for serviceQuestion id: {}, falling back to DB",
	                questionResponse.getId());
	        Query query = new Query(Criteria.where("serviceQuestionId").is(questionResponse.getId()));
	        query.fields().include("optionLabelMap");
	        ServiceQuestions sq = mongoTemplate.findOne(query, ServiceQuestions.class);
	        if (sq != null && sq.getOptionLabelMap() != null) {
	            optionLabelMap = sq.getOptionLabelMap();
	            serviceQuestionsCache.put(questionResponse.getId(), optionLabelMap);
	        }
	    }

	    try {
	        optionLabelMap(socialIndicatorOrdered, questionResponse, optionLabelMap,
	                uniqueUserSelectMap, individualCase.getUserId(), indicatorUsers,
	                socialIndicatorUsers, caseList, caseId, indicatorMap, translationDetails, languageId);
	    } catch (Exception ex) {
	        logger.info("Exception for Parent Id: {}", questionResponse.getId());
	    }
	}
	
	public void processDependentQuestionResponse(QuestionResponse questionResponse,
			Map<String, Integer> socialIndicatorOrdered, Map<String, Boolean> uniqueUserSelectMap,
			CaseSetForService individualCase, Map<String, Map<String, Set<Long>>> indicatorUsers,
			Map<String, Set<Long>> socialIndicatorUsers, Set<Long> caseList, Long caseId,
			IndicatorQuestionMapping indicatorMap, Map<Long, Map<String, String>> translationDetails,
			Long languageId) {
		dependentQuestionResponse(socialIndicatorOrdered, questionResponse, uniqueUserSelectMap,
				individualCase.getUserId(), indicatorUsers, socialIndicatorUsers, caseList, caseId, indicatorMap,
				translationDetails, languageId);
	}

	public void dependentQuestionResponse(Map<String, Integer> socialIndicators,
	        QuestionResponse individualQuestionResponse, Map<String, Boolean> uniqueUserSelectMap, Long userId,
	        Map<String, Map<String, Set<Long>>> indicatorUsers, Map<String, Set<Long>> socialIndicatorUsers,
	        Set<Long> caseList, Long caseId, IndicatorQuestionMapping indicatorMap,
	        Map<Long, Map<String, String>> translationDetails, Long langauge) {

	    for (QuestionResponse individualQuestionDependentResponse : individualQuestionResponse
	            .getDependentQuestionResponse()) {

	        Map<String, String> optionLabelMap = serviceDependentQuestionsCache
	                .get(individualQuestionDependentResponse.getId());
	        if (optionLabelMap == null) {
	            logger.warn("Cache miss for serviceDependentQuestion id: {}, falling back to DB",
	                    individualQuestionDependentResponse.getId());
	            Query query = new Query(
	                    Criteria.where("_id").is(individualQuestionDependentResponse.getId()));
	            query.fields().include("optionLabelMap");
	            ServiceDependentQuestions dq = mongoTemplate.findOne(query,
	                    ServiceDependentQuestions.class);
	            if (dq != null &&  dq.getOptionLabelMap() != null) {
	                optionLabelMap = dq.getOptionLabelMap();
	                serviceDependentQuestionsCache.put(individualQuestionDependentResponse.getId(),
	                        optionLabelMap);
	            }
	        }

	        try {
	            optionLabelMap(socialIndicators, individualQuestionDependentResponse,
	                    optionLabelMap, uniqueUserSelectMap, userId,
	                    indicatorUsers, socialIndicatorUsers, caseList, caseId,
	                    indicatorMap, translationDetails, langauge);
	        } catch (Exception ex) {
	            logger.info("Exception for dependent Id : {}",
	                    individualQuestionResponse.getId());
	        }

	        if (null != individualQuestionDependentResponse.getDependentQuestionResponse()) {
	            for (QuestionResponse dependentQuestionResponse : individualQuestionDependentResponse
	                    .getDependentQuestionResponse()) {
	                dependentQuestionResponse(socialIndicators, dependentQuestionResponse,
	                        uniqueUserSelectMap, userId, indicatorUsers, socialIndicatorUsers, caseList,
	                        caseId, indicatorMap, translationDetails, langauge);
	            }
	        }
	    }
	}

	public void optionLabelMap(Map<String, Integer> socialIndicatorOrdered,
			QuestionResponse individualQuestionResponse, Map<String, String> optionLabelMap,
			Map<String, Boolean> uniqueUserSelectMap, Long userId,
			Map<String, Map<String, Set<Long>>> indicatorUsers, Map<String, Set<Long>> socialIndicatorUsers,
			Set<Long> caseList, Long caseId, IndicatorQuestionMapping indicatorMap,
			Map<Long, Map<String, String>> translationDetails, Long language) {

		if (optionLabelMap == null || userId == null) {
			return;
		}

		for (IndicatorQuestions indicatorQuestions : indicatorMap.getIndicatorQuestionList()) {
			if (!indicatorQuestions.getQuestionId().equals(individualQuestionResponse.getId())) {
				continue;
			}

			JSONArray response = individualQuestionResponse.getResponse().getValue();
			List<String> selectedOptions = indicatorQuestions.getSelectedOptions();

			for (int i = 0, size = response.size(); i < size; i++) {
				String option = response.get(i).toString();

				if (!selectedOptions.contains(option) || !optionLabelMap.containsKey(option)) {
					continue;
				}

				String indicatorUser = optionLabelMap.get(option);
				String userKey = userId.toString() + indicatorUser;

				if (!uniqueUserSelectMap.containsKey(userKey)) {
					uniqueUserSelectMap.put(userKey, true);
					caseList.add(caseId);
					socialIndicatorOrdered.merge(indicatorUser, 1, Integer::sum);
					socialIndicatorUsers.computeIfAbsent(indicatorUser, k -> new LinkedHashSet<>())
							.add(caseId);
				} else {
					socialIndicatorUsers.computeIfAbsent(indicatorUser, k -> new LinkedHashSet<>())
							.add(caseId);
				}
			}
		}
	}

	public void processDistrictIndicators(Map<String, Map<String, Set<Long>>> indicatorUsers,
			Map<String, String> translatedDistrictIndicators,
			Map<String, Map<String, List<String>>> districtIndicator,
			Map<Long, String> caseIdandDistrictMap) {

		for (Entry<String, Map<String, Set<Long>>> serviceIndicatorEntry : indicatorUsers.entrySet()) {
			Map<String, List<String>> socialDistrictIndicator = new HashMap<>();

			for (Entry<String, Set<Long>> socialIndicatorEntry : serviceIndicatorEntry.getValue()
					.entrySet()) {
				Set<Long> caseIds = socialIndicatorEntry.getValue();
				List<String> districtList = new ArrayList<>();

				for (Long caseId : caseIds) {
					String district = caseIdandDistrictMap.get(caseId);
					if (district != null) {
						districtList.add(district);
					}
				}

				String socialIndicatorKey = socialIndicatorEntry.getKey();
				if (translatedDistrictIndicators.containsKey(socialIndicatorKey)) {
					String translatedDistrict = translatedDistrictIndicators.get(socialIndicatorKey);
					socialDistrictIndicator.put(translatedDistrict, districtList);
				}
			}

			districtIndicator.put(serviceIndicatorEntry.getKey(), socialDistrictIndicator);
		}
	}

	public void processFacilityIndicators(Map<String, Map<String, Set<Long>>> indicatorUsers,
			Map<String, String> translatedFacilityIndicators,
			Map<String, Map<String, List<String>>> facilityIndicator,
			Map<Long, Long> caseIdandFacilityMap, Map<Long, String> nearMeDetails) {

		for (Entry<String, Map<String, Set<Long>>> serviceIndicatorEntry : indicatorUsers.entrySet()) {
			Map<String, List<String>> socialFacilityIndicator = new HashMap<>();

			for (Entry<String, Set<Long>> socialIndicatorEntry : serviceIndicatorEntry.getValue()
					.entrySet()) {
				Set<Long> caseIds = socialIndicatorEntry.getValue();
				List<String> facilityList = new ArrayList<>();

				for (Long caseId : caseIds) {
					Long facilityId = caseIdandFacilityMap.get(caseId);
					if (facilityId != null) {
						String facilityName = nearMeDetails.get(facilityId);
						if (facilityName != null) {
							facilityList.add(facilityName);
						}
					}
				}

				String socialIndicatorKey = socialIndicatorEntry.getKey();
				if (translatedFacilityIndicators.containsKey(socialIndicatorKey)) {
					String translatedFacility = translatedFacilityIndicators.get(socialIndicatorKey);
					socialFacilityIndicator.put(translatedFacility, facilityList);
				}
			}

			facilityIndicator.put(serviceIndicatorEntry.getKey(), socialFacilityIndicator);
		}
	}

	// FIX: single query, removed existsBy double call
	public GetPDFDataByCommunityIdResponse fetchFromCache(Community community, String jsonString) {
		String redisKey = RedisKeyUtils.SOCIAL_INDICATOR_KEY + jsonString;

		if (Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
			logger.info("Fetching data from Redis for getSocialIndicator()");
			GetPDFDataByCommunityIdResponse cachedResponse = redisKeyUtils.getDataFromRedis(redisKey,
					GetPDFDataByCommunityIdResponse.class);
			if (Objects.nonNull(cachedResponse)) {
				return cachedResponse;
			}
		}

		if (!Constants.REDIS.equalsIgnoreCase(community.getCacheProvider()) && community.getFromCache()) {
			CommunityCacheData cacheData = communityCacheDataRepository.findByKeyAndKeyIdentifier(
					jsonString, MongoDBUtils.CLEAR_GET_SOCIAL_INDICATOR);
			if (cacheData != null) {
				logger.info("Fetching cache data from database for getSocialIndicator()");
				GetPDFDataByCommunityIdResponse response = new GetPDFDataByCommunityIdResponse();
				response.setGetPDFDataByCommunityIdData(cacheData.getResponseData());
				return response;
			}
		}

		return null;
	}
}