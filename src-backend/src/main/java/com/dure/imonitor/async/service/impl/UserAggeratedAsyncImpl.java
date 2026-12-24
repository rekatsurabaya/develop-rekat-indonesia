package com.dure.imonitor.async.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.dure.imonitor.getinvolved.model.RegistrationDependentQuestions;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.repos.RegistrationDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.RegistrationQuestionsRepository;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.UserRegistrationQuestion;
import com.dure.imonitor.user.repos.UserAggregatedDataRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.repos.UserRepository;
import com.dure.imonitor.user.request.DataAggregationForUserRequest;
import com.dure.imonitor.user.request.UpdateQuestionResponsesRequest;

@Service
public class UserAggeratedAsyncImpl {

	private static final Logger logger = LogManager.getLogger(UserAggeratedAsyncImpl.class);
	@Autowired
	private RegistrationDependentQuestionsRepository registrationDependentQuestionsRepository;
	
	@Autowired
	private UserAggregatedDataRepository userAggregatedDataRepository;
	
	@Autowired
	private RegistrationQuestionsRepository registrationQuestionsRepository;
	
	@Autowired
	private UserRegistrationInfoRepository userRegistrationInfoRepository;
	@Autowired
	private UserRepository userRepository;
	
	@Lazy
	@Autowired
	private UserServiceAsyncImpl userServiceAsyncImpl;
	
	@Autowired
	MongoTemplate mongoTemplate;
	
	@Async
	public void asyncUserAggregationDataDump(DataAggregationForUserRequest dataAggregationForUserRequest) {
		List<UserAggregatedData> userAggregatedDataList = new ArrayList<>();
		if(userAggregatedDataRepository.existsByCommunityId(dataAggregationForUserRequest.getCommunityId()))
			userAggregatedDataRepository.deleteByCommunityId(dataAggregationForUserRequest.getCommunityId());
		List<User> userList = userRepository.findByCommunityIdAndIsActiveIsTrueOrderByIdDesc(dataAggregationForUserRequest.getCommunityId());
		for(User user : userList) {
			UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByUserId(user.getId());
			if(userRegistrationInfo != null && userRegistrationInfo.getRegistrationInfoList() != null && userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo() != null){
//				List<UserRegistrationQuestion> userRegistrationInfoList = getRegistrationQuestionList(dataAggregationForUserRequest,userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo());
//				UserAggregatedData userAggregatedData = new UserAggregatedData(SequenceGenerator.generateSequence(UserAggregatedData.SEQUENCE_NAME), user.getId(),dataAggregationForUserRequest.getCommunityId(),user.getLocationDetails(), userRegistrationInfoList,
//						user.getCommunicationDetails() != null && user.getCommunicationDetails().getChannel() != null ? user.getCommunicationDetails().getChannel():"Mobile App",Boolean.TRUE,user.getCreatedDate(), user.getLastModifiedDate(),new Date(),new Date());
//				userAggregatedDataList.add(userAggregatedData);	
//							
				userServiceAsyncImpl.addUserAggregatedData(user, userRegistrationInfo);	
			}
		}
		
		
//		userAggregatedDataRepository.saveAll(userAggregatedDataList);
	}
	
	@Async
	public void updateQuestionResponse(UpdateQuestionResponsesRequest request) {
		List<UserRegistrationInfo> registrationInfoList = new LinkedList<>();
		if(request.getUserId()==null) {
		Query query = new Query(Criteria.where("communityId").is(request.getCommunityId())).addCriteria(new Criteria()
				.orOperator(Criteria.where("updated").exists(false), Criteria.where("updated").is(false)));
		registrationInfoList = mongoTemplate.find(query, UserRegistrationInfo.class);
		}
		else
		{
			Query query = new Query(Criteria.where("userId").is(request.getUserId()));
			registrationInfoList = mongoTemplate.find(query, UserRegistrationInfo.class);
		}
		for (UserRegistrationInfo registrationInfo : registrationInfoList) {
			if (registrationInfo.getRegistrationInfoList() != null) {
				List<RegistrationInfo> questions = registrationInfo.getRegistrationInfoList().getRegistrationInfo();

				for (RegistrationInfo question : questions) {
					updateResponsesForQuestion(question);

					if (question.getDependentQuestionsList() != null && !question.getDependentQuestionsList().isEmpty()
							&& question.getResponse() != null && !question.getResponse().isEmpty()) {
						for (RegistrationInfo dependentQuestion : question.getDependentQuestionsList()) {
							updateResponsesForQuestion(dependentQuestion);
						}
					}
				}
				registrationInfo.setUpdated(true);
				userRegistrationInfoRepository.save(registrationInfo);
			}
		}
	}
	
