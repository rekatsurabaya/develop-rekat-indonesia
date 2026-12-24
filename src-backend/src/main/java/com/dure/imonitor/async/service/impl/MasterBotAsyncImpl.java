package com.dure.imonitor.async.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.ServiceIndicatorData;
import com.dure.imonitor.cases.model.ServiceIndicatorQuestionData;
import com.dure.imonitor.cases.model.SurveyIndicatorData;
import com.dure.imonitor.cases.model.SurveyIndicatorQuestionData;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.repos.ServiceIndicatorDataRepository;
import com.dure.imonitor.cases.repos.SurveyIndicatorDataRepository;
import com.dure.imonitor.cases.service.CaseSetService;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.getinvolved.model.FlatRegistrationQuestionUserWiseModel;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.getinvolved.model.SurveyDependentQuestions;
import com.dure.imonitor.getinvolved.model.SurveySectionQuestions;
import com.dure.imonitor.getinvolved.repos.ServiceDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.ServiceQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveyDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.SurveySectionQuestionsRepository;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
public class MasterBotAsyncImpl {
	
	@Autowired
	private CaseSetServiceRepository caseSetServiceRepository;
	
	@Autowired
	private SurveyIndicatorDataRepository surveyIndicatorDataRepository;
	
	@Autowired
	private ServiceDependentQuestionsRepository serviceDependentQuestionsRepository;
	
	@Autowired
	ServiceIndicatorDataRepository serviceIndicatorDataRepository;
	
	@Autowired
	private CaseSetSurveyRepository repo;
	
	
	@Autowired
	SurveyDependentQuestionsRepository surveyDependentQuestionsRepository;
	
	@Autowired
	SurveySectionQuestionsRepository surveySectionQuestionsRepository;
	
	@Autowired
	ServiceQuestionsRepository serviceQuestionsRepository;
	
	@Autowired
	MongoTemplate mongoTemplate;

	@Autowired
	private CaseSetService caseSetService;
	
