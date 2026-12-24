package com.dure.imonitor.core.utils.analytics;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.dure.imonitor.cases.dto.CaseSetForServiceDTO;
import com.dure.imonitor.cases.model.AnalyticCaseSetService;
import com.dure.imonitor.cases.model.AnalyticCaseSetServiceDateWise;
import com.dure.imonitor.cases.model.AnalyticCaseSetServiceQuestionAnswers;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.QuestionResponseAnalysis;
import com.dure.imonitor.cases.repos.AnalyticCaseSetServiceDateWiseRepository;
import com.dure.imonitor.cases.repos.AnalyticCaseSetServiceQuestionAnswersRepostiory;
import com.dure.imonitor.cases.repos.AnalyticCaseSetServiceRepository;
import com.dure.imonitor.cases.request.AddCaseForServiceRequest;
import com.dure.imonitor.core.constants.ChartComponent;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigCommunity;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigCommunityData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigService;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceDependentQuestion;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceDependentQuestionData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceQuestion;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceQuestionData;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigCommunityDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigCommunityRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigServiceDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigServiceDependentQuestionDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigServiceDependentQuestionRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigServiceQuestionDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigServiceQuestionRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigServiceRepository;
import com.dure.imonitor.dynamicdashboard.repos.MasterComponentRepository;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.repos.UserRepository;

import lombok.SneakyThrows;
import net.sf.json.JSONArray;

@Component
public class CaseSetServiceAnalyticsUtils {

	@Autowired
	AnalyticCaseSetServiceRepository analyticCaseSetServiceRepository;

	@Autowired
	AnalyticCaseSetServiceDateWiseRepository analyticCaseSetServiceDateWiseRepository;
	
	@Autowired
	AnalyticCaseSetServiceQuestionAnswersRepostiory analyticCaseSetServiceQuestionAnswersRepostiory;
	
	@Autowired
	private ChartConfigServiceRepository chartConfigServiceRepository;

	@Autowired
	private ChartConfigServiceDataRepository chartConfigServiceDataRepository;
	
	@Autowired
	private ChartConfigCommunityRepository chartConfigCommunityRepository;

	@Autowired
	private ChartConfigCommunityDataRepository chartConfigCommunityDataRepository;
	
	@Autowired
	private MasterComponentRepository masterComponentRepository;
	
	@Autowired
	private ChartConfigServiceQuestionRepository chartConfigServiceQuestionRepository;

	@Autowired
	private ChartConfigServiceQuestionDataRepository chartConfigServiceQuestionDataRepository;
	
	@Autowired
	private ChartConfigServiceDependentQuestionRepository chartConfigServiceDependentQuestionRepository;

	@Autowired
	private ChartConfigServiceDependentQuestionDataRepository chartConfigServiceDependentQuestionDataRepository;
	
	@Autowired
	private UserRepository userRepository;

