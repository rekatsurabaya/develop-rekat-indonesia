package com.dure.imonitor.dynamicdashboard.utils;

import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.dure.imonitor.cases.model.AnalyticCaseSetSurvey;
import com.dure.imonitor.cases.pojo.OptionCount;
import com.dure.imonitor.cases.repos.AnalyticCaseSetSurveyRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveySubmissionTypeRepository;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigDTO;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigCommunity;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigCommunityData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurvey;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveyData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionDependentQuestion;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionDependentQuestionData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionQuestion;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigSurveySectionQuestionData;
import com.dure.imonitor.dynamicdashboard.pojo.AxisDetails;
import com.dure.imonitor.dynamicdashboard.pojo.OptionMapDetails;
import com.dure.imonitor.dynamicdashboard.pojo.OptionMapResultDetails;
import com.dure.imonitor.dynamicdashboard.pojo.SectionDependentQuestionDetails;
import com.dure.imonitor.dynamicdashboard.pojo.SectionDetails;
import com.dure.imonitor.dynamicdashboard.pojo.SectionQuestionDetails;
import com.dure.imonitor.dynamicdashboard.pojo.SubmissionTypeResultDetails;
import com.dure.imonitor.dynamicdashboard.pojo.SurveyDetails;
import com.dure.imonitor.dynamicdashboard.pojo.SurveyResultDetails;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigCommunityDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigCommunityRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigSurveyDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigSurveyRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigSurveySectionDependentQuestionDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigSurveySectionDependentQuestionRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigSurveySectionQuestionDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigSurveySectionQuestionRepository;
import com.dure.imonitor.dynamicdashboard.request.AddChartConfigRequest;
import com.dure.imonitor.dynamicdashboard.response.GetChartConfigResponse;
import com.dure.imonitor.getinvolved.repos.MasterSurveyRepository;

@Component
public class DynamicSurveyChartUtils {

	private static final Logger logger = LogManager.getLogger(DynamicSurveyChartUtils.class);
	
	@Autowired
	private CaseSetSurveyRepository caseSetSurveyRepository;
	
	@Autowired
	private ChartConfigCommunityRepository chartConfigCommunityRepository;

	@Autowired
	private ChartConfigCommunityDataRepository chartConfigCommunityDataRepository;
	
	@Autowired
    private MasterSurveyRepository masterSurveyRepository;
	
	@Autowired
	private ChartConfigSurveyRepository chartConfigSurveyRepository;

	@Autowired
	private ChartConfigSurveyDataRepository chartConfigSurveyDataRepository;
	
	@Autowired
	private ChartConfigSurveySectionQuestionRepository chartConfigSurveySectionQuestionRepository;

	@Autowired
	private ChartConfigSurveySectionQuestionDataRepository chartConfigSurveySectionQuestionDataRepository;
	
	@Autowired
	CaseSetSurveySubmissionTypeRepository caseSetSurveySubmissionTypeRepository;
	
	@Autowired
	AnalyticCaseSetSurveyRepository analyticCaseSetSurveyRepository;
	
	@Autowired
	private ChartConfigSurveySectionDependentQuestionRepository chartConfigSurveySectionDependentQuestionRepository;

	@Autowired
	private ChartConfigSurveySectionDependentQuestionDataRepository chartConfigSurveySectionDependentQuestionDataRepository;
	
	public void saveSurveysTotalCaseSetCounts(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicSurveyChartUtils - Inside saveSurveysTotalCaseSetCounts method");
		
		for(Long surveyId : addChartConfigRequest.getSurveyIdList()) {
			
			Long chartConfigSurveyId = SequenceGenerator.generateSequence(ChartConfigSurvey.SEQUENCE_NAME); 
			
			String surveyName = masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(communityId,
					surveyId, addChartConfigRequest.getLanguageId()).getName();
			
			ChartConfigSurvey chartConfigSurvey = new ChartConfigSurvey(chartConfigSurveyId,
					chartConfigId, communityId, surveyId, addChartConfigRequest.getLanguageId(),surveyName,
					0l, StringUtils.EMPTY, addChartConfigRequest.getColour(), Boolean.TRUE);
			
			chartConfigSurvey.setCreatedDate(CommonUtils.getCurrentDate());
			chartConfigSurveyRepository.save(chartConfigSurvey);
			
			Long count = caseSetSurveyRepository.countByCommunityIdAndSurveyIdAndLanguageId(communityId, surveyId, addChartConfigRequest.getLanguageId());
			
			ChartConfigSurveyData chartConfigSurveyData = new ChartConfigSurveyData(
					SequenceGenerator.generateSequence(ChartConfigSurveyData.SEQUENCE_NAME),
					chartConfigSurveyId, communityId, surveyId, addChartConfigRequest.getLanguageId(),
					surveyName, 0l, StringUtils.EMPTY, count, Boolean.TRUE);
			chartConfigSurveyData.setCreatedDate(CommonUtils.getCurrentDate());
			chartConfigSurveyDataRepository.save(chartConfigSurveyData);
		}
	}
	
