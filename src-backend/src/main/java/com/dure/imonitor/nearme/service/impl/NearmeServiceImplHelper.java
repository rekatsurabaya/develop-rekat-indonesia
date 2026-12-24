package com.dure.imonitor.nearme.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.nearme.request.GetNearmeListByServiceQuestionIdRequest;
import com.dure.imonitor.nearme.request.GetUserLocationByServiceQuestionIdRequest;
import com.dure.imonitor.nearme.response.CaseRaisedUserDetails;
import com.dure.imonitor.nearme.response.NearmeMapData;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeDetails;

@Service
public class NearmeServiceImplHelper {
	
	@Autowired
	CaseSetServiceRepository caseSetServiceRepository ;
	
	@Autowired
	MasterServiceRepository masterServiceRepository;
	
	@Autowired
	NearMeServiceImpl nearMeServiceImpl;
	
	
	 public void populateCaseRaisedUserDetails(CaseSetForService caseRaiseService) {
	        if (caseRaiseService.getNearmeCaseIdDetails() != null && caseRaiseService.getNearmeCaseIdDetails().getId() != 0L) {
	            if (caseRaiseService.getNearmeCaseIdDetails().getCaseRaisedUserDetails() == null) {
	                caseRaiseService.getNearmeCaseIdDetails().setCaseRaisedUserDetails(
	                        buildCaseRaisedUserDetails(caseRaiseService));
	            }
	        } else {
	            NearmeCaseIdDetails nearmeIdDetails = new NearmeCaseIdDetails();
	            nearmeIdDetails.setCaseRaisedUserDetails(buildCaseRaisedUserDetails(caseRaiseService));
	            caseRaiseService.setNearmeCaseIdDetails(nearmeIdDetails);
	        }
	    }

	    private CaseRaisedUserDetails buildCaseRaisedUserDetails(CaseSetForService caseRaiseService) {
	        CaseRaisedUserDetails caseUserDetails = new CaseRaisedUserDetails();
	        caseUserDetails.setCaseId(caseRaiseService.getId());
	        caseUserDetails.setUserId(caseRaiseService.getUserId());
	        caseUserDetails.setLocationDetails(caseRaiseService.getLocationDetails());
	        return caseUserDetails;
	    }

	    public List<NearmeCaseIdDetails> processCaseSetForServiceList(
	            List<CaseSetForService> caseSetForServiceList, Long questionId) {
	        List<NearmeCaseIdDetails> nearmeCaseIdDetails = new ArrayList<>();

	        for (CaseSetForService caseRaiseService : caseSetForServiceList) {
	            if (questionId != null) {
	                caseRaiseService.getQuestionResponse().stream()
	                        .filter(questionResponse -> questionResponse.getId().equals(questionId))
	                        .findFirst()
	                        .ifPresent(qr -> {
	                            populateCaseRaisedUserDetails(caseRaiseService);
	                            nearmeCaseIdDetails.add(caseRaiseService.getNearmeCaseIdDetails());
	                        });
	            } else {
	                populateCaseRaisedUserDetails(caseRaiseService);
	                nearmeCaseIdDetails.add(caseRaiseService.getNearmeCaseIdDetails());
	            }
	        }
	        return nearmeCaseIdDetails;
	    }

	    public Map<Long, List<NearmeCaseIdDetails>> buildNearmeMapForServices(
	            List<MasterService> serviceIdList, GetUserLocationByServiceQuestionIdRequest request,
	            CaseSetServiceRepository caseSetServiceRepository) {

	        Map<Long, List<NearmeCaseIdDetails>> nearmeMap = new HashMap<>();
	        Set<Long> serviceIds = serviceIdList.stream()
	                .map(MasterService::getServiceId)
	                .collect(Collectors.toSet());

	        for (Long serviceId : serviceIds) {
	            List<CaseSetForService> caseSetForServiceList =
	                    caseSetServiceRepository.findByCommunityIdAndServiceIdAndLastModifiedDateBetweenAndIsActiveIsTrueOrderByServiceIdAsc(
	                            request.getCommunityId(), serviceId, request.getDateFrom(), request.getDateTo());

	            List<NearmeCaseIdDetails> nearmeCaseIdDetails = processCaseSetForServiceList(caseSetForServiceList, request.getQuestionId());
	            nearmeMap.put(serviceId, nearmeCaseIdDetails);
	        }
	        return nearmeMap;
	    }
	
	
	    
	

		public void processAllServiceIds(GetNearmeListByServiceQuestionIdRequest request, Map<Long, List<NearmeMapData>> nearmeMap) {
		    List<MasterService> serviceIdList = masterServiceRepository
		            .findByCommunityIdAndIsActiveIsTrueOrderByServiceIdAsc(request.getCommunityId());

		    Set<Long> serviceIds = serviceIdList.stream()
		            .map(MasterService::getServiceId)
		            .collect(Collectors.toSet());

		    for (Long serviceId : serviceIds) {
		        List<NearmeDetails> nearmeDetailsList = new ArrayList<>();
		        List<NearmeCaseIdDetails> nearmeCaseIdDetails = new ArrayList<>();

		        List<CaseSetForService> caseSetList = caseSetServiceRepository
		                .findByCommunityIdAndServiceIdAndIsActiveIsTrueOrderByServiceIdAsc(request.getCommunityId(), serviceId);

		        populateNearmeLists(caseSetList, request.getQuestionId(), nearmeDetailsList, nearmeCaseIdDetails);

		        List<NearmeMapData> responseList = nearMeServiceImpl.getResponseNearmeList(nearmeDetailsList, nearmeCaseIdDetails);
		        nearmeMap.put(serviceId, responseList);
		    }
		}

		public void populateNearmeLists(List<CaseSetForService> caseSetList, Long questionId,
				List<NearmeDetails> nearmeDetailsList, List<NearmeCaseIdDetails> nearmeCaseIdDetails) {
			if (caseSetList == null || caseSetList.isEmpty()) {
				return;
			}

			for (CaseSetForService caseSet : caseSetList) {
				if (questionId != null) {
					processQuestionResponse(caseSet, questionId, nearmeDetailsList, nearmeCaseIdDetails);
				} else {
					addNearmeData(caseSet, nearmeDetailsList, nearmeCaseIdDetails);
				}
			}
		}

		public void processQuestionResponse(CaseSetForService caseSet, Long questionId,
				List<NearmeDetails> nearmeDetailsList, List<NearmeCaseIdDetails> nearmeCaseIdDetails) {
			for (QuestionResponse response : caseSet.getQuestionResponse()) {
				if (response.getId().equals(questionId)) {
					addNearmeData(caseSet, nearmeDetailsList, nearmeCaseIdDetails);
					break;
				}
			}
		}

		public void addNearmeData(CaseSetForService caseSet, List<NearmeDetails> nearmeDetailsList,
				List<NearmeCaseIdDetails> nearmeCaseIdDetails) {
			if (caseSet.getNearmeDetails() != null) {
				nearmeDetailsList.add(caseSet.getNearmeDetails());
			}
			if (caseSet.getNearmeCaseIdDetails() != null && caseSet.getNearmeCaseIdDetails().getId() != 0L) {
				nearmeCaseIdDetails.add(caseSet.getNearmeCaseIdDetails());
			}
		}



}
