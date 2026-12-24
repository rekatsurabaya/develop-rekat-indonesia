package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnRegistration;
import com.dure.imonitor.cases.request.GetCaseListForServiceRequest;
import com.dure.imonitor.cases.response.CaseListDetailsForService;
import com.dure.imonitor.cases.response.GetCaseListForInboxResponse;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.community.pojo.ServiceInfoFilter;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.response.DependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationDependentQuestionsResponse;
import com.dure.imonitor.master.model.MasterChannelType;
import com.dure.imonitor.master.model.MasterCountryCommunitywise;
import com.dure.imonitor.master.model.MasterDistrictCommunitywise;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.master.repos.MasterChannelTypeRepository;
import com.dure.imonitor.master.repos.MasterCountryCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterDistrictCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterProvinceCommunitywiseRepository;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserQuestionLinking;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.UserRegQuestionOptionData;
import com.dure.imonitor.user.repos.UserIndicatorQuestionLinkingRepository;
import com.dure.imonitor.user.repos.UserQuestionLinkingRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class CaseSetServiceUtil {

    private static final Logger logger = LogManager.getLogger(CaseSetServiceUtil.class);
    @Autowired
    private MasterProvinceCommunitywiseRepository masterProvinceCommunitywiseRepository;
    @Autowired
    private MasterCountryCommunitywiseRepository masterCountryCommunitywiseRepository;
    @Autowired
    private MasterDistrictCommunitywiseRepository masterDistrictCommunitywiseRepository;

    @Autowired
    private MasterChannelTypeRepository masterChannelTypeRepository;
    @Autowired
    private UserQuestionLinkingRepository userQuestionLinkingRepository;
    @Autowired
    UserRegistrationInfoRepository userRegistrationInfoRepository;

    @Autowired
    MasterServiceRepository masterServiceRepository;
    @Autowired
    UserRepository userRepository;

    @Autowired
    CaseSetServiceRepository caseSetServiceRepository;

    @Autowired
    UserIndicatorQuestionLinkingRepository userIndicatorQuestionLinkingRepository;

    public FilterCriteriaBasedOnLocations setLocationBasedData(JSONArray geoLocationFilterData, String communityId) {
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
                                    provinceData.add(!masterProvinceCommunitywise.getProvincealiasname().get(m).equals("")
                                            ?masterProvinceCommunitywise.getProvincealiasname().getString(m):masterProvinceCommunitywise.getProvincename());
                                }
                            }
                            else {
                                provinceData.add(provinceDataKeys);
                            }
                            //provinceData.add(provinceDataKeys);
                            JSONArray districtArray = provinceObject.getJSONArray(provinceDataKeys);
                            for (int k = 0; k < districtArray.size(); k++) {
                                MasterDistrictCommunitywise masterDistrictCommunitywise = masterDistrictCommunitywiseRepository.findByCommunityIdAndDistrictnameAndProvinceid(communityId,districtArray.getString(k),masterProvinceCommunitywise.getProvinceid());
                                if(masterDistrictCommunitywise != null && masterDistrictCommunitywise.getDistrictaliasname() != null && masterDistrictCommunitywise.getDistrictaliasname().size()>0) {
                                    for(int n=0;n<masterDistrictCommunitywise.getDistrictaliasname().size();n++) {
                                        districtData.add(!masterDistrictCommunitywise.getDistrictaliasname().get(n).equals("")
                                                ?masterDistrictCommunitywise.getDistrictaliasname().getString(n):masterDistrictCommunitywise.getDistrictname());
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

    public void createCriteria(List<UserRegQuestionOptionData> listRegQuestionsList, Query query) {
        Criteria criteria = new Criteria();
        List<Criteria> mainCriteria = new ArrayList<>();
        for (UserRegQuestionOptionData questionIndicator : listRegQuestionsList) {
            innerCriteria(mainCriteria, questionIndicator);

        }
        criteria.andOperator(mainCriteria.toArray(new Criteria[mainCriteria.size()]));

        query.addCriteria(criteria);
    }
    private void innerCriteria(List<Criteria> mainCriteria, UserRegQuestionOptionData questionIndicator) {
        if(null!=questionIndicator.getOptionMap() && !questionIndicator.getOptionMap().isEmpty())
        {
            mainCriteria.add(Criteria.where("userRegistrationQuestionList")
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
                            Criteria.where("userRegistrationQuestionList").elemMatch(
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

    public int processDependentQuestionsforServiceQues(List<DependentQuestionsResponse> dependentQuestionsList,
                                                        Map<String, Long> column, LinkedList<String> columnName, Row rowhead, int count,
                                                        Set<String> subCountyProcessed) {
        if (dependentQuestionsList != null) {
            for (DependentQuestionsResponse dependentQuestion : dependentQuestionsList) {
                if (dependentQuestion.getIsActive() != null && dependentQuestion.getIsActive()) {
                    String servicedependentQuestionName = dependentQuestion.getQuestion();
                    if (servicedependentQuestionName == null) {
                        continue;
                    }
                    servicedependentQuestionName = servicedependentQuestionName.trim();

                    // "SUB-COUNTY" is added only once per parent question
                    if (!"SUB-COUNTY NAME".equalsIgnoreCase(servicedependentQuestionName)
                            || !subCountyProcessed.contains(servicedependentQuestionName)) {
                        count++;
                        columnName.add(
                                String.valueOf(dependentQuestion.getQuestionId()) + "_" + servicedependentQuestionName);
                        column.put(dependentQuestion.getQuestionId() + "_" + servicedependentQuestionName,
                                (long) count);
                        rowhead.createCell(count).setCellValue(servicedependentQuestionName);
                        if ("SUB-COUNTY NAME".equalsIgnoreCase(servicedependentQuestionName)) {
                            subCountyProcessed.add(servicedependentQuestionName);
                        }
                        // Recursively process sub-dependent questions
                        count = processDependentQuestionsforServiceQues(dependentQuestion.getDependentQuestionsList(),
                                column, columnName, rowhead, count, subCountyProcessed);
                    }
                }
            }
        }
        return count;
    }

    public int processDependentQuestionsforRegistrationQues(RegistrationDependentQuestionsResponse dependentQuestion,
                                                            int depth, Map<String, Long> column, LinkedList<String> columnName, Row rowhead, int count) {
        if (dependentQuestion.getIsActive() != null && dependentQuestion.getIsActive()) {
            String dependentQuestionName = dependentQuestion.getName().trim();

            // Process only if its not "SUB-COUNTY NAME" or if it is, and not been processed yet for the current parent question
            if (!"SUB-COUNTY NAME".equals(dependentQuestionName) || ("SUB-COUNTY NAME".equals(dependentQuestionName) && !column.containsKey(dependentQuestionName))) {
                count++;
                columnName.add(dependentQuestionName);
                column.put(dependentQuestionName, (long) count);
                rowhead.createCell(count).setCellValue(dependentQuestionName);
            }
            // Process dependent questions of this dependent question
            for (RegistrationDependentQuestionsResponse subDependentQuestion : dependentQuestion.getDependentQuestionsList()) {
                count = processDependentQuestionsforRegistrationQues(subDependentQuestion, depth + 1, column, columnName, rowhead, count);
            }
        }
        return count;
    }

    public boolean nullCheckUserRegistrationQuestions(UserRegistrationQuestionOptionData userRegistrationFilterData) {
        return null != userRegistrationFilterData && null != userRegistrationFilterData.getUserRegQuestionOptionData() && !userRegistrationFilterData.getUserRegQuestionOptionData().isEmpty();
    }
    public List<CaseSetForService> filteredCaseSetListByLocations(String communityId,
                                                                   FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations, List<CaseSetForService> caseList) {

        List<CaseSetForService> caseSetList = new ArrayList<CaseSetForService>();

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



    public List<CaseSetForService> filteredCaseSetList(GetCaseListForServiceRequest getCaseListForServiceRequest,
                                                        List<CaseSetForService> caseSetList) {

        Set<Long> userIds = new HashSet<Long>();

        caseSetList.stream().forEach(i -> userIds.add(i.getUserId()));

        Set<Long> filteredUserSet = filterUsersByRegistrationInfo(getCaseListForServiceRequest.getFilterList(), userIds,
                getCaseListForServiceRequest.getCommunityId());

        List<CaseSetForService> removableUserList = new ArrayList<CaseSetForService>();
        for (CaseSetForService caseSetForService : caseSetList) {

            if (!filteredUserSet.contains(caseSetForService.getUserId()))
                removableUserList.add(caseSetForService);
        }
        caseSetList.removeAll(removableUserList);

        return caseSetList;
    }

    public Set<Long> filterUsersByRegistrationInfo(List<FilterCriteriaBasedOnRegistration> filterList,
                                                    Set<Long> userIds, String communityId) {

        Map<Integer, Map<Object, Set<Long>>> filteredQuestionsAndUserList = new HashMap<Integer, Map<Object, Set<Long>>>();

        Set<Long> filteredUserList = new HashSet<Long>();

        List<UserRegistrationInfo> registrationInfoList = userRegistrationInfoRepository
                .findByCommunityIdAndUserIdIn(communityId, userIds);

        filteredQuestionsAndUserList = filterQuestionsOptionsAndUsers(registrationInfoList);
        filteredUserList = userListBasedOnFilters(filterList, filteredQuestionsAndUserList);

        return filteredUserList;
    }

    private Set<Long> userListBasedOnFilters(List<FilterCriteriaBasedOnRegistration> filterList,
                                             Map<Integer, Map<Object, Set<Long>>> filteredQuestionsAndUserList) {

        Set<Long> distinctUsers = new HashSet<Long>();

        Set<Long> optionWiseUsers = new HashSet<Long>();

        Boolean firstTime = true;
        for (FilterCriteriaBasedOnRegistration filterCriteriaBasedOnRegistration : filterList) {

            Map<Object, Set<Long>> optionsAndUserList = new HashMap<Object, Set<Long>>();

            optionWiseUsers = new HashSet<Long>();

            if (filteredQuestionsAndUserList.containsKey(filterCriteriaBasedOnRegistration.getQuestionId()))
                optionsAndUserList = filteredQuestionsAndUserList
                        .get(filterCriteriaBasedOnRegistration.getQuestionId());

            if (filterCriteriaBasedOnRegistration.getOptions() != null
                    && filterCriteriaBasedOnRegistration.getOptions().size() > 0) {

                for (Integer i : filterCriteriaBasedOnRegistration.getOptions()) {

                    if (optionsAndUserList.containsKey(i))
                        optionWiseUsers = optionsAndUserList.get(i);
                }
            } else if (filterCriteriaBasedOnRegistration.getResponseOptions() != null
                    && filterCriteriaBasedOnRegistration.getResponseOptions().size() > 0) {
                for (Object obj : filterCriteriaBasedOnRegistration.getResponseOptions()) {
                    if (optionsAndUserList.containsKey(obj))
                        optionWiseUsers = optionsAndUserList.get(obj);
                }
            }

            if (!firstTime && distinctUsers != null && distinctUsers.size() > 0) {
                Set<Long> tempSet = distinctUsers;
                distinctUsers = new HashSet<Long>();
                for (Long l : optionWiseUsers)
                    if (tempSet.contains(l))
                        distinctUsers.add(l);
            } else if (firstTime)
                distinctUsers.addAll(optionWiseUsers);

            firstTime = false;
        }

        return distinctUsers;
    }
    private Map<Integer, Map<Object, Set<Long>>> filterQuestionsOptionsAndUsers(
            List<UserRegistrationInfo> registrationInfoList) {

        Map<Integer, Map<Object, Set<Long>>> questionOptions = new LinkedHashMap<>();

        for (UserRegistrationInfo userRegistrationInfo : registrationInfoList) {

            if (userRegistrationInfo.getRegistrationInfoList() != null
                    && userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo() != null
                    && userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo().size() > 0) {

                for (RegistrationInfo registrationInfo : userRegistrationInfo.getRegistrationInfoList()
                        .getRegistrationInfo()) {

                    questionOptions = questionOptionHirerachy(questionOptions, userRegistrationInfo, registrationInfo);

                }
            }
        }

        return questionOptions;
    }

    private Map<Integer, Map<Object, Set<Long>>> questionOptionHirerachy(
            Map<Integer, Map<Object, Set<Long>>> questionOptions, UserRegistrationInfo userRegistrationInfo,
            RegistrationInfo registrationInfo) {

        Set<Long> responseUserList = new HashSet<Long>();
        Map<Object, Set<Long>> usersListBasedOnOptions = new HashMap<Object, Set<Long>>();

        if (questionOptions.containsKey(registrationInfo.getQuestionId()))
            usersListBasedOnOptions = questionOptions.get(registrationInfo.getQuestionId());
        else
            usersListBasedOnOptions = new LinkedHashMap<Object, Set<Long>>();

        for (Integer i = 0; i < registrationInfo.getResponse().size(); i++) {

            responseUserList = new HashSet<Long>();

            if (registrationInfo.getQuestionType() != null
                    && "text".equalsIgnoreCase(registrationInfo.getQuestionType())) {

                if (usersListBasedOnOptions.containsKey(registrationInfo.getResponse().get(i)))
                    responseUserList = usersListBasedOnOptions.get(registrationInfo.getResponse().get(i));

                responseUserList.add(userRegistrationInfo.getUserId());
                usersListBasedOnOptions.put(registrationInfo.getResponse().get(i), responseUserList);
            } else {
                boolean condition = registrationInfo.getResponse().get(i).length() < 3 && isInteger(registrationInfo.getResponse().get(i));
                if (condition) {

                    if (usersListBasedOnOptions
                            .containsKey(Integer.valueOf(registrationInfo.getResponse().get(i))))
                        responseUserList = usersListBasedOnOptions
                                .get(Integer.valueOf(registrationInfo.getResponse().get(i)));

                    responseUserList.add(userRegistrationInfo.getUserId());
                    usersListBasedOnOptions.put(Integer.valueOf(registrationInfo.getResponse().get(i)),
                            responseUserList);
                }

            }
        }
        questionOptions.put(registrationInfo.getQuestionId(), usersListBasedOnOptions);

        if (registrationInfo.getDependentQuestionsList() != null
                && registrationInfo.getDependentQuestionsList().size() > 0) {

            for (RegistrationInfo ChildRegistrationInfo : registrationInfo.getDependentQuestionsList()) {
                questionOptions = questionOptionHirerachy(questionOptions, userRegistrationInfo, ChildRegistrationInfo);
            }
        }

        return questionOptions;
    }

    private static boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return false;
        } catch (NullPointerException e) {
            return false;
        }
        return true;
    }

    public GetCaseListForInboxResponse sortingCasesBasedOnStatus(List<CaseSetForService> caseSetList,
                                                                  GetCaseListForServiceRequest getCaseListForServiceRequest, List<CaseSetForService> caseSetListForCount, List<CaseSetForService> tempListForCount, Map<Long, String> serviceNameMapping) {
        GetCaseListForInboxResponse getCaseListForInboxResponse = new GetCaseListForInboxResponse();

        if(getCaseListForServiceRequest.getLoadAllData()) {
            getCaseListForInboxResponse = loadAllData(caseSetList,getCaseListForServiceRequest,serviceNameMapping);
        }
        else {
            getCaseListForInboxResponse = loadSpecificData(caseSetList,getCaseListForServiceRequest,caseSetListForCount,tempListForCount,serviceNameMapping);
        }
        return getCaseListForInboxResponse;

    }

    public List<CaseSetForService> filteredCaseSetListBasedOnNetworkFlag(
            GetCaseListForServiceRequest getCaseListForServiceRequest, List<CaseSetForService> caseSetList) {

        Set<Long> userIds = new HashSet<Long>();
        Set<Long> networkFlagUserIds = new HashSet<Long>();
        String responseUser = "";
        String cfmUser = "";

        User loginUser = userRepository.findByIdAndCommunityIdAndIsActiveTrue(getCaseListForServiceRequest.getUserId(),
                getCaseListForServiceRequest.getCommunityId());

        if (loginUser != null) {
            UserRegistrationInfo loginUserRegistrationInfo = userRegistrationInfoRepository
                    .findByUserIdAndCommunityId(loginUser.getId(), getCaseListForServiceRequest.getCommunityId());
            if (loginUserRegistrationInfo.getRegistrationInfoList() != null
                    && loginUserRegistrationInfo.getRegistrationInfoList().getRegistrationInfo().size() > 0) {
                for (RegistrationInfo registrationInfo : loginUserRegistrationInfo.getRegistrationInfoList()
                        .getRegistrationInfo()) {
                    if (userQuestionLinkingRepository
                            .existsByQuestionId(Long.valueOf(String.valueOf(registrationInfo.getQuestionId())))) {
                        Map<Integer, String> optionMap = registrationInfo.getOptionMap();
                        for (Map.Entry<Integer, String> set : optionMap.entrySet()) {
                            for (int b = 0; b < registrationInfo.getResponse().size(); b++) {
                                if (set.getKey().equals(
                                        Integer.valueOf(String.valueOf(registrationInfo.getResponse().get(b))))) {
                                    responseUser = set.getValue();
                                }
                            }
                        }
                    }
                }
            }
        }

        UserQuestionLinking userQuestionLinking = userQuestionLinkingRepository.findById(1l).get();

        List<UserRegistrationInfo> userRegistrationInfo = userRegistrationInfoRepository
                .findByCommunityIdAndRegistrationInfoList_LanguageId(getCaseListForServiceRequest.getCommunityId(),
                        getCaseListForServiceRequest.getSelectedLanguage());

        List<UserRegistrationInfo> networkUserRegistrationInfo = new ArrayList<UserRegistrationInfo>();

        if (userRegistrationInfo != null && userRegistrationInfo.size() > 0) {
            for (UserRegistrationInfo userReg : userRegistrationInfo) {
                if (userReg.getRegistrationInfoList().getRegistrationInfo() != null
                        && userReg.getRegistrationInfoList().getRegistrationInfo().size() > 0) {
                    for (RegistrationInfo regInfo : userReg.getRegistrationInfoList().getRegistrationInfo()) {
                        boolean condition = regInfo.getQuestionId()
                                .equals(Integer.valueOf(String.valueOf(userQuestionLinking.getQuestionId()))) && !userReg.getUserId().equals(getCaseListForServiceRequest.getUserId());
                        if (condition) {
                            networkFlagUserIds.add(userReg.getUserId());
                            networkUserRegistrationInfo.add(userReg);
                        }
                    }
                }
            }
        }

        for (CaseSetForService caseService : caseSetList) {
            boolean condition1 = networkFlagUserIds.contains(caseService.getUserId()) && networkUserRegistrationInfo != null && networkUserRegistrationInfo.size() > 0;
            if (condition1) {
                for (UserRegistrationInfo aNetworkUserRegistrationInfo : networkUserRegistrationInfo) {
                    for (RegistrationInfo registrationInfo : aNetworkUserRegistrationInfo
                            .getRegistrationInfoList().getRegistrationInfo()) {
                        if (userQuestionLinkingRepository.existsByQuestionId(
                                Long.valueOf(String.valueOf(registrationInfo.getQuestionId())))) {
                            Map<Integer, String> optionMap = registrationInfo.getOptionMap();
                            for (Map.Entry<Integer, String> set : optionMap.entrySet()) {
                                for (int b = 0; b < registrationInfo.getResponse().size(); b++) {
                                    if (set.getKey().equals(Integer
                                            .valueOf(String.valueOf(registrationInfo.getResponse().get(b))))) {
                                        cfmUser = set.getValue();
                                        boolean condition2 = responseUser.equalsIgnoreCase(cfmUser) && (!caseService.getUserId()
                                                .equals(getCaseListForServiceRequest.getUserId()))
                                                && (aNetworkUserRegistrationInfo.getUserId()
                                                .equals(caseService.getUserId()));
                                        if (condition2)
                                            userIds.add(caseService.getUserId());
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        List<CaseSetForService> responseCasesList = new ArrayList<CaseSetForService>();

        for (CaseSetForService caseSetForService : caseSetList) {
            if (userIds.contains(caseSetForService.getUserId()))
                responseCasesList.add(caseSetForService);
        }

        return responseCasesList;
    }
    private GetCaseListForInboxResponse loadAllData(List<CaseSetForService> caseSetList,
                                                    GetCaseListForServiceRequest getCaseListForServiceRequest,Map<Long, String> serviceNameMapping) {
        GetCaseListForInboxResponse getCaseListForInboxResponse = new GetCaseListForInboxResponse();
        Map<String, List<CaseListDetailsForService>> caseStatusMap = new HashMap<String, List<CaseListDetailsForService>>();
        List<CaseListDetailsForService> caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();
        Map<Long, Map<String, List<CaseListDetailsForService>>> serviceCaseMap = new HashMap<Long, Map<String, List<CaseListDetailsForService>>>();



        for (CaseSetForService caseSet : caseSetList) {

            //if (serviceIdsList.contains(caseSet.getServiceId())) {

            if (serviceCaseMap.containsKey(caseSet.getServiceId()))
                caseStatusMap = serviceCaseMap.get(caseSet.getServiceId());
            else
                caseStatusMap = new HashMap<String, List<CaseListDetailsForService>>();

            if (caseStatusMap.containsKey(caseSet.getCaseStatus().getStatus()))

                caseListDetailsForServiceList = caseStatusMap.get(caseSet.getCaseStatus().getStatus());
            else
                caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();

            CaseListDetailsForService caseListDetailsForService = new CaseListDetailsForService();
            caseListDetailsForService.setCaseId(caseSet.getId());
            caseListDetailsForService.setCreatedDate(caseSet.getCaseStatus().getCreatedDate());
            caseListDetailsForService.setUserId(caseSet.getUserId());
            caseListDetailsForService.setServiceId(caseSet.getServiceId());
            caseListDetailsForService.setCaseResponderEmail((null !=caseSet.getCaseStatus() && null !=caseSet.getCaseStatus().getCaseResponderEmail()) ?
                    caseSet.getCaseStatus().getCaseResponderEmail():null);
            // caseListDetailsForService.setServiceName(caseSet.getServiceName());
            // Pattern.compile("-").splitAsStream("004-034556").collect(Collectors.toList())
            caseListDetailsForService.setServiceName(serviceNameMapping.get(caseSet.getServiceId()));
            User user = userRepository.findByIdAndCommunityId(caseSet.getUserId(), caseSet.getCommunityId());
            UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByCommunityIdAndUserId(caseSet.getCommunityId(), caseSet.getUserId());

            if (user != null && user.getCommunicationDetails() != null
                    && user.getCommunicationDetails().getFcmId() != null)
                caseListDetailsForService.setFcmId(user.getCommunicationDetails().getFcmId());
            else
                caseListDetailsForService.setFcmId(null);

            if (user != null && user.getProfile() != null && user.getProfile().getNickName() != null)
                caseListDetailsForService.setUserName(user.getProfile().getNickName());
            else {
                caseListDetailsForService.setUserName(
                        (user != null && user.getProfile() != null && user.getProfile().getFirstName() != null)
                                ? user.getProfile().getFirstName()
                                : "");
            }
            // Channel specific details

            if (caseSet.getCommunicationDetails() != null
                    && caseSet.getCommunicationDetails().getChannel() != null) {
                MasterChannelType masterChannelType = masterChannelTypeRepository
                        .findByChannelShortName(caseSet.getCommunicationDetails().getChannel());
                caseListDetailsForService
                        .setChannel(masterChannelType != null ? masterChannelType.getChannelName() : null);
            }
            if (caseSet.getCommunicationDetails() != null && caseSet.getCommunicationDetails().getChannel() != null
                    && caseListDetailsForService.getChannel() == null) {
                MasterChannelType masterChannelType = masterChannelTypeRepository
                        .findByChannelNameIgnoreCase(caseSet.getCommunicationDetails().getChannel());
                caseListDetailsForService
                        .setChannel(masterChannelType != null ? masterChannelType.getChannelName() : null);
            }

            if (caseSet.getCommunicationDetails() != null
                    && caseSet.getCommunicationDetails().getSnatchbotUserId() != null)
                caseListDetailsForService.setSnatchbotuser(caseSet.getCommunicationDetails().getSnatchbotUserId());
            else
                caseListDetailsForService.setSnatchbotuser(null);

            if (caseSet.getUserDetails() != null && caseSet.getUserDetails().getLocation() != null)
                caseListDetailsForService.setCoordinates(caseSet.getUserDetails().getLocation().getCoordinates());
            caseListDetailsForService.setCaseReadByAdmin(caseSet.getCaseReadByAdmin());
            caseListDetailsForService.setLanguageId(caseSet.getLanguageId());
            caseListDetailsForService.setNearmeCaseIdDetails(
                    caseSet.getNearmeCaseIdDetails() != null ? caseSet.getNearmeCaseIdDetails() : null);
            caseListDetailsForService
                    .setNearmeDetails(caseSet.getNearmeDetails() != null ? caseSet.getNearmeDetails() : null);
            caseListDetailsForService
                    .setHealthWorkerId(caseSet.getHealthWorkerId() != null ? caseSet.getHealthWorkerId() : null);
            caseListDetailsForService.setHealthWorkerUsername(
                    caseSet.getHealthWorkerUsername() != null ? caseSet.getHealthWorkerUsername() : null);
            caseListDetailsForService.setIsRead(Objects.nonNull(caseSet.getIsRead()) ? caseSet.getIsRead():Boolean.FALSE);
            caseListDetailsForService.setRegistrationInfoList((userRegistrationInfo != null && userRegistrationInfo.getRegistrationInfoList() != null)  ? userRegistrationInfo.getRegistrationInfoList() : null);

            caseListDetailsForServiceList.add(caseListDetailsForService);
            caseStatusMap.put(caseSet.getCaseStatus().getStatus(), caseListDetailsForServiceList);

            serviceCaseMap.put(caseSet.getServiceId(), caseStatusMap);
            //}
        }

        // keeping default service name
        Map<String, Map<String, List<CaseListDetailsForService>>> responseCaseMap = new HashMap<String, Map<String, List<CaseListDetailsForService>>>();

        for (Map.Entry<Long, Map<String, List<CaseListDetailsForService>>> serviceMap : serviceCaseMap.entrySet()) {
            if (serviceNameMapping.containsKey(serviceMap.getKey()))
                responseCaseMap.put(serviceNameMapping.get(serviceMap.getKey()), serviceMap.getValue());
        }

        getCaseListForInboxResponse.setServiceCaseList(responseCaseMap);


        return getCaseListForInboxResponse;

    }


    private GetCaseListForInboxResponse loadSpecificData(List<CaseSetForService> caseSetList,
                                                         GetCaseListForServiceRequest getCaseListForServiceRequest,List<CaseSetForService> caseSetListForCount,List<CaseSetForService> tempListForCount,Map<Long, String> serviceNameMapping) {
        GetCaseListForInboxResponse getCaseListForInboxResponse = new GetCaseListForInboxResponse();

        Map<String, List<CaseListDetailsForService>> caseStatusMap = new HashMap<String, List<CaseListDetailsForService>>();
        List<CaseListDetailsForService> caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();
        Map<Long, Map<String, List<CaseListDetailsForService>>> serviceCaseMap = new HashMap<Long, Map<String, List<CaseListDetailsForService>>>();

        List<MasterService> masterServiceList = new ArrayList<>();

        if (!getCaseListForServiceRequest.getCommunityService()) {
            masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageId(
                    getCaseListForServiceRequest.getCommunityId(),
                    getCaseListForServiceRequest.getSelectedLanguage() != null
                            ? getCaseListForServiceRequest.getSelectedLanguage()
                            : 1);
            masterServiceList = masterServiceList.stream()
                    .filter(p -> !p.getCommunityService() || Objects.isNull(p.getCommunityService()))
                    .collect(Collectors.toList());
        } else {
            masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndCommunityService(
                    getCaseListForServiceRequest.getCommunityId(),
                    getCaseListForServiceRequest.getSelectedLanguage() != null
                            ? getCaseListForServiceRequest.getSelectedLanguage()
                            : 1,
                    Boolean.TRUE);
        }

        Map<Long, String> serviceNameMappingForsepcific = new HashMap<Long, String>();

        List<Long> serviceIdsList = new ArrayList<>();

        for (MasterService masterService : masterServiceList) {
            serviceNameMappingForsepcific.put(masterService.getServiceId(), masterService.getName());
            serviceIdsList.add(masterService.getServiceId());
        }

        for (CaseSetForService caseSet : caseSetList) {

            if (serviceIdsList.contains(caseSet.getServiceId())) {

                if (serviceCaseMap.containsKey(caseSet.getServiceId()))
                    caseStatusMap = serviceCaseMap.get(caseSet.getServiceId());
                else
                    caseStatusMap = new HashMap<String, List<CaseListDetailsForService>>();

                if (caseStatusMap.containsKey(caseSet.getCaseStatus().getStatus()))

                    caseListDetailsForServiceList = caseStatusMap.get(caseSet.getCaseStatus().getStatus());
                else
                    caseListDetailsForServiceList = new ArrayList<CaseListDetailsForService>();


                if(getCaseListForServiceRequest.getCaseStatus() != null) {
                    CaseListDetailsForService caseListDetailsForService = new CaseListDetailsForService();
                    caseListDetailsForService.setCaseId(caseSet.getId());
                    caseListDetailsForService.setCreatedDate(caseSet.getCaseStatus().getCreatedDate());
                    caseListDetailsForService.setUserId(caseSet.getUserId());
                    caseListDetailsForService.setServiceId(caseSet.getServiceId());
                    caseListDetailsForService.setCaseResponderEmail(null !=caseSet.getCaseStatus().getCaseResponderEmail() ?
                            caseSet.getCaseStatus().getCaseResponderEmail():null);
                    // caseListDetailsForService.setServiceName(caseSet.getServiceName());
                    // Pattern.compile("-").splitAsStream("004-034556").collect(Collectors.toList())
                    caseListDetailsForService.setServiceName(serviceNameMapping.get(caseSet.getServiceId()));
                    User user = userRepository.findByIdAndCommunityId(caseSet.getUserId(), caseSet.getCommunityId());
                    UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByCommunityIdAndUserId(caseSet.getCommunityId(), caseSet.getUserId());

                    if (user != null && user.getCommunicationDetails() != null
                            && user.getCommunicationDetails().getFcmId() != null)
                        caseListDetailsForService.setFcmId(user.getCommunicationDetails().getFcmId());
                    else
                        caseListDetailsForService.setFcmId(null);

                    if (user != null && user.getProfile() != null && user.getProfile().getNickName() != null)
                        caseListDetailsForService.setUserName(user.getProfile().getNickName());
                    else {
                        caseListDetailsForService.setUserName(
                                (user != null && user.getProfile() != null && user.getProfile().getFirstName() != null)
                                        ? user.getProfile().getFirstName()
                                        : "");
                    }
                    // Channel specific details

                    if (caseSet.getCommunicationDetails() != null
                            && caseSet.getCommunicationDetails().getChannel() != null) {
                        MasterChannelType masterChannelType = masterChannelTypeRepository
                                .findByChannelShortName(caseSet.getCommunicationDetails().getChannel());
                        caseListDetailsForService
                                .setChannel(masterChannelType != null ? masterChannelType.getChannelName() : null);
                    }
                    if (caseSet.getCommunicationDetails() != null && caseSet.getCommunicationDetails().getChannel() != null
                            && caseListDetailsForService.getChannel() == null) {
                        MasterChannelType masterChannelType = masterChannelTypeRepository
                                .findByChannelNameIgnoreCase(caseSet.getCommunicationDetails().getChannel());
                        caseListDetailsForService
                                .setChannel(masterChannelType != null ? masterChannelType.getChannelName() : null);
                    }

                    if (caseSet.getCommunicationDetails() != null
                            && caseSet.getCommunicationDetails().getSnatchbotUserId() != null)
                        caseListDetailsForService.setSnatchbotuser(caseSet.getCommunicationDetails().getSnatchbotUserId());
                    else
                        caseListDetailsForService.setSnatchbotuser(null);

                    if (caseSet.getUserDetails() != null && caseSet.getUserDetails().getLocation() != null)
                        caseListDetailsForService.setCoordinates(caseSet.getUserDetails().getLocation().getCoordinates());
                    caseListDetailsForService.setCaseReadByAdmin(caseSet.getCaseReadByAdmin());
                    caseListDetailsForService.setLanguageId(caseSet.getLanguageId());
                    caseListDetailsForService.setNearmeCaseIdDetails(
                            caseSet.getNearmeCaseIdDetails() != null ? caseSet.getNearmeCaseIdDetails() : null);
                    caseListDetailsForService
                            .setNearmeDetails(caseSet.getNearmeDetails() != null ? caseSet.getNearmeDetails() : null);
                    caseListDetailsForService
                            .setHealthWorkerId(caseSet.getHealthWorkerId() != null ? caseSet.getHealthWorkerId() : null);
                    caseListDetailsForService.setHealthWorkerUsername(
                            caseSet.getHealthWorkerUsername() != null ? caseSet.getHealthWorkerUsername() : null);
                    caseListDetailsForService.setIsRead(Objects.nonNull(caseSet.getIsRead()) ? caseSet.getIsRead():Boolean.FALSE);
                    caseListDetailsForService.setRegistrationInfoList((userRegistrationInfo != null && userRegistrationInfo.getRegistrationInfoList() != null)  ? userRegistrationInfo.getRegistrationInfoList() : null);

                    caseListDetailsForServiceList.add(caseListDetailsForService);
                }
                else {
                    caseListDetailsForServiceList.add(new CaseListDetailsForService());
                }

                caseStatusMap.put(caseSet.getCaseStatus().getStatus(), caseListDetailsForServiceList);

                serviceCaseMap.put(caseSet.getServiceId(), caseStatusMap);
            }

        }

        // keeping default service name
        Map<String, Map<String, List<CaseListDetailsForService>>> responseCaseMap = new HashMap<String, Map<String, List<CaseListDetailsForService>>>();

        for (Map.Entry<Long, Map<String, List<CaseListDetailsForService>>> serviceMap : serviceCaseMap.entrySet()) {
            if (serviceNameMapping.containsKey(serviceMap.getKey()))
                responseCaseMap.put(serviceNameMapping.get(serviceMap.getKey()), serviceMap.getValue());
        }


        if(!getCaseListForServiceRequest.getLoadAllData() && getCaseListForServiceRequest.getCaseStatusList() != null && getCaseListForServiceRequest.getCaseStatusList().size()>0) {
            Map<String, Integer> caseStatusCount = new HashMap<>();
            List<String> masterCaseStatusList = getCaseListForServiceRequest.getCaseStatusList();
            for(String caseStatus : masterCaseStatusList) {
                if(getCaseListForServiceRequest.getCommunityService())
                    caseStatusCount.put(caseStatus, caseSetServiceRepository.findByCommunityIdAndCaseStatus_StatusAndCommunityServiceTrueAndIsActiveTrueOrderById(getCaseListForServiceRequest.getCommunityId(), caseStatus).size());
                else {
                    caseStatusCount.put(caseStatus,findCaseStatusCount(tempListForCount,caseStatus) );
                }
            }
            getCaseListForInboxResponse.setCaseStatusCount(caseStatusCount);
        }
        getCaseListForInboxResponse.setServiceCaseList(responseCaseMap);





        return getCaseListForInboxResponse;
    }

    private Integer findCaseStatusCount(List<CaseSetForService> caseList,String caseStatus) {
        int i = 0;
        for(CaseSetForService currentCase: caseList) {
            //System.out.println(currentCase.getCaseStatus().getStatus());
            if(currentCase.getCaseStatus()!=null && currentCase.getCaseStatus().getStatus()	!= null && currentCase.getCaseStatus().getStatus().equalsIgnoreCase(caseStatus)){
                i+=1;
            }
        }

        return i;
    }

    public List<CaseSetForService> getCaseListAfterGlobalFilters(List<CaseSetForService> caseList , GlobalFilters globalFilters, String communityId){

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

            List<CaseSetForService> caseSetServiceListAfterRegistrationFilter = new ArrayList<CaseSetForService>();
          /*  for(CaseSetForService currentCase : caseList) {

				UserRegistrationInfo info = userRegistrationInfoRepository.findByUserIdAndCommunityId(currentCase.getUserId() , communityId);
				if(info !=null && info.getRegistrationInfoList() != null && info.getRegistrationInfoList().getRegistrationInfo() != null) {
					for(RegistrationInfo currentInfo : info.getRegistrationInfoList().getRegistrationInfo() ) {

						for(RegistrationInfoFilter currentFilter : globalFilters.getRegistrationInfoFilter()) {

						if((int)currentInfo.getQuestionId() == (int)currentFilter.getQuestionId()){
							if((!currentInfo.getOptionMap().isEmpty() && currentInfo.getResponse()!=null && !currentInfo.getResponse().isEmpty() && currentInfo.getResponse().get(0)!=null &&  currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0)))!=null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0))).equalsIgnoreCase(currentFilter.getOption())) || (currentInfo.getDependentQuestionsList()!=null && !currentInfo.getDependentQuestionsList().isEmpty() && containsDependentResponse(currentInfo.getDependentQuestionsList(),currentFilter.getOption()))) {
								if(!caseSetServiceListAfterRegistrationFilter.contains(currentCase)) {
								caseSetServiceListAfterRegistrationFilter.add(currentCase);
								}}

						}

					}
					}

				}
				}*/
            for(Map.Entry<Long, List<String>> currentFilter : options.entrySet()) {
                caseSetServiceListAfterRegistrationFilter = getCaseListAfterRegistrationGlobalFilter(caseList,communityId,currentFilter);
                caseList = caseSetServiceListAfterRegistrationFilter;

            }

        }

        if(globalFilters.getServiceFilters()!=null) {

            List<CaseSetForService> caseListAfterServiceFilter = new ArrayList<CaseSetForService>();

            for(CaseSetForService currentCase : caseList) {
                for(ServiceInfoFilter currentFilter : globalFilters.getServiceFilters()) {
                    boolean condition = (long)currentCase.getServiceId()==(long)currentFilter.getServiceId() && currentCase.getQuestionResponse()!=null;
                    //System.out.println(currentCase.getServiceId());
                    //System.out.println(currentFilter.getServiceId());
                    //System.out.println((long)currentCase.getServiceId()==(long)currentFilter.getServiceId());
                    if(condition) {
                        for(QuestionResponse currentQuestion : currentCase.getQuestionResponse()) {
                            boolean condition1 = (long)currentQuestion.getId() == (long)currentFilter.getQuestionId() && currentQuestion.getResponse()!=null && currentQuestion.getResponse().getValue()!=null && ((currentQuestion.getOptionMap()!=null && !currentQuestion.getOptionMap().isEmpty() && currentQuestion.getResponse()!=null && currentQuestion.getResponse().getValue()!=null && !currentQuestion.getResponse().getValue().isEmpty() && currentQuestion.getOptionMap().get(currentQuestion.getResponse().getValue().get(0))!=null && currentQuestion.getOptionMap().get(currentQuestion.getResponse().getValue().get(0)).equalsIgnoreCase(currentFilter.getOption()))
                                    ||(currentQuestion.getDependentQuestionResponse()!=null && !currentQuestion.getDependentQuestionResponse().isEmpty() && containsServiceDependentResponse(currentQuestion.getDependentQuestionResponse(),currentFilter.getOption()))) && !caseListAfterServiceFilter.contains(currentCase);
                            //System.out.println(currentQuestion.getOptionMap().get(currentQuestion.getResponse().getValue().get(0)));
						/*else if(currentQuestion.getDependentQuestionResponse()!=null ) {
						for(QuestionResponse currentDependantQuestion : currentQuestion.getDependentQuestionResponse() ) {
						if((long)currentDependantQuestion.getId() == (long)currentFilter.getQuestionId()&& currentDependantQuestion.getResponse()!=null && currentDependantQuestion.getResponse().getValue()!=null) {
						if(currentDependantQuestion.getOptionMap().get(currentDependantQuestion.getResponse().getValue().getString(0))!=null && currentDependantQuestion.getOptionMap().get(currentDependantQuestion.getResponse().getValue().getString(0)).equalsIgnoreCase(currentFilter.getOption())) {
						if(!caseListAfterServiceFilter.contains(currentCase)){
						caseListAfterServiceFilter.add(currentCase);
						}}
						}
						}
						}*/
                            if(condition1) {
                                caseListAfterServiceFilter.add(currentCase);
                            }
                        }
                    }
                }
            }

            caseList = caseListAfterServiceFilter;

        }

        if(globalFilters.getCaseStatusFilter() !=null ) {
            List<CaseSetForService> caseListAfterServiceFilter = new ArrayList<CaseSetForService>();

            for(CaseSetForService currentCase : caseList) {
                boolean condition3 = currentCase.getCaseStatus() !=null && currentCase.getCaseStatus().getStatus()!=null && globalFilters.getCaseStatusFilter().contains(currentCase.getCaseStatus().getStatus());
                if(condition3) {
                    caseListAfterServiceFilter.add(currentCase);
                }
            }

            caseList = caseListAfterServiceFilter;
        }

        if(globalFilters.getNearmeFilters() != null) {
            List<CaseSetForService> caseListAfterNearmeFilter = new ArrayList<CaseSetForService>();

            for(CaseSetForService currentCase : caseList) {
                if(currentCase.getNearmeDetails() != null || currentCase.getNearmeCaseIdDetails() != null) {
                    if(currentCase.getNearmeDetails() != null && globalFilters.getNearmeFilters().contains(currentCase.getNearmeDetails().getId())) {
                        caseListAfterNearmeFilter.add(currentCase);

                    }

                    else if(currentCase.getNearmeCaseIdDetails() != null && globalFilters.getNearmeFilters().contains(currentCase.getNearmeCaseIdDetails().getId())) {
                        caseListAfterNearmeFilter.add(currentCase);

                    }
                }
            }
            caseList = caseListAfterNearmeFilter;

        }


        // new added condition for locations

        FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations = new FilterCriteriaBasedOnLocations();
        JSONArray geoLocationFilterData = globalFilters.getGeoLocationFilter();
        if(Objects.nonNull(geoLocationFilterData) && geoLocationFilterData.size()>0) {
            filterCriteriaBasedOnLocations= setLocationBasedData(geoLocationFilterData,communityId);
            if(filterCriteriaBasedOnLocations != null) {
                globalFilters.setLocationFilters(filterCriteriaBasedOnLocations);
            }
            else {
                globalFilters.setLocationFilters(null);
            }
        }



        if(globalFilters.getLocationFilters() != null) {
            caseList = filteredCaseSetListByLocations(communityId,
                    globalFilters.getLocationFilters(), caseList);
        }

        return caseList;



    }
    public Boolean containsServiceDependentResponse(List<QuestionResponse> infoList,String optionMap) {
        for(QuestionResponse currentDependantQuestion : infoList ) {

            if(currentDependantQuestion.getOptionMap()!=null && !currentDependantQuestion.getOptionMap().isEmpty() && currentDependantQuestion.getResponse()!=null && currentDependantQuestion.getResponse().getValue()!=null && !currentDependantQuestion.getResponse().getValue().isEmpty() && currentDependantQuestion.getOptionMap().get(currentDependantQuestion.getResponse().getValue().get(0))!=null && currentDependantQuestion.getOptionMap().get(currentDependantQuestion.getResponse().getValue().get(0)).equalsIgnoreCase(optionMap)){
                return true;
            }

            if(currentDependantQuestion.getDependentQuestionResponse()!=null && !currentDependantQuestion.getDependentQuestionResponse().isEmpty()) {
                return containsServiceDependentResponse(currentDependantQuestion.getDependentQuestionResponse(),optionMap);
            }


        }

        return false;


    }

    public List<Criteria> criteriawithFilters(GlobalFilters globalFilters,
                                              Set<Long> users, List<Criteria> criteriaList, String communityId) {


        if(users!=null && !users.isEmpty())
        {
            Criteria iterationCriteria = Criteria.where("userId").in(users);
            criteriaList.add(iterationCriteria);
        }
        if(null != globalFilters.getLocationFilters())
        {
            if(null != globalFilters.getLocationFilters().getDistrict() && !globalFilters.getLocationFilters().getDistrict().isEmpty())
            {
                Criteria iterationCriteria = new Criteria().orOperator(
                        Criteria.where("userRegLocationDetails").exists(true)
                                .and("userRegLocationDetails.district").in(globalFilters.getLocationFilters().getDistrict()),
                        Criteria.where("userRegLocationDetails").exists(false)
                                .and("locationDetails.district").in(globalFilters.getLocationFilters().getDistrict()));
                criteriaList.add(iterationCriteria);
            }
            else if(null != globalFilters.getLocationFilters().getProvince() && !globalFilters.getLocationFilters().getProvince().isEmpty())
            {
                Criteria iterationCriteria = new Criteria().orOperator(
                        Criteria.where("userRegLocationDetails").exists(true)
                                .and("userRegLocationDetails.province").in(globalFilters.getLocationFilters().getProvince()),
                        Criteria.where("userRegLocationDetails").exists(false)
                                .and("locationDetails.province").in(globalFilters.getLocationFilters().getProvince()));
                criteriaList.add(iterationCriteria);
            }
            else if(null != globalFilters.getLocationFilters().getCountry() && !globalFilters.getLocationFilters().getCountry().isEmpty())
            {
                Criteria iterationCriteria = new Criteria().orOperator(
                        Criteria.where("userRegLocationDetails").exists(true)
                                .and("userRegLocationDetails.country").in(globalFilters.getLocationFilters().getCountry()),
                        Criteria.where("userRegLocationDetails").exists(false)
                                .and("locationDetails.country").in(globalFilters.getLocationFilters().getCountry()));
                criteriaList.add(iterationCriteria);
            }
        }
        if(null != globalFilters.getDateFilter()
                && null != globalFilters.getDateFilter().getFrom()
                && null != globalFilters.getDateFilter().getTo())
        {
            Criteria iterationCriteria =Criteria.where("createdDate").gte(globalFilters.getDateFilter().getFrom()).lte(globalFilters.getDateFilter().getTo());
            criteriaList.add(iterationCriteria);
        }
        if(null!= globalFilters.getCaseStatusFilter()  && !globalFilters.getCaseStatusFilter().isEmpty())
        {

            Criteria iterationCriteria =Criteria.where("caseStatus.status").in(globalFilters.getCaseStatusFilter());
            criteriaList.add(iterationCriteria);
        }

        if(null !=globalFilters.getNearmeFilters() && !globalFilters.getNearmeFilters().isEmpty() )
        {
            Criteria iterationCriteria =Criteria.where("nearmeCaseIdDetails._id").in(globalFilters.getNearmeFilters());
            criteriaList.add(iterationCriteria);
        }


        return criteriaList;
    }
    public List<CaseSetForService> getCaseListAfterRegistrationGlobalFilter(List<CaseSetForService> caseList,String communityId,Map.Entry<Long,List<String>> currentFilter){
        List<CaseSetForService> casesAfterFilters = new ArrayList<>();
        for(CaseSetForService currentUser : caseList) {
            //System.out.println(currentUser.getId());
            UserRegistrationInfo info = userRegistrationInfoRepository.findByUserIdAndCommunityId(currentUser.getUserId() , communityId);
            if(info !=null && info.getRegistrationInfoList() != null && info.getRegistrationInfoList().getRegistrationInfo() != null) {
                for(RegistrationInfo currentInfo : info.getRegistrationInfoList().getRegistrationInfo() ) {
                    //System.out.println(info.getId());

                    for(String currentOption : currentFilter.getValue()) {

                        boolean condition = (long)currentInfo.getQuestionId() == (long)currentFilter.getKey() && ((currentInfo.getOptionMap() != null && !currentInfo.getOptionMap().isEmpty() && currentInfo.getResponse()!=null && !currentInfo.getResponse().isEmpty() && currentInfo.getResponse().get(0)!=null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0)))!=null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0))).equalsIgnoreCase(currentOption))
                                || (currentInfo.getDependentQuestionsList()!=null && !currentInfo.getDependentQuestionsList().isEmpty() && containsDependentResponse(currentInfo.getDependentQuestionsList(),currentOption))) && !casesAfterFilters.contains(currentUser);
                        if(condition ) {
                            casesAfterFilters.add(currentUser);
                        }}


                }

            }
        }
        caseList = casesAfterFilters;

        return caseList;
    }

    public Boolean containsDependentResponse(List<RegistrationInfo> infoList,String optionMap) {
        for(RegistrationInfo currentInfo : infoList ) {

            if(currentInfo.getOptionMap() != null && !currentInfo.getOptionMap().isEmpty() && currentInfo.getResponse()!=null && !currentInfo.getResponse().isEmpty() && currentInfo.getResponse().get(0)!=null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0)))!=null && currentInfo.getOptionMap().get(Integer.parseInt(currentInfo.getResponse().get(0))).equalsIgnoreCase(optionMap)){
                return true;
            }

            if(currentInfo.getDependentQuestionsList()!=null && !currentInfo.getDependentQuestionsList().isEmpty()) {
                return containsDependentResponse(currentInfo.getDependentQuestionsList(),optionMap);
            }


        }

        return false;


    }
}
