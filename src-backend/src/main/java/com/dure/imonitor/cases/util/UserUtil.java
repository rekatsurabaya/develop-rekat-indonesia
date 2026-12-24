package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.constants.UserConstants;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.request.DownloadPdfReportByUserIdRequest;
import com.dure.imonitor.cases.request.GetCaseListForServiceWithGlobalFiltersRequest;
import com.dure.imonitor.cases.request.GetCasesInfoByUserRegistrationRequest;
import com.dure.imonitor.cases.request.GetReportLineListDataRequest;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.getinvolved.repos.RegistrationQuestionsRepository;
import com.dure.imonitor.nearme.service.pojo.CaseServiceDetails;
import com.dure.imonitor.record.GlobalFilterRecord;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserRegistrationData;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.service.impl.UserServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
public class UserUtil {
    private final CommunityServiceImpl communityServiceImpl;
    private final CriteriaUtil criteriaUtil;
    private final MongoTemplate mongoTemplate;
    private final UserRegistrationInfoRepository userRegistrationInfoRepository;
    private final UserRepository userRepository;
    private final UserServiceImpl userServiceImpl;
    private final RegistrationQuestionsRepository registrationQuestionsRepository;

    /**
     * Gets the filtered users based on the given request and query.
     *
     * @param getReportLineListDataRequest the request containing the global filters
     * @param filteredQuery                the query to filter the users
     * @return the set of filtered users
     */
    public Set<Long> getFilteredUsers(GetReportLineListDataRequest getReportLineListDataRequest, Query filteredQuery) {
        Set<Long> filteredUsers = new HashSet<>();
        if (hasGlobalFilters(getReportLineListDataRequest)) {
            criteriaUtil.createCriteria(
                    getReportLineListDataRequest.getGlobalFilters().getUserRegistrationFilterData().getUserRegQuestionOptionData(),
                    filteredQuery
            );
            filteredQuery.addCriteria(Criteria.where("communityId").is(getReportLineListDataRequest.getCommunityId()));
            filteredQuery.fields().include(UserConstants.USER_ID);
            filteredUsers = new HashSet<>(mongoTemplate.findDistinct(filteredQuery, UserConstants.USER_ID, "userAggregatedData", Long.class));
        }
        return filteredUsers;
    }

    /**
     * Checks if the given request has global filters and if the user registration questions are not null.
     *
     * @param request the request containing the global filters
     * @return true if the global filters are not null and the user registration questions are not null, false otherwise
     */
    private boolean hasGlobalFilters(GetReportLineListDataRequest request) {
        return request.getGlobalFilters() != null &&
                communityServiceImpl.nullCheckUserRegQuestions(request.getGlobalFilters().getUserRegistrationFilterData());
    }

    /**
     * Retrieves a set of user IDs based on the provided request, global filter, and query.
     *
     * @param getCaseListForServiceWithGlobalFiltersRequest the request containing global filters
     * @param setGlobalFilter the global filter record
     * @param query the query to filter the users
     * @param userIds the set of user IDs to be populated
     * @return the set of filtered user IDs
     */
    public Set<Long> getUserIds(GetCaseListForServiceWithGlobalFiltersRequest getCaseListForServiceWithGlobalFiltersRequest, GlobalFilterRecord setGlobalFilter, Query query, Set<Long> userIds) {
        if (getCaseListForServiceWithGlobalFiltersRequest != null
                && null != getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters()
                && UserRegistrationQuestionsUtil
                .nullCheckUserRegistrationQuestions
                        (getCaseListForServiceWithGlobalFiltersRequest
                                .getGlobalFilters().getUserRegistrationFilterData())) {
            criteriaUtil.createCriteria(getCaseListForServiceWithGlobalFiltersRequest.getGlobalFilters().getUserRegistrationFilterData().getUserRegQuestionOptionData(), query);
            query.addCriteria(
                    Criteria.where("communityId").is(getCaseListForServiceWithGlobalFiltersRequest.getCommunityId()));
            if (setGlobalFilter.existingFilteredUser() != null && !setGlobalFilter.existingFilteredUser().isEmpty()) {
                query.addCriteria(
                        Criteria.where(UserConstants.USER_ID).in(setGlobalFilter.existingFilteredUser()));

            }
            query.fields().include(UserConstants.USER_ID);
            userIds = mongoTemplate.find(query,
                    UserAggregatedData.class).stream().map(UserAggregatedData :: getUserId).collect(Collectors.toSet());
        }
        return userIds;
    }

