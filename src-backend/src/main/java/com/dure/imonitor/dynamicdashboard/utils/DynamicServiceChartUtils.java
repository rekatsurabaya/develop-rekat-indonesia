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

import com.dure.imonitor.cases.model.AnalyticCaseSetService;
import com.dure.imonitor.cases.model.LinkCommunityCaseStatus;
import com.dure.imonitor.cases.pojo.OptionCount;
import com.dure.imonitor.cases.repos.AnalyticCaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.LinkCommunityCaseStatusRepostiory;
import com.dure.imonitor.core.utils.CommonUtils;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.dynamicdashboard.dto.ChartConfigDTO;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigCommunity;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigCommunityData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigService;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceDependentQuestion;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceDependentQuestionData;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceQuestion;
import com.dure.imonitor.dynamicdashboard.model.ChartConfigServiceQuestionData;
import com.dure.imonitor.dynamicdashboard.pojo.AxisDetails;
import com.dure.imonitor.dynamicdashboard.pojo.CaseStatusResultDetails;
import com.dure.imonitor.dynamicdashboard.pojo.OptionMapDetails;
import com.dure.imonitor.dynamicdashboard.pojo.OptionMapResultDetails;
import com.dure.imonitor.dynamicdashboard.pojo.ServiceDependentQuestionDetails;
import com.dure.imonitor.dynamicdashboard.pojo.ServiceDetails;
import com.dure.imonitor.dynamicdashboard.pojo.ServiceQuestionDetails;
import com.dure.imonitor.dynamicdashboard.pojo.ServiceResultDetails;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigCommunityDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigCommunityRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigServiceDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigServiceDependentQuestionDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigServiceDependentQuestionRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigServiceQuestionDataRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigServiceQuestionRepository;
import com.dure.imonitor.dynamicdashboard.repos.ChartConfigServiceRepository;
import com.dure.imonitor.dynamicdashboard.request.AddChartConfigRequest;
import com.dure.imonitor.dynamicdashboard.response.GetChartConfigResponse;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;

@Component
public class DynamicServiceChartUtils {

	private static final Logger logger = LogManager.getLogger(DynamicServiceChartUtils.class);
	
	@Autowired
	private ChartConfigServiceQuestionRepository chartConfigServiceQuestionRepository;

	@Autowired
	private ChartConfigServiceQuestionDataRepository chartConfigServiceQuestionDataRepository;

	@Autowired
	private CaseSetServiceRepository caseSetServiceRepository;
	
	@Autowired
	private ChartConfigServiceRepository chartConfigServiceRepository;

	@Autowired
	private ChartConfigServiceDataRepository chartConfigServiceDataRepository;
	
	@Autowired
	private ChartConfigCommunityRepository chartConfigCommunityRepository;

	@Autowired
	private ChartConfigCommunityDataRepository chartConfigCommunityDataRepository;
	
	@Autowired
    private MasterServiceRepository masterServiceRepository;
	
	@Autowired
	AnalyticCaseSetServiceRepository analyticCaseSetServiceRepository;
	
	@Autowired
	LinkCommunityCaseStatusRepostiory linkCommunityCaseStatusRepostiory;
	
	@Autowired
	private ChartConfigServiceDependentQuestionRepository chartConfigServiceDependentQuestionRepository;

	@Autowired
	private ChartConfigServiceDependentQuestionDataRepository chartConfigServiceDependentQuestionDataRepository;
	
	public void saveServicesTotalCaseSetCounts(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicServiceChartUtils - Inside saveServicesTotalCaseSetCounts method");
		
		for(Long serviceId : addChartConfigRequest.getServiceIdList()) {
		
		Long chartConfigServiceId = SequenceGenerator.generateSequence(ChartConfigService.SEQUENCE_NAME); 
		
		String serviceName = masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(communityId,
				serviceId, addChartConfigRequest.getLanguageId()).getName();
		
		ChartConfigService chartConfigService = new ChartConfigService(chartConfigServiceId,
				chartConfigId, communityId, serviceId, addChartConfigRequest.getLanguageId(),serviceName,
				0, StringUtils.EMPTY, addChartConfigRequest.getColour(), Boolean.TRUE);
		
		chartConfigService.setCreatedDate(CommonUtils.getCurrentDate());
		chartConfigServiceRepository.save(chartConfigService);
		
		Long count = caseSetServiceRepository.countByCommunityIdAndServiceIdAndLanguageId(communityId, serviceId, addChartConfigRequest.getLanguageId());
		
		ChartConfigServiceData chartConfigServiceData = new ChartConfigServiceData(
				SequenceGenerator.generateSequence(ChartConfigServiceData.SEQUENCE_NAME),
				chartConfigServiceId, communityId, serviceId, addChartConfigRequest.getLanguageId(), serviceName,
				0, StringUtils.EMPTY, count, Boolean.TRUE);
		chartConfigServiceData.setCreatedDate(CommonUtils.getCurrentDate());
		chartConfigServiceDataRepository.save(chartConfigServiceData);
		
		}
	}
	