	public void saveCommunitySurveyTotalCountData(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicSurveyChartUtils - Inside saveCommunitySurveyTotalCountData method");
		
		Long chartConfigCommunityId = SequenceGenerator.generateSequence(ChartConfigCommunity.SEQUENCE_NAME);
		
		ChartConfigCommunity chartConfigCommunity =  new ChartConfigCommunity(
				chartConfigCommunityId, chartConfigId, communityId, addChartConfigRequest.getLanguageId(),
				addChartConfigRequest.getComponentId(), 0, StringUtils.EMPTY, 0l, StringUtils.EMPTY,
				addChartConfigRequest.getColour(), Boolean.TRUE);
		
		chartConfigCommunity.setCreatedDate(CommonUtils.getCurrentDate());
		chartConfigCommunityRepository.save(chartConfigCommunity);
		
		Long count  = caseSetSurveyRepository.countByCommunityIdAndLanguageId(communityId, addChartConfigRequest.getLanguageId());

		ChartConfigCommunityData chartConfigCommunityData = new ChartConfigCommunityData(
				SequenceGenerator.generateSequence(ChartConfigCommunityData.SEQUENCE_NAME),
				chartConfigCommunityId, communityId, addChartConfigRequest.getLanguageId(),
				addChartConfigRequest.getComponentId(), 0, StringUtils.EMPTY, 0l, StringUtils.EMPTY,
				count, Boolean.TRUE);
		
		chartConfigCommunityData.setCreatedDate(CommonUtils.getCurrentDate());
		chartConfigCommunityDataRepository.save(chartConfigCommunityData);
	}
	
	public void saveSurveySectionQuestionSelectedOptionCount(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicSurveyChartUtils - Inside saveSurveySectionQuestionSelectedOptionCount method");
		
		for (SurveyDetails surveyDetails : addChartConfigRequest.getSurveyDetailsList()) {

			Long surveyId = surveyDetails.getSurveyId();
			Long languageId = surveyDetails.getLanguageId();
			
			for(SectionDetails sectionDetails : surveyDetails.getSectionDetailsList()) {
				
				Long sectionId = sectionDetails.getSectionId();
				
				for (SectionQuestionDetails sectionQuestionDetails : sectionDetails.getSectionQuestionDetailsList()) {

					Long questionId = sectionQuestionDetails.getId();
					String questionName = sectionQuestionDetails.getName();

					for (OptionMapDetails optionMapDetails : sectionQuestionDetails.getOptionMapDetailsList()) {

						Long chartConfigQuestionId = SequenceGenerator.generateSequence(ChartConfigSurveySectionQuestion.SEQUENCE_NAME);
						
						ChartConfigSurveySectionQuestion chartConfigSurveySectionQuestion = new ChartConfigSurveySectionQuestion(
								chartConfigQuestionId, chartConfigId, surveyId, sectionId, languageId, questionId, questionName,
								optionMapDetails.getId(), optionMapDetails.getName(), optionMapDetails.getColour(),
								Boolean.TRUE);

						chartConfigSurveySectionQuestion.setCreatedDate(CommonUtils.getCurrentDate());
						chartConfigSurveySectionQuestionRepository.save(chartConfigSurveySectionQuestion);

						OptionCount result = caseSetSurveyRepository.countBySurveyIdAndSectionIdAndLanguageIdAndQuestionResponseQuestionIdAndQuestionResponseResponseValue(
								communityId, surveyId, sectionId, languageId, questionId, optionMapDetails.getId());
						
						ChartConfigSurveySectionQuestionData chartConfigSurveySectionQuestionData = new ChartConfigSurveySectionQuestionData(
								SequenceGenerator.generateSequence(ChartConfigSurveySectionQuestionData.SEQUENCE_NAME),
								chartConfigQuestionId, surveyId, sectionId, languageId, questionId, optionMapDetails.getId(),
								optionMapDetails.getName(), (Objects.nonNull(result) ? result.getCount() : 0l), Boolean.TRUE);
						
						chartConfigSurveySectionQuestionData.setCreatedDate(CommonUtils.getCurrentDate());
						chartConfigSurveySectionQuestionDataRepository.save(chartConfigSurveySectionQuestionData);
						
					}
				}
			}
		}
	}
	