	@SneakyThrows
	public void addCaseSetServiceAnalytics(AddCaseForServiceRequest addCaseForServiceRequest,
			String serviceName) {
		
		if(!analyticCaseSetServiceRepository.existsByCommunityIdAndLanguageIdAndServiceId(addCaseForServiceRequest.getCommunityId(),
				addCaseForServiceRequest.getLanguageId(), addCaseForServiceRequest.getServiceId())) {
			
			AnalyticCaseSetService newAnalyticCaseSetService = new AnalyticCaseSetService(
					SequenceGenerator.generateSequence(AnalyticCaseSetService.SEQUENCE_NAME),
					addCaseForServiceRequest.getCommunityId(), addCaseForServiceRequest.getLanguageId(),
					addCaseForServiceRequest.getServiceId(), serviceName, addCaseForServiceRequest.getCaseStatus().getId(),
					addCaseForServiceRequest.getCaseStatus().getStatus(), 1l, 1l, true);
			newAnalyticCaseSetService.setCreatedDate(addCaseForServiceRequest.getReqCreatedDate() != null ? addCaseForServiceRequest.getReqCreatedDate() : CommonUtils.getCurrentDate());
			analyticCaseSetServiceRepository.save(newAnalyticCaseSetService);
			
		}else {
			
			AnalyticCaseSetService analyticCaseSetService = analyticCaseSetServiceRepository
					.findByCommunityIdAndLanguageIdAndServiceIdAndCaseStatusId(addCaseForServiceRequest.getCommunityId(),
							addCaseForServiceRequest.getLanguageId(), addCaseForServiceRequest.getServiceId(), addCaseForServiceRequest.getCaseStatus().getId());
	
			if (Objects.nonNull(analyticCaseSetService)) {
				analyticCaseSetService.setCount(analyticCaseSetService.getCount() + 1);
				
				if(analyticCaseSetService.getTotalCount() > 0l) 
					analyticCaseSetService.setTotalCount(analyticCaseSetService.getTotalCount() + 1);
				else {
					AnalyticCaseSetService analyticCaseSetServiceContainsTotalCount = analyticCaseSetServiceRepository
							.findByCommunityIdAndLanguageIdAndServiceIdAndTotalCountGreaterThan(addCaseForServiceRequest.getCommunityId(),
									addCaseForServiceRequest.getLanguageId(), addCaseForServiceRequest.getServiceId(), 0l);
					if(analyticCaseSetServiceContainsTotalCount != null) {
						analyticCaseSetServiceContainsTotalCount.setTotalCount(analyticCaseSetServiceContainsTotalCount.getTotalCount() + 1);
						analyticCaseSetServiceRepository.save(analyticCaseSetServiceContainsTotalCount);
					}
					else {
						analyticCaseSetService.setTotalCount(analyticCaseSetService.getTotalCount()+1l);
					}
				}
				analyticCaseSetServiceRepository.save(analyticCaseSetService);
			} else {
				AnalyticCaseSetService newAnalyticCaseSetService = new AnalyticCaseSetService(
						SequenceGenerator.generateSequence(AnalyticCaseSetService.SEQUENCE_NAME),
						addCaseForServiceRequest.getCommunityId(), addCaseForServiceRequest.getLanguageId(),
						addCaseForServiceRequest.getServiceId(), serviceName, addCaseForServiceRequest.getCaseStatus().getId(),
						addCaseForServiceRequest.getCaseStatus().getStatus(), 1l, 0l, true);
				newAnalyticCaseSetService.setCreatedDate(addCaseForServiceRequest.getReqCreatedDate() != null ? addCaseForServiceRequest.getReqCreatedDate() : CommonUtils.getCurrentDate());
				analyticCaseSetServiceRepository.save(newAnalyticCaseSetService);
				
				AnalyticCaseSetService analyticCaseSetServiceContainsTotalCount = analyticCaseSetServiceRepository
						.findByCommunityIdAndLanguageIdAndServiceIdAndTotalCountGreaterThan(addCaseForServiceRequest.getCommunityId(),
								addCaseForServiceRequest.getLanguageId(), addCaseForServiceRequest.getServiceId(), 0l);
				analyticCaseSetServiceContainsTotalCount.setTotalCount(analyticCaseSetServiceContainsTotalCount.getTotalCount() + 1);
				analyticCaseSetServiceRepository.save(analyticCaseSetServiceContainsTotalCount);
			}
		}

		addCaseSetServiceAnalyticsDateWise(addCaseForServiceRequest.getCommunityId(),
				addCaseForServiceRequest.getLanguageId(), addCaseForServiceRequest.getCaseStatus().getId(),
				addCaseForServiceRequest.getCaseStatus().getStatus());

		updateChartConfigData(addCaseForServiceRequest);
	}
	
	private void updateChartConfigData(AddCaseForServiceRequest addCaseForServiceRequest) {
		
		updateChartConfigCommunityServiceTotalCountData(addCaseForServiceRequest);
		updateChartConfigServiceTotalCountData(addCaseForServiceRequest);
		updateChartConfigServiceQuestionSelectedOptionMapValueTotalCountData(addCaseForServiceRequest);
		
	}
	
	private void updateChartConfigServiceQuestionSelectedOptionMapValueTotalCountData(AddCaseForServiceRequest addCaseForServiceRequest) {
		
		for(QuestionResponse questionResponse : addCaseForServiceRequest.getQuestionResponse()) {
			
			if(Objects.nonNull(questionResponse.getOptionMap()) && questionResponse.getOptionMap().size() > 0) {
				
				JSONArray result = questionResponse.getResponse().getValue();
				
				for(int i= 0 ; i < result.size(); i++ ){
					
					String option = result.getString(i);
					
					List<ChartConfigServiceQuestion> chartConfigServiceQuestionList = chartConfigServiceQuestionRepository.
							findByServiceIdAndLanguageIdAndQuestionIdAndOptionSelectedId(addCaseForServiceRequest.getServiceId(),
									addCaseForServiceRequest.getLanguageId(), questionResponse.getId(), option);
				
					if(Objects.nonNull(chartConfigServiceQuestionList) && chartConfigServiceQuestionList.size() > 0) {
					
						for (ChartConfigServiceQuestion chartConfigServiceQuestion : chartConfigServiceQuestionList) {
						
							ChartConfigServiceQuestionData chartConfigServiceQuestionData = chartConfigServiceQuestionDataRepository.
									findByChartConfigQuestionId(chartConfigServiceQuestion.getId());
							chartConfigServiceQuestionData.setCount(chartConfigServiceQuestionData.getCount() + 1);
							chartConfigServiceQuestionDataRepository.save(chartConfigServiceQuestionData);
						}
					}
				}
			}
			
			if(Objects.nonNull(questionResponse.getDependentQuestionResponse()))
				updateChartConfigServiceDependentQuestionSelectedOptionMapCount(addCaseForServiceRequest, questionResponse);
		}
	}

