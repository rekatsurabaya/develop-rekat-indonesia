package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.pojo.Response;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.request.GetCasesInfoByUserRegistrationRequest;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.getinvolved.repos.ServiceDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.ServiceQuestionsRepository;
import com.dure.imonitor.nearme.service.pojo.CaseServiceDetails;
import com.dure.imonitor.nearme.service.pojo.ServiceDependentQuestion;
import com.dure.imonitor.nearme.service.pojo.ServiceQuestion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class ServiceDataUtil {
    private final MasterServiceRepository masterServiceRepository;
    private final CommunityRepository communityRepository;
    private final ServiceQuestionsRepository serviceQuestionsRepository;
    private final CaseSetServiceRepository caseSetServiceRepository;
    private final ServiceDependentQuestionsRepository serviceDependentQuestionsRepository;

    /**
     * Retrieves a list of case service details based on the provided case service details list and request.
     *
     * @param caseServiceDetailsList the list of case service details
     * @param getCasesInfoByUserRegistrationRequest the request containing user registration information
     * @return a list of case service details
     */
    public List<CaseServiceDetails> getServiceData(List<CaseServiceDetails> caseServiceDetailsList, GetCasesInfoByUserRegistrationRequest getCasesInfoByUserRegistrationRequest) {
        List<CaseServiceDetails> responseCaseServiceDetailsList = new ArrayList<>();
        if (caseServiceDetailsList == null || caseServiceDetailsList.isEmpty()) {
            return responseCaseServiceDetailsList;
        }

        Map<Long, String> serviceMap = getServiceMap(getCasesInfoByUserRegistrationRequest);
        Community community = communityRepository.findById(getCasesInfoByUserRegistrationRequest.getCommunityId()).orElse(null);
        if (community == null) {
            return responseCaseServiceDetailsList;
        }

        List<Long> languageIds = getLanguageIds(community);

        for (Map.Entry<Long, String> entry : serviceMap.entrySet()) {
            CaseServiceDetails responseCaseServiceDetails = new CaseServiceDetails();
            boolean found = false;
            for (CaseServiceDetails detailsOfCase : caseServiceDetailsList) {
                if (entry.getKey().equals(detailsOfCase.getId())) {
                    responseCaseServiceDetails = createCaseServiceDetails(entry, detailsOfCase, getCasesInfoByUserRegistrationRequest, languageIds);
                    found = true;
                    break;
                }
            }
            if (!found) {
                responseCaseServiceDetails.setId(entry.getKey());
                responseCaseServiceDetails.setServiceName(entry.getValue());
                responseCaseServiceDetails.setCount(0);
                responseCaseServiceDetails.setServiceQuestionList(new ArrayList<>());
            }
            responseCaseServiceDetailsList.add(responseCaseServiceDetails);
        }
        return responseCaseServiceDetailsList;
    }

    private Map<Long, String> getServiceMap(GetCasesInfoByUserRegistrationRequest request) {
        Map<Long, String> serviceMap = new HashMap<>();
        List<MasterService> masterServiceList = masterServiceRepository.findByCommunityIdAndLanguageIdAndIsActiveIsTrueOrderBySequenceIdAsc(request.getCommunityId(), request.getLanguageId() != null ? request.getLanguageId() : 1);
        for (MasterService masterService : masterServiceList) {
            serviceMap.put(masterService.getServiceId(), masterService.getName());
        }
        return serviceMap;
    }

    private List<Long> getLanguageIds(Community community) {
        List<Long> languageIds = new ArrayList<>();
        for (CommunityLanguageLinking languageLinking : community.getCommunityLanguageLinking()) {
            languageIds.add(languageLinking.getLanguageId());
        }
        return languageIds;
    }

    private CaseServiceDetails createCaseServiceDetails(Map.Entry<Long, String> entry, CaseServiceDetails detailsOfCase, GetCasesInfoByUserRegistrationRequest request, List<Long> languageIds) {
        CaseServiceDetails responseCaseServiceDetails = new CaseServiceDetails();
        responseCaseServiceDetails.setId(detailsOfCase.getId());
        responseCaseServiceDetails.setServiceName(entry.getValue());
        responseCaseServiceDetails.setCount(detailsOfCase.getCount());
        responseCaseServiceDetails.setCaseCount(detailsOfCase.getCaseCount());
        List<ServiceQuestions> serviceQuestionList = serviceQuestionsRepository.findByServiceIdAndLanguageIdAndIsActiveIsTrue(detailsOfCase.getId(), request.getLanguageId() != null ? request.getLanguageId() : 1);
        List<ServiceQuestion> servQueList = new ArrayList<>();
        for (ServiceQuestions serviceQuestion : serviceQuestionList) {
            ServiceQuestion servQue = new ServiceQuestion();
            servQue.setId(serviceQuestion.getServiceQuestionId());
            servQue.setName(serviceQuestion.getQuestion());
            servQue.setCount(getUserCount(serviceQuestion, detailsOfCase, languageIds));
            servQue.setServiceDependentQuestionList(getServiceDependentQuestions(serviceQuestion, request, detailsOfCase, languageIds));
            servQueList.add(servQue);
        }
        responseCaseServiceDetails.setServiceQuestionList(servQueList);
        return responseCaseServiceDetails;
    }

    private int getUserCount(ServiceQuestions serviceQuestion, CaseServiceDetails detailsOfCase, List<Long> languageIds) {
        Set<Long> users = new HashSet<>();
        List<CaseSetForService> listOfCases = caseSetServiceRepository.findByServiceIdAndLanguageIdInAndQuestionResponse_IdAndUserIdIn(serviceQuestion.getServiceId(), languageIds, serviceQuestion.getServiceQuestionId(), detailsOfCase.getUserIds());
        if (listOfCases != null) {
            listOfCases.forEach(cases -> addUserIfValidResponse(users, cases, serviceQuestion));
        }
        return users.size();
    }

    private void addUserIfValidResponse(Set<Long> users, CaseSetForService cases, ServiceQuestions serviceQuestion) {
        if (cases.getQuestionResponse() != null) {
            cases.getQuestionResponse().forEach(qresponse -> {
                if (qresponse.getId().equals(serviceQuestion.getServiceQuestionId())) {
                    Response response = qresponse.getResponse();
                    if (Objects.nonNull(response) && response.getValue() != null && !response.getValue().isEmpty() && !response.getValue().get(0).equals("")) {
                        users.add(cases.getUserId());
                    }
                }
            });
        }
    }

    private List<ServiceDependentQuestion> getServiceDependentQuestions(ServiceQuestions serviceQuestion, GetCasesInfoByUserRegistrationRequest request, CaseServiceDetails detailsOfCase, List<Long> languageIds) {
        List<ServiceDependentQuestion> servDependentQuestionsList = new ArrayList<>();
        List<ServiceDependentQuestions> serviceDependentQuestionsList = serviceDependentQuestionsRepository.findByQuestionIdAndLanguageIdAndIsActiveIsTrue(serviceQuestion.getServiceQuestionId(), request.getLanguageId() != null ? request.getLanguageId() : 1);
        for (ServiceDependentQuestions serviceDependentQuestions : serviceDependentQuestionsList) {
            ServiceDependentQuestion servDependentQuestion = new ServiceDependentQuestion();
            servDependentQuestion.setId(serviceDependentQuestions.getId());
            servDependentQuestion.setName(serviceDependentQuestions.getQuestion());
            servDependentQuestion.setCount(getDependentUserCount(serviceQuestion, serviceDependentQuestions, detailsOfCase, languageIds));
            servDependentQuestionsList.add(servDependentQuestion);
        }
        return servDependentQuestionsList;
    }

    private int getDependentUserCount(ServiceQuestions serviceQuestion, ServiceDependentQuestions serviceDependentQuestions, CaseServiceDetails detailsOfCase, List<Long> languageIds) {
        Set<Long> usersDependent = new HashSet<>();
        List<Long> serviceDependentQuestionsIds = getServiceDependentQuestionsIds(serviceQuestion.getServiceQuestionId(), serviceDependentQuestions.getSubQuestionId());
        List<CaseSetForService> listOfCasesOfServiceDependentQuestion = caseSetServiceRepository.findByServiceIdAndLanguageIdInAndQuestionResponse_IdAndQuestionResponse_DependentQuestionResponse_IdInAndUserIdIn(serviceQuestion.getServiceId(), languageIds, serviceQuestion.getServiceQuestionId(), serviceDependentQuestionsIds, detailsOfCase.getUserIds());
        if (listOfCasesOfServiceDependentQuestion != null) {
            for (CaseSetForService cases : listOfCasesOfServiceDependentQuestion) {
                usersDependent.add(cases.getUserId());
            }
        }
        return usersDependent.size();
    }

    private List<Long> getServiceDependentQuestionsIds(
            Long serviceQuestionId, Long serviceDependentSubQuestionId) {
        List<Long> getServDependentQuestIds = new ArrayList<>();
        try {
            List<ServiceDependentQuestions> getServDependentQuestIdsList = serviceDependentQuestionsRepository.findByQuestionIdAndSubQuestionId(serviceQuestionId, serviceDependentSubQuestionId);
            for (ServiceDependentQuestions serviceDependentQuestions : getServDependentQuestIdsList) {
                getServDependentQuestIds.add(serviceDependentQuestions.getId());
            }
            return getServDependentQuestIds;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return getServDependentQuestIds;
    }
}
