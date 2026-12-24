package com.dure.imonitor.async.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CasesAggregatedData;
import com.dure.imonitor.cases.pojo.CasesQuestions;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CasesAggregatedDataRepository;
import com.dure.imonitor.cases.request.DataAggregationForCasesRequest;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.getinvolved.repos.ServiceDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.ServiceQuestionsRepository;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.repos.UserAggregatedDataRepository;

@Service
public class CaseServiceAggeratedAsyncImpl {

	private static final Logger logger = LogManager.getLogger(CaseServiceAggeratedAsyncImpl.class);
	
	@Autowired
	private CommunityRepository communityRepository;
	
	@Autowired
	private ServiceDependentQuestionsRepository serviceDependentQuestionsRepository;
	
	@Autowired
	private UserAggregatedDataRepository userAggregatedDataRepository;
	
	@Autowired
	private ServiceQuestionsRepository serviceQuestionsRepository;
	
	@Autowired
	private CaseSetServiceRepository caseSetServiceRepository;
	@Autowired
	private CasesAggregatedDataRepository casesAggregatedDataRepository;
	
	@Lazy
	@Autowired
	private CaseServiceAsyncImpl caseServiceAsyncImpl;
	
	@Async
	public void asyncDumpCasesServiceAggregatedData(
			DataAggregationForCasesRequest dataAggregationForCasesRequest) {
		if(casesAggregatedDataRepository.existsByCommunityId(dataAggregationForCasesRequest.getCommunityId()))
			casesAggregatedDataRepository.deleteByCommunityId(dataAggregationForCasesRequest.getCommunityId());
		List<CasesAggregatedData> casesAggregatedDataList = new ArrayList<>();
		
			List<CaseSetForService> caseRaisedList = caseSetServiceRepository.findByCommunityIdAndIsActiveIsTrueOrderByIdDesc(dataAggregationForCasesRequest.getCommunityId());
			for(CaseSetForService caseSetForService : caseRaisedList) {
//				boolean condition = caseSetForService != null && caseSetForService.getQuestionResponse() != null && caseSetForService.getQuestionResponse().size()>0 && caseSetForService.getUserId() != null;
//				if(condition) {
//					List<CasesQuestions> casesQuestionsList = getCasesQuestionResponseList(dataAggregationForCasesRequest,caseSetForService.getQuestionResponse(),languageIds.getLanguageId());
//					UserAggregatedData userAggregatedData = userAggregatedDataRepository.findByUserId(caseSetForService.getUserId());
//					CasesAggregatedData casesAggregatedData = new CasesAggregatedData(SequenceGenerator.generateSequence(CasesAggregatedData.SEQUENCE_NAME),dataAggregationForCasesRequest.getCommunityId(),caseSetForService.getId(),caseSetForService.getServiceId(),userAggregatedData,caseSetForService.getLocationDetails(), casesQuestionsList,
//							caseSetForService.getCaseStatus() != null ? caseSetForService.getCaseStatus() : null,caseSetForService.getNearmeCaseIdDetails() != null ? caseSetForService.getNearmeCaseIdDetails(): null,
//							caseSetForService.getHealthWorkerId() != null ? caseSetForService.getHealthWorkerId() : null,
//							caseSetForService.getHealthWorkerUsername() != null ? caseSetForService.getHealthWorkerUsername() : null,		
//							caseSetForService.getCommunicationDetails() != null && caseSetForService.getCommunicationDetails().getChannel() != null ? caseSetForService.getCommunicationDetails().getChannel():"Mobile App",Boolean.TRUE,caseSetForService.getCreatedDate(), caseSetForService.getLastModifiedDate(),new Date(),new Date());
//					casesAggregatedDataList.add(casesAggregatedData);	
//				}
				caseServiceAsyncImpl.addCasesAggregatedData(caseSetForService);
			}
		casesAggregatedDataRepository.saveAll(casesAggregatedDataList);
	}
	
	
	public List<CasesQuestions> getCasesQuestionResponseList(
			DataAggregationForCasesRequest dataAggregationForCasesRequest,
			List<QuestionResponse> questionResponse,Long languageId) {
		List<CasesQuestions> casesQuestionList = new LinkedList<>();
		List<String> responseList = new ArrayList<>();
		try {
			if(questionResponse != null && questionResponse.size()>0){
				for(QuestionResponse quesResponse : questionResponse) {
					List<ServiceQuestions> parentServiceQuestionList = serviceQuestionsRepository.findByCommunityIdAndLanguageIdAndServiceQuestionIdAndIsActiveTrue(dataAggregationForCasesRequest.getCommunityId(),languageId, Long.valueOf(String.valueOf(quesResponse.getId())));
					if(parentServiceQuestionList != null && parentServiceQuestionList.size()>0) {
						for(ServiceQuestions serviceQuestions : parentServiceQuestionList) {
							CasesQuestions casesQuestions = new CasesQuestions();
							casesQuestions.setQuestionId(serviceQuestions.getServiceQuestionId());
							casesQuestions.setQuestionName(serviceQuestions.getQuestion());
							casesQuestions.setOptionMap(serviceQuestions.getOptionMap());
							
							if(quesResponse.getResponse()!=null && quesResponse.getResponse().getValue()!=null) {
							responseList = new ArrayList<>();
							for(int k=0;k<quesResponse.getResponse().getValue().size();k++)
								responseList.add(quesResponse.getResponse().getValue().getString(k));
							
							casesQuestions.setResponse(responseList);
							}
							casesQuestionList.add(casesQuestions);					
						}
					}
					if(quesResponse.getDependentQuestionResponse() !=null && quesResponse.getDependentQuestionResponse().size()>0){
						casesQuestionList = addDependentQuestionList(casesQuestionList,quesResponse,dataAggregationForCasesRequest,languageId);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return casesQuestionList;
	}
	
	
	private List<CasesQuestions> addDependentQuestionList(List<CasesQuestions> casesQuestionList,
			QuestionResponse quesResponse, DataAggregationForCasesRequest dataAggregationForCasesRequest,Long languageId) {
		if(quesResponse.getDependentQuestionResponse()!= null && quesResponse.getDependentQuestionResponse().size()>0){
			for(QuestionResponse dependentQuestionReponseData : quesResponse.getDependentQuestionResponse()) {
				ServiceDependentQuestions dependentServiceQuestionsData = serviceDependentQuestionsRepository.findByIdAndLanguageIdAndIsActiveTrue(Long.valueOf(String.valueOf(dependentQuestionReponseData.getId())),languageId);
				if(dependentServiceQuestionsData != null && dependentServiceQuestionsData.getSubQuestionId() != null && dependentServiceQuestionsData.getSubQuestionId()>0L) {
					List<ServiceDependentQuestions> dependentServiceQuestionsList = new LinkedList<>();
					if(dependentServiceQuestionsData.getDependentSubQuestionId() !=null && dependentServiceQuestionsData.getDependentSubQuestionId()>0L) {
						dependentServiceQuestionsList = serviceDependentQuestionsRepository.findByQuestionIdAndLanguageIdAndSubQuestionIdAndDependentSubQuestionIdAndIsActiveTrue(Long.valueOf(String.valueOf(dependentServiceQuestionsData.getQuestionId())),languageId,dependentServiceQuestionsData.getSubQuestionId(),dependentServiceQuestionsData.getDependentSubQuestionId());
					}
					else {
						dependentServiceQuestionsList = serviceDependentQuestionsRepository.findByQuestionIdAndLanguageIdAndSubQuestionIdAndIsActiveTrue(Long.valueOf(String.valueOf(dependentServiceQuestionsData.getQuestionId())),languageId,dependentServiceQuestionsData.getSubQuestionId());
					}
					
					if(dependentServiceQuestionsList != null && dependentServiceQuestionsList.size()>0) {
						List<String> responseList = new ArrayList<>();
						for(ServiceDependentQuestions serviceDependentQuestions : dependentServiceQuestionsList) {
							CasesQuestions casesQuestions = new CasesQuestions();
							casesQuestions.setQuestionId(serviceDependentQuestions.getId());
							casesQuestions.setQuestionName(serviceDependentQuestions.getQuestion());
							casesQuestions.setOptionMap(serviceDependentQuestions.getOptionMap());
							responseList = new ArrayList<>();
							
							if(dependentQuestionReponseData.getResponse()!=null && dependentQuestionReponseData.getResponse().getValue()!=null) {
							for(int k=0;k<dependentQuestionReponseData.getResponse().getValue().size();k++)
								responseList.add(dependentQuestionReponseData.getResponse().getValue().getString(k));
							
							casesQuestions.setResponse(responseList);
							
							casesQuestionList.add(casesQuestions);	
						}
						}
					}
					if(dependentQuestionReponseData.getDependentQuestionResponse() != null && dependentQuestionReponseData.getDependentQuestionResponse().size()>0){
						casesQuestionList = addDependentQuestionList(casesQuestionList,dependentQuestionReponseData,dataAggregationForCasesRequest,languageId);}
				}
				
			}
	}
	return casesQuestionList;
	}

	
}
