package com.dure.imonitor.cases.util;

import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.IndicatorQuestionLinking;
import com.dure.imonitor.cases.model.MasterIndicatorMapping;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cases.request.GetReportLineListDataRequest;
import com.dure.imonitor.cases.response.GetReportLineListDataResponse;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.request.GetIndicatorCountQuestionWiseRequest;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.repos.RegistrationDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationQuestionsRepository;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.repos.RoleSpecificContentRepository;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;
import com.dure.imonitor.user.service.impl.RoleAuthorityServiceImpl;
import com.dure.imonitor.user.service.impl.UserServiceImpl;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.sf.json.JSONArray;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

@Component
public class ReportLineListDataUtil {

    private static final Logger logger = LogManager.getLogger(ReportLineListDataUtil.class);
    @Autowired
    private RoleSpecificContentRepository roleSpecificContentRepository;
    @Autowired
    RegistrationDependentQuestionsRepository registrationDependentQuestionsRepository;
    @Autowired
    CommunityServiceImpl communityServiceImpl;
    @Autowired
    MongoTemplate mongoTemplate;
    @Autowired
    private RoleAuthorityServiceImpl roleAuthorityServiceImpl;
    @Autowired
    private RegistrationQuestionsRepository registrationQuestionsRepository;
    @Autowired
    private UserServiceImpl userServiceImpl;
    @Lazy
    @Autowired
    private PDFAsyncServiceImpl asyncImpl;
    @Autowired
    private CaseSetServiceUtil caseSetServiceUtil;

    Map<String, Set<Long>> indicatorWiseCases = new HashMap<>();
    List<MasterIndicatorMapping> activeIndicator = null;

    public List<GetReportLineListDataResponse> getReportLineListData(GetReportLineListDataRequest getReportLineListDataRequest, UserDTO userDTO) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            String jsonString = objectMapper.writeValueAsString(getReportLineListDataRequest);
            Query cacheQuery = new Query(Criteria.where("keyIdentifier").regex("getReportLineListDataRequest"))
                    .addCriteria(Criteria.where("key").is(jsonString));
            logger.error("Fetching Cache data from database getReportLineListDataRequest - CommunityCacheData");
            List<CommunityCacheData> retrievedData = mongoTemplate.find(cacheQuery, CommunityCacheData.class);