	public void saveCommunityServiceTotalCountData(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicServiceChartUtils - Inside saveCommunityServiceTotalCountData method");
		
		Long chartConfigCommunityId = SequenceGenerator.generateSequence(ChartConfigCommunity.SEQUENCE_NAME);
		
		ChartConfigCommunity chartConfigCommunity =  new ChartConfigCommunity(
				chartConfigCommunityId, chartConfigId, communityId, addChartConfigRequest.getLanguageId(),
				addChartConfigRequest.getComponentId(), 0, StringUtils.EMPTY, 0l, StringUtils.EMPTY,
				addChartConfigRequest.getColour(), Boolean.TRUE);
		
		chartConfigCommunity.setCreatedDate(CommonUtils.getCurrentDate());
		chartConfigCommunityRepository.save(chartConfigCommunity);
		
		Long count  = caseSetServiceRepository.countByCommunityIdAndLanguageId(communityId, addChartConfigRequest.getLanguageId());

		ChartConfigCommunityData chartConfigCommunityData = new ChartConfigCommunityData(
				SequenceGenerator.generateSequence(ChartConfigCommunityData.SEQUENCE_NAME),
				chartConfigCommunityId, communityId, addChartConfigRequest.getLanguageId(),
				addChartConfigRequest.getComponentId(), 0, StringUtils.EMPTY, 0l, StringUtils.EMPTY,
				count, Boolean.TRUE);
		
		chartConfigCommunityData.setCreatedDate(CommonUtils.getCurrentDate());
		chartConfigCommunityDataRepository.save(chartConfigCommunityData);
	}
	
	public void saveServiceQuestionSelectedOptionCount(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicServiceChartUtils - Inside saveServiceQuestionSelectedOptionCount method");
		
		for (ServiceDetails serviceDetails : addChartConfigRequest.getServiceDetailsList()) {

			Long serviceId = serviceDetails.getServiceId();
			Long languageId = serviceDetails.getLanguageId();
			for (ServiceQuestionDetails serviceQuestionDetails : serviceDetails.getServiceQuestionDetailsList()) {

				Long questionId = serviceQuestionDetails.getId();
				String questionName = serviceQuestionDetails.getName();

				for (OptionMapDetails optionMapDetails : serviceQuestionDetails.getOptionMapDetailsList()) {

					Long chartConfigQuestionId = SequenceGenerator.generateSequence(ChartConfigServiceQuestion.SEQUENCE_NAME);
					
					ChartConfigServiceQuestion chartConfigServiceQuestion = new ChartConfigServiceQuestion(
							chartConfigQuestionId, chartConfigId, serviceId, languageId, questionId, questionName,
							optionMapDetails.getId(), optionMapDetails.getName(), optionMapDetails.getColour(),
							Boolean.TRUE);

					chartConfigServiceQuestion.setCreatedDate(CommonUtils.getCurrentDate());
					chartConfigServiceQuestionRepository.save(chartConfigServiceQuestion);

					OptionCount result = caseSetServiceRepository.countByServiceIdAndLanguageIdAndQuestionResponseQuestionIdAndQuestionResponseResponseValue(
							communityId, serviceId, languageId, questionId, optionMapDetails.getId());
					
					ChartConfigServiceQuestionData chartConfigServiceQuestionData = new ChartConfigServiceQuestionData(
							SequenceGenerator.generateSequence(ChartConfigServiceQuestionData.SEQUENCE_NAME),
							chartConfigQuestionId, serviceId, languageId, questionId, optionMapDetails.getId(),
							optionMapDetails.getName(), (Objects.nonNull(result) ? result.getCount() : 0l), Boolean.TRUE);
					
					chartConfigServiceQuestionData.setCreatedDate(CommonUtils.getCurrentDate());
					chartConfigServiceQuestionDataRepository.save(chartConfigServiceQuestionData);
					
				}
			}
		}
	}
	