	private void updateChartConfigServiceDependentQuestionSelectedOptionMapCount(AddCaseForServiceRequest addCaseForServiceRequest, QuestionResponse questionResponse) {
		
		for(QuestionResponse dependentQuestionsResponse : questionResponse.getDependentQuestionResponse()) {
		
			if(dependentQuestionsResponse.getResponse()!=null &&dependentQuestionsResponse.getResponse().getValue()!=null
					&&Objects.nonNull(dependentQuestionsResponse.getOptionMap()) && dependentQuestionsResponse.getOptionMap().size() > 0) {
				
				JSONArray result = dependentQuestionsResponse.getResponse().getValue();
				
				for(int i= 0 ; i < result.size(); i++ ){
					
					String dependentOption = result.getString(i);
					
					List<ChartConfigServiceDependentQuestion> chartConfigServiceDependentQuestionList = chartConfigServiceDependentQuestionRepository.
							findByServiceIdAndLanguageIdAndQuestionIdAndDependentQuestionIdAndOptionSelectedId(addCaseForServiceRequest.getServiceId(),
									addCaseForServiceRequest.getLanguageId(), questionResponse.getId(), dependentQuestionsResponse.getId(),
									dependentOption);
				
					if(Objects.nonNull(chartConfigServiceDependentQuestionList) && chartConfigServiceDependentQuestionList.size() > 0) {
					
						for (ChartConfigServiceDependentQuestion chartConfigServiceDependentQuestion : chartConfigServiceDependentQuestionList) {
						
							ChartConfigServiceDependentQuestionData chartConfigServiceDependentQuestionData = chartConfigServiceDependentQuestionDataRepository.
									findByChartConfigDependentQuestionId(chartConfigServiceDependentQuestion.getId());
							chartConfigServiceDependentQuestionData.setCount(chartConfigServiceDependentQuestionData.getCount() + 1);
							chartConfigServiceDependentQuestionDataRepository.save(chartConfigServiceDependentQuestionData);
						}
					}
				}
			}
		}
	}

	private void updateChartConfigServiceTotalCountData(AddCaseForServiceRequest addCaseForServiceRequest) {
		
		List<ChartConfigService> chartConfigServiceList = chartConfigServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(
				addCaseForServiceRequest.getCommunityId(), addCaseForServiceRequest.getServiceId(),
				addCaseForServiceRequest.getLanguageId());
		
		if(Objects.nonNull(chartConfigServiceList) && chartConfigServiceList.size() > 0) {
			
			for (ChartConfigService chartConfigService : chartConfigServiceList) {
				
				if(Objects.nonNull(chartConfigService.getCaseStatusId()) && chartConfigService.getCaseStatusId() != 0) {
					
					if(chartConfigService.getCaseStatusId().equals(addCaseForServiceRequest.getCaseStatus().getId())) {
						ChartConfigServiceData chartConfigServiceData = chartConfigServiceDataRepository.
								findByChartConfigServiceId(chartConfigService.getId());
						chartConfigServiceData.setCount(chartConfigServiceData.getCount() + 1);
						chartConfigServiceDataRepository.save(chartConfigServiceData);
					}
					
				}else {
					ChartConfigServiceData chartConfigServiceData = chartConfigServiceDataRepository.
							findByChartConfigServiceId(chartConfigService.getId());
					chartConfigServiceData.setCount(chartConfigServiceData.getCount() + 1);
					chartConfigServiceDataRepository.save(chartConfigServiceData);
				}
			}
		}
	}

	private void updateChartConfigCommunityServiceTotalCountData(AddCaseForServiceRequest addCaseForServiceRequest) {
		
		List<ChartConfigCommunity> chartConfigCommunityList = chartConfigCommunityRepository.findByCommunityIdAndComponentIdAndLanguageId(
				addCaseForServiceRequest.getCommunityId(),
				masterComponentRepository.findByName(ChartComponent.SERVICE.getComponentName()).getId(),
				addCaseForServiceRequest.getLanguageId());
		
		if(Objects.nonNull(chartConfigCommunityList) && chartConfigCommunityList.size() > 0) {
			
			for(ChartConfigCommunity chartConfigCommunity : chartConfigCommunityList) {
				
				if(Objects.nonNull(chartConfigCommunity.getCaseStatusId()) && chartConfigCommunity.getCaseStatusId() != 0) {
					
					if(chartConfigCommunity.getCaseStatusId().equals(addCaseForServiceRequest.getCaseStatus().getId())) {
						
						ChartConfigCommunityData chartConfigCommunityData = chartConfigCommunityDataRepository.findByChartConfigCommunityId(
								chartConfigCommunity.getId());
						chartConfigCommunityData.setCount(chartConfigCommunityData.getCount() + 1);
						chartConfigCommunityDataRepository.save(chartConfigCommunityData);
					}
				}
				else {
					ChartConfigCommunityData chartConfigCommunityData = chartConfigCommunityDataRepository.findByChartConfigCommunityId(
							chartConfigCommunity.getId());
					chartConfigCommunityData.setCount(chartConfigCommunityData.getCount() + 1);
					chartConfigCommunityDataRepository.save(chartConfigCommunityData);
				}
			}
		}
	}
	

