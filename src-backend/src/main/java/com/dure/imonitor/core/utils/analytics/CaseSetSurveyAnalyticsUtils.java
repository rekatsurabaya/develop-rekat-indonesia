package com.dure.imonitor.core.utils.analytics;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.dure.imonitor.cases.model.AnalyticCaseSetSurvey;
import com.dure.imonitor.cases.model.AnalyticCaseSetSurveyDateWise;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.repos.AnalyticCaseSetSurveyDateWiseRepository;
import com.dure.imonitor.cases.repos.AnalyticCaseSetSurveyRepository;
import com.dure.imonitor.cases.request.AddCaseSetForSurveyWithMultipleSectionsRequest;
import com.dure.imonitor.cases.request.AddCaseSetSurveyRequest;
import com.dure.imonitor.core.constants.ChartComponent;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigCommunity;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigCommunityData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurvey;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveyData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionDependentQuestion;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionDependentQuestionData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionQuestion;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionQuestionData;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigCommunityDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigCommunityRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigSurveyDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigSurveyRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigSurveySectionDependentQuestionDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigSurveySectionDependentQuestionRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigSurveySectionQuestionDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigSurveySectionQuestionRepository;
import com.dure.imonitor.dynamicdashboard.repos.MasterComponentRepository;

import lombok.SneakyThrows;
import net.sf.json.JSONArray;

@Component
public class CaseSetSurveyAnalyticsUtils {

	@Autowired
	AnalyticCaseSetSurveyRepository analyticCaseSetSurveyRepository;

	@Autowired
	AnalyticCaseSetSurveyDateWiseRepository analyticCaseSetSurveyDateWiseRepository;
	
	@Autowired
	private ChartConfigCommunityRepository chartConfigCommunityRepository;

	@Autowired
	private ChartConfigCommunityDataRepository chartConfigCommunityDataRepository;
	
	@Autowired
	private MasterComponentRepository masterComponentRepository;
	
	@Autowired
	private ChartConfigSurveyRepository chartConfigSurveyRepository;

	@Autowired
	private ChartConfigSurveyDataRepository chartConfigSurveyDataRepository;
	
	@Autowired
	private ChartConfigSurveySectionQuestionRepository chartConfigSurveySectionQuestionRepository;

	@Autowired
	private ChartConfigSurveySectionQuestionDataRepository chartConfigSurveySectionQuestionDataRepository;
	
	@Autowired
	private ChartConfigSurveySectionDependentQuestionRepository chartConfigSurveySectionDependentQuestionRepository;

	@Autowired
	private ChartConfigSurveySectionDependentQuestionDataRepository chartConfigSurveySectionDependentQuestionDataRepository;

	@SneakyThrows
	public void addCaseSetSurveyAnalytics(AddCaseSetSurveyRequest addCaseSetSurveyRequest, String surveyName) {

		AnalyticCaseSetSurvey analyticCaseSetSurvey = analyticCaseSetSurveyRepository
				.findByCommunityIdAndLanguageIdAndSurveyIdAndSubmissionTypeId(addCaseSetSurveyRequest.getCommunityId(),
						addCaseSetSurveyRequest.getLanguageId(), addCaseSetSurveyRequest.getSurveyId(),
						addCaseSetSurveyRequest.getSubmissionTypeId());

		if (Objects.nonNull(analyticCaseSetSurvey)) {
			analyticCaseSetSurvey.setTotalCount(analyticCaseSetSurvey.getTotalCount() + 1);
			analyticCaseSetSurveyRepository.save(analyticCaseSetSurvey);
		} else {
			AnalyticCaseSetSurvey newAnalyticCaseSetSurvey = new AnalyticCaseSetSurvey(
					SequenceGenerator.generateSequence(AnalyticCaseSetSurvey.SEQUENCE_NAME),
					addCaseSetSurveyRequest.getCommunityId(), addCaseSetSurveyRequest.getLanguageId(),
					addCaseSetSurveyRequest.getSurveyId(), surveyName, addCaseSetSurveyRequest.getSubmissionTypeId(),
					addCaseSetSurveyRequest.getSubmissionType(), 1l, true);
			newAnalyticCaseSetSurvey.setCreatedDate(CommonUtils.getCurrentDate());
			analyticCaseSetSurveyRepository.save(newAnalyticCaseSetSurvey);
		}

		addCaseSetSurveyAnalyticsDateWise(addCaseSetSurveyRequest.getCommunityId(),
				addCaseSetSurveyRequest.getLanguageId(), addCaseSetSurveyRequest.getSubmissionTypeId(),
				addCaseSetSurveyRequest.getSubmissionType());
		
		updateChartConfigData(addCaseSetSurveyRequest);

	}
	
