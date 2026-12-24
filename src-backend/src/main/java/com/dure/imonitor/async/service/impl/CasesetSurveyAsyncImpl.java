package com.dure.imonitor.async.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.SurveyAggregatedData;
import com.dure.imonitor.cases.model.SurveyIndicatorData;
import com.dure.imonitor.cases.model.SurveyIndicatorQuestionData;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.SurveyQuestions;
import com.dure.imonitor.cases.repos.SurveyAggregatedDataRepository;
import com.dure.imonitor.cases.repos.SurveyIndicatorDataRepository;
import com.dure.imonitor.cases.request.AddCaseSetSurveyRequest;
import com.dure.imonitor.cases.request.DataAggregationForSurveysRequest;
import com.dure.imonitor.cases.service.impl.CaseSetSurveyServiceImpl;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.repos.SurveyDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveySectionQuestionsRepository;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.repos.UserAggregatedDataRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
public class CasesetSurveyAsyncImpl {

	private static final Logger logger = LogManager.getLogger(CasesetSurveyAsyncImpl.class);

	@Autowired
	MongoTemplate mongoTemplate;
	
	@Autowired
	UserRegistrationInfoRepository userRegistrationInfoRepository;
	
	
	@Lazy
	@Autowired
	CaseSetSurveyServiceImpl caseSetSurveyServiceImpl;
	
	@Autowired
	private SurveyIndicatorDataRepository surveyIndicatorDataRepository;
	
	@Autowired
	SurveyDependentQuestionsRepository surveyDependentQuestionsRepository;
	
	@Autowired
	SurveySectionQuestionsRepository surveySectionQuestionsRepository;
	
	@Autowired
	SurveyAggregatedDataRepository surveyAggregatedDataRepository;
	
	@Autowired
	private UserAggregatedDataRepository userAggregatedDataRepository;