	@SneakyThrows
	private void addCaseSetServiceAnalyticsDateWise(String communityId, Long languageId , Integer caseStatusId, String caseStatus) {

		LocalDateTime startOfDay = LocalDate.now().atTime(LocalTime.MIDNIGHT);
		LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);

		List<AnalyticCaseSetServiceDateWise> analyticCaseSetServiceDateWise = analyticCaseSetServiceDateWiseRepository
				.findByCommunityIdAndLanguageIdAndCaseStatusIdAndCreatedDateBetween(communityId,
						languageId, caseStatusId,
						Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant()),
						Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant()));

		if (Objects.nonNull(analyticCaseSetServiceDateWise)) {
			if (analyticCaseSetServiceDateWise.size() > 1) {
				for (int j = 0; j < analyticCaseSetServiceDateWise.size()-1; j++) {
					analyticCaseSetServiceDateWise.remove(j);
				}
			}
			for(AnalyticCaseSetServiceDateWise analyticCaseSetServiceDateWiseData : analyticCaseSetServiceDateWise) {
				analyticCaseSetServiceDateWiseData.setTotalCount(analyticCaseSetServiceDateWiseData.getTotalCount() + 1);
				analyticCaseSetServiceDateWiseRepository.save(analyticCaseSetServiceDateWiseData);
			}
			if(analyticCaseSetServiceDateWise.size()==0) {
				AnalyticCaseSetServiceDateWise newAnalyticCaseSetServiceDateWise = new AnalyticCaseSetServiceDateWise(
						SequenceGenerator.generateSequence(AnalyticCaseSetServiceDateWise.SEQUENCE_NAME), communityId,
						languageId, caseStatusId, caseStatus, 1l);
				newAnalyticCaseSetServiceDateWise.setCreatedDate(CommonUtils.getCurrentDate());
				analyticCaseSetServiceDateWiseRepository.save(newAnalyticCaseSetServiceDateWise);
			}
		} else {
			AnalyticCaseSetServiceDateWise newAnalyticCaseSetServiceDateWise = new AnalyticCaseSetServiceDateWise(
					SequenceGenerator.generateSequence(AnalyticCaseSetServiceDateWise.SEQUENCE_NAME), communityId,
					languageId, caseStatusId, caseStatus, 1l);
			newAnalyticCaseSetServiceDateWise.setCreatedDate(CommonUtils.getCurrentDate());
			analyticCaseSetServiceDateWiseRepository.save(newAnalyticCaseSetServiceDateWise);
		}

	}

	@SneakyThrows
	public void updateCaseSetServiceAnalytics(CaseSetForServiceDTO caseSetForServiceDTO, Integer previousCaseStatusId) {
		
		
		AnalyticCaseSetService analyticCaseSetService = analyticCaseSetServiceRepository
				.findByCommunityIdAndLanguageIdAndServiceIdAndCaseStatusId(caseSetForServiceDTO.getCommunityId(),
						caseSetForServiceDTO.getLanguageId(), caseSetForServiceDTO.getServiceId(),
						caseSetForServiceDTO.getCaseStatus().getId());

		if (Objects.nonNull(analyticCaseSetService)) {
			
			AnalyticCaseSetService analyticCaseSetServiceWithPreviousCaseStatusId = analyticCaseSetServiceRepository
			.findByCommunityIdAndLanguageIdAndServiceIdAndCaseStatusId(caseSetForServiceDTO.getCommunityId(),
					caseSetForServiceDTO.getLanguageId(), caseSetForServiceDTO.getServiceId(),
					previousCaseStatusId);
			analyticCaseSetServiceWithPreviousCaseStatusId.setCount(
					analyticCaseSetServiceWithPreviousCaseStatusId.getCount() - 1);
			
			analyticCaseSetServiceRepository.save(analyticCaseSetServiceWithPreviousCaseStatusId);
			
			analyticCaseSetService.setCount(analyticCaseSetService.getCount() + 1);
			
//			analyticCaseSetService = decreaseCount(previousCaseStatusId, analyticCaseSetService);
//
//			analyticCaseSetService = increaseCount(caseSetForServiceDTO.getCaseStatus().getStatus(), analyticCaseSetService);

			analyticCaseSetServiceRepository.save(analyticCaseSetService);
		}
		else {
			
			AnalyticCaseSetService analyticCaseSetServiceWithPreviousCaseStatusId = analyticCaseSetServiceRepository
					.findByCommunityIdAndLanguageIdAndServiceIdAndCaseStatusId(caseSetForServiceDTO.getCommunityId(),
							caseSetForServiceDTO.getLanguageId(), caseSetForServiceDTO.getServiceId(),
							previousCaseStatusId);
			analyticCaseSetServiceWithPreviousCaseStatusId.setCount(
							analyticCaseSetServiceWithPreviousCaseStatusId.getCount() - 1);
					
			analyticCaseSetServiceRepository.save(analyticCaseSetServiceWithPreviousCaseStatusId);
			
			AnalyticCaseSetService newAnalyticCaseSetService = new AnalyticCaseSetService(
					SequenceGenerator.generateSequence(AnalyticCaseSetService.SEQUENCE_NAME),
					caseSetForServiceDTO.getCommunityId(), caseSetForServiceDTO.getLanguageId(),
					caseSetForServiceDTO.getServiceId(), caseSetForServiceDTO.getServiceName(),
					caseSetForServiceDTO.getCaseStatus().getId(),
					caseSetForServiceDTO.getCaseStatus().getStatus(), 1l, 0l, true);
			newAnalyticCaseSetService.setCreatedDate(CommonUtils.getCurrentDate());
			analyticCaseSetServiceRepository.save(newAnalyticCaseSetService);
			
		}
		updateCaseSetServiceAnalyticsDateWise(caseSetForServiceDTO.getCommunityId(),caseSetForServiceDTO.getLanguageId(),
				caseSetForServiceDTO.getCaseStatus().getId(),
				caseSetForServiceDTO.getCaseStatus().getStatus(), previousCaseStatusId);

		updateChartConfigCommunityCaseStatusCount(caseSetForServiceDTO, previousCaseStatusId);
		updateChartConfigServiceCaseStatusCount(caseSetForServiceDTO, previousCaseStatusId);
		
	}

	private void updateChartConfigServiceCaseStatusCount(CaseSetForServiceDTO caseSetForServiceDTO, Integer previousCaseStatusId) {
		
		ChartConfigService chartConfigServiceWithPreviousCaseStatusId = chartConfigServiceRepository.
				findByCommunityIdAndServiceIdAndLanguageIdAndCaseStatusId(
						caseSetForServiceDTO.getCommunityId(), caseSetForServiceDTO.getServiceId(),
						caseSetForServiceDTO.getLanguageId(), previousCaseStatusId);
		
		if(Objects.nonNull(chartConfigServiceWithPreviousCaseStatusId)) {
			
			ChartConfigServiceData chartConfigServiceData = chartConfigServiceDataRepository.
					findByChartConfigServiceId(chartConfigServiceWithPreviousCaseStatusId.getId());
			chartConfigServiceData.setCount(chartConfigServiceData.getCount() - 1);
			chartConfigServiceDataRepository.save(chartConfigServiceData);
		}
		
		ChartConfigService chartConfigService = chartConfigServiceRepository.
				findByCommunityIdAndServiceIdAndLanguageIdAndCaseStatusId(
						caseSetForServiceDTO.getCommunityId(), caseSetForServiceDTO.getServiceId(),
						caseSetForServiceDTO.getLanguageId(), caseSetForServiceDTO.getCaseStatus().getId());
		
		if(Objects.nonNull(chartConfigService)) {
			
			ChartConfigServiceData chartConfigServiceData = chartConfigServiceDataRepository.
					findByChartConfigServiceId(chartConfigService.getId());
			chartConfigServiceData.setCount(chartConfigServiceData.getCount() + 1);
			chartConfigServiceDataRepository.save(chartConfigServiceData);
		}
	}
	
	private void updateChartConfigCommunityCaseStatusCount(CaseSetForServiceDTO caseSetForServiceDTO, Integer previousCaseStatusId) {
		
		ChartConfigCommunity chartConfigCommunityWithPreviousCaseStatusId = chartConfigCommunityRepository.findByCommunityIdAndLanguageIdAndCaseStatusId(
				caseSetForServiceDTO.getCommunityId(), caseSetForServiceDTO.getLanguageId(), previousCaseStatusId);
		
		if(Objects.nonNull(chartConfigCommunityWithPreviousCaseStatusId)) {
			
			ChartConfigCommunityData chartConfigCommunityData = chartConfigCommunityDataRepository.findByChartConfigCommunityId(
					chartConfigCommunityWithPreviousCaseStatusId.getId());
			chartConfigCommunityData.setCount(chartConfigCommunityData.getCount() - 1);
			chartConfigCommunityDataRepository.save(chartConfigCommunityData);
		}
		
		ChartConfigCommunity chartConfigCommunity = chartConfigCommunityRepository.findByCommunityIdAndLanguageIdAndCaseStatusId(
				caseSetForServiceDTO.getCommunityId(), caseSetForServiceDTO.getLanguageId(), caseSetForServiceDTO.getCaseStatus().getId());
		
		if(Objects.nonNull(chartConfigCommunity)) {
			
			ChartConfigCommunityData chartConfigCommunityData = chartConfigCommunityDataRepository.findByChartConfigCommunityId(
					chartConfigCommunity.getId());
			chartConfigCommunityData.setCount(chartConfigCommunityData.getCount() + 1);
			chartConfigCommunityDataRepository.save(chartConfigCommunityData);
		}
	}
	
	@SneakyThrows
	private void updateCaseSetServiceAnalyticsDateWise(String communityId, Long languageId, 
			Integer currentCaseStatusId, String currentCaseStatus, Integer previousStatusId) {

		LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
		LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

		List<AnalyticCaseSetServiceDateWise> analyticCaseSetServiceDateWiseData = analyticCaseSetServiceDateWiseRepository
				.findByCommunityIdAndLanguageIdAndCaseStatusIdAndCreatedDateBetween(communityId, languageId, currentCaseStatusId,
						Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant()),
						Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant()));

		if (Objects.nonNull(analyticCaseSetServiceDateWiseData)) {
			
			List<AnalyticCaseSetServiceDateWise> analyticCaseSetServiceDateWiseWithPreviousStatusIdData = analyticCaseSetServiceDateWiseRepository
					.findByCommunityIdAndLanguageIdAndCaseStatusIdAndCreatedDateBetween(communityId, languageId, previousStatusId,
							Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant()),
							Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant()));
			
			if (Objects.nonNull(analyticCaseSetServiceDateWiseWithPreviousStatusIdData)) {
				if (analyticCaseSetServiceDateWiseWithPreviousStatusIdData.size() > 1) {
						for (int i = 0; i < analyticCaseSetServiceDateWiseWithPreviousStatusIdData.size() - 1; i++) {
							analyticCaseSetServiceDateWiseWithPreviousStatusIdData.remove(i);
						}
					}
			
				for(AnalyticCaseSetServiceDateWise previousAnalyticCaseSetServiceDateWise : analyticCaseSetServiceDateWiseWithPreviousStatusIdData) {
					previousAnalyticCaseSetServiceDateWise.setTotalCount(previousAnalyticCaseSetServiceDateWise.getTotalCount() - 1);
					analyticCaseSetServiceDateWiseRepository.save(previousAnalyticCaseSetServiceDateWise);
				}
		}
		if (analyticCaseSetServiceDateWiseData.size() > 1) {
			for (int i = 0; i < analyticCaseSetServiceDateWiseData.size() - 1; i++) {
				analyticCaseSetServiceDateWiseData.remove(i);
			}
		}
		for (AnalyticCaseSetServiceDateWise analyticCaseSetServiceDateWise : analyticCaseSetServiceDateWiseData) {
			analyticCaseSetServiceDateWise.setTotalCount(analyticCaseSetServiceDateWise.getTotalCount() + 1);
			analyticCaseSetServiceDateWiseRepository.save(analyticCaseSetServiceDateWise);

		}
		
	
			
			