	private void updateChartConfigData(AddCaseSetSurveyRequest addCaseSetSurveyRequest) {
		
		updateChartConfigCommunitySurveyTotalCountData(addCaseSetSurveyRequest);
		updateChartConfigSurveyTotalCountData(addCaseSetSurveyRequest);
		updateChartConfigSurveySectionQuestionSelectedOptionMapValueTotalCountData(addCaseSetSurveyRequest);
		
	}
	
	private void updateChartConfigSurveySectionQuestionSelectedOptionMapValueTotalCountData(AddCaseSetSurveyRequest addCaseSetSurveyRequest) {
		
		for(QuestionResponse questionResponse : addCaseSetSurveyRequest.getQuestionResponse()) {
			
			boolean condition = Objects.nonNull(questionResponse.getOptionMap()) && questionResponse.getOptionMap().size() > 0 && questionResponse.getResponse()!=null && questionResponse.getResponse().getValue()!=null &&!questionResponse.getResponse().getValue().isEmpty();
			if(condition) {
				JSONArray result = questionResponse.getResponse().getValue();
				
				for(int i= 0 ; i < result.size(); i++ ){
					
					String option = result.getString(i);
					
					List<ChartConfigSurveySectionQuestion> chartConfigSurveySectionQuestionList = chartConfigSurveySectionQuestionRepository.
							findBySurveyIdAndSectionIdAndLanguageIdAndQuestionIdAndOptionSelectedId(addCaseSetSurveyRequest.getSurveyId(),
								addCaseSetSurveyRequest.getSectionId(),	addCaseSetSurveyRequest.getLanguageId(),
								questionResponse.getId(), option);
				
					if(Objects.nonNull(chartConfigSurveySectionQuestionList) && chartConfigSurveySectionQuestionList.size() > 0) {
					
						for (ChartConfigSurveySectionQuestion chartConfigSurveySectionQuestion : chartConfigSurveySectionQuestionList) {
						
							ChartConfigSurveySectionQuestionData chartConfigSurveySectionQuestionData = chartConfigSurveySectionQuestionDataRepository.
									findByChartConfigQuestionId(chartConfigSurveySectionQuestion.getId());
							chartConfigSurveySectionQuestionData.setCount(chartConfigSurveySectionQuestionData.getCount() + 1);
							chartConfigSurveySectionQuestionDataRepository.save(chartConfigSurveySectionQuestionData);
						}
					}
				}
			}
			
			if(Objects.nonNull(questionResponse.getDependentQuestionResponse()))
				updateChartConfigSurveySectionDependentQuestionSelectedOptionMapCount(addCaseSetSurveyRequest, questionResponse);
		}
	}
	
	private void updateChartConfigSurveySectionDependentQuestionSelectedOptionMapCount(AddCaseSetSurveyRequest addCaseSetSurveyRequest, QuestionResponse questionResponse) {
		
		for(QuestionResponse dependentQuestionsResponse : questionResponse.getDependentQuestionResponse()) {
		
			boolean condition = Objects.nonNull(dependentQuestionsResponse.getOptionMap()) && dependentQuestionsResponse.getOptionMap().size() > 0 && dependentQuestionsResponse.getResponse()!=null && dependentQuestionsResponse.getResponse().getValue()!=null;
			if(condition) {
			JSONArray result = dependentQuestionsResponse.getResponse().getValue();
			
			for(int i= 0 ; i < result.size(); i++ ){
				
				String dependentOption = result.getString(i);
			
				List<ChartConfigSurveySectionDependentQuestion> chartConfigSurveySectionDependentQuestionList = chartConfigSurveySectionDependentQuestionRepository.
						findBySurveyIdAndSectionIdAndLanguageIdAndQuestionIdAndDependentQuestionIdAndOptionSelectedId(addCaseSetSurveyRequest.getSurveyId(),
							addCaseSetSurveyRequest.getSectionId(),	addCaseSetSurveyRequest.getLanguageId(),
							questionResponse.getId(), dependentQuestionsResponse.getId(), dependentOption);
			
				if(Objects.nonNull(chartConfigSurveySectionDependentQuestionList) && chartConfigSurveySectionDependentQuestionList.size() > 0) {
				
					for (ChartConfigSurveySectionDependentQuestion chartConfigSurveySectionDependentQuestion : chartConfigSurveySectionDependentQuestionList) {
					
						ChartConfigSurveySectionDependentQuestionData chartConfigSurveySectionDependentQuestionData = chartConfigSurveySectionDependentQuestionDataRepository.
								findByChartConfigDependentQuestionId(chartConfigSurveySectionDependentQuestion.getId());
						chartConfigSurveySectionDependentQuestionData.setCount(chartConfigSurveySectionDependentQuestionData.getCount() + 1);
						chartConfigSurveySectionDependentQuestionDataRepository.save(chartConfigSurveySectionDependentQuestionData);
					}
				}
			}
}
		}
	}