	public void saveSurveySectionDependentQuestionSelectedOptionCount(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicSurveyChartUtils - Inside saveSurveySectionDependentQuestionSelectedOptionCount method");
		
		for (SurveyDetails surveyDetails : addChartConfigRequest.getSurveyDetailsList()) {

			Long surveyId = surveyDetails.getSurveyId();
			Long languageId = surveyDetails.getLanguageId();
			
			for(SectionDetails sectionDetails : surveyDetails.getSectionDetailsList()) {
				
				Long sectionId = sectionDetails.getSectionId();
				
				for (SectionQuestionDetails sectionQuestionDetails : sectionDetails.getSectionQuestionDetailsList()) {

					Long questionId = sectionQuestionDetails.getId();

					for(SectionDependentQuestionDetails sectionDependentQuestionDetails : sectionQuestionDetails.getSectionDependentQuestionDetailsList()) {
						
						Long dependentQuestionId = sectionDependentQuestionDetails.getId();
						String dependentQuestionName = sectionDependentQuestionDetails.getName();
						
						for (OptionMapDetails optionMapDetails : sectionDependentQuestionDetails.getOptionMapDetailsList()) {

							Long chartConfigDependentQuestionId = SequenceGenerator.generateSequence(ChartConfigSurveySectionDependentQuestion.SEQUENCE_NAME);
							
							ChartConfigSurveySectionDependentQuestion chartConfigSurveySectionDependentQuestion = new ChartConfigSurveySectionDependentQuestion(
									chartConfigDependentQuestionId, chartConfigId, surveyId, sectionId, languageId, questionId, dependentQuestionId,
									dependentQuestionName, optionMapDetails.getId(), optionMapDetails.getName(), optionMapDetails.getColour(),
									Boolean.TRUE);

							chartConfigSurveySectionDependentQuestion.setCreatedDate(CommonUtils.getCurrentDate());
							chartConfigSurveySectionDependentQuestionRepository.save(chartConfigSurveySectionDependentQuestion);

							OptionCount result = caseSetSurveyRepository.countBySectionDependentQuestionResponseIdAndDependentQuestionResponseResponseValue(
									communityId, surveyId, sectionId, languageId, questionId, dependentQuestionId, optionMapDetails.getId());
							
							ChartConfigSurveySectionDependentQuestionData chartConfigSurveySectionDependentQuestionData = new ChartConfigSurveySectionDependentQuestionData(
									SequenceGenerator.generateSequence(ChartConfigSurveySectionDependentQuestionData.SEQUENCE_NAME),
									chartConfigDependentQuestionId, surveyId, sectionId, languageId, questionId, dependentQuestionId,
									optionMapDetails.getId(), optionMapDetails.getName(), (Objects.nonNull(result) ? result.getCount() : 0l), Boolean.TRUE);
							
							chartConfigSurveySectionDependentQuestionData.setCreatedDate(CommonUtils.getCurrentDate());
							chartConfigSurveySectionDependentQuestionDataRepository.save(chartConfigSurveySectionDependentQuestionData);
						}
					}
				}
			}
		}
	}
	
	public void saveSubmissionTypeCountForGivenSurveyIdAndSubmissionTypeId(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicSurveyChartUtils - Inside saveSubmissionTypeCountForGivenSurveyIdAndSubmissionTypeId method");
		
		for(Long surveyId : addChartConfigRequest.getSurveyIdList()) {
			
			for (Long submissionTypeId : addChartConfigRequest.getSubmissionTypeIdList()) {
			
				Long chartConfigSurveyId = SequenceGenerator.generateSequence(ChartConfigSurvey.SEQUENCE_NAME); 
				
				String surveyName = masterSurveyRepository.findByCommunityIdAndSurveyIdAndLanguageId(communityId,
						surveyId, addChartConfigRequest.getLanguageId()).getName();
			
				String submissionType = caseSetSurveySubmissionTypeRepository.findById(submissionTypeId).get().getName();
				
				ChartConfigSurvey chartConfigSurvey = new ChartConfigSurvey(chartConfigSurveyId,
						chartConfigId, communityId, surveyId, addChartConfigRequest.getLanguageId(),
						surveyName, submissionTypeId, submissionType, addChartConfigRequest.getColour(), Boolean.TRUE);
				
				chartConfigSurvey.setCreatedDate(CommonUtils.getCurrentDate());
				chartConfigSurveyRepository.save(chartConfigSurvey);
			
				AnalyticCaseSetSurvey analyticCaseSetSurvey = analyticCaseSetSurveyRepository.
						findByCommunityIdAndLanguageIdAndSurveyIdAndSubmissionTypeId(communityId,
								addChartConfigRequest.getLanguageId(), surveyId, submissionTypeId);
			
				ChartConfigSurveyData chartConfigSurveyData = new ChartConfigSurveyData(
						SequenceGenerator.generateSequence(ChartConfigSurveyData.SEQUENCE_NAME),
						chartConfigSurveyId, communityId, surveyId, addChartConfigRequest.getLanguageId(),
						surveyName, submissionTypeId, submissionType, analyticCaseSetSurvey.getTotalCount(), Boolean.TRUE);
				chartConfigSurveyData.setCreatedDate(CommonUtils.getCurrentDate());
				chartConfigSurveyDataRepository.save(chartConfigSurveyData);
			
			}
		}
	}
	
