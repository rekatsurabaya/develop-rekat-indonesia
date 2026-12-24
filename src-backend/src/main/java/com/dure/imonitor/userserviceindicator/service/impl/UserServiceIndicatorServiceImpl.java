package com.dure.imonitor.userserviceindicator.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.RegistrationData;
import com.dure.imonitor.cases.model.UserServiceIndicatorData;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.UserServiceIndicatorRepository;
import com.dure.imonitor.cases.request.DumpServiceIndicatorDataUsingCommunityIdRequest;
import com.dure.imonitor.cases.request.GetParentChildQuestionDataRequest;
import com.dure.imonitor.cases.request.UserServiceIndicatorDataRequest;
import com.dure.imonitor.cases.response.GetParentChildQuestionDataResponse;
import com.dure.imonitor.cases.response.UserServiceIndicatorDataResponse;
import com.dure.imonitor.cases.service.impl.CaseSetServiceImpl;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.pojo.ServiceQuestionIndicatorData;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.userserviceindicator.service.UserServiceIndicatorService;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class UserServiceIndicatorServiceImpl implements UserServiceIndicatorService {

	private static final Logger logger = LogManager.getLogger(UserServiceIndicatorServiceImpl.class);



	@Autowired
	CaseSetServiceRepository caseSetServiceRepository;

	@Autowired
	MasterServiceRepository masterServiceRepository;

	@Autowired
	CommunityRepository communityRepository;

	@Autowired
	UserRegistrationInfoRepository userRegistrationInfoRepository;
	
	@Autowired
	MongoTemplate mongoTemplate;
	
	@Autowired
	CaseSetServiceImpl caseSetServiceImpl;
	
	@Autowired
	UserServiceIndicatorRepository userServiceIndicatorRepository;

	@Override
	public String dumpUserServiceIndicatorDataUsingCommunityId(
			DumpServiceIndicatorDataUsingCommunityIdRequest dumpServiceIndicatorDataUsingCommunityIdRequest,
			UserDTO userDTO) {
		try {

			if(userServiceIndicatorRepository.existsByCommunityId(dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId())) {
				userServiceIndicatorRepository.deleteByCommunityId(dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId());
			}
			Query query = new Query(
					Criteria.where("communityId").is(dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId()))
					.addCriteria(Criteria.where("isActive").is(true));
			query.fields().include("userId");
			List<CaseSetForService> caseSetService = mongoTemplate.find(query, CaseSetForService.class);
			Set<Long> userIds = new HashSet<>();
			GetParentChildQuestionDataRequest questionRequest = new GetParentChildQuestionDataRequest();
			
			questionRequest.setCommunityId(dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId());
			GetParentChildQuestionDataResponse questionParentChildResponse = caseSetServiceImpl.getParentChildQuestionData(questionRequest, null);
			Map<Long, Map<Long, LinkedList<ServiceQuestionIndicatorData>>> serviceIdIndicatorData = new HashMap<>();
			logger.info("questionResponse Size {}", questionParentChildResponse.getParentChildQuestionData().size());
			for (CaseSetForService caseset : caseSetService) {
				userIds.add(caseset.getUserId());
			}
			
			logger.info("ServiceIndicator {}",serviceIdIndicatorData);
			for (Long userId : userIds) {
				
				addServiceindicatorForUser(dumpServiceIndicatorDataUsingCommunityIdRequest.getCommunityId(), questionParentChildResponse,
						serviceIdIndicatorData, userId);
			}
			
			return "Data Migrated";
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}


	public void addServiceindicatorForUser(
			String communityId,
			GetParentChildQuestionDataResponse questionParentChildResponse,
			Map<Long, Map<Long, LinkedList<ServiceQuestionIndicatorData>>> serviceIdIndicatorData, Long userId) {
		buildServiceIndicatorByServiceId(communityId,
				questionParentChildResponse, serviceIdIndicatorData, userId);
		
		userSpecificCaseCount(communityId, userId);
	}


	private void buildServiceIndicatorByServiceId(
			String communityId,
			GetParentChildQuestionDataResponse questionParentChildResponse,
			Map<Long, Map<Long, LinkedList<ServiceQuestionIndicatorData>>> serviceIdIndicatorData, Long userId) {
		Query query;
		UserServiceIndicatorData userServiceInidicator = new UserServiceIndicatorData();
		query = new Query(Criteria.where("communityId").is(communityId))
				//.addCriteria(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("userId").is(userId));
		UserRegistrationInfo userRegistrationInfo = mongoTemplate.findOne(query,UserRegistrationInfo.class);
		if (null!= userRegistrationInfo  && null != userRegistrationInfo.getIsActive())
		{
			userServiceInidicator.setIsActive(userRegistrationInfo.getIsActive());
		}
		buildRegistrationDataList(userServiceInidicator, userRegistrationInfo);
		userServiceInidicator.setId(SequenceGenerator.generateSequence(UserServiceIndicatorData.SEQUENCE_NAME));
		userServiceInidicator.setUserId(userId);
		for (int i = 0; i < questionParentChildResponse.getParentChildQuestionData().size(); i++) {
			for (Entry<Long, Map<Long, LinkedList<ServiceQuestionIndicatorData>>> questionResponse : questionParentChildResponse
					.getParentChildQuestionData().get(i).entrySet()) {
				serviceIdIndicatorData.put(questionResponse.getKey(), questionResponse.getValue());
			}
		}

		userServiceInidicator.setServiceIdIndicator(serviceIdIndicatorData);
		mongoTemplate.save(userServiceInidicator);
	}


	public void buildRegistrationDataList(UserServiceIndicatorData userServiceInidicator,
			UserRegistrationInfo userRegistrationInfo) {
		List<RegistrationData> registrationDataList =new LinkedList<>();
		if(null!=userRegistrationInfo && null!=userRegistrationInfo.getRegistrationInfoList()
				&& null!=userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo()
					&& !userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo().isEmpty())
		{
			for(RegistrationInfo registrationInfo: userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo())
			{
				if((registrationInfo.getQuestionType()!= null && ("radio".equalsIgnoreCase(registrationInfo.getQuestionType())
						|| "dropdown".equalsIgnoreCase(registrationInfo.getQuestionType())
						|| "checkbox".equalsIgnoreCase(registrationInfo.getQuestionType()))) ||!registrationInfo.getOptionMap().isEmpty())
				{
					RegistrationData registrationData = new RegistrationData();
					registrationData.setQuestionId(registrationInfo.getQuestionId());
					registrationData.setQuestionName(registrationInfo.getName()!=null?registrationInfo.getName():null);
					if(registrationInfo.getResponse()!=null && !registrationInfo.getResponse().isEmpty()) {
					registrationData.setOptionSelected(registrationInfo.getResponse().get(0));
					}
					registrationDataList.add(registrationData);
				}
			}
		}
		userServiceInidicator.setRegistrationData(registrationDataList);
	}


	private void userSpecificCaseCount(
			String communityId,
			Long userId) {
		Query query = new Query(Criteria.where("userId").is(userId));
		UserServiceIndicatorData userServiceInidicator = mongoTemplate.findOne(query, UserServiceIndicatorData.class);
		query = new Query(Criteria.where("communityId")
				.is(communityId))
				.addCriteria(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("userId").is(userId));
		
		List<CaseSetForService> userCases = mongoTemplate.find(query, CaseSetForService.class);
		List<Long> casesetId = new ArrayList<>();
		List<ServiceQuestionIndicatorData> questions = new LinkedList<>();
		if(userServiceInidicator!=null)
		{
		for (CaseSetForService cases : userCases) {
			userServiceInidicator.setCommunityId(cases.getCommunityId());
			addCasesInUserServiceIndicator(userServiceInidicator, casesetId, cases);
		}
		userServiceInidicator.setCaseSetIds(casesetId);
		mongoTemplate.save(userServiceInidicator);
		}

	}


	public void addCasesInUserServiceIndicator(UserServiceIndicatorData userServiceInidicator, List<Long> casesetId,
			CaseSetForService cases) {
		List<ServiceQuestionIndicatorData> questions;
		casesetId.add(cases.getId());
		for (Entry<Long, Map<Long, LinkedList<ServiceQuestionIndicatorData>>> serviceIndicator : userServiceInidicator.getServiceIdIndicator()
				.entrySet()) {
		//	logger.info("individual ServiceIndictor {} ", serviceIndicator);
			for (QuestionResponse questionResponse : cases.getQuestionResponse()) {
				questions = serviceIndicator.getValue().get(cases.getLanguageId());
				Map<Integer,List<String>> questionIndexOptionsMap= new HashMap<>();
				questionResponseCount(questions, questionResponse,questionIndexOptionsMap);
			//	logger.info("service Id {} , questionIndexOptionsMap {} ", cases.getServiceId() ,questionIndexOptionsMap);
				for(Entry<Long, LinkedList<ServiceQuestionIndicatorData>> restLanguages:   serviceIndicator.getValue().entrySet())
				{
					if(!restLanguages.getKey().equals(cases.getLanguageId()))
					{
					//logger.info("restLanguage {}",restLanguages);
					for(int i =0;i<restLanguages.getValue().size();i++)
					{
						
						if(questionIndexOptionsMap.containsKey(i))
						{
						//	logger.info("QuestionList {}",restLanguages.getValue().get(i) );
							for(String options: questionIndexOptionsMap.get(i))
							{
								restLanguages.getValue().get(i).getOptionMap().put(options, 1);
							}
						}
					}
					
					}
				}
			}
		}
	}


	private void questionResponseCount(List<ServiceQuestionIndicatorData> questions,
			QuestionResponse questionResponse, Map<Integer, List<String>> questionIndexOptionsMap) {
		for (int i = 0; i < questions.size(); i++) {
			if (questionResponse.getId().equals(questions.get(i).getQuestionId())) {
				Integer questionIndex = i;
				if (questionResponse.getResponse() != null
						&& !questionResponse.getResponse().getValue().isEmpty()) {
					List<String> optionSelected = new LinkedList<>();
					for (int j = 0; j < questionResponse.getResponse().getValue().size(); j++) {
						if (questions.get(i).getOptionMap().containsKey(
								questionResponse.getResponse().getValue().get(j).toString())) {
							
							questions.get(i).getOptionMap().put(
									questionResponse.getResponse().getValue().get(j).toString(), 1);
							
							optionSelected.add(questionResponse.getResponse().getValue().get(j).toString());
							questionIndexOptionsMap.put(questionIndex, optionSelected);
						}

					}
				}
			}
		}
		for(QuestionResponse depQuestionRespone :questionResponse.getDependentQuestionResponse())
		{
			questionResponseCount(questions, depQuestionRespone, questionIndexOptionsMap);
		}
	}

	@Override
	public UserServiceIndicatorDataResponse getUserServiceIndicatorData(
			UserServiceIndicatorDataRequest usersServiceIndicatorDataRequest, UserDTO userDTO) {
		try {
			UserServiceIndicatorDataResponse userServiceIndicatorDataResponse = new UserServiceIndicatorDataResponse();
			if(usersServiceIndicatorDataRequest.getCommunityId() != null) {
				List<UserServiceIndicatorData> userServiceIndicatorDataList = new ArrayList<>();
				
				if(!userServiceIndicatorRepository.existsByCommunityId(usersServiceIndicatorDataRequest.getCommunityId())) {
					DumpServiceIndicatorDataUsingCommunityIdRequest dumpServiceIndicatorDataUsingCommunityIdRequest = new DumpServiceIndicatorDataUsingCommunityIdRequest();
						dumpServiceIndicatorDataUsingCommunityIdRequest.setCommunityId(usersServiceIndicatorDataRequest.getCommunityId());
						
						dumpUserServiceIndicatorDataUsingCommunityId(dumpServiceIndicatorDataUsingCommunityIdRequest, new UserDTO());
					
					
				}
						
			
					userServiceIndicatorDataList = userServiceIndicatorRepository.findByCommunityIdAndIsActiveTrue(
							usersServiceIndicatorDataRequest.getCommunityId());
			
				
					userServiceIndicatorDataResponse.setUserServiceIndicatorDataList(userServiceIndicatorDataList);
				return userServiceIndicatorDataResponse;
			}
			throw new NotFoundException(ErrorMessages.INCORRECT_INPUT_PARAMETERS);
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
		
	}

}