	private void updateChartConfigSurveyTotalCountData(AddCaseSetSurveyRequest addCaseSetSurveyRequest) {
		
		List<ChartConfigSurvey> chartConfigSurveyList = chartConfigSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(
				addCaseSetSurveyRequest.getCommunityId(), addCaseSetSurveyRequest.getSurveyId(),
				addCaseSetSurveyRequest.getLanguageId());
		
		if(Objects.nonNull(chartConfigSurveyList) && chartConfigSurveyList.size() > 0) {
			
			for (ChartConfigSurvey chartConfigSurvey : chartConfigSurveyList) {
				
				if(Objects.nonNull(chartConfigSurvey.getSubmissionTypeId()) && chartConfigSurvey.getSubmissionTypeId() != 0) {
					
					if(chartConfigSurvey.getSubmissionTypeId().equals(addCaseSetSurveyRequest.getSubmissionTypeId())) {
						ChartConfigSurveyData chartConfigSurveyData = chartConfigSurveyDataRepository.
								findByChartConfigSurveyId(chartConfigSurvey.getId());
						chartConfigSurveyData.setCount(chartConfigSurveyData.getCount() + 1);
						chartConfigSurveyDataRepository.save(chartConfigSurveyData);
					}
					
				}else {
					ChartConfigSurveyData chartConfigSurveyData = chartConfigSurveyDataRepository.
							findByChartConfigSurveyId(chartConfigSurvey.getId());
					chartConfigSurveyData.setCount(chartConfigSurveyData.getCount() + 1);
					chartConfigSurveyDataRepository.save(chartConfigSurveyData);
				}
			}
		}
	}

	private void updateChartConfigCommunitySurveyTotalCountData(AddCaseSetSurveyRequest addCaseSetSurveyRequest) {
		
		List<ChartConfigCommunity> chartConfigCommunityList = chartConfigCommunityRepository.findByCommunityIdAndComponentIdAndLanguageId(
				addCaseSetSurveyRequest.getCommunityId(),
				masterComponentRepository.findByName(ChartComponent.SURVEY.getComponentName()).getId(),
				addCaseSetSurveyRequest.getLanguageId());
		
		if(Objects.nonNull(chartConfigCommunityList) && chartConfigCommunityList.size() > 0) {
			
			for(ChartConfigCommunity chartConfigCommunity : chartConfigCommunityList) {
				
				if(Objects.nonNull(chartConfigCommunity.getSubmissionTypeId()) && chartConfigCommunity.getSubmissionTypeId() != 0) {
					
					if(chartConfigCommunity.getSubmissionTypeId().equals(addCaseSetSurveyRequest.getSubmissionTypeId())) {
						ChartConfigCommunityData chartConfigCommunityData = chartConfigCommunityDataRepository.findByChartConfigCommunityId(chartConfigCommunity.getId());
						chartConfigCommunityData.setCount(chartConfigCommunityData.getCount() + 1);
						chartConfigCommunityDataRepository.save(chartConfigCommunityData);
					}
				}
				else {
					ChartConfigCommunityData chartConfigCommunityData = chartConfigCommunityDataRepository.findByChartConfigCommunityId(chartConfigCommunity.getId());
					chartConfigCommunityData.setCount(chartConfigCommunityData.getCount() + 1);
					chartConfigCommunityDataRepository.save(chartConfigCommunityData);
				}
			}
		}
	}