	@Autowired
	CaseSurveyAggeratedAsyncImpl caseSurveyAggeratedAsyncImpl;
	@Async
	public void addSurveyIndicatorData(AddCaseSetSurveyRequest addCaseSetSurveyRequest) {
		try {
			Integer index = 0;
			//List<SurveyIndicatorQuestionData> surveyQuestionDataList = new ArrayList<>();
			List<SurveyIndicatorData> updateSurveyIndicatorData = new ArrayList<>();
			SurveyIndicatorData surveyIndicatorData = new SurveyIndicatorData();
			SurveyIndicatorData updatedSurveyIndicatorData = new SurveyIndicatorData();
			JSONArray mainDataArray = new JSONArray();
			//JSONArray dataArray = new JSONArray();
			List<Integer> indexUpdateData = new LinkedList<>();
			List<SurveyIndicatorData> surveyIndicatorDataList = surveyIndicatorDataRepository.findByCommunityIdAndSurveyId(
					addCaseSetSurveyRequest.getCommunityId(),addCaseSetSurveyRequest.getSurveyId());
			
			if(surveyIndicatorDataList.size()>0) {
				for (SurveyIndicatorData aSurveyIndicatorDataList : surveyIndicatorDataList) {
					surveyIndicatorData = aSurveyIndicatorDataList;
					//surveyQuestionDataList = new ArrayList<>();
					updatedSurveyIndicatorData = new SurveyIndicatorData();
					mainDataArray = getSurveysQuestionIds(addCaseSetSurveyRequest);
					indexUpdateData = new LinkedList<>();
					SurveyIndicatorData surveyIndicatorLanguageSpecificData = surveyIndicatorDataRepository.findByCommunityIdAndSurveyIdAndLanguageId(
								addCaseSetSurveyRequest.getCommunityId(),addCaseSetSurveyRequest.getSurveyId(),addCaseSetSurveyRequest.getLanguageId());	
						if(surveyIndicatorLanguageSpecificData.getSurveyIndicatorQuestionData() != null && surveyIndicatorLanguageSpecificData.getSurveyIndicatorQuestionData().size()>0) {
							for(int z=0;z<mainDataArray.size();z++) {	
								for(int k=0;k<surveyIndicatorLanguageSpecificData.getSurveyIndicatorQuestionData().size();k++) {
									if(surveyIndicatorLanguageSpecificData.getSurveyIndicatorQuestionData().get(k).getQuestionId().equals(mainDataArray.getJSONObject(z).getLong("surveyQuestionId"))) {
										indexUpdateData.add(k);
										break;
								}
							}
						}
					}
					//boolean flagMatchData = false;
					if(surveyIndicatorData.getSurveyIndicatorQuestionData() != null && surveyIndicatorData.getSurveyIndicatorQuestionData().size()>0) {
						Integer indexOfMainDataArray = 0;
						for(Integer indexData : indexUpdateData) {
							SurveyIndicatorQuestionData surveyIndicatorQuestionData = surveyIndicatorData.getSurveyIndicatorQuestionData().get(indexData);
							boolean condition = surveyIndicatorQuestionData.getOptionMap() != null && mainDataArray.getJSONObject(indexOfMainDataArray).get("index") != null;
							if(condition) {
								for(int h=0;h<mainDataArray.getJSONObject(indexOfMainDataArray).getJSONArray("index").size();h++) {
									LinkedHashMap<String,Integer> surveyQuestionOptionMap  = (LinkedHashMap<String, Integer>) surveyIndicatorQuestionData.getOptionMap();
									index = 0;
									for (Map.Entry<String,Integer> entry : surveyQuestionOptionMap.entrySet()) {
										if(Objects.nonNull(mainDataArray.getJSONObject(indexOfMainDataArray).getJSONArray("index").getInt(h))) {
											if(index.equals(mainDataArray.getJSONObject(indexOfMainDataArray).getJSONArray("index").getInt(h))) {
												surveyQuestionOptionMap.put(entry.getKey(), entry.getValue()+1);
											}
											else {
												surveyQuestionOptionMap.put(entry.getKey(), entry.getValue());
											}
										}
										else {
											surveyQuestionOptionMap.put(entry.getKey(), 1);
										}
										index++;
									}
									surveyIndicatorQuestionData.setOptionMap(surveyQuestionOptionMap);
								}
							}
							surveyIndicatorData.getSurveyIndicatorQuestionData().set(indexData, surveyIndicatorQuestionData);
							indexOfMainDataArray++;
						}
						updatedSurveyIndicatorData.setId(surveyIndicatorData.getId());
						updatedSurveyIndicatorData.setCommunityId(surveyIndicatorData.getCommunityId());
						updatedSurveyIndicatorData.setSurveyId(surveyIndicatorData.getSurveyId());
						updatedSurveyIndicatorData.setLanguageId(surveyIndicatorData.getLanguageId());
						updatedSurveyIndicatorData.setSurveyName(surveyIndicatorData.getSurveyName());
						updatedSurveyIndicatorData.setSurveyIndicatorQuestionData(surveyIndicatorData.getSurveyIndicatorQuestionData());
						updateSurveyIndicatorData.add(updatedSurveyIndicatorData);
					}
				}
				surveyIndicatorDataRepository.saveAll(updateSurveyIndicatorData);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private JSONArray getSurveysQuestionIds(AddCaseSetSurveyRequest addCaseSetSurveyRequest) {
		JSONObject jsonData = new JSONObject();
		JSONObject depqJsonData = new JSONObject();
		JSONArray responseArray = new JSONArray();
		JSONArray depqJsonArray = new JSONArray();
		List<String> responseData = new ArrayList<>();
		List<String> depqResponseData = new ArrayList<>();
		try {
			if(addCaseSetSurveyRequest.getSurveyId() != null && addCaseSetSurveyRequest.getQuestionResponse() != null &&
					addCaseSetSurveyRequest.getQuestionResponse().size()>0) {
				for(QuestionResponse questionResponse : addCaseSetSurveyRequest.getQuestionResponse()) {
					jsonData = new JSONObject();
					responseData = new ArrayList<>();
					
					if(("radio".equalsIgnoreCase(questionResponse.getType()) || "checkbox".equalsIgnoreCase(questionResponse.getType())
							|| "dropdown".equalsIgnoreCase(questionResponse.getType())) && (questionResponse.getResponse().getValue() != null && questionResponse.getResponse().getValue().size()>0 && !"".equalsIgnoreCase(String.valueOf(questionResponse.getResponse().getValue().get(0))))) {
						for(int j=0;j<questionResponse.getResponse().getValue().size();j++) {
							responseData.add(questionResponse.getOptionMap().get(questionResponse.getResponse().getValue().get(j)));
						}
						jsonData.put("surveyQuestionId", questionResponse.getId());
						jsonData.put("surveySubQuestionId", 0L);
						jsonData.put("selectedOption", responseData);
						jsonData.put("index", getIndex(responseData, addCaseSetSurveyRequest.getLanguageId(), questionResponse.getId(), "parent"));
						responseArray.add(jsonData);
					}
					if(questionResponse.getDependentQuestionResponse() != null && questionResponse.getDependentQuestionResponse().size()>0) {
						//jsonData.put("serviceDependentQuestionId", getServiceIdsDependentQuestionIds(questionResponse.getDependentQuestionResponse(),new JSONArray()));
						//zdcndsjicns
						depqJsonArray = getSurveyIdsDependentQuestionIds(questionResponse.getDependentQuestionResponse(),new JSONArray());
						for(int j=0;j<depqJsonArray.size();j++) {
							depqJsonData = new JSONObject();
							if(depqJsonArray.getJSONObject(j).getJSONArray("selectedOption") != null) {
								depqResponseData = new ArrayList<>();
								for(int k=0;k<depqJsonArray.getJSONObject(j).getJSONArray("selectedOption").size();k++) {
									depqResponseData.add(depqJsonArray.getJSONObject(j).getJSONArray("selectedOption").getString(k));
								}
								depqJsonData.put("surveyQuestionId", depqJsonArray.getJSONObject(j).getLong("surveyDepQuestionId"));
								depqJsonData.put("surveySubQuestionId", depqJsonArray.getJSONObject(j).getLong("surveySubQuestionId"));
								depqJsonData.put("selectedOption", depqResponseData);
								depqJsonData.put("index", getIndex(depqResponseData, addCaseSetSurveyRequest.getLanguageId(), depqJsonArray.getJSONObject(j).getLong("surveyDepQuestionId"), "dependent"));
							}
							responseArray.add(depqJsonData);
						}
					
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseArray;
	}
	
	private JSONArray getSurveyIdsDependentQuestionIds(List<QuestionResponse> dependentQuestionResponse,JSONArray depQuestionIdArr) {
		JSONObject jsonData = new JSONObject();
		List<String> responseData = new ArrayList<>();
		try {
			if(dependentQuestionResponse != null && dependentQuestionResponse.size()>0) {
				for(QuestionResponse depQuestionResponse : dependentQuestionResponse) {
					jsonData = new JSONObject();
					responseData = new ArrayList<>();
					
					if("radio".equalsIgnoreCase(depQuestionResponse.getType()) || "checkbox".equalsIgnoreCase(depQuestionResponse.getType())
							|| "dropdown".equalsIgnoreCase(depQuestionResponse.getType())) {
						for(int j=0;j<depQuestionResponse.getResponse().getValue().size();j++) {
							responseData.add(depQuestionResponse.getOptionMap().get(depQuestionResponse.getResponse().getValue().get(j)));
						}
						jsonData.put("surveyDepQuestionId", depQuestionResponse.getId());
						jsonData.put("surveySubQuestionId", surveyDependentQuestionsRepository.findById(depQuestionResponse.getId()).get().getSubQuestionId());
						jsonData.put("selectedOption", responseData);
						depQuestionIdArr.add(jsonData);
					}
					if(depQuestionResponse.getDependentQuestionResponse() != null && 
							depQuestionResponse.getDependentQuestionResponse().size()>0) {
						depQuestionIdArr = getSurveyIdsDependentQuestionIds(depQuestionResponse.getDependentQuestionResponse(),depQuestionIdArr);
					}
				}
			}
		}catch (Exception e) {
			e.printStackTrace();
		}
		return depQuestionIdArr;
	}


	private List<Integer> getIndex(List<String> key,Long languageId,Long questionId,String questionType) {
		List<Integer> indexList = new ArrayList<>();
		Integer index = 0;
		try {
			if("parent".equalsIgnoreCase(questionType)) {
				SurveySectionQuestions surveySectionQuestions = surveySectionQuestionsRepository.findBySurveySectionQuestionIdAndLanguageId(questionId, languageId);
				if(surveySectionQuestions.getOptionMap() != null) {
					for(String keys : key) {
						index = 0;
						for(Map.Entry<String, String> entry : surveySectionQuestions.getOptionMap().entrySet()){
							if(entry.getValue().equalsIgnoreCase(keys)) {
						    	  indexList.add(index);
						      }
						      index++;
						 }
					}
				}
			}
			else {
				SurveyDependentQuestions surveyDependentQuestion = surveyDependentQuestionsRepository.findById(questionId).get();
				if(surveyDependentQuestion.getOptionMap() != null) {
					for(String keys : key) {
						index = 0;
						for(Map.Entry<String, String> entry : surveyDependentQuestion.getOptionMap().entrySet()){
						      if(entry.getValue().equalsIgnoreCase(keys)) {
						    	  indexList.add(index);
						      }
						      index++;
						 }
					}
				}
			}
				
		} catch (Exception e) {
			e.printStackTrace();
		}
		return indexList;
	}
	
	
	@Async
	public void addSurveysAggregatedData(CaseSetSurvey caseSetSurvey) {
		try {
			if (Objects.nonNull(caseSetSurvey.getCommunityId())) {
				DataAggregationForSurveysRequest dataAggregationForSurveysRequest = new DataAggregationForSurveysRequest();
				dataAggregationForSurveysRequest.setCommunityId(caseSetSurvey.getCommunityId());
				List<SurveyAggregatedData> surveyAggregatedDataList = new ArrayList<>();
					if (caseSetSurvey != null && caseSetSurvey.getQuestionResponse() != null
							&& caseSetSurvey.getQuestionResponse().size() > 0) {
						if (caseSetSurvey.getUserId() != null) {
							if(caseSetSurvey.getLanguageId() != null) {
								List<SurveyQuestions> surveyQuestionsList = caseSurveyAggeratedAsyncImpl.getSurveyQuestionResponseList(
										dataAggregationForSurveysRequest, caseSetSurvey.getQuestionResponse(),caseSetSurvey.getLanguageId());
								UserAggregatedData userAggregatedData = userAggregatedDataRepository
										.findByUserId(caseSetSurvey.getUserId());
								SurveyAggregatedData surveyAggregatedData = new SurveyAggregatedData(
										SequenceGenerator.generateSequence(SurveyAggregatedData.SEQUENCE_NAME),
										dataAggregationForSurveysRequest.getCommunityId(), caseSetSurvey.getId(),
										caseSetSurvey.getSurveyId(),
										caseSetSurvey.getSectionId() != null ? caseSetSurvey.getSectionId() : null,
										userAggregatedData, surveyQuestionsList,
										caseSetSurvey.getCommunicationDetails() != null
												&& caseSetSurvey.getCommunicationDetails().getChannel() != null
														? caseSetSurvey.getCommunicationDetails().getChannel()
														: "Mobile App",Boolean.TRUE,
										caseSetSurvey.getCreatedDate(), caseSetSurvey.getLastModifiedDate(),caseSetSurvey.getLocationDetails() != null ? caseSetSurvey.getLocationDetails() : null, new Date(),
										new Date(),caseSetSurvey.getHealthWorkerId()!= null ? caseSetSurvey.getHealthWorkerId():null,
												caseSetSurvey.getSurveyStatus(),caseSetSurvey.getSocialUID()!=null?caseSetSurvey.getSocialUID():null,caseSetSurvey.getUserId());
								surveyAggregatedData.setProjectIds(caseSetSurvey.getProjectIds());
								surveyAggregatedDataList.add(surveyAggregatedData);
							}
						}
					}
					surveyAggregatedDataRepository.saveAll(surveyAggregatedDataList);
				}
			} catch (Exception e) {
			e.printStackTrace();;
		}
		
	}


}