	public void saveSubmissionTypeCountForGivenCommunityIdAndSubmissionTypeId(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicSurveyChartUtils - Inside saveSubmissionTypeCountForGivenCommunityIdAndSubmissionTypeId method");
		
		for (Long submissionTypeId : addChartConfigRequest.getSubmissionTypeIdList()) {
			
			String submissionType = caseSetSurveySubmissionTypeRepository.findById(submissionTypeId).get().getName();
				
			Long chartConfigCommunityId = SequenceGenerator.generateSequence(ChartConfigCommunity.SEQUENCE_NAME);
				
			ChartConfigCommunity chartConfigCommunity =  new ChartConfigCommunity(
					chartConfigCommunityId, chartConfigId, communityId, addChartConfigRequest.getLanguageId(),
					addChartConfigRequest.getComponentId(), 0, StringUtils.EMPTY, submissionTypeId, submissionType,
					addChartConfigRequest.getColour(), Boolean.TRUE);
				
			chartConfigCommunity.setCreatedDate(CommonUtils.getCurrentDate());
			chartConfigCommunityRepository.save(chartConfigCommunity);
				
			Long count  = caseSetSurveyRepository.countByCommunityIdAndLanguageIdAndSubmissionTypeId(communityId, addChartConfigRequest.getLanguageId(), submissionTypeId);

			ChartConfigCommunityData chartConfigCommunityData = new ChartConfigCommunityData(
					SequenceGenerator.generateSequence(ChartConfigCommunityData.SEQUENCE_NAME),
					chartConfigCommunityId, communityId, addChartConfigRequest.getLanguageId(),
					addChartConfigRequest.getComponentId(), 0, StringUtils.EMPTY, submissionTypeId,
					submissionType, count, Boolean.TRUE);
				
			chartConfigCommunityData.setCreatedDate(CommonUtils.getCurrentDate());
			chartConfigCommunityDataRepository.save(chartConfigCommunityData);
		}
	}
	
	public void getSumOfTotalCaseSetCountForGivenSurveysBlockChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicSurveyChartUtils - Inside getSumOfTotalCaseSetCountForGivenSurveysBlockChart method");
		
		List<ChartConfigSurvey> chartConfigSurveyList = chartConfigSurveyRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<Long> surveyIdList = new LinkedList();
		List<SurveyResultDetails> surveyResultDetailsList = new LinkedList();
		