            if (getReportLineListDataRequest.getLoadAllData() && !retrievedData.isEmpty()) {
                logger.error("Fetching Cache data from database getReportLineListDataRequest");
                List<GetReportLineListDataResponse> response = new ArrayList<>();
                for (CommunityCacheData data : retrievedData) {
                    response.addAll(data.getGetReportLineListDataResponse());
                }
                return response;
            } else {
                initializeGlobalFiltersIfNeeded(getReportLineListDataRequest);

                if (isValidCommunityAndLanguage(getReportLineListDataRequest)) {
                    handleRoleSpecificFilters(getReportLineListDataRequest);
                    logger.info("Request Body {} ", getReportLineListDataRequest);
                    Set<Long> indicatorIds = new HashSet<>();
                    Set<Long> filteredUsers = getFilteredUsersIfApplicable(getReportLineListDataRequest);
                    TreeSet<CaseSetForService> caseList = getCaseList(getReportLineListDataRequest, filteredUsers,indicatorIds);
                    Map<Long, UserRegistrationInfo> userDetails = getUserDetails(caseList);

                    List<GetReportLineListDataResponse> response = buildResponse(getReportLineListDataRequest, caseList, userDetails,indicatorIds);
                    if (getReportLineListDataRequest.getLoadAllData()) {
                        asyncImpl.saveDataInCommunityCachingReportLineList(jsonString, response, "getReportLineListDataRequest");
                    }
                    return response;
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

    private void initializeGlobalFiltersIfNeeded(GetReportLineListDataRequest request) {
        if (request.getGlobalFilters() == null) {
            request.setGlobalFilters(new GlobalFilters());
        }

        if (request.getGlobalFilters().getUserRegistrationFilterData() == null) {
            request.getGlobalFilters().setUserRegistrationFilterData(new UserRegistrationQuestionOptionData());
        }
    }

    private boolean isValidCommunityAndLanguage(GetReportLineListDataRequest request) {
        return request.getCommunityId() != null && request.getLanguageId() != null;
    }

    private void handleRoleSpecificFilters(GetReportLineListDataRequest request) {
        if (request.getRoleId() != null && roleSpecificContentRepository.existsByCommunityIdAndRoleId(request.getCommunityId(), request.getRoleId())) {
            GlobalFilters globalFilters = roleAuthorityServiceImpl.setRoleSpecificFiltersData(request.getRoleId(), request.getCommunityId());

            if (request.getIsDefaultFilters()) {
                applyGlobalFilters(request, globalFilters);
            } else {
                applyNonDefaultFilters(request, globalFilters);
            }
        }
    }

    private void applyGlobalFilters(GetReportLineListDataRequest request, GlobalFilters globalFilters) {
        FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
        JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
        if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
            filterCriteriaBasedOnLocations = caseSetServiceUtil.setLocationBasedData(geoLocationFilterData, request.getCommunityId());
            request.getGlobalFilters().setLocationFilters(filterCriteriaBasedOnLocations != null ? filterCriteriaBasedOnLocations : null);
        }
        if (Objects.nonNull(globalFilters.getDateFilter())) {
            request.getGlobalFilters().setDateFilter(globalFilters.getDateFilter());
        }
        if (Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
            request.getGlobalFilters().setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
        }
    }

    private void applyNonDefaultFilters(GetReportLineListDataRequest request, GlobalFilters globalFilters) {
        if (!Objects.nonNull(request.getGlobalFilters().getLocationFilters())) {
            FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = null;
            JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
            if (Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size() > 0) {
                filterCriteriaBasedOnLocations = caseSetServiceUtil.setLocationBasedData(geoLocationFilterData, request.getCommunityId());
                request.getGlobalFilters().setLocationFilters(filterCriteriaBasedOnLocations != null ? filterCriteriaBasedOnLocations : null);
            }
        }
        if (!Objects.nonNull(request.getGlobalFilters().getDateFilter()) && Objects.nonNull(globalFilters.getDateFilter())) {
            request.getGlobalFilters().setDateFilter(globalFilters.getDateFilter());
        }
        if (Objects.nonNull(globalFilters.getUserRegistrationFilterData())) {
            request.getGlobalFilters().setUserRegistrationFilterData(globalFilters.getUserRegistrationFilterData());
        }
    }

    private Set<Long> getFilteredUsersIfApplicable(GetReportLineListDataRequest request) {
        Set<Long> filteredUsers = new HashSet<>();
        if (request.getGlobalFilters() != null && communityServiceImpl.nullCheckUserRegQuestions(request.getGlobalFilters().getUserRegistrationFilterData())) {
            Query filteredQuery = new Query();
            caseSetServiceUtil.createCriteria(request.getGlobalFilters().getUserRegistrationFilterData().getUserRegQuestionOptionData(), filteredQuery);
            filteredQuery.addCriteria(Criteria.where("communityId").is(request.getCommunityId()));
            filteredQuery.fields().include("userId");
            filteredUsers = new HashSet<>(mongoTemplate.findDistinct(filteredQuery, "userId", "userAggregatedData", Long.class));
        }
        return filteredUsers;
    }

    private TreeSet<CaseSetForService> getCaseList(GetReportLineListDataRequest request, Set<Long> filteredUsers, Set<Long> indicatorIds) {
        TreeSet<CaseSetForService> caseList = new TreeSet<>(Comparator.comparing(CaseSetForService::getCreatedDate).reversed().thenComparing(CaseSetForService::getId));
        IndicatorQuestionLinking indicatorQuestionLinking = mongoTemplate.findOne(new Query(Criteria.where("communityId").is(request.getCommunityId())), IndicatorQuestionLinking.class);

        if (indicatorQuestionLinking != null) {
            Query query = communityServiceImpl.guerywithFiltersforCase(createGetIndicatorCountQuestionWiseRequest(request), filteredUsers, new Query());
            query.addCriteria(communityServiceImpl.criteriaGetAllCasesforIndicator(createGetIndicatorCountQuestionWiseRequest(request), indicatorQuestionLinking));
            query.with(Sort.by(Sort.Direction.DESC, "createdDate"));
            query.fields().include("_id");
            if (request.getLimitToApply() && Objects.nonNull(request.getLimitFrom()) && Objects.nonNull(request.getLimitTo())) {
                query.skip(request.getLimitFrom());
                query.limit(request.getLimitTo() - request.getLimitFrom());
            }

            Set<Long> caseSetIds = new HashSet<>(mongoTemplate.findDistinct(query, "_id", "caseSetForService", Long.class));
            for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
                processIndicatorMap(caseSetIds, indicatorMap, indicatorWiseCases, caseList, indicatorIds);
            }
        }
        return caseList;
    }