    public List<CaseServiceDetails> getUserRegistrationData(List<CaseSetForService> caseSetForServiceList,
                                                            GetCasesInfoByUserRegistrationRequest getCasesInfoByUserRegistrationRequest) {
        List<CaseServiceDetails> caseServiceDetailsList = new ArrayList<>();
        Set<Long> uniqueServiceIdCount = new HashSet<>();
        int count = 0;

        for (CaseSetForService userCases : caseSetForServiceList) {
            if (isValidUser(userCases)) {
                UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByUserIdAndUserTypeIn(userCases.getUserId(), getCasesInfoByUserRegistrationRequest.getRoleType());
                if (isValidRegistrationInfo(userRegistrationInfo)) {
                    processRegistrationInfo(caseServiceDetailsList, uniqueServiceIdCount, userCases, userRegistrationInfo, getCasesInfoByUserRegistrationRequest, count);
                }
            }
        }
        return caseServiceDetailsList;
    }

    private boolean isValidUser(CaseSetForService userCases) {
        return userCases.getUserId() != null && userCases.getUserId() != 0L;
    }

    private boolean isValidRegistrationInfo(UserRegistrationInfo userRegistrationInfo) {
        return userRegistrationInfo != null
                && userRegistrationInfo.getRegistrationInfoList() != null
                && !userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo().isEmpty();
    }

    private void processRegistrationInfo(List<CaseServiceDetails> caseServiceDetailsList, Set<Long> uniqueServiceIdCount, CaseSetForService userCases, UserRegistrationInfo userRegistrationInfo, GetCasesInfoByUserRegistrationRequest getCasesInfoByUserRegistrationRequest, int count) {
        for (RegistrationInfo registrationInfo : userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo()) {
            if (isValidUserRegistrationQuestions(getCasesInfoByUserRegistrationRequest)) {
                for (var map : getCasesInfoByUserRegistrationRequest.getUserRegistrationQuestions()) {
                    for (Map.Entry<Long, String> entry : map.entrySet()) {
                        if (entry.getKey().equals(Long.valueOf(registrationInfo.getQuestionId()))) {
                            processUserOptionMap(caseServiceDetailsList, uniqueServiceIdCount, userCases, registrationInfo, entry, count);
                        }
                    }
                }
            }
        }
    }

    private boolean isValidUserRegistrationQuestions(GetCasesInfoByUserRegistrationRequest getCasesInfoByUserRegistrationRequest) {
        return getCasesInfoByUserRegistrationRequest.getUserRegistrationQuestions() != null
                && !getCasesInfoByUserRegistrationRequest.getUserRegistrationQuestions().isEmpty();
    }

    private void processUserOptionMap(List<CaseServiceDetails> caseServiceDetailsList, Set<Long> uniqueServiceIdCount, CaseSetForService userCases, RegistrationInfo registrationInfo, Map.Entry<Long, String> entry, int count) {
        for (Map.Entry<Integer, String> userOptionMap : registrationInfo.getOptionMap().entrySet()) {
            if (entry.getValue().equalsIgnoreCase(String.valueOf(userOptionMap.getKey()))) {
                processResponses(caseServiceDetailsList, uniqueServiceIdCount, userCases, registrationInfo, userOptionMap, count);
            }
        }
    }

    private void processResponses(List<CaseServiceDetails> caseServiceDetailsList, Set<Long> uniqueServiceIdCount, CaseSetForService userCases, RegistrationInfo registrationInfo, Map.Entry<Integer, String> userOptionMap, int count) {
        for (String response : registrationInfo.getResponse()) {
            if (userOptionMap.getKey().equals(Integer.valueOf(response))) {
                updateCaseServiceDetails(caseServiceDetailsList, uniqueServiceIdCount, userCases, count);
            }
        }
    }