	public void saveServiceDependentQuestionSelectedOptionCount(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicServiceChartUtils - Inside saveServiceDependentQuestionSelectedOptionCount method");
		
		for (ServiceDetails serviceDetails : addChartConfigRequest.getServiceDetailsList()) {

			Long serviceId = serviceDetails.getServiceId();
			Long languageId = serviceDetails.getLanguageId();
			
			for (ServiceQuestionDetails serviceQuestionDetails : serviceDetails.getServiceQuestionDetailsList()) {

				Long questionId = serviceQuestionDetails.getId();
				
				for (ServiceDependentQuestionDetails serviceDependentQuestionDetails : serviceQuestionDetails.getServiceDependentQuestionDetailsList()) {
					
					Long dependentQuestionId = serviceDependentQuestionDetails.getId();
					String dependentQuestionName = serviceDependentQuestionDetails.getName();
					
					for (OptionMapDetails optionMapDetails : serviceDependentQuestionDetails.getOptionMapDetailsList()) {

						Long chartConfigDependentQuestionId = SequenceGenerator.generateSequence(ChartConfigServiceDependentQuestion.SEQUENCE_NAME);
						
						ChartConfigServiceDependentQuestion chartConfigServiceDependentQuestion = new ChartConfigServiceDependentQuestion(
								chartConfigDependentQuestionId, chartConfigId, serviceId, languageId, questionId, dependentQuestionId,
								dependentQuestionName, optionMapDetails.getId(), optionMapDetails.getName(), optionMapDetails.getColour(),
								Boolean.TRUE);

						chartConfigServiceDependentQuestion.setCreatedDate(CommonUtils.getCurrentDate());
						chartConfigServiceDependentQuestionRepository.save(chartConfigServiceDependentQuestion);

						OptionCount result = caseSetServiceRepository.countByServiceDependentQuestionResponseIdAndDependentQuestionResponseResponseValue(
								communityId, serviceId, languageId, questionId, dependentQuestionId, optionMapDetails.getId());
						
						ChartConfigServiceDependentQuestionData chartConfigServiceDependentQuestionData = new ChartConfigServiceDependentQuestionData(
								SequenceGenerator.generateSequence(ChartConfigServiceDependentQuestionData.SEQUENCE_NAME),
								chartConfigDependentQuestionId, serviceId, languageId, questionId, dependentQuestionId, optionMapDetails.getId(),
								optionMapDetails.getName(), (Objects.nonNull(result) ? result.getCount() : 0l), Boolean.TRUE);
						
						chartConfigServiceDependentQuestionData.setCreatedDate(CommonUtils.getCurrentDate());
						chartConfigServiceDependentQuestionDataRepository.save(chartConfigServiceDependentQuestionData);
					}
				}
			}
		}
	}
	
	public void saveCaseStatusCountForGivenServiceIdAndCaseStatusId(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicServiceChartUtils - Inside saveCaseStatusCountForGivenServiceIdAndCaseStatusId method");
		
		for(Long serviceId : addChartConfigRequest.getServiceIdList()) {
			
			for (Integer caseStatusId : addChartConfigRequest.getCaseStatusIdList()) {
			
				Long chartConfigServiceId = SequenceGenerator.generateSequence(ChartConfigService.SEQUENCE_NAME); 
			
				String serviceName = masterServiceRepository.findByCommunityIdAndServiceIdAndLanguageId(communityId,
					serviceId, addChartConfigRequest.getLanguageId()).getName();
			
				LinkCommunityCaseStatus linkCommunityCaseStatus = linkCommunityCaseStatusRepostiory.
					findByCommunityIdAndCaseStatusId(communityId, caseStatusId);
			
				String caseStatus = linkCommunityCaseStatus.getCaseStatus();
			
				ChartConfigService chartConfigService = new ChartConfigService(chartConfigServiceId,
					chartConfigId, communityId, serviceId, addChartConfigRequest.getLanguageId(),serviceName,
					caseStatusId, caseStatus, addChartConfigRequest.getColour(), Boolean.TRUE);
			
				chartConfigService.setCreatedDate(CommonUtils.getCurrentDate());
				chartConfigServiceRepository.save(chartConfigService);
			
				AnalyticCaseSetService analyticCaseSetService = analyticCaseSetServiceRepository.
					findByCommunityIdAndLanguageIdAndServiceIdAndCaseStatusId(communityId,
							addChartConfigRequest.getLanguageId(), serviceId, caseStatusId);
			
				ChartConfigServiceData chartConfigServiceData = new ChartConfigServiceData(
					SequenceGenerator.generateSequence(ChartConfigServiceData.SEQUENCE_NAME),
					chartConfigServiceId, communityId, serviceId, addChartConfigRequest.getLanguageId(),
					serviceName, caseStatusId, caseStatus, analyticCaseSetService.getCount(),
					Boolean.TRUE);
				chartConfigServiceData.setCreatedDate(CommonUtils.getCurrentDate());
				chartConfigServiceDataRepository.save(chartConfigServiceData);
			
			}
		}
	}
	
