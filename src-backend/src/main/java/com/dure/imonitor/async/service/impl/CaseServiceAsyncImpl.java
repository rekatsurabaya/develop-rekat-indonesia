package com.dure.imonitor.async.service.impl;

import java.io.File;
import java.io.FileOutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import com.dure.imonitor.cases.util.QuestionProcessingUtil;
import com.dure.imonitor.cases.util.UserRegistrationQuestionsUtil;
import org.apache.commons.collections.MapUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StopWatch;
import org.springframework.util.StringUtils;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CasesAggregatedData;
import com.dure.imonitor.cases.model.IndicatorQuestionLinking;
import com.dure.imonitor.cases.model.OverviewProgramDashboardData;
import com.dure.imonitor.cases.model.ServiceIndicatorData;
import com.dure.imonitor.cases.model.ServiceIndicatorQuestionData;
import com.dure.imonitor.cases.model.UserServiceIndicatorData;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.CasesQuestions;
import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.Response;
import com.dure.imonitor.cases.pojo.ServiceData;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.cases.repos.CasesAggregatedDataRepository;
import com.dure.imonitor.cases.repos.IndicatorQuestionLinkingRepository;
import com.dure.imonitor.cases.repos.OverviewProgramDashboardDataRepository;
import com.dure.imonitor.cases.repos.ServiceIndicatorDataRepository;
import com.dure.imonitor.cases.repos.UserServiceIndicatorRepository;
import com.dure.imonitor.cases.request.AddCaseForServiceRequest;
import com.dure.imonitor.cases.request.DataAggregationForCasesRequest;
import com.dure.imonitor.cases.request.GetParentChildQuestionDataRequest;
import com.dure.imonitor.cases.response.GetParentChildQuestionDataResponse;
import com.dure.imonitor.cases.service.impl.CaseSetServiceImpl;
import com.dure.imonitor.core.dto.MailUtilityDTO;
import com.dure.imonitor.core.utils.SendGridMailUtility;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.RegistrationQuestions;
import com.dure.imonitor.getinvolved.model.ServiceDependentQuestions;
import com.dure.imonitor.getinvolved.model.ServiceQuestions;
import com.dure.imonitor.getinvolved.pojo.ServiceQuestionIndicatorData;
import com.dure.imonitor.getinvolved.repos.RegistrationQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.ServiceDependentQuestionsRepository;
import com.dure.imonitor.getinvolved.repos.ServiceQuestionsRepository;
import com.dure.imonitor.getinvolved.request.GetQuestionsByServiceRequest;
import com.dure.imonitor.getinvolved.request.GetRegistrationQuestionsRequest;
import com.dure.imonitor.getinvolved.request.GetSurveySectionQuestionsBySectionIdRequest;
import com.dure.imonitor.getinvolved.response.DependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.GetQuestionsByServiceResponse;
import com.dure.imonitor.getinvolved.response.GetRegistrationQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationDependentQuestionsResponse;
import com.dure.imonitor.getinvolved.response.RegistrationQuestionResponse;
import com.dure.imonitor.getinvolved.response.ServiceQuestionnaireResponse;
import com.dure.imonitor.getinvolved.service.impl.GetInvolvedServiceImpl;
import com.dure.imonitor.getinvolved.service.impl.RegistrationServiceImpl;
import com.dure.imonitor.master.dto.MasterSourceDTO;
import com.dure.imonitor.master.dto.MasterSourceMappingDTO;
import com.dure.imonitor.master.model.ExcelErrorLogs;
import com.dure.imonitor.master.model.MasterCaseStatus;
import com.dure.imonitor.master.pojo.ExcelErrorDetails;
import com.dure.imonitor.master.repos.ExcelErrorLogsRepository;
import com.dure.imonitor.master.repos.MasterCaseStatusRepository;
import com.dure.imonitor.master.service.MasterSourceMappingService;
import com.dure.imonitor.master.service.MasterSourceService;
import com.dure.imonitor.nearme.service.pojo.ServiceQuestion;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.DeviceDetails;
import com.dure.imonitor.user.pojo.Profile;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.pojo.RegistrationInfoList;
import com.dure.imonitor.user.repos.UserAggregatedDataRepository;
import com.dure.imonitor.user.repos.UserRegistrationInfoRepository;
import com.dure.imonitor.user.request.AddApplicantRequest;
import com.dure.imonitor.user.response.AddApplicantResponse;
import com.dure.imonitor.user.service.impl.UserServiceImpl;
import com.dure.imonitor.userserviceindicator.service.impl.UserServiceIndicatorServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@Service
public class CaseServiceAsyncImpl {

	private static final Logger logger = LogManager.getLogger(CaseServiceAsyncImpl.class);

	@Autowired
	MongoTemplate mongoTemplate;

	@Lazy
	@Autowired
	CaseSetServiceImpl caseSetServiceImpl;

	@Lazy
	@Autowired
	QuestionProcessingUtil questionProcessingUtil;

	@Autowired
	UserServiceIndicatorRepository userServiceIndicatorRepository;
	
	@Lazy
	@Autowired
	UserServiceIndicatorServiceImpl userServiceIndicatorServiceImpl;
	
	@Autowired
	private ServiceIndicatorDataRepository serviceIndicatorDataRepository;
	
	
	@Autowired
	private ServiceDependentQuestionsRepository serviceDependentQuestionsRepository;
	
	@Autowired
	private ServiceQuestionsRepository serviceQuestionsRepository;
	
	@Autowired
	UserRegistrationInfoRepository userRegistrationInfoRepository;
	
	@Autowired
	private OverviewProgramDashboardDataRepository overviewProgramDashboardDataRepository;
	
	@Autowired
	private UserAggregatedDataRepository userAggregatedDataRepository;
	
	@Autowired
	private CasesAggregatedDataRepository casesAggregatedDataRepository;
	
	@Autowired
	private CaseServiceAggeratedAsyncImpl caseServiceAggeratedAsyncImpl;
	
	@Autowired
	private IndicatorQuestionLinkingRepository indicatorQuestionLinkingRepository;
	
	@Lazy
	@Autowired
	private GetInvolvedServiceImpl getInvolvedServiceImpl;
	
	@Autowired
	private MasterCaseStatusRepository masterCaseStatusRepository;
	
	@Lazy
	@Autowired
	RegistrationServiceImpl registrationServiceImpl;
	
	@Lazy
	@Autowired
	private UserServiceImpl userServiceImpl;

	@Autowired
	private MasterSourceMappingService masterSourceMappingService;
	
	@Value("${email.caseraised.from}")
	private String mailFrom;
	
	@Autowired
	private SendGridMailUtility sendgridMailUtility;
	
	@Value("${email.excelnotification.to:null}")
	private String mailTo;

	@Value("${dure.user.survey.error.excel.path:null}")
	private String errorExcelPath;

	@Autowired
	private MasterSourceService masterSourceService;
	
	@Autowired
	private RegistrationQuestionsRepository regQuestionRepo;

	@Autowired
	private ExcelErrorLogsRepository excelErrorLogsRepository;