    private void updateCaseServiceDetails(List<CaseServiceDetails> caseServiceDetailsList, Set<Long> uniqueServiceIdCount, CaseSetForService userCases, int count) {
        int countOfService;
        List<Long> userIds = new ArrayList<>();
        if (uniqueServiceIdCount.contains(userCases.getServiceId())) {
            countOfService = caseServiceDetailsList.get(caseServiceDetailsList.size() - 1).getCount() + 1;
            caseServiceDetailsList.get(caseServiceDetailsList.size() - 1).setCount(countOfService);
            userIds.add(userCases.getUserId());
            caseServiceDetailsList.get(caseServiceDetailsList.size() - 1).setUserIds(userIds);
        } else {
            countOfService = ++count;
            uniqueServiceIdCount.add(userCases.getServiceId());
            CaseServiceDetails caseServiceDetails = new CaseServiceDetails();
            caseServiceDetails.setId(userCases.getServiceId());
            caseServiceDetails.setServiceName(userCases.getServiceName());
            caseServiceDetails.setCount(countOfService);
            userIds.add(userCases.getUserId());
            caseServiceDetails.setUserIds(userIds);
            caseServiceDetailsList.add(caseServiceDetails);
        }
    }

    public User saveUpdatedUserData(User user, LocationDetails locationDetails) {
        User updateUserData = userRepository.findById(user.getId()).orElse(new User());
        LocationDetails locationDetailsData = new LocationDetails();
        locationDetailsData.setCountry(locationDetails.getCountry() != null ? locationDetails.getCountry() : null);
        locationDetailsData.setProvince(locationDetails.getProvince() != null ? locationDetails.getProvince() : null);
        locationDetailsData.setDistrict(locationDetails.getDistrict() != null ? locationDetails.getDistrict() : null);
        updateUserData.setLocationDetails(locationDetails);
        userServiceImpl.save(updateUserData);
        return updateUserData;
    }

    public List<UserRegistrationData> getUserRegistrationData(DownloadPdfReportByUserIdRequest downloadPdfReportByUserIdRequest, UserRegistrationInfo userRegInfo, List<UserRegistrationData> userRegDataList) {
        if (userRegInfo != null) {
            userRegDataList = new ArrayList<>();
            if (userRegInfo.getRegistrationInfoList() != null) {
                if (userRegInfo.getRegistrationInfoList().getRegistrationInfo() != null && userRegInfo.getRegistrationInfoList().getRegistrationInfo().size() > 0)
                    for (RegistrationInfo regInfo : userRegInfo.getRegistrationInfoList().getRegistrationInfo()) {
                        UserRegistrationData userRegData = new UserRegistrationData();
                        List<String> responseList = new ArrayList<>();
                        userRegData.setQuestion(registrationQuestionsRepository.findByCommunityIdAndQuestionIdAndLanguageId(downloadPdfReportByUserIdRequest.getCommunityId(), Long.valueOf(String.valueOf(regInfo.getQuestionId())), downloadPdfReportByUserIdRequest.getLanguageId() != null ? Long.valueOf(String.valueOf(downloadPdfReportByUserIdRequest.getLanguageId())) : 1l).getQuestion());
                        if (regInfo.getQuestionType() != null) {
                            if (regInfo.getQuestionType().equalsIgnoreCase("radio") || regInfo.getQuestionType().equalsIgnoreCase("checkbox") || regInfo.getQuestionType().equalsIgnoreCase("dropdown")) {
                                for (int i = 0; i < regInfo.getResponse().size(); i++)
                                    responseList.add(regInfo.getOptionMap().get(Integer.valueOf(String.valueOf(regInfo.getResponse().get(i)))));
                                userRegData.setResponse(responseList);
                            } else if (regInfo.getQuestionType().equalsIgnoreCase("text")) {
                                responseList.add(regInfo.getResponse().get(0));
                                userRegData.setResponse(responseList);
                            }
                        } else if (regInfo.getOptionMap() != null && regInfo.getOptionMap().size() > 0) {
                            for (int i = 0; i < regInfo.getResponse().size(); i++)
                                responseList.add(regInfo.getOptionMap().get(Integer.valueOf(String.valueOf(regInfo.getResponse().get(i)))));
                            userRegData.setResponse(responseList);
                        } else {
                            responseList.add(regInfo.getResponse().get(0) != null ? regInfo.getResponse().get(0) : "");
                            userRegData.setResponse(responseList);
                        }
                        userRegDataList.add(userRegData);
                    }

            }

        }
        return userRegDataList;
    }
}