	public void saveCaseStatusCountForGivenCommunityIdAndCaseStatusId(AddChartConfigRequest addChartConfigRequest, String communityId, Long chartConfigId)
			throws ParseException {
		
		logger.info("DynamicServiceChartUtils - Inside saveCaseStatusCountForGivenCommunityIdAndCaseStatusId method");
		
		for (Integer caseStatusId : addChartConfigRequest.getCaseStatusIdList()) {
			
			LinkCommunityCaseStatus linkCommunityCaseStatus = linkCommunityCaseStatusRepostiory.
					findByCommunityIdAndCaseStatusId(communityId, caseStatusId);
			
			String caseStatus = linkCommunityCaseStatus.getCaseStatus();
			
			Long chartConfigCommunityId = SequenceGenerator.generateSequence(ChartConfigCommunity.SEQUENCE_NAME);
			
			ChartConfigCommunity chartConfigCommunity =  new ChartConfigCommunity(
					chartConfigCommunityId, chartConfigId, communityId, addChartConfigRequest.getLanguageId(),
					addChartConfigRequest.getComponentId(), caseStatusId, caseStatus, 0l, StringUtils.EMPTY,
					addChartConfigRequest.getColour(), Boolean.TRUE);
			
			chartConfigCommunity.setCreatedDate(CommonUtils.getCurrentDate());
			chartConfigCommunityRepository.save(chartConfigCommunity);
			
			Long count  = caseSetServiceRepository.countByCommunityIdAndLanguageIdAndCaseStatusId(communityId, addChartConfigRequest.getLanguageId(), caseStatusId);

			ChartConfigCommunityData chartConfigCommunityData = new ChartConfigCommunityData(
					SequenceGenerator.generateSequence(ChartConfigCommunityData.SEQUENCE_NAME),
					chartConfigCommunityId, communityId, addChartConfigRequest.getLanguageId(),
					addChartConfigRequest.getComponentId(), caseStatusId, caseStatus,0l, StringUtils.EMPTY,
					count, Boolean.TRUE);
			
			chartConfigCommunityData.setCreatedDate(CommonUtils.getCurrentDate());
			chartConfigCommunityDataRepository.save(chartConfigCommunityData);
			
		}
	}
	
	public void getSumOfTotalCaseSetCountForGivenServicesBlockChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicServiceChartUtils - Inside getSumOfTotalCaseSetCountForGivenServicesBlockChart method");
		
		List<ChartConfigService> chartConfigServiceList = chartConfigServiceRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<Long> serviceIdList = new LinkedList();
		List<ServiceResultDetails> serviceResultDetailsList =  new LinkedList();
		