		for (ChartConfigSurvey chartConfigSurvey : chartConfigSurveyList) {
			
			ChartConfigSurveyData chartConfigSurveyData = chartConfigSurveyDataRepository.findByChartConfigSurveyId(chartConfigSurvey.getId());
			
			SurveyResultDetails surveyResultDetails =  new SurveyResultDetails();
			surveyResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			surveyResultDetails.setSurveyId(chartConfigSurveyData.getSurveyId());
			surveyResultDetails.setSurveyName(chartConfigSurveyData.getSurveyName());
			surveyResultDetails.setLanguageId(chartConfigSurveyData.getLanguageId());
			surveyResultDetails.setColour(chartConfigSurvey.getColour());
			surveyResultDetails.setCount(chartConfigSurveyData.getCount());
			
			surveyResultDetailsList.add(surveyResultDetails);
			totalCount = totalCount + chartConfigSurveyData.getCount();
			surveyIdList.add(chartConfigSurveyData.getSurveyId());
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setSurveyIdList(surveyIdList);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		getChartConfigResponse.setSurveyResultDetails(surveyResultDetailsList);
		
		if(Objects.nonNull(chartConfigSurveyList) && chartConfigSurveyList.size() > 0 && Objects.nonNull(chartConfigSurveyList.get(0)))
			getChartConfigResponse.setColour(chartConfigSurveyList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getTotalCountOfAllCaseSetSurveysSubmittedForCommunityBlockChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicSurveyChartUtils - Inside getTotalCountOfAllCaseSetSurveysSubmittedForCommunityBlockChart method");
		
		List<ChartConfigCommunity> chartConfigCommunityList = chartConfigCommunityRepository.findByChartConfigId(chartConfigDTO.getId());
			
		for(ChartConfigCommunity chartConfigCommunity : chartConfigCommunityList) {
			ChartConfigCommunityData chartConfigCommunityData = chartConfigCommunityDataRepository.findByChartConfigCommunityId(chartConfigCommunity.getId());
			
			GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
				getChartConfigResponse.setColour(chartConfigCommunity.getColour());
				getChartConfigResponse.setTotalCount(chartConfigCommunityData.getCount());
				getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
			
				getChartConfigResponseList.add(getChartConfigResponse);
		}
	}
	
	public void getSumOfSelectedOptionForGivenSurveySectionQuestionBlockChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicSurveyChartUtils - Inside getSumOfSelectedOptionForGivenSurveySectionQuestionBlockChart method");
		
		List<ChartConfigSurveySectionQuestion> chartConfigSurveySectionQuestionList = chartConfigSurveySectionQuestionRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<OptionMapResultDetails> optionMapResultDetailsList = new LinkedList();
		
		for (ChartConfigSurveySectionQuestion chartConfigSurveySectionQuestion : chartConfigSurveySectionQuestionList) {
			
			ChartConfigSurveySectionQuestionData chartConfigSurveySectionQuestionData = chartConfigSurveySectionQuestionDataRepository.
					findByChartConfigQuestionId(chartConfigSurveySectionQuestion.getId());
			
			OptionMapResultDetails optionMapResultDetails = new OptionMapResultDetails();
			optionMapResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			optionMapResultDetails.setSurveyId(chartConfigSurveySectionQuestionData.getSurveyId());
			optionMapResultDetails.setSectionId(chartConfigSurveySectionQuestionData.getSectionId());
			optionMapResultDetails.setLanguageId(chartConfigSurveySectionQuestionData.getLanguageId());
			optionMapResultDetails.setQuestionId(chartConfigSurveySectionQuestionData.getQuestionId());
			optionMapResultDetails.setQuestionName(chartConfigSurveySectionQuestion.getQuestionName());
			optionMapResultDetails.setId(chartConfigSurveySectionQuestionData.getOptionSelectedId());
			optionMapResultDetails.setName(chartConfigSurveySectionQuestionData.getOptionSelectedName());
			optionMapResultDetails.setColour(chartConfigSurveySectionQuestion.getColour());
			optionMapResultDetails.setCount(chartConfigSurveySectionQuestionData.getCount());
			optionMapResultDetails.setIsService(Boolean.FALSE);
			optionMapResultDetails.setIsDependentQuestion(Boolean.FALSE);
			
			optionMapResultDetailsList.add(optionMapResultDetails);
			
			totalCount = totalCount + chartConfigSurveySectionQuestionData.getCount();
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		getChartConfigResponse.setOptionMapResultDetails(optionMapResultDetailsList);
		
		if(Objects.nonNull(chartConfigSurveySectionQuestionList) && chartConfigSurveySectionQuestionList.size() > 0 && Objects.nonNull(chartConfigSurveySectionQuestionList.get(0)))
			getChartConfigResponse.setColour(chartConfigSurveySectionQuestionList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getSubmissionTypeCountForGivenSurveyIdAndSubmissionTypeIdBlockChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicSurveyChartUtils - Inside getSubmissionTypeCountForGivenSurveyIdAndSubmissionTypeIdBlockChart method");
		
		List<ChartConfigSurvey> chartConfigSurveyList = chartConfigSurveyRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<Long> surveyIdList = new LinkedList();
		List<SubmissionTypeResultDetails> submissionTypeResultDetailsList = new LinkedList();
		
		for (ChartConfigSurvey chartConfigSurvey : chartConfigSurveyList) {
			
			ChartConfigSurveyData chartConfigSurveyData = chartConfigSurveyDataRepository.findByChartConfigSurveyId(chartConfigSurvey.getId());
			
			SubmissionTypeResultDetails submissionTypeResultDetails = new SubmissionTypeResultDetails();
			submissionTypeResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			submissionTypeResultDetails.setSurveyId(chartConfigSurveyData.getSurveyId());
			submissionTypeResultDetails.setId(chartConfigSurveyData.getSubmissionTypeId());
			submissionTypeResultDetails.setType(chartConfigSurveyData.getSubmissionType());
			submissionTypeResultDetails.setCount(chartConfigSurveyData.getCount());
			
			submissionTypeResultDetailsList.add(submissionTypeResultDetails);
			
			totalCount = totalCount + chartConfigSurveyData.getCount();
			surveyIdList.add(chartConfigSurveyData.getSurveyId());
		}
		
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setSurveyIdList(surveyIdList);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSubmissionTypeResultDetails(submissionTypeResultDetailsList);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		
		if(Objects.nonNull(chartConfigSurveyList) && chartConfigSurveyList.size() > 0 && Objects.nonNull(chartConfigSurveyList.get(0)))
			getChartConfigResponse.setColour(chartConfigSurveyList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getSubmissionTypeCountForGivenCommunityIdAndSubmissionTypeIdBlockChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicSurveyChartUtils - Inside getSubmissionTypeCountForGivenCommunityIdAndSubmissionTypeIdBlockChart method");
		
		List<ChartConfigCommunity> chartConfigCommunityList = chartConfigCommunityRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<SubmissionTypeResultDetails> submissionTypeResultDetailsList = new LinkedList();
		
		for (ChartConfigCommunity chartConfigCommunity : chartConfigCommunityList) {
			
			ChartConfigCommunityData chartConfigCommunityData = chartConfigCommunityDataRepository.findByChartConfigCommunityId(chartConfigCommunity.getId());
			
			SubmissionTypeResultDetails submissionTypeResultDetails = new SubmissionTypeResultDetails();
			submissionTypeResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			submissionTypeResultDetails.setId(chartConfigCommunityData.getSubmissionTypeId());
			submissionTypeResultDetails.setType(chartConfigCommunityData.getSubmissionType());
			submissionTypeResultDetails.setCount(chartConfigCommunityData.getCount());
			
			submissionTypeResultDetailsList.add(submissionTypeResultDetails);
			totalCount = totalCount + chartConfigCommunityData.getCount();
		}
		
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSubmissionTypeResultDetails(submissionTypeResultDetailsList);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		
		if(Objects.nonNull(chartConfigCommunityList) && chartConfigCommunityList.size() > 0 && Objects.nonNull(chartConfigCommunityList.get(0)))
			getChartConfigResponse.setColour(chartConfigCommunityList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getTotalCountOfSurveysSubmittedTodayForCommunityBlockChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicSurveyChartUtils - Inside getTotalCountOfSurveysSubmittedTodayForCommunityBlockChart method");
		
		LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
		LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

		Long caseSetCountForToday = caseSetSurveyRepository.countByCommunityIdAndLanguageIdAndCreatedDateBetween(
				chartConfigDTO.getCommunityId(), chartConfigDTO.getLanguageId(),
				Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant()),
				Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant()));
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setTotalCount(caseSetCountForToday);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getSumOfSelectedOptionForGivenSurveySectionQuestionBarChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO, List<AxisDetails> axisDetailsList) {
		
		logger.info("DynamicSurveyChartUtils - Inside getSumOfSelectedOptionForGivenSurveySectionQuestionBarChart method");
		
		List<ChartConfigSurveySectionQuestion> chartConfigSurveySectionQuestionList = chartConfigSurveySectionQuestionRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<OptionMapResultDetails> optionMapResultDetailsList = new LinkedList();
		
		for (ChartConfigSurveySectionQuestion chartConfigSurveySectionQuestion : chartConfigSurveySectionQuestionList) {
			
			ChartConfigSurveySectionQuestionData chartConfigSurveySectionQuestionData = chartConfigSurveySectionQuestionDataRepository.
					findByChartConfigQuestionId(chartConfigSurveySectionQuestion.getId());
			
			OptionMapResultDetails optionMapResultDetails = new OptionMapResultDetails();
			optionMapResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			optionMapResultDetails.setSurveyId(chartConfigSurveySectionQuestionData.getSurveyId());
			optionMapResultDetails.setSectionId(chartConfigSurveySectionQuestionData.getSectionId());
			optionMapResultDetails.setLanguageId(chartConfigSurveySectionQuestionData.getLanguageId());
			optionMapResultDetails.setQuestionId(chartConfigSurveySectionQuestionData.getQuestionId());
			optionMapResultDetails.setQuestionName(chartConfigSurveySectionQuestion.getQuestionName());
			optionMapResultDetails.setId(chartConfigSurveySectionQuestionData.getOptionSelectedId());
			optionMapResultDetails.setName(chartConfigSurveySectionQuestionData.getOptionSelectedName());
			optionMapResultDetails.setColour(chartConfigSurveySectionQuestion.getColour());
			optionMapResultDetails.setCount(chartConfigSurveySectionQuestionData.getCount());
			optionMapResultDetails.setIsService(Boolean.FALSE);
			optionMapResultDetails.setIsDependentQuestion(Boolean.FALSE);
			
			optionMapResultDetailsList.add(optionMapResultDetails);
			
			totalCount = totalCount + chartConfigSurveySectionQuestionData.getCount();
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		getChartConfigResponse.setOptionMapResultDetails(optionMapResultDetailsList);
		getChartConfigResponse.setAxisDetailsList(axisDetailsList);
		
		if(Objects.nonNull(chartConfigSurveySectionQuestionList) && chartConfigSurveySectionQuestionList.size() > 0 && Objects.nonNull(chartConfigSurveySectionQuestionList.get(0)))
			getChartConfigResponse.setColour(chartConfigSurveySectionQuestionList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getSumOfSelectedOptionForGivenSurveySectionDependentQuestionBarChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO, List<AxisDetails> axisDetailsList) {
		
		logger.info("DynamicSurveyChartUtils - Inside getSumOfSelectedOptionForGivenSurveySectionDependentQuestionBarChart method");
		
		List<ChartConfigSurveySectionDependentQuestion> chartConfigSurveySectionDependentQuestionList = chartConfigSurveySectionDependentQuestionRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<OptionMapResultDetails> optionMapResultDetailsList = new LinkedList();
		
		for (ChartConfigSurveySectionDependentQuestion chartConfigSurveySectionDependentQuestion : chartConfigSurveySectionDependentQuestionList) {
			
			ChartConfigSurveySectionDependentQuestionData chartConfigSurveySectionDependentQuestionData = chartConfigSurveySectionDependentQuestionDataRepository.
					findByChartConfigDependentQuestionId(chartConfigSurveySectionDependentQuestion.getId());
			
			OptionMapResultDetails optionMapResultDetails = new OptionMapResultDetails();
			optionMapResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			optionMapResultDetails.setSurveyId(chartConfigSurveySectionDependentQuestionData.getSurveyId());
			optionMapResultDetails.setSectionId(chartConfigSurveySectionDependentQuestionData.getSectionId());
			optionMapResultDetails.setLanguageId(chartConfigSurveySectionDependentQuestionData.getLanguageId());
			optionMapResultDetails.setQuestionId(chartConfigSurveySectionDependentQuestionData.getQuestionId());
			optionMapResultDetails.setDependentQuestionId(chartConfigSurveySectionDependentQuestionData.getDependentQuestionId());
			optionMapResultDetails.setDependentQuestionName(chartConfigSurveySectionDependentQuestion.getDependentQuestionName());
			optionMapResultDetails.setId(chartConfigSurveySectionDependentQuestionData.getOptionSelectedId());
			optionMapResultDetails.setName(chartConfigSurveySectionDependentQuestionData.getOptionSelectedName());
			optionMapResultDetails.setColour(chartConfigSurveySectionDependentQuestion.getColour());
			optionMapResultDetails.setCount(chartConfigSurveySectionDependentQuestionData.getCount());
			optionMapResultDetails.setIsService(Boolean.FALSE);
			optionMapResultDetails.setIsDependentQuestion(Boolean.TRUE);
			
			optionMapResultDetailsList.add(optionMapResultDetails);
			
			totalCount = totalCount + chartConfigSurveySectionDependentQuestionData.getCount();
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		getChartConfigResponse.setOptionMapResultDetails(optionMapResultDetailsList);
		getChartConfigResponse.setAxisDetailsList(axisDetailsList);
		
		if(Objects.nonNull(chartConfigSurveySectionDependentQuestionList) && chartConfigSurveySectionDependentQuestionList.size() > 0 && Objects.nonNull(chartConfigSurveySectionDependentQuestionList.get(0)))
			getChartConfigResponse.setColour(chartConfigSurveySectionDependentQuestionList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getSumOfTotalCaseSetCountForGivenSurveysBarChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO, List<AxisDetails> axisDetailsList) {
		
		logger.info("DynamicSurveyChartUtils - Inside getSumOfTotalCaseSetCountForGivenSurveysBarChart method");
		
		List<ChartConfigSurvey> chartConfigSurveyList = chartConfigSurveyRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<Long> surveyIdList = new LinkedList();
		List<SurveyResultDetails> surveyResultDetailsList = new LinkedList();
		
		for (ChartConfigSurvey chartConfigSurvey : chartConfigSurveyList) {
			
			ChartConfigSurveyData chartConfigSurveyData = chartConfigSurveyDataRepository.findByChartConfigSurveyId(chartConfigSurvey.getId());
			
			SurveyResultDetails surveyResultDetails =  new SurveyResultDetails();
			surveyResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			surveyResultDetails.setSurveyId(chartConfigSurveyData.getSurveyId());
			surveyResultDetails.setSurveyName(chartConfigSurveyData.getSurveyName());
			surveyResultDetails.setLanguageId(chartConfigSurveyData.getLanguageId());
			surveyResultDetails.setColour(chartConfigSurvey.getColour());
			surveyResultDetails.setCount(chartConfigSurveyData.getCount());
			
			surveyResultDetailsList.add(surveyResultDetails);
			totalCount = totalCount + chartConfigSurveyData.getCount();
			surveyIdList.add(chartConfigSurveyData.getSurveyId());
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setSurveyIdList(surveyIdList);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		getChartConfigResponse.setSurveyResultDetails(surveyResultDetailsList);
		getChartConfigResponse.setAxisDetailsList(axisDetailsList);
		
		
		if(Objects.nonNull(chartConfigSurveyList) && chartConfigSurveyList.size() > 0 && Objects.nonNull(chartConfigSurveyList.get(0)))
			getChartConfigResponse.setColour(chartConfigSurveyList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getSubmissionTypeCountForGivenSurveyIdAndSubmissionTypeIdBarChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO, List<AxisDetails> axisDetailsList) {
		
		logger.info("DynamicSurveyChartUtils - Inside getSubmissionTypeCountForGivenSurveyIdAndSubmissionTypeIdBarChart method");
		
		List<ChartConfigSurvey> chartConfigSurveyList = chartConfigSurveyRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<Long> surveyIdList = new LinkedList();
		List<SubmissionTypeResultDetails> submissionTypeResultDetailsList = new LinkedList();
		
		for (ChartConfigSurvey chartConfigSurvey : chartConfigSurveyList) {
			
			ChartConfigSurveyData chartConfigSurveyData = chartConfigSurveyDataRepository.findByChartConfigSurveyId(chartConfigSurvey.getId());
			
			SubmissionTypeResultDetails submissionTypeResultDetails = new SubmissionTypeResultDetails();
			submissionTypeResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			submissionTypeResultDetails.setSurveyId(chartConfigSurveyData.getSurveyId());
			submissionTypeResultDetails.setId(chartConfigSurveyData.getSubmissionTypeId());
			submissionTypeResultDetails.setType(chartConfigSurveyData.getSubmissionType());
			submissionTypeResultDetails.setCount(chartConfigSurveyData.getCount());
			
			submissionTypeResultDetailsList.add(submissionTypeResultDetails);
			totalCount = totalCount + chartConfigSurveyData.getCount();
			surveyIdList.add(chartConfigSurveyData.getSurveyId());
		}
		
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setSurveyIdList(surveyIdList);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSubmissionTypeResultDetails(submissionTypeResultDetailsList);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		getChartConfigResponse.setAxisDetailsList(axisDetailsList);
		
		if(Objects.nonNull(chartConfigSurveyList) && chartConfigSurveyList.size() > 0 && Objects.nonNull(chartConfigSurveyList.get(0)))
			getChartConfigResponse.setColour(chartConfigSurveyList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getSubmissionTypeCountForGivenCommunityIdAndSubmissionTypeIdBarChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO, List<AxisDetails> axisDetailsList) {
		
		logger.info("DynamicSurveyChartUtils - Inside getSubmissionTypeCountForGivenCommunityIdAndSubmissionTypeIdBarChart method");
		
		List<ChartConfigCommunity> chartConfigCommunityList = chartConfigCommunityRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<SubmissionTypeResultDetails> submissionTypeResultDetailsList = new LinkedList();
		
		for (ChartConfigCommunity chartConfigCommunity : chartConfigCommunityList) {
			
			ChartConfigCommunityData chartConfigCommunityData = chartConfigCommunityDataRepository.findByChartConfigCommunityId(chartConfigCommunity.getId());
			
			SubmissionTypeResultDetails submissionTypeResultDetails = new SubmissionTypeResultDetails();
			submissionTypeResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			submissionTypeResultDetails.setId(chartConfigCommunityData.getSubmissionTypeId());
			submissionTypeResultDetails.setType(chartConfigCommunityData.getSubmissionType());
			submissionTypeResultDetails.setCount(chartConfigCommunityData.getCount());
			
			submissionTypeResultDetailsList.add(submissionTypeResultDetails);
			totalCount = totalCount + chartConfigCommunityData.getCount();
		}
		
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSubmissionTypeResultDetails(submissionTypeResultDetailsList);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		getChartConfigResponse.setAxisDetailsList(axisDetailsList);
		
		if(Objects.nonNull(chartConfigCommunityList) && chartConfigCommunityList.size() > 0 && Objects.nonNull(chartConfigCommunityList.get(0)))
			getChartConfigResponse.setColour(chartConfigCommunityList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	private GetChartConfigResponse getChartConfigResponseForGivenChartConfig(ChartConfigDTO chartConfigDTO) {
		
		GetChartConfigResponse getChartConfigResponse = new GetChartConfigResponse();
		getChartConfigResponse.setId(chartConfigDTO.getId());
		getChartConfigResponse.setCommunityId(chartConfigDTO.getCommunityId());
		getChartConfigResponse.setTemplateSectionId(chartConfigDTO.getTemplateSectionId());
		getChartConfigResponse.setTemplateSubSectionId(chartConfigDTO.getTemplateSubSectionId());
		getChartConfigResponse.setLanguageId(chartConfigDTO.getLanguageId());
		getChartConfigResponse.setChartId(chartConfigDTO.getChartId());
		getChartConfigResponse.setComponentId(chartConfigDTO.getComponentId());
		getChartConfigResponse.setOperationsId(chartConfigDTO.getOperationsId());
		getChartConfigResponse.setName(chartConfigDTO.getName());
		getChartConfigResponse.setDescription(chartConfigDTO.getDescription());
		
		return getChartConfigResponse;
	}
	
}