	@SneakyThrows
	private void addCaseSetSurveyAnalyticsDateWise(String communityId, Long languageId, Long submissionTypeId,
			String submissionType) {

		LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
		LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

		List<AnalyticCaseSetSurveyDateWise> analyticCaseSetSurveyDateWise = analyticCaseSetSurveyDateWiseRepository
				.findByCommunityIdAndLanguageIdAndSubmissionTypeIdAndCreatedDateBetween(communityId, languageId,
						submissionTypeId, Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant()),
						Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant()));
		
		if (Objects.nonNull(analyticCaseSetSurveyDateWise)) {
			if (analyticCaseSetSurveyDateWise.size() > 1) {
				for (int j = 0; j < analyticCaseSetSurveyDateWise.size()-1; j++) {
					analyticCaseSetSurveyDateWise.remove(j);
				}
			}
			for(AnalyticCaseSetSurveyDateWise analyticCaseSetServiceDateWiseData : analyticCaseSetSurveyDateWise) {
				analyticCaseSetServiceDateWiseData.setTotalCount(analyticCaseSetServiceDateWiseData.getTotalCount() + 1);
				analyticCaseSetSurveyDateWiseRepository.save(analyticCaseSetServiceDateWiseData);
			}
			if(analyticCaseSetSurveyDateWise.size()==0) {
				AnalyticCaseSetSurveyDateWise newAnalyticCaseSetSurveyDateWise = new AnalyticCaseSetSurveyDateWise(
						SequenceGenerator.generateSequence(AnalyticCaseSetSurveyDateWise.SEQUENCE_NAME), communityId,
						languageId, submissionTypeId, submissionType, 1l, true);
				newAnalyticCaseSetSurveyDateWise.setCreatedDate(CommonUtils.getCurrentDate());
				analyticCaseSetSurveyDateWiseRepository.save(newAnalyticCaseSetSurveyDateWise);
			}
		} else {
			AnalyticCaseSetSurveyDateWise newAnalyticCaseSetSurveyDateWise = new AnalyticCaseSetSurveyDateWise(
					SequenceGenerator.generateSequence(AnalyticCaseSetSurveyDateWise.SEQUENCE_NAME), communityId,
					languageId, submissionTypeId, submissionType, 1l, true);
			newAnalyticCaseSetSurveyDateWise.setCreatedDate(CommonUtils.getCurrentDate());
			analyticCaseSetSurveyDateWiseRepository.save(newAnalyticCaseSetSurveyDateWise);
		}
		

		

	}
	
	@SneakyThrows
	public void addCaseSetSurveyWithMultipleSectionsAnalytics(AddCaseSetForSurveyWithMultipleSectionsRequest addCaseSetForSurveyWithMultipleSectionsRequest, String surveyName) {
	
	AnalyticCaseSetSurvey analyticCaseSetSurvey = analyticCaseSetSurveyRepository
			.findByCommunityIdAndLanguageIdAndSurveyIdAndSubmissionTypeId(addCaseSetForSurveyWithMultipleSectionsRequest.getCommunityId(),
					addCaseSetForSurveyWithMultipleSectionsRequest.getLanguageId(), addCaseSetForSurveyWithMultipleSectionsRequest.getSurveyId(),
					addCaseSetForSurveyWithMultipleSectionsRequest.getSubmissionTypeId());

	if (Objects.nonNull(analyticCaseSetSurvey)) {
		analyticCaseSetSurvey.setTotalCount(analyticCaseSetSurvey.getTotalCount() + 1);
		analyticCaseSetSurveyRepository.save(analyticCaseSetSurvey);
	} else {
		AnalyticCaseSetSurvey newAnalyticCaseSetSurvey = new AnalyticCaseSetSurvey(
				SequenceGenerator.generateSequence(AnalyticCaseSetSurvey.SEQUENCE_NAME),
				addCaseSetForSurveyWithMultipleSectionsRequest.getCommunityId(), addCaseSetForSurveyWithMultipleSectionsRequest.getLanguageId(),
				addCaseSetForSurveyWithMultipleSectionsRequest.getSurveyId(), surveyName, addCaseSetForSurveyWithMultipleSectionsRequest.getSubmissionTypeId(),
				addCaseSetForSurveyWithMultipleSectionsRequest.getSubmissionType(), 1l, true);
		newAnalyticCaseSetSurvey.setCreatedDate(CommonUtils.getCurrentDate());
		analyticCaseSetSurveyRepository.save(newAnalyticCaseSetSurvey);
	}

	addCaseSetSurveyAnalyticsDateWise(addCaseSetForSurveyWithMultipleSectionsRequest.getCommunityId(),
			addCaseSetForSurveyWithMultipleSectionsRequest.getLanguageId(), addCaseSetForSurveyWithMultipleSectionsRequest.getSubmissionTypeId(),
			addCaseSetForSurveyWithMultipleSectionsRequest.getSubmissionType());
	
	//updateChartConfigData(addCaseSetSurveyRequest);
	}
	


}