	private void updateResponsesForQuestion(RegistrationInfo question) {
		if (question.getResponse() != null && !question.getResponse().isEmpty()) {
			List<String> updatedResponses = new ArrayList<>();

			for (String response : question.getResponse()) {
				boolean optionMatched = false;
				for (Entry<Integer, String> optionMapData : question.getOptionMap().entrySet()) {
					if (response.equals(optionMapData.getValue())) {
						updatedResponses.add(String.valueOf(optionMapData.getKey()));
						optionMatched = true;
						break;
					}
				}
				if (!optionMatched) {
					updatedResponses.add(response);
				}
			}
			question.setResponse(updatedResponses);
		}

		if (question.getDependentQuestionsList() != null && !question.getDependentQuestionsList().isEmpty()
				&& question.getResponse() != null && !question.getResponse().isEmpty()) {
			for (RegistrationInfo dependentQuestion : question.getDependentQuestionsList()) {
				updateResponsesForQuestion(dependentQuestion);
			}
		}
	}

	

	
	public void updateResponse(String communityId)
	{
		
		Query getParentRegistrationQuestions = new Query(Criteria.where("communityId").is(communityId))
				.addCriteria(Criteria.where("isActive").is(true))
				.addCriteria(Criteria.where("languageId").is(1))
				.addCriteria(Criteria.where("type").in(Arrays.asList("dropdown", "radio")));
		List<RegistrationQuestions> questions = mongoTemplate.find(getParentRegistrationQuestions,RegistrationQuestions.class);
		Map<Long,Map<Integer,String>> optionMapQuestion = new LinkedHashMap<>();
		for(RegistrationQuestions question:questions)
		{
			optionMapQuestion.put(question.getQuestionId(),question.getOptionMap());
		}
		
		
		
		List<RegistrationDependentQuestions> dependentQuestions = mongoTemplate.find(getParentRegistrationQuestions,RegistrationDependentQuestions.class);
		Map<Long,Map<Integer,String>> optionDependentQuestion = new LinkedHashMap<>();
		for(RegistrationQuestions question:questions)
		{
			optionDependentQuestion.put(question.getQuestionId(),question.getOptionMap());
		}
		
		//for()
		
	}
	
	
	public List<UserRegistrationQuestion> getRegistrationQuestionList(DataAggregationForUserRequest dataAggregationForUserRequest,List<RegistrationInfo> registrationInfo) {
		List<UserRegistrationQuestion> userRegistrationQuestionList = new LinkedList<>();
		try {
			if(registrationInfo != null && registrationInfo.size()>0){
				for(RegistrationInfo registrationData : registrationInfo) {
					//List<RegistrationQuestions> parentRegistrationQuestionsList = registrationQuestionsRepository.findByCommunityIdAndQuestionIdAndIsActiveTrue(dataAggregationForUserRequest.getCommunityId(), Long.valueOf(String.valueOf(registrationData.getQuestionId())));
					if(registrationData != null ) {
							UserRegistrationQuestion userRegistrationQuestions = new UserRegistrationQuestion();
							userRegistrationQuestions.setQuestionId(Integer.valueOf(String.valueOf(registrationData.getQuestionId())));
							userRegistrationQuestions.setQuestionName(registrationData.getName());
							userRegistrationQuestions.setOptionMap(registrationData.getOptionMap());
							userRegistrationQuestions.setResponse(registrationData.getResponse());
							userRegistrationQuestions.setSubQuestionId(0L);
							userRegistrationQuestionList.add(userRegistrationQuestions);
					}
					if(registrationData.getDependentQuestionsList() !=null && registrationData.getDependentQuestionsList().size()>0){
						userRegistrationQuestionList = addDependentQuestionList(userRegistrationQuestionList,registrationData,dataAggregationForUserRequest);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return userRegistrationQuestionList;
	}

	private List<UserRegistrationQuestion> addDependentQuestionList(List<UserRegistrationQuestion> userRegistrationQuestionList,
			RegistrationInfo registrationInfo,DataAggregationForUserRequest dataAggregationForUserRequest) {
		if(registrationInfo.getDependentQuestionsList() != null && registrationInfo.getDependentQuestionsList().size()>0){
				for(RegistrationInfo dependentRegistrationData : registrationInfo.getDependentQuestionsList()) {
					//List<RegistrationDependentQuestions> dependentRegistrationQuestionsList = registrationDependentQuestionsRepository.findByCommunityIdAndSubQuestionIdAndIsActiveTrue(dataAggregationForUserRequest.getCommunityId(), Long.valueOf(String.valueOf(dependentRegistrationData.getQuestionId())));
					if(dependentRegistrationData != null && dependentRegistrationData.getResponse()!=null && !dependentRegistrationData.getResponse().isEmpty()) {
							UserRegistrationQuestion userRegistrationQuestions = new UserRegistrationQuestion();
							userRegistrationQuestions.setQuestionId(Integer.valueOf(String.valueOf(dependentRegistrationData.getQuestionId())));
							userRegistrationQuestions.setQuestionName(dependentRegistrationData.getName());
							userRegistrationQuestions.setOptionMap(dependentRegistrationData.getOptionMap());
							userRegistrationQuestions.setResponse(dependentRegistrationData.getResponse());
//							userRegistrationQuestions.setSubQuestionId(dependentRegistrationData.getSubQuestionId() != null ? dependentRegistrationDependentQuestions.getSubQuestionId() : null);
							userRegistrationQuestionList.add(userRegistrationQuestions);
					}
					if(dependentRegistrationData.getDependentQuestionsList() != null && dependentRegistrationData.getDependentQuestionsList().size()>0){
						userRegistrationQuestionList = addDependentQuestionList(userRegistrationQuestionList,dependentRegistrationData,dataAggregationForUserRequest);
					}
				}
		}
		return userRegistrationQuestionList;
	}


}