	@Async
	public void addUserServiceIndicatorData(AddCaseForServiceRequest addCaseForServiceRequest,CaseSetForService caseSetForService) {
		try {
			if(userServiceIndicatorRepository.existsByCommunityIdAndUserId(addCaseForServiceRequest.getCommunityId(),addCaseForServiceRequest.getUserId()))
			{
				
				UserServiceIndicatorData userServiceIndicator = userServiceIndicatorRepository.findByCommunityIdAndUserId(addCaseForServiceRequest.getCommunityId(),addCaseForServiceRequest.getUserId());
				List<Long> casesetId = userServiceIndicator.getCaseSetIds();
				userServiceIndicatorServiceImpl.addCasesInUserServiceIndicator(userServiceIndicator, casesetId, caseSetForService);
				mongoTemplate.save(userServiceIndicator);
			}
			else
			{
				GetParentChildQuestionDataRequest questionRequest = new GetParentChildQuestionDataRequest();
				questionRequest.setCommunityId(addCaseForServiceRequest.getCommunityId());
				GetParentChildQuestionDataResponse questionParentChildResponse = caseSetServiceImpl.getParentChildQuestionData(questionRequest, null);
				Map<Long, Map<Long, LinkedList<ServiceQuestionIndicatorData>>> serviceIdIndicatorData = new HashMap<>();
				userServiceIndicatorServiceImpl.addServiceindicatorForUser(addCaseForServiceRequest.getCommunityId(), questionParentChildResponse, serviceIdIndicatorData, addCaseForServiceRequest.getUserId());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	
	@Async
	public void addServiceIndicatorData(AddCaseForServiceRequest addCaseForServiceRequest) {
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
					addCaseForServiceRequest.getCommunityId(),addCaseForServiceRequest.getServiceId());
			
			if(serviceIndicatorDataList.size()>0) {
				for (ServiceIndicatorData aServiceIndicatorDataList : serviceIndicatorDataList) {
					serviceIndicatorData = aServiceIndicatorDataList;
					//surveyQuestionDataList = new ArrayList<>();
					updatedServiceIndicatorData = new ServiceIndicatorData();
					mainDataArray = getServiceQuestionIds(addCaseForServiceRequest);
					indexUpdateData = new LinkedList<>();
					ServiceIndicatorData serviceIndicatorLanguageSpecificData = serviceIndicatorDataRepository.findByCommunityIdAndServiceIdAndLanguageId(
							addCaseForServiceRequest.getCommunityId(),addCaseForServiceRequest.getServiceId(),addCaseForServiceRequest.getLanguageId());	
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
					//boolean flagMatchData = false;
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

	
	private JSONArray getServiceQuestionIds(AddCaseForServiceRequest addCaseSetServiceRequest) {
		JSONObject jsonData = new JSONObject();
		JSONObject depqJsonData = new JSONObject();
		JSONArray responseArray = new JSONArray();
		JSONArray depqJsonArray = new JSONArray();
		List<String> responseData = new ArrayList<>();
		List<String> depqResponseData = new ArrayList<>();
		try {
			if(addCaseSetServiceRequest.getServiceId() != null && addCaseSetServiceRequest.getQuestionResponse() != null &&
					addCaseSetServiceRequest.getQuestionResponse().size()>0) {
				for(QuestionResponse questionResponse : addCaseSetServiceRequest.getQuestionResponse()) {
					jsonData = new JSONObject();
					responseData = new ArrayList<>();
					
					if(questionResponse.getResponse() != null && ("radio".equalsIgnoreCase(questionResponse.getType()) || "checkbox".equalsIgnoreCase(questionResponse.getType())
							|| "dropdown".equalsIgnoreCase(questionResponse.getType())) && (questionResponse.getResponse().getValue() != null && questionResponse.getResponse().getValue().size()>0 && !"".equalsIgnoreCase(String.valueOf(questionResponse.getResponse().getValue().get(0))))) {
						for(int j=0;j<questionResponse.getResponse().getValue().size();j++) {
							responseData.add(questionResponse.getOptionMap().get(questionResponse.getResponse().getValue().get(j)));
						}
						jsonData.put("serviceQuestionId", questionResponse.getId());
						jsonData.put("serviceSubQuestionId", 0L);
						jsonData.put("selectedOption", responseData);
						jsonData.put("index", getIndex(responseData, addCaseSetServiceRequest.getLanguageId(), questionResponse.getId(), "parent"));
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
								depqJsonData.put("serviceSubQuestionId", depqJsonArray.getJSONObject(j).getLong("serviceSubQuestionId"));
								depqJsonData.put("selectedOption", depqResponseData);
								depqJsonData.put("index", getIndex(depqResponseData, addCaseSetServiceRequest.getLanguageId(), depqJsonArray.getJSONObject(j).getLong("serviceDepQuestionId"), "dependent"));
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
					
					if(depQuestionResponse.getResponse()!=null && depQuestionResponse.getResponse().getValue()!=null  &&
							"radio".equalsIgnoreCase(depQuestionResponse.getType()) || "checkbox".equalsIgnoreCase(depQuestionResponse.getType())
							|| "dropdown".equalsIgnoreCase(depQuestionResponse.getType())) {
						for(int j=0;j<depQuestionResponse.getResponse().getValue().size();j++) {
							responseData.add(depQuestionResponse.getOptionMap().get(depQuestionResponse.getResponse().getValue().get(j)));
						}
						jsonData.put("serviceDepQuestionId", depQuestionResponse.getId());
						jsonData.put("serviceSubQuestionId", serviceDependentQuestionsRepository.findById(depQuestionResponse.getId()).get().getSubQuestionId());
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

	private List<Integer> getIndex(List<String> key,Long languageId,Long questionId,String questionType) {
		List<Integer> indexList = new ArrayList<>();
		Integer index = 0;
		try {
			if("parent".equalsIgnoreCase(questionType)) {
				ServiceQuestions serviceQuestions = serviceQuestionsRepository.findByServiceQuestionIdAndLanguageId(questionId, languageId);
				if(serviceQuestions.getOptionMap() != null) {
					for(String keys : key) {
						index = 0;
						for(Map.Entry<String, String> entry : serviceQuestions.getOptionMap().entrySet()){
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
	public void addOperationalOverviewProgramData(AddCaseForServiceRequest addCaseForServiceRequest) {
		try {
			List<ServiceData> serviceDataList = new ArrayList<>();
			List<RegistrationInfo> userRegistrationInfoList = new ArrayList<>();
			List<ServiceQuestion> serviceQuestionDataList = new ArrayList<>();
			UserRegistrationInfo userRegistrationInfo = userRegistrationInfoRepository.findByCommunityIdAndUserId(
					addCaseForServiceRequest.getCommunityId(), addCaseForServiceRequest.getUserId());
			List<OverviewProgramDashboardData> overviewProgramDashboardDataList = overviewProgramDashboardDataRepository.findByCommunityId(
					addCaseForServiceRequest.getCommunityId());
			
			JSONArray dataArray = getServiceIdandQuestionIds(addCaseForServiceRequest);
			logger.info(dataArray);
			boolean condition = userRegistrationInfo != null && userRegistrationInfo.getRegistrationInfoList() != null && 
					userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo() != null && 
						userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo().size()>0;
			if (condition) {
 userRegistrationInfoList = userRegistrationInfo.getRegistrationInfoList().getRegistrationInfo();
for(RegistrationInfo registrationInfo : userRegistrationInfoList) {
			if(registrationInfo.getQuestionId() != null) {
				for(OverviewProgramDashboardData overviewProgramDashboardData : overviewProgramDashboardDataList) {
					if(Integer.valueOf(String.valueOf(overviewProgramDashboardData.getUserRegistrationQuestions().getQuestionId())).equals(registrationInfo.getQuestionId())) {
						if(overviewProgramDashboardData.getUserRegistrationQuestions().getOptionNameLanguageWise().equalsIgnoreCase(
								registrationInfo.getOptionMap().get(Integer.valueOf(registrationInfo.getResponse().get(0))))) {
							 serviceDataList = overviewProgramDashboardData.getServiceDataList();
								for(int x=0;x<serviceDataList.size();x++) {
									ServiceData serviceData = serviceDataList.get(x);
									if(serviceData.getId().equals(addCaseForServiceRequest.getServiceId())) {
										serviceData.setCount(serviceData.getCount()+1);
										serviceQuestionDataList = serviceData.getServiceQuestionDataList();
										for(int i=0;i<serviceQuestionDataList.size();i++) {
											if(dataArray != null && dataArray.size()>0) {
												for(int p=0;p<dataArray.size();p++) {
													JSONObject dataObject = dataArray.getJSONObject(p);
													if(serviceQuestionDataList.get(i).getId().equals(dataObject.getLong("serviceQuestionId"))) {
														serviceQuestionDataList.get(i).setCount(serviceQuestionDataList.get(i).getCount()+1);
														if(serviceQuestionDataList.get(i).getServiceDependentQuestionList() != null && serviceQuestionDataList.get(i).getServiceDependentQuestionList().size()>0) {
															for(int t=0;t<serviceQuestionDataList.get(i).getServiceDependentQuestionList().size();t++) {
																JSONArray subDepQuestionIdArray = dataObject.getJSONArray("serviceDependentQuestionId");
																for(int l=0;l<subDepQuestionIdArray.size();l++) {
																	if(serviceQuestionDataList.get(i).getServiceDependentQuestionList().get(t).getId().equals(Long.valueOf(String.valueOf(subDepQuestionIdArray.get(l))))) {
																		serviceQuestionDataList.get(i).getServiceDependentQuestionList().get(t).setCount(serviceQuestionDataList.get(i).getServiceDependentQuestionList().get(t).getCount()+1);
																		serviceQuestionDataList.get(i).getServiceDependentQuestionList().set(t, serviceQuestionDataList.get(i).getServiceDependentQuestionList().get(t));
																	}
																	
																}
															}
														}
														serviceQuestionDataList.set(i, serviceQuestionDataList.get(i));
													}
												}
											}
											
										}
									serviceDataList.set(x, serviceData);
								}
								
							}
						}
						overviewProgramDashboardData.setServiceDataList(serviceDataList);
						overviewProgramDashboardDataRepository.save(overviewProgramDashboardData);
					}
					
				}
			}
}
}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	private JSONArray getServiceIdandQuestionIds(AddCaseForServiceRequest addCaseForServiceRequest) {
		JSONObject jsonData = new JSONObject();
		JSONArray responseArray = new JSONArray();
		try {
			if(addCaseForServiceRequest.getServiceId() != null && addCaseForServiceRequest.getQuestionResponse() != null &&
					addCaseForServiceRequest.getQuestionResponse().size()>0) {
				for(QuestionResponse questionResponse : addCaseForServiceRequest.getQuestionResponse()) {
					jsonData = new JSONObject();
					jsonData.put("serviceQuestionId", questionResponse.getId());
					if(questionResponse.getDependentQuestionResponse() != null && questionResponse.getDependentQuestionResponse().size()>0) {
						jsonData.put("serviceDependentQuestionId", getDependentQuestionIds(questionResponse.getDependentQuestionResponse(),new JSONArray()));
					}
					responseArray.add(jsonData);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return responseArray;
		
	}
	
	private JSONArray getDependentQuestionIds(List<QuestionResponse> dependentQuestionResponse,JSONArray depQuestionIdArr) {
		try {
			if(dependentQuestionResponse != null && dependentQuestionResponse.size()>0) {
				for(QuestionResponse depQuestionResponse : dependentQuestionResponse) {
					depQuestionIdArr.add(depQuestionResponse.getId());
					if(depQuestionResponse.getDependentQuestionResponse() != null && 
							depQuestionResponse.getDependentQuestionResponse().size()>0) {
						depQuestionIdArr = getDependentQuestionIds(depQuestionResponse.getDependentQuestionResponse(),depQuestionIdArr);
					}
				}
			}
		}catch (Exception e) {
			e.printStackTrace();
		}
		return depQuestionIdArr;
	}

	
	@Async
	public void addCasesAggregatedData(CaseSetForService caseSetForService) {
		try {
			if(Objects.nonNull(caseSetForService.getCommunityId())) {
				List<CasesAggregatedData> casesAggregatedDataList = new ArrayList<>();
				DataAggregationForCasesRequest dataAggregationForCasesRequest = new DataAggregationForCasesRequest();
				dataAggregationForCasesRequest.setCommunityId(caseSetForService.getCommunityId());
				boolean condition = caseSetForService != null && caseSetForService.getQuestionResponse() != null && caseSetForService.getQuestionResponse().size()>0 && caseSetForService.getUserId() != null;
				if(condition) {
					List<CasesQuestions> casesQuestionsList = caseServiceAggeratedAsyncImpl.getCasesQuestionResponseList(dataAggregationForCasesRequest,caseSetForService.getQuestionResponse(),caseSetForService.getLanguageId());
					UserAggregatedData userAggregatedData = userAggregatedDataRepository.findByUserId(caseSetForService.getUserId());
					CasesAggregatedData casesAggregatedData = new CasesAggregatedData(SequenceGenerator.generateSequence(CasesAggregatedData.SEQUENCE_NAME),dataAggregationForCasesRequest.getCommunityId(),caseSetForService.getId(),caseSetForService.getServiceId(),userAggregatedData,caseSetForService.getLocationDetails(), casesQuestionsList,
							caseSetForService.getCaseStatus() != null ? caseSetForService.getCaseStatus() : null,caseSetForService.getNearmeCaseIdDetails() != null ? caseSetForService.getNearmeCaseIdDetails(): null,
							caseSetForService.getHealthWorkerId() != null ? caseSetForService.getHealthWorkerId() : null,
							caseSetForService.getHealthWorkerUsername() != null ? caseSetForService.getHealthWorkerUsername() : null,		
							caseSetForService.getCommunicationDetails() != null && caseSetForService.getCommunicationDetails().getChannel() != null ? caseSetForService.getCommunicationDetails().getChannel():"Mobile App",Boolean.TRUE,caseSetForService.getCreatedDate(), caseSetForService.getLastModifiedDate(),new Date(),new Date());
					casesAggregatedData.setProjectIds(caseSetForService.getProjectIds());
					casesAggregatedDataList.add(casesAggregatedData);	
				}
				casesAggregatedDataRepository.saveAll(casesAggregatedDataList);
			}	
		} catch (Exception e) {
			e.printStackTrace();
		}
		finally
		{
			Query userQuery = new Query(Criteria.where("communityId").is(caseSetForService.getCommunityId()))
					.addCriteria(Criteria.where("_id").is(caseSetForService.getUserId()))
					.addCriteria(Criteria.where("isActive").is(true));
			User user = mongoTemplate.findOne(userQuery,User.class);
			Update update = new Update();
try {
	if(user.getLocationDetails()!=null && null !=user.getLocationDetails().getProvince()) {
						update.set("userRegLocationDetails",user.getLocationDetails());
						Query caseUpdateQuery = new Query(Criteria.where("communityId").is(caseSetForService.getCommunityId()))
								.addCriteria(Criteria.where("_id").is(caseSetForService.getId()))
								.addCriteria(Criteria.where("isActive").is(true));
						mongoTemplate.updateMulti(caseUpdateQuery,update,CaseSetForService.class);
			
						mongoTemplate.updateMulti(caseUpdateQuery,update,CasesAggregatedData.class); 
	}
}
catch(Exception ex)
{
	logger.error("Exception User Id {}",caseSetForService.getUserId());
}
						
			
		}
		
	}
	
	@Async
	public void updateIndicatorQuestionMapping(Long indicatorId, boolean isActive) {
		try {
			List<IndicatorQuestionLinking> updateIndicatorQuestionLinking = new LinkedList<>();
			List<IndicatorQuestionLinking> indicatorQuestionLinking = indicatorQuestionLinkingRepository.findAll();
			for(IndicatorQuestionLinking indQuesLink : indicatorQuestionLinking) {
				if(indQuesLink != null && indQuesLink.getIndicatorQuestionMapping() != null) {
					for(IndicatorQuestionMapping indicatorQuestionMapping : indQuesLink.getIndicatorQuestionMapping()) {
						if(indicatorQuestionMapping.getIndicatorId().equals(indicatorId)) {
							indicatorQuestionMapping.setIsActive(isActive);
						}
					}
				}
				updateIndicatorQuestionLinking.add(indQuesLink);
			}
			indicatorQuestionLinkingRepository.saveAll(updateIndicatorQuestionLinking);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	@Async
	public void uploadExcelDataAsync(String communityId, Long languageId, Long serviceId, UserDTO userDTO,
	                                 GetRegistrationQuestionsRequest request, GetSurveySectionQuestionsBySectionIdRequest surveyRequest,
	                                 AddApplicantRequest addApplicantRequest, RegistrationInfo registrationInfo,
	                                 LinkedList<RegistrationInfo> regInfoList, List<List<QuestionResponse>> surveysList,
	                                 List<RegistrationInfoList> registrationList, List<QuestionResponse> questionResponseList,
	                                 LinkedList<CaseStatus> caseStatusList, QuestionResponse quesResp, List<QuestionResponse> depQuesList,
	                                 JsonNode data, String name, String dataSourceId) {
	    
	    logger.info("Inside uploadExcelDataAsync method");
	    StopWatch stopWatch = new StopWatch();
	    stopWatch.start();
	    
	    // Process in batches to reduce memory consumption
	    final int BATCH_SIZE = 100; // Configurable batch size
	    final int MAX_ROWS = 5000; // Enforce row limit
	    
	    try {
	        // Pre-load master data once
	        List<MasterCaseStatus> masterCaseStatusList = masterCaseStatusRepository.findAll();
	        CacheableQuestionData questionCache = preloadQuestionData(communityId, languageId, serviceId, userDTO, request, surveyRequest);
	        
	        // Process Excel data in streaming fashion
	        processExcelDataInBatches(data, questionCache, masterCaseStatusList, communityId, languageId, 
	                                serviceId, userDTO, addApplicantRequest, dataSourceId, name, 
	                                BATCH_SIZE, MAX_ROWS);
	        
	    } catch (Exception e) {
	        logger.error("Error in uploadExcelDataAsync", e);
	        throw new RuntimeException("Excel upload processing failed", e);
	    } finally {
	        stopWatch.stop();
	        logger.info("Upload Time taken " + stopWatch.getTotalTimeMillis());
	    }
	}

	// Cache question data to avoid repeated database calls
	private static class CacheableQuestionData {
	    private final List<GetRegistrationQuestionsResponse> regQuesList;
	    private final List<GetQuestionsByServiceResponse> serviceQuesList;
	    private final Long profileQuestionId;
	    private final Map<String, ServiceQuestions> serviceQuestionMap;
	    
	    // Constructor and getters
	    public CacheableQuestionData(List<GetRegistrationQuestionsResponse> regQuesList,
	                                List<GetQuestionsByServiceResponse> serviceQuesList,
	                                Long profileQuestionId,
	                                Map<String, ServiceQuestions> serviceQuestionMap) {
	        this.regQuesList = regQuesList;
	        this.serviceQuesList = serviceQuesList;
	        this.profileQuestionId = profileQuestionId;
	        this.serviceQuestionMap = serviceQuestionMap;
	    }
	    
	    // Getters
	    public List<GetRegistrationQuestionsResponse> getRegQuesList() { return regQuesList; }
	    public List<GetQuestionsByServiceResponse> getServiceQuesList() { return serviceQuesList; }
	    public Long getProfileQuestionId() { return profileQuestionId; }
	    public Map<String, ServiceQuestions> getServiceQuestionMap() { return serviceQuestionMap; }
	}

	private CacheableQuestionData preloadQuestionData(String communityId, Long languageId, Long serviceId, 
	                                                 UserDTO userDTO, GetRegistrationQuestionsRequest request,
	                                                 GetSurveySectionQuestionsBySectionIdRequest surveyRequest) {
	    
	    // Load registration questions once
	    List<GetRegistrationQuestionsResponse> regQuesList = registrationServiceImpl.getRegistrationQuestionsForDashboard(request, userDTO);
	    
	    // Load service questions once
	    GetQuestionsByServiceRequest getQuestionsByServiceRequest = new GetQuestionsByServiceRequest();
	    getQuestionsByServiceRequest.setCommunityId(communityId);
	    getQuestionsByServiceRequest.setLanguageId(languageId);
	    getQuestionsByServiceRequest.setServiceId(serviceId);
	    List<GetQuestionsByServiceResponse> serviceQuesList = getInvolvedServiceImpl.getQuestionsByServiceIdForDashboard(getQuestionsByServiceRequest, userDTO);
	    
	    // Pre-cache service questions for faster lookup
	    Map<String, ServiceQuestions> serviceQuestionMap = new HashMap<>();
	    // Populate the map with service questions for O(1) lookup
	    
	    Long profileQuestionId = checkProfileQuestion(communityId, "Profile", true, languageId);
	    
	    return new CacheableQuestionData(regQuesList, serviceQuesList, profileQuestionId, serviceQuestionMap);
	}
	
	private Long checkProfileQuestion(String communityId, String commonIdentifier, Boolean isActive, long languageId) {

		Long questionId = 0L;

		try {

			RegistrationQuestions regQuestion = regQuestionRepo
					.findByCommunityIdAndCommonIdentifierAndIsActiveAndLanguageId(communityId, commonIdentifier,
							isActive, languageId);

			if (regQuestion != null) {

				questionId = regQuestion.getQuestionId();

			}

		} catch (Exception e) {
			e.printStackTrace();

		}
		return questionId;
	}

	private void processExcelDataInBatches(JsonNode data, CacheableQuestionData questionCache,
	        List<MasterCaseStatus> masterCaseStatusList,
	        String communityId, Long languageId, Long serviceId,
	        UserDTO userDTO, AddApplicantRequest addApplicantRequest,
	        String dataSourceId, String name, int batchSize, int maxRows) {

	    Iterator<Map.Entry<String, JsonNode>> fields = data.fields();
	    Map<Integer, ExcelErrorDetails> globalErrorMap = new HashMap<>();
	    int globalRowNumber = 0; // Global row counter
	    long totalSuccessCount = 0;

	    while (fields.hasNext()) {
	        Map.Entry<String, JsonNode> field = fields.next();
	        JsonNode array = field.getValue();

	        List<JsonNode> batch = new ArrayList<>();

	        for (JsonNode jsonNode : array) {
	            globalRowNumber++; // Increment global counter
	            
	            if (globalRowNumber > maxRows) {
	                logger.warn("Exceeded maximum row limit of {}, stopping processing", maxRows);
	                break;
	            }

	            batch.add(jsonNode);

	            if (batch.size() >= batchSize) {
	                int batchStartRow = globalRowNumber - batchSize + 1;
	                BatchProcessResult result = processBatch(batch, questionCache, masterCaseStatusList,
	                        communityId, languageId, serviceId, userDTO,
	                        addApplicantRequest, dataSourceId, batchStartRow);

	                // Use unique keys for errors
	                mergeErrorMaps(globalErrorMap, result.getErrorMap(), batchStartRow);
	                totalSuccessCount += result.getSuccessCount();
	                
	                batch.clear();
	            }
	        }

	        // Process remaining batch
	        if (!batch.isEmpty()) {
	            int batchStartRow = globalRowNumber - batch.size() + 1;
	            BatchProcessResult result = processBatch(batch, questionCache, masterCaseStatusList,
	                    communityId, languageId, serviceId, userDTO,
	                    addApplicantRequest, dataSourceId, batchStartRow);
	            
	            mergeErrorMaps(globalErrorMap, result.getErrorMap(), batchStartRow);
	            totalSuccessCount += result.getSuccessCount();
	        }
	    }

	    sendCompletionEmail(name, totalSuccessCount, globalErrorMap, communityId, languageId);
	}

	private void mergeErrorMaps(Map<Integer, ExcelErrorDetails> globalMap, 
	                           Map<Integer, ExcelErrorDetails> batchMap, 
	                           int rowOffset) {
	    for (Map.Entry<Integer, ExcelErrorDetails> entry : batchMap.entrySet()) {
	        int globalKey = entry.getKey() + rowOffset - 1; // Adjust for global positioning
	        globalMap.put(globalKey, entry.getValue());
	    }
	}
	
	//working old
//	private void processExcelDataInBatches(JsonNode data, CacheableQuestionData questionCache, 
//	                                     List<MasterCaseStatus> masterCaseStatusList,
//	                                     String communityId, Long languageId, Long serviceId, 
//	                                     UserDTO userDTO, AddApplicantRequest addApplicantRequest,
//	                                     String dataSourceId, String name, int batchSize, int maxRows) {
//	    
//	    Iterator<Map.Entry<String, JsonNode>> fields = data.fields();
//	    Map<Integer, ExcelErrorDetails> globalErrorMap = new HashMap<>();
//	    int globalKeyCounter = 0;
//	    long totalSuccessCount = 0;
//	    
//	    while (fields.hasNext()) {
//	        Map.Entry<String, JsonNode> field = fields.next();
//	        JsonNode array = field.getValue();
//	        
//	        // Process rows in batches
//	        List<JsonNode> batch = new ArrayList<>();
//	        int rowNumber = 0;
//	        
//	        for (JsonNode jsonNode : array) {
//	            rowNumber++;
//	            if (rowNumber > maxRows) {
//	                logger.warn("Exceeded maximum row limit of {}, stopping processing", maxRows);
//	                break;
//	            }
//	            
//	            batch.add(jsonNode);
//	            
//	            // Process batch when it reaches the batch size
//	            if (batch.size() >= batchSize) {
//	                BatchProcessResult result = processBatch(batch, questionCache, masterCaseStatusList, 
//	                                                       communityId, languageId, serviceId, userDTO, 
//	                                                       addApplicantRequest, dataSourceId, 
//	                                                       rowNumber - batchSize + 1);
//	                
//	                // Merge results
//	                globalErrorMap.putAll(result.getErrorMap());
//	                totalSuccessCount += result.getSuccessCount();
//	                
//	                // Clear batch to free memory
//	                batch.clear();
//	                
//	                // Force garbage collection periodically
//	                if (totalSuccessCount % (batchSize * 5) == 0) {
//	                    System.gc();
//	                }
//	            }
//	        }
//	        
//	        // Process remaining items in the last batch
//	        if (!batch.isEmpty()) {
//	            BatchProcessResult result = processBatch(batch, questionCache, masterCaseStatusList, 
//	                                                   communityId, languageId, serviceId, userDTO, 
//	                                                   addApplicantRequest, dataSourceId, 
//	                                                   rowNumber - batch.size() + 1);
//	            globalErrorMap.putAll(result.getErrorMap());
//	            totalSuccessCount += result.getSuccessCount();
//	        }
//	    }
//	    
//	    // Send final email with results
//	    sendCompletionEmail(name, totalSuccessCount, globalErrorMap, communityId, languageId);
//	}

	private static class BatchProcessResult {
	    private final Map<Integer, ExcelErrorDetails> errorMap;
	    private final long successCount;
	    
	    public BatchProcessResult(Map<Integer, ExcelErrorDetails> errorMap, long successCount) {
	        this.errorMap = errorMap;
	        this.successCount = successCount;
	    }
	    
	    public Map<Integer, ExcelErrorDetails> getErrorMap() { return errorMap; }
	    public long getSuccessCount() { return successCount; }
	}

	private BatchProcessResult processBatch(List<JsonNode> batch, CacheableQuestionData questionCache,
	                                       List<MasterCaseStatus> masterCaseStatusList,
	                                       String communityId, Long languageId, Long serviceId,
	                                       UserDTO userDTO, AddApplicantRequest addApplicantRequest,
	                                       String dataSourceId, int startingRowNumber) {
	    
	    Map<Integer, ExcelErrorDetails> batchErrorMap = new HashMap<>();
	    int keyCounter = 0;
	    long successCount = 0;
	    
	    // Process each row in the batch
	    for (int i = 0; i < batch.size(); i++) {
	        JsonNode jsonNode = batch.get(i);
	        int currentRow = startingRowNumber + i;
	        
	        try {
	            // Create lightweight objects for each row
	            RowProcessingResult rowResult = processRow(jsonNode, questionCache, masterCaseStatusList, 
	                                                     communityId, languageId, serviceId, 
	                                                     currentRow, keyCounter);
	            
	            if (rowResult.hasErrors()) {
	                batchErrorMap.putAll(rowResult.getErrors());
	                keyCounter += rowResult.getErrors().size();
	            } else {
	                // Process successful row
	                processSuccessfulRow(rowResult, userDTO, addApplicantRequest, dataSourceId, 
	                                   communityId, languageId, serviceId);
	                successCount++;
	            }
	            
	        } catch (Exception e) {
	            logger.error("Error processing row {}: {}", currentRow, e.getMessage());
	            batchErrorMap.put(keyCounter++, new ExcelErrorDetails("Row " + currentRow, currentRow, 
	                            "Processing error: " + e.getMessage()));
	        }
	    }
	    
	    return new BatchProcessResult(batchErrorMap, successCount);
	}

	private RowProcessingResult processRow(JsonNode jsonNode, CacheableQuestionData questionCache,
	                                      List<MasterCaseStatus> masterCaseStatusList,
	                                      String communityId, Long languageId, Long serviceId,
	                                      int rowNumber, int startingKeyCounter) {
	    
	    // Create lightweight row data structures
	    Map<Integer, ExcelErrorDetails> rowErrors = new HashMap<>();
	    int keyCounter = startingKeyCounter;
	    
	    // Process date once
	    Date formattedDateAsDate = parseCreatedDate(jsonNode);
	    
	    // Create minimal data structures for this row only
	    RegistrationInfoList regInfoListObj = createRegistrationInfoForRow(jsonNode, questionCache.getRegQuesList(), 
	                                                                       rowErrors, keyCounter, rowNumber);
	    List<QuestionResponse> questionResponses = createQuestionResponsesForRow(jsonNode, questionCache.getServiceQuesList(),
	                                                                            rowErrors, keyCounter, rowNumber);
	    CaseStatus caseStatus = createCaseStatusForRow(masterCaseStatusList, formattedDateAsDate);
	    
	    // Set created date
	    regInfoListObj.setCreatedDate(formattedDateAsDate);
	    regInfoListObj.setLanguageId(languageId);
	    
	    return new RowProcessingResult(regInfoListObj, questionResponses, caseStatus, rowErrors);
	}

	private static class RowProcessingResult {
	    private final RegistrationInfoList registrationInfo;
	    private final List<QuestionResponse> questionResponses;
	    private final CaseStatus caseStatus;
	    private final Map<Integer, ExcelErrorDetails> errors;
	    
	    public RowProcessingResult(RegistrationInfoList registrationInfo, List<QuestionResponse> questionResponses,
	                              CaseStatus caseStatus, Map<Integer, ExcelErrorDetails> errors) {
	        this.registrationInfo = registrationInfo;
	        this.questionResponses = questionResponses;
	        this.caseStatus = caseStatus;
	        this.errors = errors;
	    }
	    
	    public boolean hasErrors() { return !errors.isEmpty(); }
	    
	    // Getters
	    public RegistrationInfoList getRegistrationInfo() { return registrationInfo; }
	    public List<QuestionResponse> getQuestionResponses() { return questionResponses; }
	    public CaseStatus getCaseStatus() { return caseStatus; }
	    public Map<Integer, ExcelErrorDetails> getErrors() { return errors; }
	}

	private Date parseCreatedDate(JsonNode jsonNode) {
	    if (!jsonNode.has("Created date")) {
	        return new Date();
	    }
	    
	    String dateStr = jsonNode.get("Created date").textValue();
	    if (StringUtils.isEmpty(dateStr)) {
	        return new Date();
	    }
	    
	    try {
	        SimpleDateFormat inputFormat = dateStr.length() == 10 
	            ? new SimpleDateFormat("yyyy-MM-dd")
	            : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	        return inputFormat.parse(dateStr);
	    } catch (ParseException e) {
	        logger.warn("Failed to parse Created date: {}, using current date", dateStr);
	        return new Date();
	    }
	}

	// Additional optimized helper methods...
	private RegistrationInfoList createRegistrationInfoForRow(JsonNode jsonNode, 
	                                                         List<GetRegistrationQuestionsResponse> regQuesList,
	                                                         Map<Integer, ExcelErrorDetails> errors,
	                                                         int keyCounter, int rowNumber) {
	    RegistrationInfoList result = new RegistrationInfoList();
	    List<RegistrationInfo> regInfos = new ArrayList<>();
	    
	    // Process only fields that exist in the JSON node
	    Map<String, JsonNode> fieldMap = new HashMap<>();
	    Iterator<Map.Entry<String, JsonNode>> fields = jsonNode.fields();
	    fields.forEachRemaining(entry -> fieldMap.put(entry.getKey().trim(), entry.getValue()));
	    
	    // Extract UUID if present
	    if (fieldMap.containsKey("_uuid")) {
	        result.setUuid(fieldMap.get("_uuid").asText().trim());
	    }
	    
	    // Process main registration questions
	    for (GetRegistrationQuestionsResponse regQues : regQuesList) {
	        for (RegistrationQuestionResponse quesRespo : regQues.getQuestionList()) {
	            String questionName = quesRespo.getQuestion().trim();
	            
	            if (fieldMap.containsKey(questionName)) {
	                JsonNode value = fieldMap.get(questionName);
	                RegistrationInfo regInfo = createRegistrationInfoFromQuestion(quesRespo, value, 
	                                                                             errors, keyCounter, rowNumber);
	                
	                // Process dependent questions and capture their responses
	                if (regInfo.getDependentQuestionsList() != null && !regInfo.getDependentQuestionsList().isEmpty()) {
	                    processDependentQuestionResponses(regInfo.getDependentQuestionsList(), fieldMap, 
	                                                    errors, keyCounter, rowNumber);
	                }
	                
	                regInfos.add(regInfo);
	            }
	        }
	    }
	    
	    result.setRegistrationInfo(regInfos);
	    return result;
	}

	// New method to process dependent question responses
	private void processDependentQuestionResponses(List<RegistrationInfo> dependentQuestions, 
	                                              Map<String, JsonNode> fieldMap,
	                                              Map<Integer, ExcelErrorDetails> errors,
	                                              int keyCounter, int rowNumber) {
	    
	    for (RegistrationInfo depQuestion : dependentQuestions) {
	        String depQuestionName = depQuestion.getName() != null ? depQuestion.getName().trim() : "";
	        String depQuestionText = depQuestion.getQuestionName() != null ? depQuestion.getQuestionName().trim() : "";
	        
	        // Try to find matching field using both name and questionName
	        JsonNode depValue = null;
	        String matchedFieldName = null;
	        
	        // First try exact match with question name
	        if (fieldMap.containsKey(depQuestionName) && !StringUtils.isEmpty(depQuestionName)) {
	            depValue = fieldMap.get(depQuestionName);
	            matchedFieldName = depQuestionName;
	        } 
	        // Then try with question text
	        else if (fieldMap.containsKey(depQuestionText) && !StringUtils.isEmpty(depQuestionText)) {
	            depValue = fieldMap.get(depQuestionText);
	            matchedFieldName = depQuestionText;
	        }
	        // Try partial matching for common patterns
	        else {
	            for (Map.Entry<String, JsonNode> field : fieldMap.entrySet()) {
	                String fieldKey = field.getKey().trim();
	                // Check for partial matches or common variations
	                if ((!StringUtils.isEmpty(depQuestionName) && fieldKey.toLowerCase().contains(depQuestionName.toLowerCase())) ||
	                    (!StringUtils.isEmpty(depQuestionText) && fieldKey.toLowerCase().contains(depQuestionText.toLowerCase())) ||
	                    (depQuestionName.toLowerCase().contains(fieldKey.toLowerCase()) && fieldKey.length() > 3)) {
	                    depValue = field.getValue();
	                    matchedFieldName = fieldKey;
	                    break;
	                }
	            }
	        }
	        
	        if (depValue != null && matchedFieldName != null) {
	            String depValueText = depValue.asText().trim();
	            
	            if (!StringUtils.isEmpty(depValueText)) {
	                List<String> depResponses = new ArrayList<>();
	                boolean responseProcessed = false;
	                Integer selectedOptionKey = null;
	                
	                if (depQuestion.getOptionMap() != null && !depQuestion.getOptionMap().isEmpty()) {
	                    // Handle dropdown/radio dependent questions
	                    for (Map.Entry<Integer, String> option : depQuestion.getOptionMap().entrySet()) {
	                        if (depValueText.equalsIgnoreCase(option.getValue().trim())) {
	                            depResponses.add(String.valueOf(option.getKey()));
	                            selectedOptionKey = option.getKey();
	                            responseProcessed = true;
	                            break;
	                        }
	                    }
	                    
	                    // If no exact match found but it's a mandatory field, add validation error
	                    if (!responseProcessed && depQuestion.getIsMandatory()) {
	                        if (!"text".equalsIgnoreCase(depQuestion.getQuestionType()) && 
	                            !"freetext".equalsIgnoreCase(depQuestion.getQuestionType())) {
	                            errors.put(keyCounter++, new ExcelErrorDetails(matchedFieldName, rowNumber,
	                                    matchedFieldName + " value '" + depValueText + "' should match with available options."));
	                        }
	                    }
	                } 
	                
	                if (!responseProcessed) {
	                    // Handle text/freetext dependent questions or fallback for unmatched options
	                    depResponses.add(depValueText);
	                    responseProcessed = true;
	                }
	                
	                // Set the response for dependent question
	                if (responseProcessed && !depResponses.isEmpty()) {
	                    depQuestion.setResponse(depResponses);
	                }
	                
	                // Process nested dependent questions based on current selection
	                if (depQuestion.getDependentQuestionsList() != null && !depQuestion.getDependentQuestionsList().isEmpty()) {
	                    // Filter nested dependent questions based on current selection
	                    List<RegistrationInfo> filteredNestedDependents = filterDependentQuestions(
	                        depQuestion.getDependentQuestionsList(), selectedOptionKey);
	                    
	                    // Update the dependent question list with filtered results
	                    depQuestion.setDependentQuestionsList(filteredNestedDependents);
	                    
	                    // Recursively process the filtered nested dependent questions
	                    processDependentQuestionResponses(filteredNestedDependents, fieldMap, errors, keyCounter, rowNumber);
	                }
	            } else {
	                // Handle empty dependent question validation
	                if (depQuestion.getIsMandatory()) {
	                    errors.put(keyCounter++, new ExcelErrorDetails(matchedFieldName, rowNumber,
	                            matchedFieldName + " is mandatory to fill."));
	                }
	            }
	        } else {
	            // No matching field found for this dependent question
	            if (depQuestion.getIsMandatory()) {
	                String questionRef = !StringUtils.isEmpty(depQuestionName) ? depQuestionName : depQuestionText;
	                if (!StringUtils.isEmpty(questionRef)) {
	                    errors.put(keyCounter++, new ExcelErrorDetails(questionRef, rowNumber,
	                            "Missing required field: " + questionRef));
	                }
	            }
	        }
	        
	        // Process nested dependent questions even if no response was found (for structure)
	        if (depQuestion.getDependentQuestionsList() != null && !depQuestion.getDependentQuestionsList().isEmpty()) {
	            // Filter out duplicates and irrelevant nested dependencies
	            List<RegistrationInfo> filteredNestedDependents = filterDependentQuestions(
	                depQuestion.getDependentQuestionsList(), null);
	            
	            // Update the dependent question list with filtered results
	            depQuestion.setDependentQuestionsList(filteredNestedDependents);
	            
	            // Recursively process nested dependent questions
	            processDependentQuestionResponses(filteredNestedDependents, fieldMap, errors, keyCounter, rowNumber);
	        }
	    }
	}

	// New helper method to filter dependent questions and remove duplicates
	private List<RegistrationInfo> filterDependentQuestions(List<RegistrationInfo> dependentQuestions, Integer selectedOptionKey) {
	    List<RegistrationInfo> filteredList = new ArrayList<>();
	    Set<String> seenQuestions = new HashSet<>();
	    
	    for (RegistrationInfo depQuestion : dependentQuestions) {
	        // Create unique key for deduplication
	        String uniqueKey = depQuestion.getQuestionId() + "_" + 
	                          (depQuestion.getName() != null ? depQuestion.getName() : "") + "_" +
	                          (depQuestion.getQuestionType() != null ? depQuestion.getQuestionType() : "");
	        
	        // Skip if we've already seen this exact question
	        if (seenQuestions.contains(uniqueKey)) {
	            continue;
	        }
	        
	        boolean shouldInclude = false;
	        
	        // Check if this dependent question should be included based on parent selection
	        if (selectedOptionKey != null) {
	            if (depQuestion.getSelectedOption() != null && !depQuestion.getSelectedOption().isEmpty()) {
	                // Include if parent's selected option matches dependent's constraint
	                shouldInclude = depQuestion.getSelectedOption().contains(selectedOptionKey);
	            } else {
	                // No constraints means it's always applicable when parent has selection
	                shouldInclude = true;
	            }
	        } else {
	            // No parent selection, include if no constraints or if it's unconditional
	            shouldInclude = (depQuestion.getSelectedOption() == null || depQuestion.getSelectedOption().isEmpty());
	        }
	        
	        if (shouldInclude) {
	            filteredList.add(depQuestion);
	            seenQuestions.add(uniqueKey);
	        }
	    }
	    
	    return filteredList;
	}

	private RegistrationInfo createRegistrationInfoFromQuestion(RegistrationQuestionResponse quesRespo, 
	                                                           JsonNode value,
	                                                           Map<Integer, ExcelErrorDetails> errors,
	                                                           int keyCounter, int rowNumber) {
	    RegistrationInfo regInfo = new RegistrationInfo();
	    regInfo.setQuestionId((int)(long)quesRespo.getQuestionId());
	    regInfo.setQuestionName(quesRespo.getQuestion());
	    regInfo.setName(quesRespo.getName());
	    regInfo.setQuestionType(quesRespo.getType());
	    regInfo.setOptionMap(quesRespo.getOptionMap());
	    regInfo.setQuestionCategory(quesRespo.getQuestionCategory());
	    regInfo.setIsMandatory(quesRespo.getIsMandatory());
	    
	    // Process response
	    List<String> responses = new ArrayList<>();
	    String valueText = value.asText().trim();
	    Integer selectedOptionKey = null;
	    
	    if (!StringUtils.isEmpty(valueText)) {
	        if (quesRespo.getOptionMap() != null && !quesRespo.getOptionMap().isEmpty()) {
	            // Find matching option
	            boolean optionFound = false;
	            for (Map.Entry<Integer, String> option : quesRespo.getOptionMap().entrySet()) {
	                if (valueText.equalsIgnoreCase(option.getValue().trim())) {
	                    responses.add(String.valueOf(option.getKey()));
	                    selectedOptionKey = option.getKey();
	                    optionFound = true;
	                    break;
	                }
	            }
	            
	            // Validation for mandatory fields
	            if (!optionFound && quesRespo.getIsMandatory()) {
	                if (!"text".equalsIgnoreCase(quesRespo.getType())) {
	                    errors.put(keyCounter, new ExcelErrorDetails(quesRespo.getQuestion(), rowNumber,
	                            quesRespo.getQuestion() + " should match with available options."));
	                }
	            }
	        } else {
	            // Text field
	            responses.add(valueText);
	        }
	    } else {
	        // Empty value validation
	        if (quesRespo.getIsMandatory()) {
	            errors.put(keyCounter, new ExcelErrorDetails(quesRespo.getQuestion(), rowNumber,
	                    quesRespo.getQuestion() + " is mandatory to fill."));
	        }
	    }
	    
	    regInfo.setResponse(responses);
	    
	    // Handle dependent questions - Include ALL relevant ones based on parent response
	    if (quesRespo.getDependentQuestionsList() != null && !quesRespo.getDependentQuestionsList().isEmpty()) {
	        List<RegistrationInfo> dependentInfoList = new ArrayList<>();
	        
	        // Convert dependent question responses to RegistrationInfo objects
	        for (RegistrationDependentQuestionsResponse depRegQues : quesRespo.getDependentQuestionsList()) {
	            if (depRegQues.getIsActive()) {
	                RegistrationInfo depRegInfo = new RegistrationInfo();
	                UserRegistrationQuestionsUtil.registrationDepQuesStructure(depRegQues, depRegInfo);
	                dependentInfoList.add(depRegInfo);
	            }
	        }
	        
	        // Filter the dependent questions based on parent selection
	        List<RegistrationInfo> filteredDepQuestions = filterDependentQuestions(dependentInfoList, selectedOptionKey);
	        regInfo.setDependentQuestionsList(filteredDepQuestions);
	    }
	    
	    return regInfo;
	}

	private List<QuestionResponse> createQuestionResponsesForRow(JsonNode jsonNode, 
	                                                            List<GetQuestionsByServiceResponse> serviceQuesList,
	                                                            Map<Integer, ExcelErrorDetails> errors,
	                                                            int keyCounter, int rowNumber) {
	    List<QuestionResponse> questionResponses = new ArrayList<>();
	    
	    // Create field map for efficient lookup
	    Map<String, JsonNode> fieldMap = new HashMap<>();
	    Iterator<Map.Entry<String, JsonNode>> fields = jsonNode.fields();
	    fields.forEachRemaining(entry -> fieldMap.put(entry.getKey(), entry.getValue()));
	    
	    for (GetQuestionsByServiceResponse serviceList : serviceQuesList) {
	        for (ServiceQuestionnaireResponse service : serviceList.getQuestionnaire()) {
	            if (service.getIsActive()) {
	                String questionText = service.getQuestion();
	                
	                if (fieldMap.containsKey(questionText)) {
	                    QuestionResponse quesResp = new QuestionResponse();
	                    quesResp.setId(service.getId());
	                    quesResp.setQuestion(service.getQuestion());
	                    quesResp.setDescription(service.getDescription());
	                    quesResp.setType(service.getType());
	                    quesResp.setTitle(service.getTitle());
	                    quesResp.setOptionMap(service.getOptionMap());
	                    quesResp.setIsMandatory(service.getIsMandatory());
	                    
	                    // Process response
	                    Response response = new Response();
	                    JSONArray valueArray = new JSONArray();
	                    String valueText = fieldMap.get(questionText).asText().trim();
	                    
	                    if (!StringUtils.isEmpty(valueText)) {
	                        if (service.getOptionMap() != null && !service.getOptionMap().isEmpty()) {
	                            boolean optionFound = false;
	                            for (Map.Entry<String, String> option : service.getOptionMap().entrySet()) {
	                                if (valueText.equalsIgnoreCase(option.getValue().trim())) {
	                                    valueArray.add(option.getKey());
	                                    optionFound = true;
	                                    break;
	                                }
	                            }
	                            
	                            if (!optionFound && service.getIsMandatory()) {
	                                errors.put(keyCounter++, new ExcelErrorDetails(questionText, rowNumber,
	                                        questionText + " should match with available options."));
	                            }
	                        } else {
	                            valueArray.add(valueText);
	                        }
	                    } else {
	                        if (service.getIsMandatory()) {
	                            errors.put(keyCounter++, new ExcelErrorDetails(questionText, rowNumber,
	                                    questionText + " is mandatory to fill."));
	                        }
	                    }
	                    
	                    response.setValue(valueArray);
	                    quesResp.setResponse(response);
	                    
	                    // Handle dependent questions
	                    List<QuestionResponse> depQuesList = new ArrayList<>();
	                    if (service.getDependentQuestionsList() != null && !service.getDependentQuestionsList().isEmpty()) {
	                        for (DependentQuestionsResponse depQues : service.getDependentQuestionsList()) {
	                            if (depQues.getIsActive()) {
	                                QuestionResponse depQuesResp = new QuestionResponse();
	                                questionProcessingUtil.serviceDepQuesCreation(depQuesResp, depQues);
	                                depQuesList.add(depQuesResp);
	                            }
	                        }
	                    }
	                    quesResp.setDependentQuestionResponse(depQuesList);
	                    
	                    questionResponses.add(quesResp);
	                }
	            }
	        }
	    }
	    
	    return questionResponses;
	}

	private CaseStatus createCaseStatusForRow(List<MasterCaseStatus> masterCaseStatusList, Date createdDate) {
	    CaseStatus caseStatus = new CaseStatus();
	    
	    // Find "Open" status
	    for (MasterCaseStatus status : masterCaseStatusList) {
	        if ("Open".equalsIgnoreCase(status.getStatus())) {
	            caseStatus.setId(status.getId().intValue());
	            caseStatus.setStatus(status.getStatus());
	            caseStatus.setCreatedDate(createdDate != null ? createdDate : new Date());
	            break;
	        }
	    }
	    
	    return caseStatus;
	}

	private AddCaseForServiceRequest createMinimalCaseRequest(Long userId,
	                                                         RegistrationInfoList registrationInfo,
	                                                         List<QuestionResponse> questionResponses,
	                                                         CaseStatus caseStatus,
	                                                         String communityId, Long languageId, Long serviceId,
	                                                         String dataSourceId) {
	    AddCaseForServiceRequest request = new AddCaseForServiceRequest();
	    
	    // Set user details
	    UserDetails userDetails = new UserDetails();
	    userDetails.setSerialNumber(registrationInfo.getUuid());
	    request.setUserDetails(userDetails);
	    
	    request.setUserId(userId);
	    request.setCommunityId(communityId);
	    request.setLanguageId(languageId);
	    request.setServiceId(serviceId);
	    request.setQuestionResponse(questionResponses);
	    request.setCaseStatus(caseStatus);
	    request.setDataSourceId(dataSourceId);
	    request.setReqCreatedDate(registrationInfo.getCreatedDate());
	    request.setReqLastModifiedDate(registrationInfo.getCreatedDate());
	    
	    // Set communication details
	    CommunicationDetails communicationDetails = new CommunicationDetails();
	    communicationDetails.setChannel("Default"); // Or get from master source
	    request.setCommunicationDetails(communicationDetails);
	    
	    return request;
	}

	private void updateSourceMapping(String communityId, Long serviceId, String dataSourceId) {
	    try {
	        // Get master source info
	        MasterSourceDTO masterSource = masterSourceService.getMasterSourceById(dataSourceId);
	        if (masterSource == null) {
	            masterSource = masterSourceService.getMasterSourceByName("Default");
	        }
	        
	        if (masterSource != null) {
	            JSONObject jsonObject = new JSONObject();
	            jsonObject.put("id", serviceId);
	            jsonObject.put("datasource", masterSource.getDataSource());
	            jsonObject.put("total", 1);
	            
	            MasterSourceMappingDTO masterSourceMapping = new MasterSourceMappingDTO();
	            masterSourceMapping.setCommunityId(communityId);
	            masterSourceMapping.setType("Service");
	            masterSourceMapping.setService(Collections.singletonList(jsonObject));
	            
	            masterSourceMappingService.addMasterSourceMapping(masterSourceMapping);
	        }
	    } catch (Exception e) {
	        logger.error("Failed to update source mapping", e);
	        // Don't throw exception, just log the error
	    }
	}

	private void processSuccessfulRow(RowProcessingResult rowResult, UserDTO userDTO, 
	                                 AddApplicantRequest addApplicantRequest, String dataSourceId,
	                                 String communityId, Long languageId, Long serviceId) {
	    
	    try {
	        // Create applicant
	        AddApplicantRequest request = createMinimalApplicantRequest(addApplicantRequest, 
	                                                                   rowResult.getRegistrationInfo(), 
	                                                                   dataSourceId);
	        AddApplicantResponse response = userServiceImpl.addApplicant(request, userDTO);
	        
	        // Create case
	        AddCaseForServiceRequest caseRequest = createMinimalCaseRequest(response.getUserId(),
	                                                                       rowResult.getRegistrationInfo(),
	                                                                       rowResult.getQuestionResponses(),
	                                                                       rowResult.getCaseStatus(),
	                                                                       communityId, languageId, serviceId,
	                                                                       dataSourceId);
	        
	        caseSetServiceImpl.addCaseForService(caseRequest, userDTO);
	        
	        // Update source mapping
	        updateSourceMapping(communityId, serviceId, dataSourceId);
	        
	    } catch (Exception e) {
	        logger.error("Failed to process successful row", e);
	        throw e;
	    }
	}

	private AddApplicantRequest createMinimalApplicantRequest(AddApplicantRequest template,
	                                                         RegistrationInfoList registrationInfo,
	                                                         String dataSourceId) {
	    AddApplicantRequest request = new AddApplicantRequest();
	    request.setCommunityId(template.getCommunityId());
	    request.setPreferredLanguageId(template.getPreferredLanguageId());
	    request.setLaporTBUserFlag(true);
	    request.setUserType("Applicant");
	    request.setRegistrationInfoList(registrationInfo);
	    request.setDataSourceId(dataSourceId);
	    request.setReqCreatedDate(registrationInfo.getCreatedDate());
	    request.setReqLastModifiedDate(registrationInfo.getCreatedDate());
	    
	    // Set device details
	    DeviceDetails dd = new DeviceDetails();
	    dd.setSerialNumber(registrationInfo.getUuid());
	    request.setDeviceDetails(dd);
	    
	    // Set communication details
	    CommunicationDetails comm = new CommunicationDetails();
	    comm.setChannel("Default"); // Or get from master source
	    request.setCommunicationDetails(comm);
	    
	    return request;
	}

	private void sendCompletionEmail(String fileName, long successCount, 
	                               Map<Integer, ExcelErrorDetails> errorMap,
	                               String communityId, Long languageId) {
	    
	    String body = String.format("Uploaded %s file with %d success records. Records are limited to 5000 rows per upload.", 
	                               fileName, successCount);
	    
	    MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(mailFrom, mailTo, null, 
	                                                       "Bulk Service Upload", body);
	    
	    if (!errorMap.isEmpty()) {
	        List<ExcelErrorDetails> errorList = new ArrayList<>(errorMap.values());
	        ExcelErrorLogs errorLogs = addExcelErrorLogs(communityId, languageId, fileName, errorList);
	        File excel = createExcel(errorLogs);
	        if (excel != null) {
	            mailUtilityDTO.setFiles(new File[]{excel});
	        }
	    }
	    
	    try {
	        sendgridMailUtility.sendEmail(mailUtilityDTO);
	    } catch (Exception ex) {
	        logger.error("Failed to send completion email", ex);
	    }
	}

	public File createExcel(ExcelErrorLogs excelErrorLogs) {
		HSSFWorkbook workbook = new HSSFWorkbook();
		HSSFSheet sheet = workbook.createSheet("errors");
		int simpleCounter = 1;
		Map<Long, Object[]> data = new TreeMap<>();
		data.put(0L, new Object[] { "File name", "Row Number", "Field Name", "Error details", "Community Id",
				"Service Id", "Survey Id" });
		if (!CollectionUtils.isEmpty(excelErrorLogs.getError())) {
			for (ExcelErrorDetails details : excelErrorLogs.getError()) {
				data.put((long) simpleCounter,
						new Object[] { excelErrorLogs.getFileName(), String.valueOf(details.getRowNo()),
								details.getFieldName(), details.getErrorDetails(), excelErrorLogs.getCommunityId(),
								String.valueOf(excelErrorLogs.getServiceId()),
								String.valueOf(excelErrorLogs.getSurveyId()) });
				simpleCounter++;
			}
		}
		Set<Long> keySet = data.keySet();
		int rownum = 0;
		for (Long key : keySet) {
			Row row = sheet.createRow(rownum++);
			Object[] objArr = data.get(key);
			int cellnum = 0;
			for (Object obj : objArr) {
				Cell cell = row.createCell(cellnum++);
				if (obj instanceof String string) {
					cell.setCellValue(string);

					int textLength = string.length();

					sheet.autoSizeColumn(cell.getColumnIndex());
					sheet.setColumnWidth(cell.getColumnIndex(), sheet.getColumnWidth(cell.getColumnIndex()) + 1000);

				}

			}

		}

		File file = null;

		try {

			String fileName = errorExcelPath + "/" + "errors.xls";

			file = new File(fileName);

			FileOutputStream out = new FileOutputStream(file);

			workbook.write(out);

			out.close();

		} catch (Exception e) {

			e.printStackTrace();
			logger.error("Error message ------" + e.getMessage());

		}
		return file;

	}


	public ExcelErrorLogs addExcelErrorLogs(String communityId, Long languageId, String fileName,
			List<ExcelErrorDetails> errorList) {

		ExcelErrorLogs excelErrorLogs = new ExcelErrorLogs();
		excelErrorLogs.setFileName(fileName);
		excelErrorLogs.setCommunityId(communityId);
		excelErrorLogs.setServiceId(languageId);
		excelErrorLogs.setError(errorList);
		try {
			return excelErrorLogsRepository.save(excelErrorLogs);
		} catch (Exception e) {
			logger.error("Error message ------" + e.getMessage());
		}
		return excelErrorLogs;

	}
	


}