		for (ChartConfigService chartConfigService : chartConfigServiceList) {
			
			ChartConfigServiceData chartConfigServiceData = chartConfigServiceDataRepository.findByChartConfigServiceId(chartConfigService.getId());
			
			ServiceResultDetails serviceResultDetails = new ServiceResultDetails();
			serviceResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			serviceResultDetails.setServiceId(chartConfigServiceData.getServiceId());
			serviceResultDetails.setServiceName(chartConfigServiceData.getServiceName());
			serviceResultDetails.setLanguageId(chartConfigServiceData.getLanguageId());
			serviceResultDetails.setColour(chartConfigService.getColour());
			serviceResultDetails.setCount(chartConfigServiceData.getCount());
			
			serviceResultDetailsList.add(serviceResultDetails);
			totalCount = totalCount + chartConfigServiceData.getCount();
			serviceIdList.add(chartConfigServiceData.getServiceId());
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setServiceIdList(serviceIdList);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		getChartConfigResponse.setServiceResultDetails(serviceResultDetailsList);
		
		if(Objects.nonNull(chartConfigServiceList) && chartConfigServiceList.size() > 0 && Objects.nonNull(chartConfigServiceList.get(0)))
			getChartConfigResponse.setColour(chartConfigServiceList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getTotalCountOfAllCaseSetServicesSubmittedForCommunityBlockChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicServiceChartUtils - Inside getTotalCountOfAllCaseSetServicesSubmittedForCommunityBlockChart method");
		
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
	
	public void getSumOfSelectedOptionForGivenServiceQuestionBlockChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicServiceChartUtils - Inside getSumOfSelectedOptionForGivenServiceQuestionBlockChart method");

		List<ChartConfigServiceQuestion> chartConfigServiceQuestionList = chartConfigServiceQuestionRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<OptionMapResultDetails> optionMapResultDetailsList = new LinkedList();
		
		for (ChartConfigServiceQuestion chartConfigServiceQuestion : chartConfigServiceQuestionList) {
			
			ChartConfigServiceQuestionData chartConfigServiceQuestionData = chartConfigServiceQuestionDataRepository.findByChartConfigQuestionId(chartConfigServiceQuestion.getId());
			
			OptionMapResultDetails optionMapResultDetails = new OptionMapResultDetails();
			optionMapResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			optionMapResultDetails.setServiceId(chartConfigServiceQuestionData.getServiceId());
			optionMapResultDetails.setLanguageId(chartConfigServiceQuestionData.getLanguageId());
			optionMapResultDetails.setQuestionId(chartConfigServiceQuestionData.getQuestionId());
			optionMapResultDetails.setQuestionName(chartConfigServiceQuestion.getQuestionName());
			optionMapResultDetails.setId(chartConfigServiceQuestionData.getOptionSelectedId());
			optionMapResultDetails.setName(chartConfigServiceQuestionData.getOptionSelectedName());
			optionMapResultDetails.setColour(chartConfigServiceQuestion.getColour());
			optionMapResultDetails.setCount(chartConfigServiceQuestionData.getCount());
			optionMapResultDetails.setIsService(Boolean.TRUE);
			optionMapResultDetails.setIsDependentQuestion(Boolean.FALSE);
			
			optionMapResultDetailsList.add(optionMapResultDetails);
			
			totalCount = totalCount + chartConfigServiceQuestionData.getCount();
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		getChartConfigResponse.setOptionMapResultDetails(optionMapResultDetailsList);
		
		if(Objects.nonNull(chartConfigServiceQuestionList) && chartConfigServiceQuestionList.size() > 0 && Objects.nonNull(chartConfigServiceQuestionList.get(0)))
			getChartConfigResponse.setColour(chartConfigServiceQuestionList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getCaseStatusCountForGivenServiceIdAndCaseStatusIdBlockChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicServiceChartUtils - Inside getCaseStatusCountForGivenServiceIdAndCaseStatusIdBlockChart method");
		
		List<ChartConfigService> chartConfigServiceList = chartConfigServiceRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<Long> serviceIdList = new LinkedList();
		List<CaseStatusResultDetails> caseStatusResultDetailsList = new LinkedList();
		
		for (ChartConfigService chartConfigService : chartConfigServiceList) {
			
			ChartConfigServiceData chartConfigServiceData = chartConfigServiceDataRepository.findByChartConfigServiceId(chartConfigService.getId());
			
			CaseStatusResultDetails caseStatusResultDetails = new CaseStatusResultDetails();
			caseStatusResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			caseStatusResultDetails.setServiceId(chartConfigServiceData.getServiceId());
			caseStatusResultDetails.setId(chartConfigServiceData.getCaseStatusId());
			caseStatusResultDetails.setStatus(chartConfigServiceData.getCaseStatus());
			caseStatusResultDetails.setCount(chartConfigServiceData.getCount());
			
			caseStatusResultDetailsList.add(caseStatusResultDetails);
			
			totalCount = totalCount + chartConfigServiceData.getCount();
			serviceIdList.add(chartConfigServiceData.getServiceId());
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setServiceIdList(serviceIdList);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setCaseStatusResultDetails(caseStatusResultDetailsList);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		
		if(Objects.nonNull(chartConfigServiceList) && chartConfigServiceList.size() > 0 && Objects.nonNull(chartConfigServiceList.get(0)))
			getChartConfigResponse.setColour(chartConfigServiceList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getCaseStatusCountForGivenCommunityIdAndCaseStatusIdBlockChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicServiceChartUtils - Inside getCaseStatusCountForGivenCommunityIdAndCaseStatusIdBlockChart method");
		
		List<ChartConfigCommunity> chartConfigCommunityList = chartConfigCommunityRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<CaseStatusResultDetails> caseStatusResultDetailsList = new LinkedList();
		
		for (ChartConfigCommunity chartConfigCommunity : chartConfigCommunityList) {
			
			ChartConfigCommunityData chartConfigCommunityData = chartConfigCommunityDataRepository.findByChartConfigCommunityId(chartConfigCommunity.getId());
			
			CaseStatusResultDetails caseStatusResultDetails = new CaseStatusResultDetails();
			caseStatusResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			caseStatusResultDetails.setId(chartConfigCommunityData.getCaseStatusId());
			caseStatusResultDetails.setStatus(chartConfigCommunityData.getCaseStatus());
			caseStatusResultDetails.setCount(chartConfigCommunityData.getCount());
			
			caseStatusResultDetailsList.add(caseStatusResultDetails);
			totalCount = totalCount + chartConfigCommunityData.getCount();
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setCaseStatusResultDetails(caseStatusResultDetailsList);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		
		if(Objects.nonNull(chartConfigCommunityList) && chartConfigCommunityList.size() > 0 && Objects.nonNull(chartConfigCommunityList.get(0)))
			getChartConfigResponse.setColour(chartConfigCommunityList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getTotalCountOfServicesSubmittedTodayForCommunityBlockChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO) {
		
		logger.info("DynamicServiceChartUtils - Inside getTotalCountOfServicesSubmittedTodayForCommunityBlockChart method");
		
		LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
		LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

		Long caseSetCountForToday = caseSetServiceRepository.countByCommunityIdAndLanguageIdAndCreatedDateBetween(
				chartConfigDTO.getCommunityId(), chartConfigDTO.getLanguageId(),
				Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant()),
				Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant()));
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setTotalCount(caseSetCountForToday);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getSumOfSelectedOptionForGivenServiceQuestionBarChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO,  List<AxisDetails> axisDetailsList) {
		
		logger.info("DynamicServiceChartUtils - Inside getSumOfSelectedOptionForGivenServiceQuestionBarChart method");

		List<ChartConfigServiceQuestion> chartConfigServiceQuestionList = chartConfigServiceQuestionRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<OptionMapResultDetails> optionMapResultDetailsList = new LinkedList();
		
		for (ChartConfigServiceQuestion chartConfigServiceQuestion : chartConfigServiceQuestionList) {
			
			ChartConfigServiceQuestionData chartConfigServiceQuestionData = chartConfigServiceQuestionDataRepository.findByChartConfigQuestionId(chartConfigServiceQuestion.getId());
			
			OptionMapResultDetails optionMapResultDetails = new OptionMapResultDetails();
			optionMapResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			optionMapResultDetails.setServiceId(chartConfigServiceQuestionData.getServiceId());
			optionMapResultDetails.setLanguageId(chartConfigServiceQuestionData.getLanguageId());
			optionMapResultDetails.setQuestionId(chartConfigServiceQuestionData.getQuestionId());
			optionMapResultDetails.setQuestionName(chartConfigServiceQuestion.getQuestionName());
			optionMapResultDetails.setId(chartConfigServiceQuestionData.getOptionSelectedId());
			optionMapResultDetails.setName(chartConfigServiceQuestionData.getOptionSelectedName());
			optionMapResultDetails.setColour(chartConfigServiceQuestion.getColour());
			optionMapResultDetails.setCount(chartConfigServiceQuestionData.getCount());
			optionMapResultDetails.setIsService(Boolean.TRUE);
			optionMapResultDetails.setIsDependentQuestion(Boolean.FALSE);
			
			optionMapResultDetailsList.add(optionMapResultDetails);
			
			totalCount = totalCount + chartConfigServiceQuestionData.getCount();
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		getChartConfigResponse.setOptionMapResultDetails(optionMapResultDetailsList);
		getChartConfigResponse.setAxisDetailsList(axisDetailsList);
		
		if(Objects.nonNull(chartConfigServiceQuestionList) && chartConfigServiceQuestionList.size() > 0 && Objects.nonNull(chartConfigServiceQuestionList.get(0)))
			getChartConfigResponse.setColour(chartConfigServiceQuestionList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getSumOfSelectedOptionForGivenServiceDependentQuestionBarChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO,  List<AxisDetails> axisDetailsList) {
		
		logger.info("DynamicServiceChartUtils - Inside getSumOfSelectedOptionForGivenServiceDependentQuestionBarChart method");

		List<ChartConfigServiceDependentQuestion> chartConfigServiceDependentQuestionList = chartConfigServiceDependentQuestionRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<OptionMapResultDetails> optionMapResultDetailsList = new LinkedList();
		
		for (ChartConfigServiceDependentQuestion chartConfigServiceDependentQuestion : chartConfigServiceDependentQuestionList) {
			
			ChartConfigServiceDependentQuestionData chartConfigServiceDependentQuestionData = chartConfigServiceDependentQuestionDataRepository.findByChartConfigDependentQuestionId(chartConfigServiceDependentQuestion.getId());
			
			OptionMapResultDetails optionMapResultDetails = new OptionMapResultDetails();
			optionMapResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			optionMapResultDetails.setServiceId(chartConfigServiceDependentQuestionData.getServiceId());
			optionMapResultDetails.setLanguageId(chartConfigServiceDependentQuestionData.getLanguageId());
			optionMapResultDetails.setQuestionId(chartConfigServiceDependentQuestionData.getQuestionId());
			optionMapResultDetails.setDependentQuestionId(chartConfigServiceDependentQuestionData.getDependentQuestionId());
			optionMapResultDetails.setDependentQuestionName(chartConfigServiceDependentQuestion.getDependentQuestionName());
			optionMapResultDetails.setId(chartConfigServiceDependentQuestionData.getOptionSelectedId());
			optionMapResultDetails.setName(chartConfigServiceDependentQuestionData.getOptionSelectedName());
			optionMapResultDetails.setColour(chartConfigServiceDependentQuestion.getColour());
			optionMapResultDetails.setCount(chartConfigServiceDependentQuestionData.getCount());
			optionMapResultDetails.setIsService(Boolean.TRUE);
			optionMapResultDetails.setIsDependentQuestion(Boolean.TRUE);
			
			optionMapResultDetailsList.add(optionMapResultDetails);
			
			totalCount = totalCount + chartConfigServiceDependentQuestionData.getCount();
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		getChartConfigResponse.setOptionMapResultDetails(optionMapResultDetailsList);
		getChartConfigResponse.setAxisDetailsList(axisDetailsList);
		
		if(Objects.nonNull(chartConfigServiceDependentQuestionList) && chartConfigServiceDependentQuestionList.size() > 0 && Objects.nonNull(chartConfigServiceDependentQuestionList.get(0)))
			getChartConfigResponse.setColour(chartConfigServiceDependentQuestionList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getSumOfTotalCaseSetCountForGivenServicesBarChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO, List<AxisDetails> axisDetailsList ) {
		
		logger.info("DynamicServiceChartUtils - Inside getSumOfTotalCaseSetCountForGivenServicesBarChart method");
		
		List<ChartConfigService> chartConfigServiceList = chartConfigServiceRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<Long> serviceIdList = new LinkedList();
		List<ServiceResultDetails> serviceResultDetailsList =  new LinkedList();
		
		for (ChartConfigService chartConfigService : chartConfigServiceList) {
			
			ChartConfigServiceData chartConfigServiceData = chartConfigServiceDataRepository.findByChartConfigServiceId(chartConfigService.getId());
			
			ServiceResultDetails serviceResultDetails = new ServiceResultDetails();
			serviceResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			serviceResultDetails.setServiceId(chartConfigServiceData.getServiceId());
			serviceResultDetails.setServiceName(chartConfigServiceData.getServiceName());
			serviceResultDetails.setLanguageId(chartConfigServiceData.getLanguageId());
			serviceResultDetails.setColour(chartConfigService.getColour());
			serviceResultDetails.setCount(chartConfigServiceData.getCount());
			
			serviceResultDetailsList.add(serviceResultDetails);
			totalCount = totalCount + chartConfigServiceData.getCount();
			serviceIdList.add(chartConfigServiceData.getServiceId());
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setServiceIdList(serviceIdList);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		getChartConfigResponse.setServiceResultDetails(serviceResultDetailsList);
		getChartConfigResponse.setAxisDetailsList(axisDetailsList);
		
		if(Objects.nonNull(chartConfigServiceList) && chartConfigServiceList.size() > 0 && Objects.nonNull(chartConfigServiceList.get(0)))
			getChartConfigResponse.setColour(chartConfigServiceList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getCaseStatusCountForGivenServiceIdAndCaseStatusIdBarChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO, List<AxisDetails> axisDetailsList) {
		
		logger.info("DynamicServiceChartUtils - Inside getCaseStatusCountForGivenServiceIdAndCaseStatusIdBarChart method");
		
		List<ChartConfigService> chartConfigServiceList = chartConfigServiceRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<Long> serviceIdList = new LinkedList();
		List<CaseStatusResultDetails> caseStatusResultDetailsList = new LinkedList();
		
		for (ChartConfigService chartConfigService : chartConfigServiceList) {
			
			ChartConfigServiceData chartConfigServiceData = chartConfigServiceDataRepository.findByChartConfigServiceId(chartConfigService.getId());
			
			CaseStatusResultDetails caseStatusResultDetails = new CaseStatusResultDetails();
			caseStatusResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			caseStatusResultDetails.setServiceId(chartConfigServiceData.getServiceId());
			caseStatusResultDetails.setId(chartConfigServiceData.getCaseStatusId());
			caseStatusResultDetails.setStatus(chartConfigServiceData.getCaseStatus());
			caseStatusResultDetails.setCount(chartConfigServiceData.getCount());
			
			caseStatusResultDetailsList.add(caseStatusResultDetails);
			
			totalCount = totalCount + chartConfigServiceData.getCount();
			serviceIdList.add(chartConfigServiceData.getServiceId());
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setServiceIdList(serviceIdList);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setCaseStatusResultDetails(caseStatusResultDetailsList);
		getChartConfigResponse.setSequenceId(chartConfigDTO.getSequenceId());
		getChartConfigResponse.setAxisDetailsList(axisDetailsList);
		
		if(Objects.nonNull(chartConfigServiceList) && chartConfigServiceList.size() > 0 && Objects.nonNull(chartConfigServiceList.get(0)))
			getChartConfigResponse.setColour(chartConfigServiceList.get(0).getColour());
		
		getChartConfigResponseList.add(getChartConfigResponse);
	}
	
	public void getCaseStatusCountForGivenCommunityIdAndCaseStatusIdBarChart(List<GetChartConfigResponse> getChartConfigResponseList, ChartConfigDTO chartConfigDTO, List<AxisDetails> axisDetailsList) {
		
		logger.info("DynamicServiceChartUtils - Inside getCaseStatusCountForGivenCommunityIdAndCaseStatusIdBarChart method");
		
		List<ChartConfigCommunity> chartConfigCommunityList = chartConfigCommunityRepository.findByChartConfigId(chartConfigDTO.getId());
		Long totalCount = 0l;
		List<CaseStatusResultDetails> caseStatusResultDetailsList = new LinkedList();
		
		for (ChartConfigCommunity chartConfigCommunity : chartConfigCommunityList) {
			
			ChartConfigCommunityData chartConfigCommunityData = chartConfigCommunityDataRepository.findByChartConfigCommunityId(chartConfigCommunity.getId());
			
			CaseStatusResultDetails caseStatusResultDetails = new CaseStatusResultDetails();
			caseStatusResultDetails.setCommunityId(chartConfigDTO.getCommunityId());
			caseStatusResultDetails.setId(chartConfigCommunityData.getCaseStatusId());
			caseStatusResultDetails.setStatus(chartConfigCommunityData.getCaseStatus());
			caseStatusResultDetails.setCount(chartConfigCommunityData.getCount());
			
			caseStatusResultDetailsList.add(caseStatusResultDetails);
			totalCount = totalCount + chartConfigCommunityData.getCount();
		}
		
		GetChartConfigResponse getChartConfigResponse = getChartConfigResponseForGivenChartConfig(chartConfigDTO);
		getChartConfigResponse.setTotalCount(totalCount);
		getChartConfigResponse.setCaseStatusResultDetails(caseStatusResultDetailsList);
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
