package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.MasterIndicatorMapping;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.response.GetReportLineListDataResponse;
import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.service.impl.UserServiceImpl;
import com.dure.imonitor.user.service.impl.UserServiecImplHelper;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class CaseSetResponseUtil {
    private final UserServiceImpl userServiceImpl;
    
    @Autowired
    private UserServiecImplHelper userServiecImplHelper;
    

    /**
     * Prepares the response for the given case list by processing each case and adding the relevant details to the response list.
     *
     * @param languageIdServiceMap a map of language IDs to service names
     * @param caseList a sorted set of cases to be processed
     * @param indicatorWiseCases a map of indicators to sets of case IDs
     * @param activeIndicator a list of active indicator mappings
     * @param userDetails a map of user IDs to user registration information
     * @param depQuesList a list of registration dependent questions
     * @param response a list to which the prepared responses will be added
     * @param registrationQuestionMap a concurrent hash map of registration questions
     * @param breakOnRepeat a set of case IDs to avoid processing the same case multiple times
     * @param healthWorkerIdUsernameMap a map of health worker IDs to their usernames
     */
    public void prepareResponse(Map<Long, String> languageIdServiceMap, TreeSet<CaseSetForService> caseList, Map<String, Set<Long>> indicatorWiseCases, List<MasterIndicatorMapping> activeIndicator, Map<Long, UserRegistrationInfo> userDetails, List<RegistrationDependentQuestions> depQuesList, List<GetReportLineListDataResponse> response, ConcurrentHashMap<Integer, RegistrationQuestions> registrationQuestionMap, Set<Long> breakOnRepeat, Map<Long, String> healthWorkerIdUsernameMap) {
              for (CaseSetForService currentCase : caseList) {
                  if (!breakOnRepeat.add(currentCase.getId())) {
                      continue;
                  }

                  List<String> indicators = new ArrayList<>();
                  for (Map.Entry<String, Set<Long>> entry : indicatorWiseCases.entrySet()) {
                      if (entry.getValue().contains(currentCase.getId())) {
                          indicators.add(entry.getKey());
                      }
                  }

                  Map<String, List<String>> aaaqIndicatorMap = new HashMap<>();
                  Map<String, List<String>> socialIndicatorMap = new HashMap<>();
                  Map<String, String> cascadeIndicator = new HashMap<>();

                  for (String indicator : indicators) {
                      for (MasterIndicatorMapping active : activeIndicator) {
                          if (active.getIndicatorLabel().equals(indicator)) {
                              aaaqIndicatorMap.put(indicator, active.getSocialIndicator());
                              socialIndicatorMap.put(indicator, active.getTBIndicator());
                              cascadeIndicator.put(indicator, active.getSttIndicators());
                          }
                      }
                  }

                  CaseStatus status = currentCase.getCaseStatus();
                  UserRegistrationInfo userRegistrationInfo = userDetails.getOrDefault(currentCase.getUserId(), new UserRegistrationInfo());

                  GetReportLineListDataResponse currentReponse = new GetReportLineListDataResponse(
                          currentCase.getId(),
                          currentCase.getUserId(),
                          currentCase.getHealthWorkerUsername(),
                          currentCase.getHealthWorkerId(),
                          currentCase.getCreatedDate(),
                          status != null ? status.getStatus() : null,
                          "Validated".equalsIgnoreCase(status != null ? status.getStatus() : null) ? currentCase.getLastModifiedDate() : null,
                          "Resolved".equalsIgnoreCase(status != null ? status.getStatus() : null) ? currentCase.getLastModifiedDate() : null,
                          languageIdServiceMap.getOrDefault(currentCase.getServiceId(), currentCase.getServiceName()),
                          indicators,
                          aaaqIndicatorMap.get(indicators.get(0)),
                          socialIndicatorMap.get(indicators.get(0)),
                          cascadeIndicator.toString(),
                          (long) indicators.size(),
                          currentCase.getNearmeCaseIdDetails() != null ? currentCase.getNearmeCaseIdDetails().getName() : null,
                          currentCase.getCommunicationDetails() != null ? currentCase.getCommunicationDetails().getChannel() : null,
                          userRegistrationInfo.getRegistrationInfoList() != null ? userServiecImplHelper.sortingResponsesList(userRegistrationInfo.getRegistrationInfoList(), registrationQuestionMap, depQuesList) : null,
                          currentCase.getLocationDetails(),
                          currentCase.getUserRegLocationDetails()
                  );

                  currentReponse.setHealthWorkerUsername(healthWorkerIdUsernameMap.get(currentCase.getHealthWorkerId()));
                  response.add(currentReponse);
              }
          }
}