//			analyticCaseSetServiceDateWise = decreaseCountDateWise(previousStatus, analyticCaseSetServiceDateWise);
//
//			analyticCaseSetServiceDateWise = increaseCountDateWise(currentStatus, analyticCaseSetServiceDateWise);
			
			
		} else {
			
			List<AnalyticCaseSetServiceDateWise> analyticCaseSetServiceDateWiseWithPreviousStatusIdData = analyticCaseSetServiceDateWiseRepository
					.findByCommunityIdAndLanguageIdAndCaseStatusIdAndCreatedDateBetween(communityId, languageId, previousStatusId,
							Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant()),
							Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant()));
			
			if (Objects.nonNull(analyticCaseSetServiceDateWiseWithPreviousStatusIdData)) {
				if (analyticCaseSetServiceDateWiseWithPreviousStatusIdData.size() > 1) {
					for(int i = 0; i < analyticCaseSetServiceDateWiseWithPreviousStatusIdData.size() - 1; i++) {
						analyticCaseSetServiceDateWiseWithPreviousStatusIdData.remove(i);
					}
				}
				for(AnalyticCaseSetServiceDateWise previousStatusAnalyticCaseSetServiceDateWise : analyticCaseSetServiceDateWiseWithPreviousStatusIdData) {
					previousStatusAnalyticCaseSetServiceDateWise.setTotalCount(previousStatusAnalyticCaseSetServiceDateWise.getTotalCount() - 1);
					analyticCaseSetServiceDateWiseRepository.save(previousStatusAnalyticCaseSetServiceDateWise);
				}
			}
			AnalyticCaseSetServiceDateWise newAnalyticCaseSetServiceDateWise = new AnalyticCaseSetServiceDateWise(
						SequenceGenerator.generateSequence(AnalyticCaseSetServiceDateWise.SEQUENCE_NAME), communityId,
						languageId, currentCaseStatusId, currentCaseStatus, 1l);
				newAnalyticCaseSetServiceDateWise.setCreatedDate(CommonUtils.getCurrentDate());
				analyticCaseSetServiceDateWiseRepository.save(newAnalyticCaseSetServiceDateWise);
		}

	}
	
	private AnalyticCaseSetService increaseCount(String currentStatus,
			AnalyticCaseSetService analyticCaseSetService) {
//		if (currentStatus.equalsIgnoreCase("Resolved"))
//			analyticCaseSetService.setResolvedCount(analyticCaseSetService.getResolvedCount() + 1);
//		else if (currentStatus.equalsIgnoreCase("Declined"))
//			analyticCaseSetService.setDeclinedCount(analyticCaseSetService.getDeclinedCount() + 1);
//		else if (currentStatus.equalsIgnoreCase("Escalated"))
//			analyticCaseSetService.setEscalatedCount(analyticCaseSetService.getEscalatedCount() + 1);
//		else if (currentStatus.equalsIgnoreCase("Confirmed"))
//			analyticCaseSetService.setConfirmedCount(analyticCaseSetService.getConfirmedCount() + 1);
//		else if (currentStatus.equalsIgnoreCase("Notconfirmed"))
//			analyticCaseSetService.setNonconfirmedCount(analyticCaseSetService.getNonconfirmedCount() + 1);
//		else if (currentStatus.equalsIgnoreCase("Validated"))
//			analyticCaseSetService.setValidatedCount(analyticCaseSetService.getValidatedCount() + 1);
		
		analyticCaseSetService.setTotalCount(analyticCaseSetService.getTotalCount() + 1);

		return analyticCaseSetService;
	}


	private AnalyticCaseSetServiceDateWise increaseCountDateWise(String caseStatus,
			AnalyticCaseSetServiceDateWise analyticCaseSetServiceDateWise) {
		
//		if (caseStatus.equalsIgnoreCase("Resolved"))
//			analyticCaseSetServiceDateWise.setResolvedCount(analyticCaseSetServiceDateWise.getResolvedCount() + 1);
//		else if (caseStatus.equalsIgnoreCase("Declined"))
//			analyticCaseSetServiceDateWise.setDeclinedCount(analyticCaseSetServiceDateWise.getDeclinedCount() + 1);
//		else if (caseStatus.equalsIgnoreCase("Escalated"))
//			analyticCaseSetServiceDateWise.setEscalatedCount(analyticCaseSetServiceDateWise.getEscalatedCount() + 1);
//		else if (caseStatus.equalsIgnoreCase("Confirmed"))
//			analyticCaseSetServiceDateWise.setConfirmedCount(analyticCaseSetServiceDateWise.getConfirmedCount() + 1);
//		else if (caseStatus.equalsIgnoreCase("Notconfirmed"))
//			analyticCaseSetServiceDateWise.setNonconfirmedCount(analyticCaseSetServiceDateWise.getNonconfirmedCount() + 1);
//		else if (caseStatus.equalsIgnoreCase("Validated"))
//			analyticCaseSetServiceDateWise.setValidatedCount(analyticCaseSetServiceDateWise.getValidatedCount() + 1);
//	
		return analyticCaseSetServiceDateWise;
	}

	private AnalyticCaseSetServiceDateWise decreaseCountDateWise(String previousStatus,
			AnalyticCaseSetServiceDateWise analyticCaseSetServiceDateWise) {
//		if (previousStatus.equalsIgnoreCase("Open"))
//			analyticCaseSetServiceDateWise.setOpenCount(analyticCaseSetServiceDateWise.getOpenCount() - 1);
//		else if (previousStatus.equalsIgnoreCase("Resolved"))
//			analyticCaseSetServiceDateWise.setResolvedCount(analyticCaseSetServiceDateWise.getResolvedCount() - 1);
//		else if (previousStatus.equalsIgnoreCase("Declined"))
//			analyticCaseSetServiceDateWise.setDeclinedCount(analyticCaseSetServiceDateWise.getDeclinedCount() - 1);
//		else if (previousStatus.equalsIgnoreCase("Escalated"))
//			analyticCaseSetServiceDateWise.setEscalatedCount(analyticCaseSetServiceDateWise.getEscalatedCount() - 1);
//		else if (previousStatus.equalsIgnoreCase("Confirmed"))
//			analyticCaseSetServiceDateWise.setConfirmedCount(analyticCaseSetServiceDateWise.getConfirmedCount() - 1);
//		else if (previousStatus.equalsIgnoreCase("Notconfirmed"))
//			analyticCaseSetServiceDateWise.setNonconfirmedCount(analyticCaseSetServiceDateWise.getNonconfirmedCount() - 1);
//		else if (previousStatus.equalsIgnoreCase("Validated"))
//			analyticCaseSetServiceDateWise.setValidatedCount(analyticCaseSetServiceDateWise.getValidatedCount() - 1);

		return analyticCaseSetServiceDateWise;
	
	}

	public void addCaseSetServiceQuestionAnswerAnalytics(CaseSetForServiceDTO caseSetForServiceDTO) {

		User userDetails = userRepository.findById(caseSetForServiceDTO.getUserId()).get();
		AnalyticCaseSetServiceQuestionAnswers analyticCaseSetServiceQuestionAnswers = new AnalyticCaseSetServiceQuestionAnswers
				(SequenceGenerator.generateSequence(AnalyticCaseSetServiceQuestionAnswers.SEQUENCE_NAME),caseSetForServiceDTO.getUserId(),
						caseSetForServiceDTO.getCommunityId(),caseSetForServiceDTO.getId(),caseSetForServiceDTO.getLanguageId(),caseSetForServiceDTO.getUserDetails() != null ? caseSetForServiceDTO.getUserDetails().getUserName() : null,userDetails.getProfile() != null ? (userDetails.getProfile().getNickName() != null ? userDetails.getProfile().getNickName() : null ): null,
								caseSetForServiceDTO.getCreatedDate(),caseSetForServiceDTO.getServiceId(),caseSetForServiceDTO.getServiceName(),
								caseSetForServiceDTO.getCaseStatus().getStatus(),sortingQuestions(caseSetForServiceDTO.getQuestionResponse()), true, caseSetForServiceDTO.getChannelType(),
								caseSetForServiceDTO.getCaseCategory(),caseSetForServiceDTO.getLocationDetails(),caseSetForServiceDTO.getCaseHistory(),caseSetForServiceDTO.getCaseReport(),caseSetForServiceDTO.getLastModifiedDate() != null ? caseSetForServiceDTO.getLastModifiedDate() : null,null,null);
		
		analyticCaseSetServiceQuestionAnswersRepostiory.save(analyticCaseSetServiceQuestionAnswers);
		
	}
	
