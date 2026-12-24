package com.dure.imonitor.async.service.impl;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.SurveyAggregatedData;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.SurveyQuestions;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.repos.SurveyAggregatedDataRepository;
import com.dure.imonitor.cases.request.DataAggregationForSurveysRequest;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.repos.SurveyDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveySectionQuestionsRepository;
import com.dure.imonitor.user.repos.UserAggregatedDataRepository;

@Service
public class CaseSurveyAggeratedAsyncImpl {

	private static final Logger logger = LogManager.getLogger(CaseSurveyAggeratedAsyncImpl.class);
	
	@Autowired
	private CaseSetSurveyRepository caseSetSurveyRepository;
	
	@Autowired
	private CommunityRepository communityRepository;
	
	@Autowired
	private SurveyAggregatedDataRepository surveyAggregatedDataRepository;
	
	@Autowired
	private UserAggregatedDataRepository userAggregatedDataRepository;
	
	@Autowired
	private SurveySectionQuestionsRepository surveySectionQuestionsRepository;
	@Autowired
	private SurveyDependentQuestionsRepository surveyDependentQuestionsRepository;
	
	@Lazy
	@Autowired
	CasesetSurveyAsyncImpl casesetSurveyAsyncImpl;
	
	
	@Async
	public void asyncDumpSurveyAggregated(DataAggregationForSurveysRequest dataAggregationForSurveysRequest) {
		if(surveyAggregatedDataRepository.existsByCommunityId(dataAggregationForSurveysRequest.getCommunityId()))
			surveyAggregatedDataRepository.deleteByCommunityId(dataAggregationForSurveysRequest.getCommunityId());
			
		List<SurveyAggregatedData> surveyAggregatedDataList = new ArrayList<>();
		List<CommunityLanguageLinking> communityLanguageLinking = communityRepository.findById(dataAggregationForSurveysRequest.getCommunityId()).get().getCommunityLanguageLinking();
		for(CommunityLanguageLinking languageIds  : communityLanguageLinking) {
			List<CaseSetSurvey> surveyRaisedList = caseSetSurveyRepository.findByCommunityIdAndLanguageIdAndUserIdNotNullAndIsActiveIsTrueOrderByIdDesc(dataAggregationForSurveysRequest.getCommunityId(),languageIds.getLanguageId());
			for(CaseSetSurvey caseSetSurvey : surveyRaisedList) {
//				if(caseSetSurvey != null && caseSetSurvey.getQuestionResponse() != null && caseSetSurvey.getQuestionResponse().size()>0){
//					if(caseSetSurvey.getUserId() != null){
//						List<SurveyQuestions> surveyQuestionsList = getSurveyQuestionResponseList(dataAggregationForSurveysRequest,caseSetSurvey.getQuestionResponse(),languageIds.getLanguageId());
//						UserAggregatedData userAggregatedData = userAggregatedDataRepository.findByUserId(caseSetSurvey.getUserId());
//						SurveyAggregatedData surveyAggregatedData = new SurveyAggregatedData(SequenceGenerator.generateSequence(SurveyAggregatedData.SEQUENCE_NAME),dataAggregationForSurveysRequest.getCommunityId(),caseSetSurvey.getId(),caseSetSurvey.getSurveyId(),caseSetSurvey.getSectionId() != null ? caseSetSurvey.getSectionId() : null ,userAggregatedData, surveyQuestionsList,
//								caseSetSurvey.getCommunicationDetails() != null && caseSetSurvey.getCommunicationDetails().getChannel() != null ? caseSetSurvey.getCommunicationDetails().getChannel():"Mobile App",Boolean.TRUE,caseSetSurvey.getCreatedDate(), caseSetSurvey.getLastModifiedDate(),caseSetSurvey.getLocationDetails() != null ? caseSetSurvey.getLocationDetails() : null ,new Date(),new Date());
//						surveyAggregatedDataList.add(surveyAggregatedData);	
//					}
//				}
				
				casesetSurveyAsyncImpl.addSurveysAggregatedData(caseSetSurvey);
			}
			//surveyAggregatedDataRepository.saveAll(surveyAggregatedDataList);
		}
	}
	
	
	
	
	public List<SurveyQuestions> getSurveyQuestionResponseList(
			DataAggregationForSurveysRequest dataAggregationForSurveysRequest,
			LinkedList<QuestionResponse> questionResponse,Long languageId) {
		List<SurveyQuestions> surveyQuestionsList = new LinkedList<>();
		List<String> responseList = new ArrayList<>();
		try {
			if(questionResponse != null && questionResponse.size()>0){
				for(QuestionResponse quesResponse : questionResponse) {
					List<SurveySectionQuestions> parentSurveyQuestionList = surveySectionQuestionsRepository.findByCommunityIdAndLanguageIdAndSurveySectionQuestionIdAndIsActiveTrue(dataAggregationForSurveysRequest.getCommunityId(),languageId, Long.valueOf(String.valueOf(quesResponse.getId())));
					if(parentSurveyQuestionList != null && parentSurveyQuestionList.size()>0) {
						for(SurveySectionQuestions surveySectionQuestions : parentSurveyQuestionList) {
							SurveyQuestions surveyQuestions = new SurveyQuestions();
							surveyQuestions.setQuestionId(surveySectionQuestions.getSurveySectionQuestionId());
							surveyQuestions.setQuestionName(surveySectionQuestions.getQuestion());
							surveyQuestions.setOptionMap(surveySectionQuestions.getOptionMap());
							
							responseList = new ArrayList<>();
							if(quesResponse.getResponse()!=null && quesResponse.getResponse().getValue()!=null) {
							for(int k=0;k<quesResponse.getResponse().getValue().size();k++)
								responseList.add(quesResponse.getResponse().getValue().getString(k));
							}
							surveyQuestions.setResponse(responseList);
							surveyQuestionsList.add(surveyQuestions);					
						}
					}
					if(quesResponse.getDependentQuestionResponse() !=null && quesResponse.getDependentQuestionResponse().size()>0){
						surveyQuestionsList = addDependentQuestionList(surveyQuestionsList,quesResponse,dataAggregationForSurveysRequest,languageId);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return surveyQuestionsList;
	}

	
	private List<SurveyQuestions> addDependentQuestionList(List<SurveyQuestions> surveyQuestionsList,
			QuestionResponse quesResponse, DataAggregationForSurveysRequest dataAggregationForSurveysRequest,Long languageId) {
		if(quesResponse.getDependentQuestionResponse()!= null && quesResponse.getDependentQuestionResponse().size()>0){
			for(QuestionResponse dependentQuestionReponseData : quesResponse.getDependentQuestionResponse()) {
				SurveyDependentQuestions dependentSurveyQuestionsData = surveyDependentQuestionsRepository.findByIdAndLanguageIdAndIsActiveTrue(Long.valueOf(String.valueOf(dependentQuestionReponseData.getId())),languageId);
				if(dependentSurveyQuestionsData != null && dependentSurveyQuestionsData.getSubQuestionId() != null && dependentSurveyQuestionsData.getSubQuestionId()>0L) {
					List<SurveyDependentQuestions> dependentSurveyQuestionsList = new LinkedList<>();
					if(dependentSurveyQuestionsData.getDependentSubQuestionId() !=null && dependentSurveyQuestionsData.getDependentSubQuestionId()>0L) {
						dependentSurveyQuestionsList = surveyDependentQuestionsRepository.findByQuestionIdAndSubQuestionIdAndDependentSubQuestionIdAndLanguageIdAndIsActiveTrue(Long.valueOf(String.valueOf(dependentSurveyQuestionsData.getQuestionId())),dependentSurveyQuestionsData.getSubQuestionId(),dependentSurveyQuestionsData.getDependentSubQuestionId(),languageId);
					}
					else {
						dependentSurveyQuestionsList = surveyDependentQuestionsRepository.findByQuestionIdAndSubQuestionIdAndLanguageIdAndIsActiveTrue(Long.valueOf(String.valueOf(dependentSurveyQuestionsData.getQuestionId())),dependentSurveyQuestionsData.getSubQuestionId(),languageId);
					}
				
				if(dependentSurveyQuestionsList != null && dependentSurveyQuestionsList.size()>0) {
					List<String> responseList = new ArrayList<>();
					for(SurveyDependentQuestions surveyDependentQuestions : dependentSurveyQuestionsList) {
						SurveyQuestions surveyQuestions = new SurveyQuestions();
						surveyQuestions.setQuestionId(surveyDependentQuestions.getId());
						surveyQuestions.setQuestionName(surveyDependentQuestions.getQuestion());
						surveyQuestions.setOptionMap(surveyDependentQuestions.getOptionMap());
						responseList = new ArrayList<>();
						if(dependentQuestionReponseData.getResponse()!=null && dependentQuestionReponseData.getResponse().getValue()!=null) {
						for(int k=0;k<dependentQuestionReponseData.getResponse().getValue().size();k++)
							responseList.add(dependentQuestionReponseData.getResponse().getValue().getString(k));
						}
						surveyQuestions.setResponse(responseList);
						surveyQuestionsList.add(surveyQuestions);					
					}
				}
				if(dependentQuestionReponseData.getDependentQuestionResponse() != null && dependentQuestionReponseData.getDependentQuestionResponse().size()>0){
					surveyQuestionsList = addDependentQuestionList(surveyQuestionsList,dependentQuestionReponseData,dataAggregationForSurveysRequest,languageId);
				}
			}
		}
	}
	return surveyQuestionsList;
	}
	
}