	@Async
	public void updateInactiveCasesForIncompleteCasesStatus() {
		try {
			List<CaseSetForService> casesList = caseSetServiceRepository.findByServiceStatusAndIsActive("INCOMPLETE",true);
			
			for(CaseSetForService casesData : casesList) {
				casesData.setIsActive(false);
				caseSetService.save(casesData);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	
	@Async
	public void addBotSurveyIndicatorData(CaseSetSurvey caseSetSurvey) {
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
					caseSetSurvey.getCommunityId(),caseSetSurvey.getSurveyId());
			
			if(surveyIndicatorDataList.size()>0) {
				for (SurveyIndicatorData aSurveyIndicatorDataList : surveyIndicatorDataList) {
					surveyIndicatorData = aSurveyIndicatorDataList;
					//surveyQuestionDataList = new ArrayList<>();
					updatedSurveyIndicatorData = new SurveyIndicatorData();
					mainDataArray = getBotSurveysQuestionIds(caseSetSurvey);
					
					
					indexUpdateData = new LinkedList<>();
					SurveyIndicatorData surveyIndicatorLanguageSpecificData = surveyIndicatorDataRepository.findByCommunityIdAndSurveyIdAndLanguageId(
							caseSetSurvey.getCommunityId(),caseSetSurvey.getSurveyId(),caseSetSurvey.getLanguageId());	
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
	
	
	@Async
	public void addBotServiceIndicatorData(CaseSetForService caseSetForService) {
		try {
			Integer index = 0;
			//List<SurveyIndicatorQuestionData> surveyQuestionDataList = new ArrayList<>();
			List<ServiceIndicatorData> updateServiceIndicatorData = new ArrayList<>();
			ServiceIndicatorData serviceIndicatorData = new ServiceIndicatorData();
			ServiceIndicatorData updatedServiceIndicatorData = new ServiceIndicatorData();
			JSONArray mainDataArray = new JSONArray();
			//JSONArray dataArray = new JSONArray();
			List<Integer> indexUpdateData = new LinkedList<>();
			List<ServiceIndicatorData> serviceIndicatorDataList = serviceIndicatorDataRepository.findByCommunityIdAndServiceId(
					caseSetForService.getCommunityId(),caseSetForService.getServiceId());
			
			if(serviceIndicatorDataList.size()>0) {
				for (ServiceIndicatorData aServiceIndicatorDataList : serviceIndicatorDataList) {
					serviceIndicatorData = aServiceIndicatorDataList;
					//surveyQuestionDataList = new ArrayList<>();
					updatedServiceIndicatorData = new ServiceIndicatorData();
					mainDataArray = getBotServiceQuestionIds(caseSetForService);
					
					
					indexUpdateData = new LinkedList<>();
					ServiceIndicatorData serviceIndicatorLanguageSpecificData = serviceIndicatorDataRepository.findByCommunityIdAndServiceIdAndLanguageId(
							caseSetForService.getCommunityId(),caseSetForService.getServiceId(),caseSetForService.getLanguageId());	
						if(serviceIndicatorLanguageSpecificData.getServiceIndicatorQuestionData() != null && serviceIndicatorLanguageSpecificData.getServiceIndicatorQuestionData().size()>0) {
							for(int z=0;z<mainDataArray.size();z++) {	
								for(int k=0;k<serviceIndicatorLanguageSpecificData.getServiceIndicatorQuestionData().size();k++) {
									if(serviceIndicatorLanguageSpecificData.getServiceIndicatorQuestionData().get(k).getQuestionId().equals(mainDataArray.getJSONObject(z).getLong("serviceQuestionId"))) {
										indexUpdateData.add(k);
										break;
								}
							}
						}
					}
						
						if(serviceIndicatorData.getServiceIndicatorQuestionData() != null && serviceIndicatorData.getServiceIndicatorQuestionData().size()>0) {
							Integer indexOfMainDataArray = 0;
							for(Integer indexData : indexUpdateData) {
								ServiceIndicatorQuestionData serviceIndicatorQuestionData = serviceIndicatorData.getServiceIndicatorQuestionData().get(indexData);
								boolean condition = serviceIndicatorQuestionData.getOptionMap() != null && mainDataArray.getJSONObject(indexOfMainDataArray).get("index") != null;
								if(condition) {
									for(int h=0;h<mainDataArray.getJSONObject(indexOfMainDataArray).getJSONArray("index").size();h++) {
										LinkedHashMap<String,Integer> serviceQuestionOptionMap  = (LinkedHashMap<String, Integer>) serviceIndicatorQuestionData.getOptionMap();
										index = 0;
										for (Map.Entry<String,Integer> entry : serviceQuestionOptionMap.entrySet()) {
											if(Objects.nonNull(mainDataArray.getJSONObject(indexOfMainDataArray).getJSONArray("index").getInt(h))) {
												if(index.equals(mainDataArray.getJSONObject(indexOfMainDataArray).getJSONArray("index").getInt(h))) {
													serviceQuestionOptionMap.put(entry.getKey(), entry.getValue()+1);
												}
												else {
													serviceQuestionOptionMap.put(entry.getKey(), entry.getValue());
												}
											}
											else {
												serviceQuestionOptionMap.put(entry.getKey(), 1);
											}
											index++;
										}
										serviceIndicatorQuestionData.setOptionMap(serviceQuestionOptionMap);
									}
								}
								serviceIndicatorData.getServiceIndicatorQuestionData().set(indexData, serviceIndicatorQuestionData);
								indexOfMainDataArray++;
							}
							updatedServiceIndicatorData.setId(serviceIndicatorData.getId());
							updatedServiceIndicatorData.setCommunityId(serviceIndicatorData.getCommunityId());
							updatedServiceIndicatorData.setServiceId(serviceIndicatorData.getServiceId());
							updatedServiceIndicatorData.setLanguageId(serviceIndicatorData.getLanguageId());
							updatedServiceIndicatorData.setServiceName(serviceIndicatorData.getServiceName());
							updatedServiceIndicatorData.setServiceIndicatorQuestionData(serviceIndicatorData.getServiceIndicatorQuestionData());
							updateServiceIndicatorData.add(updatedServiceIndicatorData);
						}
				}
				serviceIndicatorDataRepository.saveAll(updateServiceIndicatorData);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Async
	public void updateInactiveSurveysForIncompleteCasesStatus() {
		try {
			List<CaseSetSurvey> inactiveStatusList = new ArrayList<>();
			List<CaseSetSurvey> surveyList = repo.findBySurveyStatusAndIsActive("INCOMPLETE",true);
			
			for(CaseSetSurvey surveysData : surveyList) {
				surveysData.setIsActive(false);
				inactiveStatusList.add(surveysData);
			}
			if(inactiveStatusList !=null && inactiveStatusList.size()>0)
				repo.saveAll(inactiveStatusList);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	private JSONArray getBotSurveysQuestionIds(CaseSetSurvey caseSetForSurvey) {
		JSONObject jsonData = new JSONObject();
		JSONObject depqJsonData = new JSONObject();
		JSONArray responseArray = new JSONArray();
		JSONArray depqJsonArray = new JSONArray();
		List<String> responseData = new ArrayList<>();
		List<String> depqResponseData = new ArrayList<>();
		try {
			if(caseSetForSurvey.getSurveyId() != null && caseSetForSurvey.getQuestionResponse() != null &&
					caseSetForSurvey.getQuestionResponse().size()>0) {
				for(QuestionResponse questionResponse : caseSetForSurvey.getQuestionResponse()) {
					jsonData = new JSONObject();
					responseData = new ArrayList<>();
					
					if("radio".equalsIgnoreCase(questionResponse.getType()) || "checkbox".equalsIgnoreCase(questionResponse.getType())
							|| "dropdown".equalsIgnoreCase(questionResponse.getType())) {
						for(int j=0;j<questionResponse.getResponse().getValue().size();j++) {
							responseData.add(questionResponse.getOptionMap().get(questionResponse.getResponse().getValue().get(j)));
						}
						jsonData.put("surveyQuestionId", questionResponse.getId());
						jsonData.put("surveySubQuestionId", 0L);
						jsonData.put("selectedOption", responseData);
						jsonData.put("index", getSurveyQuestionIndex(responseData, caseSetForSurvey.getLanguageId(), questionResponse.getId(), "parent"));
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
								depqJsonData.put("surveySubQuestionId", depqJsonArray.getJSONObject(j).getLong("surveyDepSubQuestionId"));
								depqJsonData.put("selectedOption", depqResponseData);
								depqJsonData.put("index", getSurveyQuestionIndex(depqResponseData, caseSetForSurvey.getLanguageId(), depqJsonArray.getJSONObject(j).getLong("surveyDepQuestionId"), "dependent"));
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
	
	private List<Integer> getSurveyQuestionIndex(List<String> key,Long languageId,Long questionId,String questionType) {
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
	
	
	
	
	
	private JSONArray getBotServiceQuestionIds(CaseSetForService caseSetForService) {
		JSONObject jsonData = new JSONObject();
		JSONObject depqJsonData = new JSONObject();
		JSONArray responseArray = new JSONArray();
		JSONArray depqJsonArray = new JSONArray();
		List<String> responseData = new ArrayList<>();
		List<String> depqResponseData = new ArrayList<>();
		try {
			if(caseSetForService.getServiceId() != null && caseSetForService.getQuestionResponse() != null &&
					caseSetForService.getQuestionResponse().size()>0) {
				for(QuestionResponse questionResponse : caseSetForService.getQuestionResponse()) {
					jsonData = new JSONObject();
					responseData = new ArrayList<>();
					
					if("radio".equalsIgnoreCase(questionResponse.getType()) || "checkbox".equalsIgnoreCase(questionResponse.getType())
							|| "dropdown".equalsIgnoreCase(questionResponse.getType())) {
						for(int j=0;j<questionResponse.getResponse().getValue().size();j++) {
							responseData.add(questionResponse.getOptionMap().get(questionResponse.getResponse().getValue().get(j)));
						}
						jsonData.put("serviceQuestionId", questionResponse.getId());
						jsonData.put("serviceSubQuestionId", 0L);
						jsonData.put("selectedOption", responseData);
						jsonData.put("index", getServiceQuestionIndex(responseData, caseSetForService.getLanguageId(), questionResponse.getId(), "parent"));
						responseArray.add(jsonData);
					}
					if(questionResponse.getDependentQuestionResponse() != null && questionResponse.getDependentQuestionResponse().size()>0) {
						//jsonData.put("serviceDependentQuestionId", getServiceIdsDependentQuestionIds(questionResponse.getDependentQuestionResponse(),new JSONArray()));
						//zdcndsjicns
						depqJsonArray = getServiceIdsDependentQuestionIds(questionResponse.getDependentQuestionResponse(),new JSONArray());
						for(int j=0;j<depqJsonArray.size();j++) {
							depqJsonData = new JSONObject();
							if(depqJsonArray.getJSONObject(j).getJSONArray("selectedOption") != null) {
								depqResponseData = new ArrayList<>();
								for(int k=0;k<depqJsonArray.getJSONObject(j).getJSONArray("selectedOption").size();k++) {
									depqResponseData.add(depqJsonArray.getJSONObject(j).getJSONArray("selectedOption").getString(k));
								}
								depqJsonData.put("serviceQuestionId", depqJsonArray.getJSONObject(j).getLong("serviceDepQuestionId"));
								depqJsonData.put("serviceSubQuestionId", depqJsonArray.getJSONObject(j).getLong("serviceDepSubQuestionId"));
								depqJsonData.put("selectedOption", depqResponseData);
								depqJsonData.put("index", getServiceQuestionIndex(depqResponseData, caseSetForService.getLanguageId(), depqJsonArray.getJSONObject(j).getLong("serviceDepQuestionId"), "dependent"));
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
	
	private JSONArray getServiceIdsDependentQuestionIds(List<QuestionResponse> dependentQuestionResponse,JSONArray depQuestionIdArr) {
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
						jsonData.put("serviceDepQuestionId", depQuestionResponse.getId());
						jsonData.put("serviceDepSubQuestionId", serviceDependentQuestionsRepository.findById(depQuestionResponse.getId()).get().getSubQuestionId());
						jsonData.put("selectedOption", responseData);
						depQuestionIdArr.add(jsonData);
					}
					if(depQuestionResponse.getDependentQuestionResponse() != null && 
							depQuestionResponse.getDependentQuestionResponse().size()>0) {
						depQuestionIdArr = getServiceIdsDependentQuestionIds(depQuestionResponse.getDependentQuestionResponse(),depQuestionIdArr);
					}
				}
			}
		}catch (Exception e) {
			e.printStackTrace();
		}
		return depQuestionIdArr;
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
						jsonData.put("surveyDepSubQuestionId", surveyDependentQuestionsRepository.findById(depQuestionResponse.getId()).get().getSubQuestionId());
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
	
	
	private List<Integer> getServiceQuestionIndex(List<String> key,Long languageId,Long questionId,String questionType) {
		List<Integer> indexList = new ArrayList<>();
		Integer index = 0;
		try {
			if("parent".equalsIgnoreCase(questionType)) {
				ServiceQuestions surveySectionQuestions = serviceQuestionsRepository.findByServiceQuestionIdAndLanguageId(questionId, languageId);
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
				ServiceDependentQuestions serviceDependentQuestion = serviceDependentQuestionsRepository.findById(questionId).get();
				if(serviceDependentQuestion.getOptionMap() != null) {
					for(String keys : key) {
						index = 0;
						for(Map.Entry<String, String> entry : serviceDependentQuestion.getOptionMap().entrySet()){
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
	public void asyncTranslation(FlatRegistrationQuestionUserWiseModel flatRegistrationQuestionUserWiseModel,
			Map<String,String> countryDetails) {
		Query query1 = new Query(Criteria.where("communityId").is(flatRegistrationQuestionUserWiseModel.getCommunityId()))
				.addCriteria(Criteria.where("languageId").is(flatRegistrationQuestionUserWiseModel.getLanguageId()))
				.addCriteria(Criteria.where("labelType").is("Dashboard"))
				.addCriteria(Criteria.where("isactive").is(true));
		query1.fields().include("label");
		Translations translations = mongoTemplate.findOne(query1, Translations.class);
		countryDetails.put("Bot_Country",translations.getLabel().get("Bot_Country"));
		countryDetails.put("Bot_Province",translations.getLabel().get("Bot_Province"));		
}
}