private List<QuestionResponseAnalysis> sortingQuestions(List<QuestionResponse> questionResponse) {
		
		List<QuestionResponseAnalysis> responseValues = new ArrayList<QuestionResponseAnalysis>();
		for(QuestionResponse quesResponse : questionResponse) {
			QuestionResponseAnalysis questionResponseAnalysis = new QuestionResponseAnalysis();
			questionResponseAnalysis.setQuestionId(quesResponse.getId());
			questionResponseAnalysis.setQuestionName(quesResponse.getQuestion());
			questionResponseAnalysis.setResponse(sortingResponses(quesResponse));
			if(quesResponse.getDependentQuestionResponse() != null)
				questionResponseAnalysis.setDependentQuestionResponse(sortingQuestions(quesResponse.getDependentQuestionResponse()));
			else
				questionResponseAnalysis.setDependentQuestionResponse(new ArrayList<>());
			responseValues.add(questionResponseAnalysis);
		}
		return responseValues;
	}

	private List<String> sortingResponses(QuestionResponse quesResponse) {
		
		List<String> responseValues = new ArrayList<String>();
		if(quesResponse.getResponse()!=null && quesResponse.getResponse().getValue()!=null) {
		for(Integer i = 0 ; i < quesResponse.getResponse().getValue().size() ; i++) {

				if(quesResponse.getOptionMap() != null && quesResponse.getOptionMap().containsKey(quesResponse.getResponse().getValue().get(i).toString())) 
					responseValues.add(quesResponse.getOptionMap().get(quesResponse.getResponse().getValue().get(i).toString()));
				else
					responseValues.add((String) quesResponse.getResponse().getValue().get(i));

		}		
	}
		return responseValues;
	}
	private static boolean isNumber(String s)
    {
        for (int i = 0; i < s.length(); i++)
            if (Character.isDigit(s.charAt(i)) == false)
                return false;
 
        return true;
    }

	public void updateCaseSetServiceQuestionAnswers(CaseSetForServiceDTO caseSetForServiceDTO, String status) {

		AnalyticCaseSetServiceQuestionAnswers analyticCaseSetServiceQuestionAnswers  = analyticCaseSetServiceQuestionAnswersRepostiory.findByUserIdAndCommunityIdAndCaseId(caseSetForServiceDTO.getUserId(),caseSetForServiceDTO.getCommunityId(),caseSetForServiceDTO.getId());
		analyticCaseSetServiceQuestionAnswers.setCaseStatus(status);
		if(caseSetForServiceDTO.getCaseHistory()!=null)
		analyticCaseSetServiceQuestionAnswers.setCaseHistory(caseSetForServiceDTO.getCaseHistory());
		if(caseSetForServiceDTO.getCaseReport()!=null)
			analyticCaseSetServiceQuestionAnswers.setCaseReport(caseSetForServiceDTO.getCaseReport());
		if(caseSetForServiceDTO.getCaseCategory()!=null)
			analyticCaseSetServiceQuestionAnswers.setCaseCategory(caseSetForServiceDTO.getCaseCategory());
		if(caseSetForServiceDTO.getLocationDetails()!=null)
			analyticCaseSetServiceQuestionAnswers.setLocationDetails(caseSetForServiceDTO.getLocationDetails());
		analyticCaseSetServiceQuestionAnswersRepostiory.save(analyticCaseSetServiceQuestionAnswers);
		
	}

}