    private GetIndicatorCountQuestionWiseRequest createGetIndicatorCountQuestionWiseRequest(GetReportLineListDataRequest request) {
        GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
        getIndicatorCountQuestionWiseRequest.setCommunityId(request.getCommunityId());
        getIndicatorCountQuestionWiseRequest.setDateFilter(request.getGlobalFilters() != null ? request.getGlobalFilters().getDateFilter() : null);
        getIndicatorCountQuestionWiseRequest.setLocationFilters(request.getGlobalFilters() != null ? request.getGlobalFilters().getLocationFilters() : null);
        if (request.getGlobalFilters() != null && request.getGlobalFilters().getDataSourceFilter() != null) {
            getIndicatorCountQuestionWiseRequest.setDataSourceFilter(request.getGlobalFilters().getDataSourceFilter());
        }
        if (request.getGlobalFilters() != null && request.getGlobalFilters().getServiceIds() != null) {
            getIndicatorCountQuestionWiseRequest.setServiceIds(request.getGlobalFilters().getServiceIds());
        }
        return getIndicatorCountQuestionWiseRequest;
    }

    private void processIndicatorMap(Set<Long> caseSetIds, IndicatorQuestionMapping indicatorMap, Map<String, Set<Long>> indicatorWiseCases, TreeSet<CaseSetForService> caseList, Set<Long> indicatorIds) {
        Query individualIndicatorQuery = new Query();
        Long indicatorId = indicatorMap.getIndicatorId();
        indicatorIds.add(indicatorId);
        List<CaseSetForService> caseSetForServiceList = new LinkedList<>();
        if (indicatorMap.getIndicatorQuestionList() != null && !indicatorMap.getIndicatorQuestionList().isEmpty()) {
            Criteria individualIndicatorCriteria = communityServiceImpl.getCriteriaBasedonIndicatorForCaseIds(indicatorMap);
            individualIndicatorQuery.addCriteria(Criteria.where("_id").in(caseSetIds))
                    .addCriteria(individualIndicatorCriteria);
            caseSetForServiceList = mongoTemplate.find(individualIndicatorQuery, CaseSetForService.class);
        }

        Set<Long> caseIdSet = caseSetForServiceList.stream().map(CaseSetForService::getId).collect(Collectors.toSet());
        if (indicatorWiseCases.containsKey(indicatorMap.getIndicatorName())) {
            caseIdSet.addAll(indicatorWiseCases.get(indicatorMap.getIndicatorName()));
        }
        indicatorWiseCases.put(indicatorMap.getIndicatorName(), caseIdSet);
        caseList.addAll(caseSetForServiceList);
    }

    private Map<Long, UserRegistrationInfo> getUserDetails(TreeSet<CaseSetForService> caseList) {
        Set<Long> userIds = caseList.stream().map(CaseSetForService::getUserId).collect(Collectors.toSet());
        List<UserRegistrationInfo> userRegistrationList = mongoTemplate.find(new Query(Criteria.where("userId").in(userIds)), UserRegistrationInfo.class);
        return userRegistrationList.stream().collect(Collectors.toMap(UserRegistrationInfo::getUserId, user -> user));
    }

    private List<GetReportLineListDataResponse> buildResponse(GetReportLineListDataRequest request, TreeSet<CaseSetForService> caseList, Map<Long, UserRegistrationInfo> userDetails, Set<Long> indicatorIds) {
        List<RegistrationDependentQuestions> depQuesList = registrationDependentQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrue(request.getCommunityId(), request.getLanguageId());
        List<RegistrationQuestions> registrationQuestionList = registrationQuestionsRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(request.getCommunityId(), request.getLanguageId());

        ConcurrentMap<Long, RegistrationQuestions> registrationQuestionMap = registrationQuestionList.stream()
                .collect(Collectors.toConcurrentMap(RegistrationQuestions::getQuestionId, registrationQuestions -> registrationQuestions));

        Map<Long, String> healthWorkerIdUsernameMap = getHealthWorkerIdUsernameMap(request.getCommunityId());

        List<GetReportLineListDataResponse> response = new ArrayList<>();
        Set<Long> breakOnRepeat = new HashSet<>();


        /*for (CaseSetForService currentCase : caseList) {
            if (!breakOnRepeat.contains(currentCase.getId())) {
                breakOnRepeat.add(currentCase.getId());

                List<String> tbIndicator= new ArrayList<String>();
                List<String> socialIndicator= new ArrayList<String>();
                List<String> indicators = getIndicatorsForCase(currentCase.getId(),caseList,indicatorIds,request);
                Map<String, List<String>> aaaqIndicatorMap = new HashMap<>();
                Map<String, List<String>> socialIndicatorMap = new HashMap<>();
                Map<String, String> cascadeIndicatorMap = new HashMap<>();
                buildAllIndicators(indicators, aaaqIndicatorMap,socialIndicatorMap, cascadeIndicatorMap,tbIndicator, socialIndicator);
                GetReportLineListDataResponse currentResponse = buildCurrentResponse(currentCase, indicators, aaaqIndicatorMap, socialIndicatorMap, cascadeIndicatorMap, userDetails, registrationQuestionMap, depQuesList, healthWorkerIdUsernameMap);
                response.add(currentResponse);
            }
        }*/
        return response;
    }

