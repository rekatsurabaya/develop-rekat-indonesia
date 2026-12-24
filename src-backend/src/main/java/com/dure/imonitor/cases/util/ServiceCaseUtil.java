package com.dure.imonitor.cases.util;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.request.GetCaseListForServiceRequest;
import com.dure.imonitor.cases.response.CaseListDetailsForService;
import com.dure.imonitor.master.model.MasterChannelType;
import com.dure.imonitor.master.repos.MasterChannelTypeRepository;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class ServiceCaseUtil {
    private final MasterChannelTypeRepository masterChannelTypeRepository;
    public void prepareServiceCaseMap(GetCaseListForServiceRequest getCaseListForServiceRequest, Map<Long, String> serviceNameMapping, List<CaseSetForService> filteredCaseList, Map<Long, Map<String, List<CaseListDetailsForService>>> serviceCaseMap, Map<Long, User> userDetails, Map<Long, UserRegistrationInfo> userRegDetails) {
        List<CaseListDetailsForService> caseListDetailsForServiceList;
        Map<String, List<CaseListDetailsForService>> caseStatusMap;
        for (CaseSetForService caseSet : filteredCaseList) {

            if (serviceCaseMap.containsKey(caseSet.getServiceId()))
                caseStatusMap = serviceCaseMap.get(caseSet.getServiceId());
            else
                caseStatusMap = new HashMap<>();

            if (caseStatusMap.containsKey(caseSet.getCaseStatus().getStatus()))

                caseListDetailsForServiceList = caseStatusMap.get(caseSet.getCaseStatus().getStatus());
            else
                caseListDetailsForServiceList = new ArrayList<>();
            if (getCaseListForServiceRequest.getCaseStatus() != null) {
                CaseListDetailsForService caseListDetailsForService = new CaseListDetailsForService();
                caseListDetailsForService.setCaseId(caseSet.getId());
                caseListDetailsForService.setCreatedDate(caseSet.getCaseStatus().getCreatedDate());
                caseListDetailsForService.setUserId(caseSet.getUserId());
                caseListDetailsForService.setServiceId(caseSet.getServiceId());
                caseListDetailsForService.setCaseResponderEmail(null != caseSet.getCaseStatus().getCaseResponderEmail() ?
                        caseSet.getCaseStatus().getCaseResponderEmail() : null);
                caseListDetailsForService.setServiceName(serviceNameMapping.get(caseSet.getServiceId()));
                //To be optimize the Multiple MongoDB Query
                User user = userDetails.get(caseSet.getUserId());
                UserRegistrationInfo userRegistrationInfo = userRegDetails.get(caseSet.getUserId());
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
                //To be optimize the Multiple MongoDB Query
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
                caseListDetailsForService.setIsRead(Objects.nonNull(caseSet.getIsRead()) ? caseSet.getIsRead() : Boolean.FALSE);
                caseListDetailsForService.setRegistrationInfoList((userRegistrationInfo != null && userRegistrationInfo.getRegistrationInfoList() != null) ? userRegistrationInfo.getRegistrationInfoList() : null);
                caseListDetailsForService.setPostValidateStatus(caseSet.getPostValidateStatus());
                caseListDetailsForServiceList.add(caseListDetailsForService);
            } else {
                caseListDetailsForServiceList.add(new CaseListDetailsForService());
            }
            caseStatusMap.put(caseSet.getCaseStatus().getStatus(), caseListDetailsForServiceList);
            serviceCaseMap.put(caseSet.getServiceId(), caseStatusMap);
        }
    }
}