    private void buildAllIndicators(List<String> indicators, Map<String, List<String>> aaaqIndicatorMap, Map<String, List<String>> socialIndicatorMap, Map<String, String> cascadeIndicatorMap, List<String> tbIndicator, List<String> socialIndicator){
        for(String indicator:indicators) {
            for (MasterIndicatorMapping active : activeIndicator) {
                if (active.getIndicatorLabel().equals(indicator)) {
                    tbIndicator = active.getTBIndicator();
                    socialIndicator = active.getSocialIndicator();

                    aaaqIndicatorMap.put(indicator, socialIndicator);
                    socialIndicatorMap.put(indicator, tbIndicator);
                    cascadeIndicatorMap.put(indicator,active.getSttIndicators());
                }
            }
        }
    }

    private Map<Long, String> getHealthWorkerIdUsernameMap(String communityId) {
        List<User> healthWorkers = mongoTemplate.find(new Query(Criteria.where("communityId").is(communityId).and("userName").ne(null)), User.class);
        return healthWorkers.stream().collect(Collectors.toMap(User::getId, User::getUserName));
    }

    private List<String> getIndicatorsForCase(Long caseId, TreeSet<CaseSetForService> caseList, Set<Long> indicatorIds, GetReportLineListDataRequest request) {
        List<String> indicators = new ArrayList<>();
        for(CaseSetForService currentCase : caseList) {
            for (String indicator : indicatorWiseCases.keySet()) {
                if (indicatorWiseCases.get(indicator).contains(currentCase.getId())) {
                    indicators.add(indicator);
                }
            }
        }
        Query activatedCommunities= new Query(Criteria.where("_id").in(indicatorIds).and("activatedCommunityId").in(request.getCommunityId()));
        activeIndicator = mongoTemplate.find(activatedCommunities,MasterIndicatorMapping.class);
        return indicators;
    }



    /*private GetReportLineListDataResponse buildCurrentResponse(CaseSetForService currentCase, List<String> indicators, Map<String, List<String>> aaaqIndicatorMap, Map<String, List<String>> socialIndicatorMap, Map<String, String> cascadeIndicatorMap, Map<Long, UserRegistrationInfo> userDetails, ConcurrentMap<Long, RegistrationQuestions> registrationQuestionMap, List<RegistrationDependentQuestions> depQuesList, Map<Long, String> healthWorkerIdUsernameMap) {
        UserRegistrationInfo userRegistrationInfo = currentCase.getUserId() != null ? userDetails.get(currentCase.getUserId()) : new UserRegistrationInfo();
        CaseStatus status = currentCase.getCaseStatus();

        GetReportLineListDataResponse response = new GetReportLineListDataResponse(
                currentCase.getId(),
                currentCase.getUserId(),
                currentCase.getHealthWorkerUsername(),
                currentCase.getHealthWorkerId(),
                currentCase.getCreatedDate(),
                status != null ? status.getStatus() : null,
                status != null && "Validated".equalsIgnoreCase(status.getStatus()) ? currentCase.getLastModifiedDate() : null,
                status != null && "Resolved".equalsIgnoreCase(status.getStatus()) ? currentCase.getLastModifiedDate() : null,
                currentCase.getServiceName(),
                indicators,
                aaaqIndicatorMap.get(indicators.get(0)),
                socialIndicatorMap.get(indicators.get(0)),
                cascadeIndicatorMap.toString(),
                (long) indicators.size(),
                currentCase.getNearmeCaseIdDetails() != null ? currentCase.getNearmeCaseIdDetails().getName() : null,
                currentCase.getCommunicationDetails() != null ? currentCase.getCommunicationDetails().getChannel() : null,
                userRegistrationInfo.getRegistrationInfoList() != null ? userServiceImpl.sortingResponsesList(userRegistrationInfo.getRegistrationInfoList(), registrationQuestionMap, depQuesList) : null,
                currentCase.getLocationDetails(),
                currentCase.getUserRegLocationDetails()
        );

        response.setHealthWorkerUsername(healthWorkerIdUsernameMap.get(currentCase.getHealthWorkerId()));
        return response;
    }*/
  }
